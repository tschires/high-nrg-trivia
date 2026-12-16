const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");

initializeApp();
const db = getFirestore();
const MAX_GLOBAL_PLAYERS = 25;

function normalize(value) {
  return String(value || "")
    .trim()
    .toLocaleLowerCase()
    .replace(/\s+/g, " ");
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

  const startedAt = Number(roomData.startedAt || 0);
  if (!startedAt || Date.now() - startedAt > 30000) {
    throw new HttpsError("deadline-exceeded", "The answer window has closed.");
  }

  const answerKey = await roomRef.collection("answerKeys").doc(String(questionIndex)).get();
  const correctAnswer = String(answerKey.data()?.answer || "").trim();
  if (!correctAnswer) throw new HttpsError("failed-precondition", "This question has no answer key.");

  const correct = normalize(answer) === normalize(correctAnswer);
  const points = correct ? 100 : 0;
  const answerRef = roomRef.collection("answers").doc(`${request.auth.uid}_${questionIndex}`);
  if ((await answerRef.get()).exists) {
    throw new HttpsError("already-exists", "You already answered this question.");
  }
  await answerRef.set({
    uid: request.auth.uid,
    questionIndex,
    answer,
    correct,
    points,
    submittedAt: FieldValue.serverTimestamp(),
  });

  return { correct, points, correctAnswer };
});

exports.joinGlobalMix = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to join Global Mix.");
  const uid = request.auth.uid;
  const name = String(request.data?.name || "Player").slice(0, 40);
  const avatar = String(request.data?.avatar || "avatar_neon_runner").slice(0, 80);
  const questions = Array.isArray(request.data?.questions) ? request.data.questions : [];
  if (!questions.length) throw new HttpsError("invalid-argument", "Questions are required.");

  const rooms = await db.collection("rooms").where("visibility", "==", "global").get();
  // Reconnect returning players to their existing room before assigning a new slot.
  for (const room of rooms.docs) {
    const existingPlayer = await room.ref.collection("players").doc(uid).get();
    if (existingPlayer.exists && ["playing", "paused"].includes(room.data().status)) {
      return { roomId: room.id, maxPlayers: MAX_GLOBAL_PLAYERS, reconnected: true };
    }
  }
  const candidates = rooms.docs
    .filter((doc) => ["playing", "paused"].includes(doc.data().status) && Number(doc.data().playerCount || 0) < MAX_GLOBAL_PLAYERS)
    .sort((a, b) => Number(a.data().roomNumber || 0) - Number(b.data().roomNumber || 0));

  for (const room of candidates) {
    const roomRef = room.ref;
    const playerRef = roomRef.collection("players").doc(uid);
    let joined = false;
    await db.runTransaction(async (tx) => {
      const currentRoom = await tx.get(roomRef);
      const currentPlayer = await tx.get(playerRef);
      if (!currentRoom.exists || currentPlayer.exists) { joined = true; return; }
      const data = currentRoom.data() || {};
      const count = Number(data.playerCount || 0);
      if (count >= MAX_GLOBAL_PLAYERS) return;
      const updates = { playerCount: count + 1, status: "playing" };
      if (!data.hostUid) { updates.hostUid = uid; updates.startedAt = Date.now(); }
      tx.update(roomRef, updates);
      joined = true;
    });
    if (joined) {
      await playerRef.set({ name, avatar });
      return { roomId: room.id, maxPlayers: MAX_GLOBAL_PLAYERS };
    }
  }

  const nextNumber = rooms.docs.reduce((max, doc) => Math.max(max, Number(doc.data().roomNumber || 0)), 0) + 1;
  const roomId = `GLOBAL-MIX-${nextNumber}`;
  const roomRef = db.collection("rooms").doc(roomId);
  const packed = questions.map((question) => ({ category: String(question.category || "General"), text: String(question.text || ""), source: String(question.source || "High NRG Trivia") }));
  await roomRef.create({ hostUid: uid, status: "playing", visibility: "global", roomNumber: nextNumber, playerCount: 1, questionIndex: 0, startedAt: Date.now(), questions: packed, createdAt: FieldValue.serverTimestamp() });
  const keyBatch = db.batch();
  questions.forEach((question, index) => keyBatch.set(roomRef.collection("answerKeys").doc(String(index)), { answer: String(question.answer || "") }));
  await keyBatch.commit();
  await roomRef.collection("players").doc(uid).set({ name, avatar });
  return { roomId, maxPlayers: MAX_GLOBAL_PLAYERS };
});

exports.leaveGlobalMix = onCall(async (request) => {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to leave Global Mix.");
  const roomId = String(request.data?.roomId || "");
  if (!roomId.startsWith("GLOBAL-MIX-")) throw new HttpsError("invalid-argument", "Invalid Global Mix room.");
  const roomRef = db.collection("rooms").doc(roomId);
  const playerRef = roomRef.collection("players").doc(request.auth.uid);
  const room = await roomRef.get();
  if (!room.exists) return { ok: true };
  const wasHost = room.data().hostUid === request.auth.uid;
  const currentCount = Number(room.data().playerCount || 1);
  await playerRef.delete();
  const remaining = await roomRef.collection("players").limit(1).get();
  if (remaining.empty) {
    await roomRef.update({ playerCount: 0, status: "paused", hostUid: "" });
  } else {
    const nextHost = remaining.docs[0].id;
    const updates = { playerCount: Math.max(1, currentCount - 1) };
    if (wasHost) updates.hostUid = nextHost;
    await roomRef.update(updates);
  }
  return { ok: true };
});
