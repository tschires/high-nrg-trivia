const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getAuth } = require("firebase-admin/auth");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();
const db = getFirestore();
const MAX_GLOBAL_PLAYERS = 25;
const GLOBAL_MATCH_QUESTIONS = 100;
const LEGACY_GLOBAL_MATCH_QUESTIONS = 5;
const PLAYER_TIMEOUT_MS = 90_000;
const ADMIN_EMAIL = "tschires@gmail.com";
const ADMIN_UID = "Q88EvuZvsuWvLmqsfz1jruQz6Ex1";

exports.notifyFriendRequest = onDocumentCreated("friendRequests/{userId}/incoming/{fromUid}", async (event) => {
  const request = event.data?.data() || {};
  const profile = await db.collection("profiles").doc(event.params.userId).get();
  const token = profile.get("notificationToken");
  if (!token) return null;
  await getMessaging().send({
    token,
    notification: {
      title: "New friend request",
      body: `${request.fromName || "A player"} wants to be your friend on High NRG Trivia.`,
    },
    data: { type: "friend_request", fromUid: event.params.fromUid },
  });
  return null;
});

exports.notifyRoomInvite = onDocumentCreated("roomInvites/{userId}/inbox/{inviteId}", async (event) => {
  const invite = event.data?.data() || {};
  const profile = await db.collection("profiles").doc(event.params.userId).get();
  const token = profile.get("notificationToken");
  if (!token) return null;
  await getMessaging().send({
    token,
    notification: {
      title: "Private game invite",
      body: `${invite.fromName || "A friend"} invited you to room ${invite.roomCode || event.params.inviteId}.`,
    },
    data: { type: "room_invite", roomCode: String(invite.roomCode || event.params.inviteId) },
  });
  return null;
});

exports.acceptFriendRequest = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to accept friend requests.");
  const fromUid = String(request.data?.fromUid || "");
  if (!fromUid || fromUid === request.auth.uid) throw new HttpsError("invalid-argument", "That friend request is invalid.");
  const userUid = request.auth.uid;
  const requestRef = db.collection("friendRequests").doc(userUid).collection("incoming").doc(fromUid);
  const currentProfileRef = db.collection("profiles").doc(userUid);
  const senderProfileRef = db.collection("profiles").doc(fromUid);
  const currentFriendRef = db.collection("friends").doc(userUid).collection("list").doc(fromUid);
  const senderFriendRef = db.collection("friends").doc(fromUid).collection("list").doc(userUid);
  await db.runTransaction(async (transaction) => {
    const friendRequest = await transaction.get(requestRef);
    if (!friendRequest.exists) throw new HttpsError("not-found", "That friend request is no longer available.");
    const currentProfile = await transaction.get(currentProfileRef);
    const senderProfile = await transaction.get(senderProfileRef);
    const current = currentProfile.data() || {};
    const sender = senderProfile.data() || {};
    const currentName = String(current.name || "Player");
    const currentAvatar = String(current.avatar || "avatar_neon_runner");
    const senderName = String(sender.name || friendRequest.get("name") || "Player");
    const senderAvatar = String(sender.avatar || friendRequest.get("avatar") || "avatar_neon_runner");
    transaction.set(currentFriendRef, { name: senderName, avatar: senderAvatar, matchesPlayed: 0, friendshipLevel: 1, addedAt: FieldValue.serverTimestamp() }, { merge: true });
    transaction.set(senderFriendRef, { name: currentName, avatar: currentAvatar, matchesPlayed: 0, friendshipLevel: 1, addedAt: FieldValue.serverTimestamp() }, { merge: true });
    transaction.delete(requestRef);
  });
  return { ok: true };
});

exports.searchPublicProfiles = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to search players.");
  const name = String(request.data?.name || "").trim();
  if (!name) return { players: [] };
  const snapshot = await db.collection("profiles").where("name", "==", name).limit(10).get();
  return {
    players: snapshot.docs
      .filter((doc) => doc.get("publicProfile") !== false)
      .map((doc) => ({
        uid: doc.id,
        name: String(doc.get("name") || "Player"),
        avatar: String(doc.get("avatar") || "avatar_neon_runner"),
      })),
  };
});

exports.getPublicProfile = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to view profiles.");
  const uid = String(request.data?.uid || "");
  if (!uid) throw new HttpsError("invalid-argument", "A player is required.");
  const profile = await db.collection("profiles").doc(uid).get();
  if (!profile.exists || profile.get("publicProfile") === false) {
    throw new HttpsError("not-found", "This profile is unavailable.");
  }
  const data = profile.data() || {};
  const account = await getAuth().getUser(uid);
  return {
    uid,
    name: String(data.name || "Player"),
    avatar: String(data.avatar || "avatar_neon_runner"),
    age: data.showAge ? String(data.age || "") : "",
    location: data.showLocation ? String(data.location || "") : "",
    bio: data.showBio ? String(data.bio || "") : "",
    points: Number(data.points || 0),
    level: Number(data.level || 1),
    localGames: Number(data.localGames || 0),
    globalGames: Number(data.globalGames || 0),
    localPoints: Number(data.localPoints || 0),
    globalPoints: Number(data.globalPoints || 0),
    correct: Number(data.correct || 0),
    answered: Number(data.answered || 0),
    streak: Number(data.streak || 0),
    xp: Number(data.xp || 0),
    isAdmin: uid === ADMIN_UID || String(account.email || "").toLowerCase() === ADMIN_EMAIL,
  };
});

exports.deleteAccount = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to delete your account.");
  const uid = request.auth.uid;
  await cleanupAccountReferences(uid);
  const refs = [
    db.collection("profiles").doc(uid),
    db.collection("publicProfiles").doc(uid),
    db.collection("leaderboards").doc(uid),
    db.collection("presence").doc(uid),
    db.collection("friends").doc(uid),
    db.collection("friendRequests").doc(uid),
    db.collection("roomInvites").doc(uid),
  ];
  await Promise.all(refs.map((ref) => db.recursiveDelete(ref)));
  await getAuth().deleteUser(uid);
  return { ok: true };
});

async function deleteMatchingSubcollection(rootRef, collectionName, uid) {
  const snapshot = await rootRef.collection(collectionName).get();
  const matches = snapshot.docs.filter((doc) => {
    const data = doc.data() || {};
    return doc.id === uid || data.uid === uid || data.fromUid === uid || data.toUid === uid;
  });
  await Promise.all(matches.map((doc) => doc.ref.delete()));
}

async function cleanupAccountReferences(uid) {
  for (const collectionName of ["friends", "friendRequests", "roomInvites", "friendActivity"]) {
    const roots = await db.collection(collectionName).listDocuments();
    await Promise.all(roots.map(async (rootRef) => {
      if (rootRef.id === uid) return;
      const children = collectionName === "friends" ? ["list"] : ["incoming", "inbox", "feed"];
      for (const child of children) await deleteMatchingSubcollection(rootRef, child, uid);
    }));
  }

  const reports = await db.collection("questionReports").where("uid", "==", uid).get();
  await Promise.all(reports.docs.map((doc) => doc.ref.delete()));

  const rooms = await db.collection("rooms").listDocuments();
  await Promise.all(rooms.map(async (roomRef) => {
    const room = await roomRef.get();
    if (!room.exists) return;
    const playerRef = roomRef.collection("players").doc(uid);
    const player = await playerRef.get();
    const [reactions, chat, answers] = await Promise.all([
      roomRef.collection("reactions").where("uid", "==", uid).get(),
      roomRef.collection("chat").where("uid", "==", uid).get(),
      roomRef.collection("answers").where("uid", "==", uid).get(),
    ]);
    const deletes = [...reactions.docs, ...chat.docs, ...answers.docs, ...(player.exists ? [player] : [])];
    await Promise.all(deletes.map((doc) => doc.ref.delete()));
    if (room.get("hostUid") === uid) {
      const remaining = await roomRef.collection("players").get();
      await roomRef.update({
        hostUid: remaining.docs[0]?.id || "",
        playerCount: remaining.size,
        status: remaining.size ? room.get("status") : "paused",
      });
    }
  }));
}

function normalize(value) {
  return String(value || "")
    .trim()
    .toLowerCase()
    .replace(/\s+/g, " ")
    .replace(/^(the|a|an) /, "");
}

async function pruneStaleGlobalPlayers(roomRef, roomData) {
  const playerSnapshot = await roomRef.collection("players").get();
  const now = Date.now();
  const stale = playerSnapshot.docs.filter((doc) => {
    const lastSeen = Number(doc.get("lastSeenAt") || 0);
    return !lastSeen || now - lastSeen >= PLAYER_TIMEOUT_MS;
  });
  if (!stale.length) return;
  const batch = db.batch();
  stale.forEach((doc) => batch.delete(doc.ref));
  const active = playerSnapshot.docs.filter((doc) => !stale.includes(doc));
  const nextHost = active[0]?.id || "";
  batch.update(roomRef, {
    playerCount: active.length,
    status: active.length ? roomData.status : "paused",
    hostUid: nextHost,
  });
  await batch.commit();
}

exports.submitAnswer = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to submit an answer.");

  const roomId = String(request.data?.roomId || "");
  const questionIndex = Number(request.data?.questionIndex);
  const answer = String(request.data?.answer || "").trim();
  if (!roomId || !Number.isInteger(questionIndex) || !answer) {
    throw new HttpsError("invalid-argument", "A room, question, and answer are required.");
  }

  const roomRef = db.collection("rooms").doc(roomId);
  const room = await roomRef.get();
  if (!room.exists) throw new HttpsError("not-found", "That room no longer exists.");

  const roomData = room.data() || {};
  if (roomData.status !== "playing" || Number(roomData.questionIndex) !== questionIndex) {
    throw new HttpsError("failed-precondition", "That question is no longer active.");
  }

  const player = await roomRef.collection("players").doc(request.auth.uid).get();
  if (!player.exists) throw new HttpsError("permission-denied", "You are not a player in this room.");
  if (roomData.visibility === "global" && questionIndex < (player.get("firstQuestionIndex") ?? 0)) {
    throw new HttpsError("failed-precondition", "You can answer starting with the next question.");
  }

  const startedAt = Number(roomData.startedAt || 0);
  if (!startedAt || Date.now() - startedAt > 30000) {
    throw new HttpsError("deadline-exceeded", "The answer window has closed.");
  }

  const answerKey = await roomRef.collection("answerKeys").doc(String(questionIndex)).get();
  const key = answerKey.data();
  const correctAnswer = String(key?.answer || "").trim();
  if (!correctAnswer) throw new HttpsError("failed-precondition", "This question has no answer key.");

  const acceptedAnswers = Array.isArray(key.acceptedAnswers) ? key.acceptedAnswers : [];
  const normalizedAnswer = normalize(answer);
  const correct = normalizedAnswer !== "" && [correctAnswer, ...acceptedAnswers].some(
    (value) => typeof value === "string" && normalize(value) === normalizedAnswer
  );
  const points = correct ? 100 : 0;
  const answerRef = roomRef.collection("answers").doc(`${request.auth.uid}_${questionIndex}`);
  const roomPlayerRef = roomRef.collection("players").doc(request.auth.uid);
  const profileRef = db.collection("profiles").doc(request.auth.uid);
  const leaderboardRef = db.collection("leaderboards").doc(request.auth.uid);
  await db.runTransaction(async (transaction) => {
    const existingAnswer = await transaction.get(answerRef);
    if (existingAnswer.exists) {
      throw new HttpsError("already-exists", "You already answered this question.");
    }
    transaction.set(answerRef, {
      uid: request.auth.uid,
      questionIndex,
      answer,
      correct,
      points,
      submittedAt: FieldValue.serverTimestamp(),
    });
    transaction.set(roomPlayerRef, {
      points: FieldValue.increment(points),
      lastSeenAt: Date.now(),
    }, { merge: true });
    transaction.set(profileRef, {
      points: FieldValue.increment(points),
      globalPoints: FieldValue.increment(points),
      correct: FieldValue.increment(correct ? 1 : 0),
      globalCorrect: FieldValue.increment(correct ? 1 : 0),
      answered: FieldValue.increment(1),
      globalAnswered: FieldValue.increment(1),
      xp: FieldValue.increment(points + (correct ? 25 : 0)),
      updatedAt: FieldValue.serverTimestamp(),
    }, { merge: true });
    transaction.set(leaderboardRef, {
      points: FieldValue.increment(points),
      globalPoints: FieldValue.increment(points),
      updatedAt: FieldValue.serverTimestamp(),
    }, { merge: true });
  });

  return { correct, points, correctAnswer };
});

exports.joinGlobalMix = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to join Global Mix.");
  const uid = request.auth.uid;
  const name = String(request.data?.name || "Player").slice(0, 40);
  const avatar = String(request.data?.avatar || "avatar_neon_runner").slice(0, 80);
  const forceNew = request.data?.forceNew === true;
  const questions = Array.isArray(request.data?.questions) ? request.data.questions : [];
  const questionCount = questions.length;
  if (![GLOBAL_MATCH_QUESTIONS, LEGACY_GLOBAL_MATCH_QUESTIONS].includes(questionCount)) {
    throw new HttpsError("invalid-argument", "Global Mix requires 100 questions (5 for older apps).");
  }
  const packed = questions.map((question) => ({ category: String(question.category || "General"), text: String(question.text || ""), source: String(question.source || "High NRG Trivia") }));
  const allocatorRef = db.collection("globalMix").doc("allocator");
  const allocatorBefore = await allocatorRef.get();
  const existingRoomId = String(allocatorBefore.get("roomId") || "");
  if (existingRoomId) {
    const existingRoomRef = db.collection("rooms").doc(existingRoomId);
    const existingRoom = await existingRoomRef.get();
    if (existingRoom.exists) await pruneStaleGlobalPlayers(existingRoomRef, existingRoom.data());
  }
  const result = await db.runTransaction(async (tx) => {
    const allocatorSnap = await tx.get(allocatorRef);
    const allocator = allocatorSnap.data() || {};
    const currentRoomId = String(allocator.roomId || "");
    const currentRoomRef = currentRoomId ? db.collection("rooms").doc(currentRoomId) : null;
    const currentRoomSnap = currentRoomRef ? await tx.get(currentRoomRef) : null;
    const currentRoom = currentRoomSnap?.exists ? currentRoomSnap.data() : null;
    const currentCanJoin = !forceNew && currentRoom && ["playing", "paused"].includes(currentRoom.status)
      && currentRoom.visibility === "global"
      && Array.isArray(currentRoom.questions)
      && currentRoom.questions.length === questionCount
      && Number(currentRoom.questionIndex || 0) < questionCount
      && Number(currentRoom.playerCount || 0) < MAX_GLOBAL_PLAYERS;

    if (currentCanJoin && currentRoomRef) {
      const playerRef = currentRoomRef.collection("players").doc(uid);
      const playerSnap = await tx.get(playerRef);
      const firstQuestionIndex = Number(currentRoom.questionIndex || 0) + (currentRoom.status === "playing" && questionCount === GLOBAL_MATCH_QUESTIONS ? 1 : 0);
      if (firstQuestionIndex >= questionCount) return null;
      tx.update(currentRoomRef, {
        playerCount: Number(currentRoom.playerCount || 0) + (playerSnap.exists ? 0 : 1),
        status: "playing",
        hostUid: currentRoom.hostUid || uid,
        startedAt: currentRoom.hostUid ? currentRoom.startedAt : Date.now(),
      });
      tx.set(playerRef, { name, avatar, lastSeenAt: Date.now(), firstQuestionIndex }, { merge: true });
      return { roomId: currentRoomId, maxPlayers: MAX_GLOBAL_PLAYERS, firstQuestionIndex };
    }

    const nextNumber = Number(allocator.nextNumber || 0) + 1;
    const roomId = `GLOBAL-MIX-${nextNumber}`;
    const roomRef = db.collection("rooms").doc(roomId);
    tx.set(allocatorRef, { roomId, nextNumber, updatedAt: FieldValue.serverTimestamp() }, { merge: true });
    tx.set(roomRef, { hostUid: uid, status: "playing", visibility: "global", roomNumber: nextNumber, playerCount: 1, questionIndex: 0, startedAt: Date.now(), questions: packed, createdAt: FieldValue.serverTimestamp() });
    questions.forEach((question, index) => {
      const acceptedAnswers = Array.isArray(question.acceptedAnswers)
        ? question.acceptedAnswers.filter((value) => typeof value === "string" && value.trim()).slice(0, 12)
        : [];
      tx.set(roomRef.collection("answerKeys").doc(String(index)), { answer: String(question.answer || ""), acceptedAnswers });
    });
    tx.set(roomRef.collection("players").doc(uid), { name, avatar, lastSeenAt: Date.now(), firstQuestionIndex: 0 });
    return { roomId, maxPlayers: MAX_GLOBAL_PLAYERS, firstQuestionIndex: 0 };
  });
  if (!result) throw new HttpsError("failed-precondition", "The Global Mix is between rounds. Please try again.");
  return result;
});

exports.revealGlobalAnswer = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to reveal the answer.");
  const roomId = String(request.data?.roomId || "");
  const questionIndex = Number(request.data?.questionIndex);
  if (!roomId || !Number.isInteger(questionIndex) || questionIndex < 0) {
    throw new HttpsError("invalid-argument", "Invalid room question.");
  }
  const roomRef = db.collection("rooms").doc(roomId);
  const room = await roomRef.get();
  if (!room.exists || !["global", "private"].includes(room.get("visibility"))) {
    throw new HttpsError("not-found", "That room is no longer available.");
  }
  const player = await roomRef.collection("players").doc(request.auth.uid).get();
  if (!player.exists) throw new HttpsError("permission-denied", "You are not in that room.");
  if (Number(room.get("questionIndex") || 0) !== questionIndex) {
    throw new HttpsError("failed-precondition", "That question is no longer active.");
  }
  const startedAt = Number(room.get("startedAt") || 0);
  if (Date.now() - startedAt < 29_000) {
    throw new HttpsError("failed-precondition", "That question is still active.");
  }
  const answerKey = await roomRef.collection("answerKeys").doc(String(questionIndex)).get();
  if (!answerKey.exists) throw new HttpsError("not-found", "The answer is unavailable.");
  return { correctAnswer: String(answerKey.get("answer") || "") };
});

exports.leaveGlobalMix = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to leave Global Mix.");
  const roomId = String(request.data?.roomId || "");
  if (!roomId.startsWith("GLOBAL-MIX-")) throw new HttpsError("invalid-argument", "Invalid Global Mix room.");
  const roomRef = db.collection("rooms").doc(roomId);
  const playerRef = roomRef.collection("players").doc(request.auth.uid);
  const room = await roomRef.get();
  if (!room.exists) return { ok: true };
  await pruneStaleGlobalPlayers(roomRef, room.data());
  await playerRef.delete();
  const remaining = await roomRef.collection("players").get();
  await roomRef.update(remaining.empty
    ? { playerCount: 0, status: "paused", hostUid: "" }
    : { playerCount: remaining.size, status: "playing", hostUid: remaining.docs[0].id });
  return { ok: true };
});

exports.recoverGlobalMix = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to recover Global Mix.");
  const roomId = String(request.data?.roomId || "");
  if (!roomId.startsWith("GLOBAL-MIX-")) throw new HttpsError("invalid-argument", "Invalid Global Mix room.");
  const roomRef = db.collection("rooms").doc(roomId);
  const room = await roomRef.get();
  if (!room.exists) throw new HttpsError("not-found", "That Global Mix room no longer exists.");
  await pruneStaleGlobalPlayers(roomRef, room.data());
  const freshRoom = await roomRef.get();
  const activePlayers = await roomRef.collection("players").get();
  const active = activePlayers.docs;
  if (!active.length) {
    await roomRef.update({ playerCount: 0, status: "paused", hostUid: "" });
    return { ok: true, status: "paused" };
  }
  const currentHost = freshRoom.get("hostUid") || "";
  if (!active.some((doc) => doc.id === currentHost)) {
    await roomRef.update({ playerCount: active.length, status: "playing", hostUid: active[0].id });
  } else if (Number(freshRoom.get("playerCount") || 0) !== active.length) {
    await roomRef.update({ playerCount: active.length });
  }
  return { ok: true, status: "playing", hostUid: active.some((doc) => doc.id === currentHost) ? currentHost : active[0].id };
});
