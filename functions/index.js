const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore, FieldValue } = require("firebase-admin/firestore");

initializeApp();
const db = getFirestore();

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
