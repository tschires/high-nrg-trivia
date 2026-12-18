package com.worldtrivia.app

import android.app.Activity
import android.Manifest
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Typeface
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.perf.FirebasePerformance
import com.google.firebase.messaging.FirebaseMessaging
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.io.File
import java.io.FileOutputStream

private val Ink = Color(0xFFF5F1FA)
private val Black = Color(0xFF08070B)
private val Purple = Color(0xFF2B0B3F)
private val DarkPurple = Color(0xFF160C21)
private val Neon = Color(0xFF39FF14)
private val Canvas = Black
private val Surface = Color(0xFF14111A)
private val Muted = Color(0xFFAAA2B4)
private val Coral = Neon
private const val ADMIN_EMAIL = "tschires@gmail.com"
private const val ADMIN_UID = "Q88EvuZvsuWvLmqsfz1jruQz6Ex1"

private fun isAdminAccount(user: FirebaseUser?): Boolean =
    user?.email?.equals(ADMIN_EMAIL, ignoreCase = true) == true

data class Question(
    val category: String,
    val text: String,
    val answers: List<String>,
    val correct: Int,
    val source: String,
    val acceptedAnswers: List<String> = emptyList()
)
private data class RawQuestion(
    val category: String,
    val text: String,
    val answer: String,
    val source: String,
    val acceptedAnswers: List<String>
)
private data class PlayerStats(val localGames: Int, val localPoints: Int, val localCorrect: Int, val localAnswered: Int, val globalGames: Int, val globalPoints: Int, val globalCorrect: Int, val globalAnswered: Int, val streak: Int, val xp: Int) {
    val games: Int get() = localGames + globalGames
    val points: Int get() = localPoints + globalPoints
    val correct: Int get() = localCorrect + globalCorrect
    val answered: Int get() = localAnswered + globalAnswered
    val level: Int get() = (xp / 1000) + 1
    val levelProgress: Float get() = (xp % 1000) / 1000f
}
private data class AppSettings(val sound: Boolean, val haptics: Boolean, val musicVolume: Float, val effectsVolume: Float, val notifications: Boolean)
private data class ProfilePrivacy(val publicProfile: Boolean, val showAge: Boolean, val showLocation: Boolean, val showBio: Boolean)
private data class CloudRanking(val uid: String, val name: String, val localPoints: Int, val globalPoints: Int, val totalPoints: Int, val weeklyPoints: Int, val monthlyPoints: Int, val avatar: String)
private data class MatchRecord(val mode: String, val score: Int, val correct: Int, val total: Int, val createdAt: Long)
private data class FriendActivity(val name: String, val text: String, val createdAt: Long)
private data class RoomChatMessage(val uid: String, val name: String, val text: String, val announcement: Boolean = false, val reaction: Boolean = false, val createdAt: Long = 0L)
private data class FriendProfile(val uid: String, val name: String, val avatar: String, val matchesPlayed: Int = 0, val online: Boolean = false, val sharedPoints: Int = 0) {
    val friendshipLevel: Int get() = (1 + matchesPlayed / 5).coerceAtMost(10)
}
private data class FriendRequest(val uid: String, val name: String, val avatar: String)
private data class RoomInvite(val id: String, val code: String, val fromName: String)
private data class PublicProfile(
    val uid: String,
    val name: String,
    val avatar: String,
    val age: String,
    val location: String,
    val bio: String,
    val points: Int,
    val level: Int,
    val localGames: Int = 0,
    val globalGames: Int = 0,
    val localPoints: Int = 0,
    val globalPoints: Int = 0,
    val correct: Int = 0,
    val answered: Int = 0,
    val streak: Int = 0,
    val xp: Int = 0,
    val isAdmin: Boolean = false
)
private data class Achievement(val title: String, val detail: String, val unlocked: Boolean, val badge: String)

private object EasterEggStore {
    private const val PREFS = "high_nrg_easter_eggs"
    fun bananaPancakes(context: Context): Boolean = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("banana_pancakes", false)
    fun unlockBananaPancakes(context: Context) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("banana_pancakes", true).apply() }
}

private object DailyChallengeStore {
    private const val PREFS = "high_nrg_daily"
    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    fun completedToday(context: Context): Boolean = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("completed", "") == today()
    fun markCompleted(context: Context) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("completed", today()).apply() }
}

private fun matchDate(timestamp: Long): String = if (timestamp <= 0L) "Just now" else SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
private fun chatTime(timestamp: Long): String = if (timestamp <= 0L) "now" else SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))

private fun shareProfile(context: Context, uid: String, name: String) {
    val link = "https://high-nrg-trivia.web.app/join?player=$uid"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Join me on High NRG Trivia")
        putExtra(Intent.EXTRA_TEXT, "Play High NRG Trivia with $name! Join here: $link")
    }
    context.startActivity(Intent.createChooser(intent, "Share High NRG Trivia"))
}

private fun shareRoomInvite(context: Context, roomCode: String) {
    val link = "https://high-nrg-trivia.web.app/join?room=$roomCode"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Join my High NRG Trivia room")
        putExtra(Intent.EXTRA_TEXT, "Join my private High NRG Trivia game! Room code: $roomCode\n$link")
    }
    context.startActivity(Intent.createChooser(intent, "Share Private Room"))
}

private fun shareResults(context: Context, score: Int, correct: Int, total: Int, mode: String) {
    val text = "I scored $score points in High NRG Trivia ($correct/$total correct) in $mode!"
    runCatching {
        val bitmap = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        canvas.drawColor(android.graphics.Color.rgb(8, 7, 11))
        val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(57, 255, 20) }
        canvas.drawRect(64f, 90f, 1016f, 98f, accent)
        canvas.drawCircle(160f, 250f, 86f, accent)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(245, 241, 250); typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val muted = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(170, 162, 180); typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL) }
        val neon = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(57, 255, 20); typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        canvas.drawText("HIGH NRG", 96f, 190f, neon)
        canvas.drawText("TRIVIA", 96f, 235f, ink)
        canvas.drawText("RESULTS", 96f, 385f, neon)
        canvas.drawText(mode.uppercase(Locale.getDefault()), 96f, 435f, muted)
        ink.textSize = 170f; canvas.drawText(score.toString(), 96f, 700f, ink)
        muted.textSize = 34f; canvas.drawText("POINTS", 100f, 755f, muted)
        neon.textSize = 52f; canvas.drawText("$correct / $total", 96f, 900f, neon)
        muted.textSize = 30f; canvas.drawText("CORRECT ANSWERS", 100f, 950f, muted)
        canvas.drawRect(96f, 1030f, 984f, 1038f, accent)
        ink.textSize = 36f; canvas.drawText("Play again. Bring the energy.", 96f, 1140f, ink)
        muted.textSize = 26f; canvas.drawText("high-nrg-trivia.web.app", 96f, 1210f, muted)
        val file = File(context.cacheDir, "high-nrg-results.png")
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = android.content.ClipData.newRawUri("High NRG Trivia results", uri)
        }
        context.startActivity(Intent.createChooser(intent, "Share your results card"))
    }.onFailure {
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, "Share your results"))
    }
}

private fun achievements(stats: PlayerStats, recentPacks: Set<String> = emptySet(), bananaPancakes: Boolean = false): List<Achievement> = listOf(
    Achievement("FIRST SPARK", "Finish your first match", stats.games >= 1, "⚡"),
    Achievement("BRAIN BUZZ", "Answer 10 questions correctly", stats.correct >= 10, "🧠"),
    Achievement("PERFECT ROUND", "Get every answer right", stats.games > 0 && stats.correct > 0 && stats.correct == stats.answered, "💎"),
    Achievement("10-GAME STREAK", "Build a 10-game streak", stats.streak >= 10, "🔥"),
    Achievement("GLOBAL CHAMPION", "Earn 1,000 online points", stats.globalPoints >= 1000, "🏆"),
    Achievement("MOVIE BUFF", "Finish a Movies pack match", "movies" in recentPacks, "🎬"),
    Achievement("SCIENCE MASTER", "Finish a Science pack match", "science" in recentPacks, "🧪"),
    Achievement("BANANA PANCAKES", "Discover the profile music easter egg", bananaPancakes, "🍌")
)

private fun profileTitle(stats: PlayerStats): String = when {
    stats.globalPoints >= 1000 -> "GLOBAL POWERHOUSE"
    stats.correct >= 50 -> "BRAIN BUZZER"
    stats.games >= 5 -> "REGULAR PLAYER"
    else -> "ROOKIE SPARK"
}
private data class RoomPlayer(val uid: String, val name: String, val avatar: String, val firstQuestionIndex: Int, val points: Int = 0, val lastSeenAt: Long = 0L)
private data class GlobalRoomEntry(val code: String, val firstQuestionIndex: Int)
private data class PublicRoom(val code: String, val playerCount: Int)
private data class MultiplayerQuestion(val category: String, val text: String, val answer: String, val source: String)
private data class RoomSession(val hostUid: String, val status: String, val questionIndex: Int, val startedAt: Long, val questions: List<MultiplayerQuestion>, val packId: String = "general", val questionsPerRound: Int = 5, val rounds: Int = 1)

private fun packLabel(id: String): String = when (id) {
    "movies" -> "Movies"
    "music" -> "Music"
    "sports" -> "Sports"
    "science" -> "Science"
    "history" -> "History"
    "gaming" -> "Gaming"
    else -> "General"
}
private fun packIcon(id: String): String = when (id) {
    "movies" -> "🎬"
    "music" -> "🎵"
    "sports" -> "🏆"
    "science" -> "🧪"
    "history" -> "🏛️"
    "gaming" -> "🎮"
    else -> "⚡"
}
private fun packColor(id: String): Color = when (id) {
    "movies" -> Color(0xFFFF4D8D)
    "music" -> Color(0xFFB66CFF)
    "sports" -> Color(0xFFFFA62B)
    "science" -> Color(0xFF41D9FF)
    "history" -> Color(0xFFFFD166)
    "gaming" -> Color(0xFF7CFF6B)
    else -> Neon
}

private object PackHistoryStore {
    private const val PREFS = "high_nrg_pack_history"
    fun recent(context: Context): List<String> = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("recent", "")
        ?.split(",")?.filter { it.isNotBlank() }.orEmpty()
    fun mark(context: Context, id: String) {
        val values = (listOf(id) + recent(context)).distinct().take(5)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("recent", values.joinToString(",")).apply()
    }
}

private object Feedback {
    private fun play(context: Context, resource: Int, volume: Float) {
        val settings = SettingsStore.read(context)
        if (!settings.sound || settings.effectsVolume <= 0f) return
        MediaPlayer.create(context, resource)?.apply {
            setVolume(volume * settings.effectsVolume, volume * settings.effectsVolume)
            setOnCompletionListener { it.release() }
            start()
        }
    }
    fun tap(context: Context) = play(context, R.raw.tap, .65f)
    fun correct(context: Context) = play(context, R.raw.correct, 1f)
    fun incorrect(context: Context) = play(context, R.raw.incorrect, .85f)
    fun preview(context: Context) = tap(context)
}

private object MenuMusic {
    private var player: MediaPlayer? = null
    private var wantsToPlay = false
    private var currentTrack = 0

    fun update(context: Context, enabled: Boolean, track: Int = R.raw.menu_music) {
        wantsToPlay = enabled
        if (!enabled || !SettingsStore.read(context).sound) {
            stop()
            return
        }
        if (player == null || currentTrack != track) {
            player?.release()
            currentTrack = track
            player = MediaPlayer.create(context.applicationContext, track)?.apply {
                isLooping = true
                start()
            }
        }
        val volume = .32f * SettingsStore.read(context).musicVolume
        player?.setVolume(volume, volume)
    }

    fun pause() { player?.pause() }

    fun resume(context: Context) {
        if (wantsToPlay && SettingsStore.read(context).sound) {
            if (player == null) update(context, true) else player?.start()
        }
    }

    fun stop() {
        player?.release()
        player = null
        currentTrack = 0
    }

    fun preview(context: Context) {
        if (!SettingsStore.read(context).sound || SettingsStore.read(context).musicVolume <= 0f) return
        MediaPlayer.create(context.applicationContext, R.raw.menu_music)?.apply {
            isLooping = false
            val volume = .32f * SettingsStore.read(context).musicVolume
            setVolume(volume, volume)
            setOnCompletionListener { it.release() }
            start()
        }
    }
}

private object GameMusic {
    private var player: MediaPlayer? = null
    private var wantsToPlay = false
    private var trackIndex = 0
    private val tracks = listOf(R.raw.game_music, R.raw.menu_music, R.raw.profile_chilll)

    fun update(context: Context, enabled: Boolean) {
        wantsToPlay = enabled
        if (!enabled || !SettingsStore.read(context).sound) {
            stop()
            return
        }
        if (player == null) startCurrent(context.applicationContext)
        val volume = .28f * SettingsStore.read(context).musicVolume
        player?.setVolume(volume, volume)
    }

    private fun startCurrent(context: Context) {
        player?.release()
        player = MediaPlayer.create(context, tracks[trackIndex])?.apply {
            setOnCompletionListener {
                trackIndex = (trackIndex + 1) % tracks.size
                if (wantsToPlay && SettingsStore.read(context).sound) startCurrent(context)
            }
            val volume = .28f * SettingsStore.read(context).musicVolume
            setVolume(volume, volume)
            start()
        }
    }

    fun pause() { player?.pause() }
    fun resume(context: Context) { if (wantsToPlay && SettingsStore.read(context).sound) { if (player == null) startCurrent(context.applicationContext) else player?.start() } }
    fun stop() { player?.release(); player = null; wantsToPlay = false; trackIndex = 0 }
}

@Composable
private fun MusicToggle() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(SettingsStore.read(context).sound) }
    TextButton(onClick = {
        enabled = !enabled
        SettingsStore.setSound(context, enabled)
        MenuMusic.update(context, enabled)
        GameMusic.update(context, enabled)
    }) { Text(if (enabled) "♫ MUSIC ON" else "♫ MUSIC OFF", color = if (enabled) Neon else Muted, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
}

private val AnswerWhitespace = Regex("[\\s\\p{Z}]+")
private val LeadingAnswerArticle = Regex("^(the|a|an) ")

private fun friendlyError(error: Throwable?, fallback: String): String {
    val raw = error?.message.orEmpty()
    val text = raw.lowercase()
    return when {
        text.contains("permission_denied") || text.contains("missing or insufficient permissions") -> "You don’t have permission to do that. Check your account and try again."
        text.contains("network") || text.contains("unable to resolve host") || text.contains("unavailable") -> "Connection problem. Check your internet and try again."
        text.contains("deadline") || text.contains("timed out") -> "That took too long. Check your connection and try again."
        text.contains("unauthenticated") || text.contains("sign in") -> "Please sign in again to continue."
        text.contains("not-found") || text.contains("not found") -> "We couldn’t find that room or player."
        else -> fallback
    }
}

private fun normalizeTriviaAnswer(answer: String): String =
    answer.trim().lowercase().replace(AnswerWhitespace, " ").replace(LeadingAnswerArticle, "")

private object QuestionBank {
    fun sourceKey(pack: String, text: String): String = "$pack:${text.trim().lowercase()}"
    fun sourceDocumentId(pack: String, text: String): String = "asset_${pack}_${text.trim().lowercase().hashCode().toUInt().toString(16)}"

    fun builtInForAdmin(context: Context, pack: String): List<Map<String, String>> {
        val source = JSONArray(context.assets.open("packs/$pack.json").bufferedReader().use { it.readText() })
        return buildList {
            for (index in 0 until source.length()) {
                val item = source.getJSONObject(index)
                val text = item.optString("question").trim()
                val answer = item.optString("answer").trim()
                if (text.isNotBlank() && answer.isNotBlank()) add(mapOf(
                    "sourceKey" to sourceKey(pack, text), "pack" to pack, "category" to item.optString("category", "General"),
                    "question" to text, "answer" to answer, "aliases" to (0 until (item.optJSONArray("acceptedAnswers")?.length() ?: 0)).mapNotNull { item.optJSONArray("acceptedAnswers")?.optString(it)?.trim()?.takeIf(String::isNotBlank) }.joinToString(", "),
                    "source" to item.optString("source", "High NRG Trivia pack")
                ))
            }
        }
    }

    fun load(context: Context, pack: String, limit: Int = 5): List<Question> {
        val json = context.assets.open("packs/$pack.json").bufferedReader().use { it.readText() }
        val source = JSONArray(json)
        val raw = buildList {
            for (index in 0 until source.length()) {
                val item = source.getJSONObject(index)
                val text = item.optString("question").trim()
                val answer = item.optString("answer").trim()
                if (text.isNotEmpty() && answer.isNotEmpty()) {
                    val aliases = item.optJSONArray("acceptedAnswers")
                    val acceptedAnswers = buildList {
                        if (aliases != null) {
                            for (aliasIndex in 0 until aliases.length()) {
                                val alias = (aliases.opt(aliasIndex) as? String)?.trim().orEmpty()
                                if (alias.isNotEmpty()) add(alias)
                            }
                        }
                    }
                    add(RawQuestion(item.optString("category", "General"), text, answer,
                        item.optString("source", "High NRG Trivia pack"), acceptedAnswers))
                }
            }
        }
        val answerPool = raw.map { it.answer }.distinct()
        val random = kotlin.random.Random(System.nanoTime())
        return raw.shuffled().distinctBy { it.text.lowercase() }.take(limit).mapNotNull { item ->
            val answer = item.answer
            val distractors = buildList {
                while (size < 3) {
                    val candidate = answerPool[random.nextInt(answerPool.size)]
                    if (candidate != answer && candidate !in this) add(candidate)
                }
            }
            if (distractors.size < 3) return@mapNotNull null
            val choices = (distractors + answer).shuffled()
            Question(item.category, item.text, choices, choices.indexOf(answer), item.source, item.acceptedAnswers)
        }.shuffled()
    }

    fun loadIncludingPublished(context: Context, pack: String, limit: Int, onComplete: (List<Question>) -> Unit) {
        val local = load(context, pack, limit = 1000)
        FirebaseFirestore.getInstance().collection("publishedQuestions")
            .whereEqualTo("pack", pack)
            .whereEqualTo("status", "published")
            .get()
            .addOnSuccessListener { snapshot ->
                val answerPool = local.flatMap { it.answers }.distinct().toMutableList()
                val published = snapshot.documents.mapNotNull { doc ->
                    if (doc.getBoolean("deleted") == true) return@mapNotNull null
                    val text = doc.getString("question")?.trim().orEmpty()
                    val answer = doc.getString("answer")?.trim().orEmpty()
                    if (text.isBlank() || answer.isBlank()) return@mapNotNull null
                    if (answer !in answerPool) answerPool += answer
                    val distractors = answerPool.filter { it != answer }.shuffled().take(3)
                    if (distractors.size < 3) return@mapNotNull null
                    val choices = (distractors + answer).shuffled()
                    val aliases = doc.getString("aliases").orEmpty().split(",").map { it.trim() }.filter { it.isNotBlank() }
                    Question(doc.getString("category") ?: "General", text, choices, choices.indexOf(answer), doc.getString("source") ?: "High NRG Trivia", aliases)
                }
                val overrideKeys = snapshot.documents.mapNotNull { it.getString("sourceKey") }.toSet()
                val base = local.filter { sourceKey(pack, it.text) !in overrideKeys }
                onComplete((base + published).distinctBy { it.text.lowercase() }.shuffled().take(limit))
            }
            .addOnFailureListener { onComplete(local.shuffled().take(limit)) }
    }
}

private object StatsStore {
    private const val PREFS = "high_nrg_stats"
    fun read(context: Context): PlayerStats {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val hasSplitStats = prefs.contains("local_points") || prefs.contains("global_points")
        return if (hasSplitStats) PlayerStats(prefs.getInt("local_games", 0), prefs.getInt("local_points", 0), prefs.getInt("local_correct", 0), prefs.getInt("local_answered", 0), prefs.getInt("global_games", 0), prefs.getInt("global_points", 0), prefs.getInt("global_correct", 0), prefs.getInt("global_answered", 0), prefs.getInt("streak", 0), prefs.getInt("xp", 0))
        else PlayerStats(prefs.getInt("games", 0), prefs.getInt("points", 0), prefs.getInt("correct", 0), prefs.getInt("answered", 0), 0, 0, 0, 0, prefs.getInt("streak", 0), prefs.getInt("points", 0))
    }
    fun record(context: Context, score: Int, correct: Int, total: Int, mode: String = "local") {
        val old = read(context)
        val local = mode == "local"
        val earnedXp = score + (correct * 25) + if (correct == total && total > 0) 100 else 0
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("local_games", old.localGames + if (local) 1 else 0)
            .putInt("local_points", old.localPoints + if (local) score else 0)
            .putInt("local_correct", old.localCorrect + if (local) correct else 0)
            .putInt("local_answered", old.localAnswered + if (local) total else 0)
            .putInt("global_games", old.globalGames + if (local) 0 else 1)
            .putInt("global_points", old.globalPoints + if (local) 0 else score)
            .putInt("global_correct", old.globalCorrect + if (local) 0 else correct)
            .putInt("global_answered", old.globalAnswered + if (local) 0 else total)
            .putInt("streak", old.streak + 1)
            .putInt("xp", old.xp + earnedXp)
            .apply()
    }
    fun replace(context: Context, stats: PlayerStats) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("local_games", stats.localGames)
            .putInt("local_points", stats.localPoints)
            .putInt("local_correct", stats.localCorrect)
            .putInt("local_answered", stats.localAnswered)
            .putInt("global_games", stats.globalGames)
            .putInt("global_points", stats.globalPoints)
            .putInt("global_correct", stats.globalCorrect)
            .putInt("global_answered", stats.globalAnswered)
            .putInt("streak", stats.streak)
            .putInt("xp", stats.xp)
            .apply()
    }
    fun recordOnlineAnswer(context: Context, points: Int, correct: Boolean) {
        val old = read(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("global_points", old.globalPoints + points)
            .putInt("global_correct", old.globalCorrect + if (correct) 1 else 0)
            .putInt("global_answered", old.globalAnswered + 1)
            .putInt("xp", old.xp + points + if (correct) 25 else 0)
            .apply()
    }
    fun recordOnlineGame(context: Context) {
        val old = read(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt("global_games", old.globalGames + 1).apply()
    }
    fun addBonusXp(context: Context, bonus: Int) {
        val old = read(context)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("xp", old.xp + bonus).apply()
    }
}

private object SeasonStore {
    private const val PREFS = "high_nrg_seasons"
    private fun keys(): Pair<String, String> {
        val now = java.time.LocalDate.now()
        val week = "${now.year}-W${now.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear())}"
        return week to "${now.year}-${now.monthValue}"
    }
    fun weekly(context: Context): Int { val (week, _) = keys(); val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE); return if (prefs.getString("week_key", "") == week) prefs.getInt("week_points", 0) else 0 }
    fun monthly(context: Context): Int { val (_, month) = keys(); val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE); return if (prefs.getString("month_key", "") == month) prefs.getInt("month_points", 0) else 0 }
    fun add(context: Context, points: Int) { val (week, month) = keys(); val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE); prefs.edit().putString("week_key", week).putString("month_key", month).putInt("week_points", weekly(context) + points).putInt("month_points", monthly(context) + points).apply() }
}

private object ProfileStore {
    private const val PREFS = "high_nrg_profile"
    fun name(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("name", "Player 842") ?: "Player 842"
    fun saveName(context: Context, name: String) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("name", name.trim()).apply() }
    fun age(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("age", "") ?: ""
    fun location(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("location", "") ?: ""
    fun bio(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("bio", "") ?: ""
    fun saveProfile(context: Context, name: String, age: String, location: String, bio: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("name", name.trim())
            .putString("age", age.trim())
            .putString("location", location.trim())
            .putString("bio", bio.trim())
            .apply()
    }
    fun avatar(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("avatar", "avatar_neon_runner") ?: "avatar_neon_runner"
    fun saveAvatar(context: Context, avatar: String) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("avatar", avatar).apply() }
}

private fun avatarResource(id: String): Int = when (id) {
    "avatar_neon_glasses" -> R.drawable.avatar_neon_glasses
    "avatar_robot" -> R.drawable.avatar_robot
    "avatar_fox" -> R.drawable.avatar_fox
    "avatar_05" -> R.drawable.avatar_05
    "avatar_06" -> R.drawable.avatar_06
    "avatar_07" -> R.drawable.avatar_07
    "avatar_08" -> R.drawable.avatar_08
    "avatar_09" -> R.drawable.avatar_09
    "avatar_10" -> R.drawable.avatar_10
    "avatar_11" -> R.drawable.avatar_11
    "avatar_12" -> R.drawable.avatar_12
    "avatar_13" -> R.drawable.avatar_13
    "avatar_14" -> R.drawable.avatar_14
    "avatar_15" -> R.drawable.avatar_15
    "avatar_16" -> R.drawable.avatar_16
    "avatar_17" -> R.drawable.avatar_17
    "avatar_18" -> R.drawable.avatar_18
    "avatar_19" -> R.drawable.avatar_19
    "avatar_20" -> R.drawable.avatar_20
    "avatar_21" -> R.drawable.avatar_21
    "avatar_22" -> R.drawable.avatar_22
    "avatar_23" -> R.drawable.avatar_23
    "avatar_24" -> R.drawable.avatar_24
    "avatar_25" -> R.drawable.avatar_25
    "avatar_26" -> R.drawable.avatar_26
    "avatar_27" -> R.drawable.avatar_27
    else -> R.drawable.avatar_neon_runner
}

private object SettingsStore {
    private const val PREFS = "high_nrg_settings"
    fun read(context: Context): AppSettings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return AppSettings(
            sound = prefs.getBoolean("sound", true),
            haptics = prefs.getBoolean("haptics", true),
            musicVolume = prefs.getFloat("music_volume", .8f),
            effectsVolume = prefs.getFloat("effects_volume", 1f),
            notifications = prefs.getBoolean("notifications", true)
        )
    }
    fun setSound(context: Context, enabled: Boolean) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("sound", enabled).apply() }
    fun setHaptics(context: Context, enabled: Boolean) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("haptics", enabled).apply() }
    fun setMusicVolume(context: Context, volume: Float) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat("music_volume", volume.coerceIn(0f, 1f)).apply() }
    fun setEffectsVolume(context: Context, volume: Float) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat("effects_volume", volume.coerceIn(0f, 1f)).apply() }
    fun setNotifications(context: Context, enabled: Boolean) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("notifications", enabled).apply() }
}

private object AccountStore {
    fun delete(context: Context, onComplete: (String?) -> Unit) {
        FirebaseFunctions.getInstance().getHttpsCallable("deleteAccount").call()
            .addOnSuccessListener {
                context.getSharedPreferences("high_nrg_profile", Context.MODE_PRIVATE).edit().clear().apply()
                context.getSharedPreferences("high_nrg_stats", Context.MODE_PRIVATE).edit().clear().apply()
                context.getSharedPreferences("high_nrg_privacy", Context.MODE_PRIVATE).edit().clear().apply()
                context.getSharedPreferences("high_nrg_seasons", Context.MODE_PRIVATE).edit().clear().apply()
                context.getSharedPreferences("high_nrg_settings", Context.MODE_PRIVATE).edit().clear().apply()
                FirebaseAuth.getInstance().signOut()
                onComplete(null)
            }
            .addOnFailureListener { onComplete(friendlyError(it, "We couldn’t delete your account. Please try again.")) }
    }
}

private object PrivacyStore {
    private const val PREFS = "high_nrg_privacy"
    fun read(context: Context): ProfilePrivacy {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return ProfilePrivacy(
            publicProfile = prefs.getBoolean("public_profile", true),
            showAge = prefs.getBoolean("show_age", false),
            showLocation = prefs.getBoolean("show_location", false),
            showBio = prefs.getBoolean("show_bio", false)
        )
    }
    fun setPublicProfile(context: Context, enabled: Boolean) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("public_profile", enabled).apply() }
    fun setShowAge(context: Context, enabled: Boolean) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("show_age", enabled).apply() }
    fun setShowLocation(context: Context, enabled: Boolean) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("show_location", enabled).apply() }
    fun setShowBio(context: Context, enabled: Boolean) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("show_bio", enabled).apply() }
}

private object ProfileCloudStore {
    private val db = FirebaseFirestore.getInstance()

    fun save(context: Context, user: FirebaseUser, avatar: String = ProfileStore.avatar(context)) {
        val privacy = PrivacyStore.read(context)
        val stats = StatsStore.read(context)
        val publicAvatar = if (avatar.startsWith("uri:")) "avatar_neon_runner" else avatar
        val profile = mapOf(
            "name" to ProfileStore.name(context),
            "age" to ProfileStore.age(context),
            "location" to ProfileStore.location(context),
            "bio" to ProfileStore.bio(context),
            "avatar" to if (avatar.startsWith("uri:")) null else avatar,
            "games" to stats.games,
            "points" to stats.points,
            "correct" to stats.correct,
            "answered" to stats.answered,
            "localGames" to stats.localGames,
            "localPoints" to stats.localPoints,
            "localCorrect" to stats.localCorrect,
            "localAnswered" to stats.localAnswered,
            "globalGames" to stats.globalGames,
            "globalPoints" to stats.globalPoints,
            "globalCorrect" to stats.globalCorrect,
            "globalAnswered" to stats.globalAnswered,
            "streak" to stats.streak,
            "xp" to stats.xp,
            "level" to stats.level,
            "weeklyPoints" to SeasonStore.weekly(context),
            "monthlyPoints" to SeasonStore.monthly(context),
            "publicProfile" to privacy.publicProfile,
            "showAge" to privacy.showAge,
            "showLocation" to privacy.showLocation,
            "showBio" to privacy.showBio
        )
        db.collection("profiles").document(user.uid).set(profile, SetOptions.merge())
        db.collection("leaderboards").document(user.uid).set(mapOf("name" to ProfileStore.name(context), "points" to stats.points, "localPoints" to stats.localPoints, "globalPoints" to stats.globalPoints, "publicProfile" to privacy.publicProfile, "avatar" to publicAvatar), SetOptions.merge())
        db.collection("publicProfiles").document(user.uid).set(mapOf(
            "name" to ProfileStore.name(context),
            "avatar" to publicAvatar,
            "age" to if (privacy.showAge) ProfileStore.age(context) else "",
            "location" to if (privacy.showLocation) ProfileStore.location(context) else "",
            "bio" to if (privacy.showBio) ProfileStore.bio(context) else "",
            "points" to stats.points,
            "level" to stats.level,
            "publicProfile" to privacy.publicProfile
        ), SetOptions.merge())
    }
    fun heartbeat(user: FirebaseUser) {
        val now = System.currentTimeMillis()
        db.collection("profiles").document(user.uid).set(mapOf("lastSeenAt" to now), SetOptions.merge())
        db.collection("presence").document(user.uid).set(mapOf("lastSeenAt" to now), SetOptions.merge())
    }

    fun recordMatch(user: FirebaseUser, mode: String, score: Int, correct: Int, total: Int) {
        db.collection("profiles").document(user.uid).collection("matches").add(mapOf("mode" to mode, "score" to score, "correct" to correct, "total" to total, "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()))
    }

    fun loadMatches(user: FirebaseUser, onComplete: (List<MatchRecord>) -> Unit) {
        db.collection("profiles").document(user.uid).collection("matches").orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING).limit(10).get()
            .addOnSuccessListener { snapshot -> onComplete(snapshot.documents.map { doc -> MatchRecord(doc.getString("mode") ?: "local", doc.getLong("score")?.toInt() ?: 0, doc.getLong("correct")?.toInt() ?: 0, doc.getLong("total")?.toInt() ?: 5, doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L) }) }
            .addOnFailureListener { onComplete(emptyList()) }
    }

    fun load(context: Context, user: FirebaseUser, onComplete: (String?) -> Unit) {
        db.collection("profiles").document(user.uid).get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                onComplete(null)
                return@addOnSuccessListener
            }
            ProfileStore.saveProfile(context, snapshot.getString("name") ?: ProfileStore.name(context), snapshot.getString("age") ?: "", snapshot.getString("location") ?: "", snapshot.getString("bio") ?: "")
            val avatar = snapshot.getString("avatar") ?: ProfileStore.avatar(context)
            ProfileStore.saveAvatar(context, avatar)
            val localPoints = snapshot.getLong("localPoints")?.toInt() ?: snapshot.getLong("points")?.toInt() ?: 0
            StatsStore.replace(context, PlayerStats(snapshot.getLong("localGames")?.toInt() ?: snapshot.getLong("games")?.toInt() ?: 0, localPoints, snapshot.getLong("localCorrect")?.toInt() ?: snapshot.getLong("correct")?.toInt() ?: 0, snapshot.getLong("localAnswered")?.toInt() ?: snapshot.getLong("answered")?.toInt() ?: 0, snapshot.getLong("globalGames")?.toInt() ?: 0, snapshot.getLong("globalPoints")?.toInt() ?: 0, snapshot.getLong("globalCorrect")?.toInt() ?: 0, snapshot.getLong("globalAnswered")?.toInt() ?: 0, snapshot.getLong("streak")?.toInt() ?: 0, snapshot.getLong("xp")?.toInt() ?: localPoints))
            PrivacyStore.setPublicProfile(context, snapshot.getBoolean("publicProfile") ?: true)
            PrivacyStore.setShowAge(context, snapshot.getBoolean("showAge") ?: false)
            PrivacyStore.setShowLocation(context, snapshot.getBoolean("showLocation") ?: false)
            PrivacyStore.setShowBio(context, snapshot.getBoolean("showBio") ?: false)
            onComplete(avatar)
        }.addOnFailureListener { onComplete(null) }
    }

    fun loadRankings(onComplete: (List<CloudRanking>) -> Unit) {
        db.collection("leaderboards").whereEqualTo("publicProfile", true).get()
            .addOnSuccessListener { snapshot ->
                onComplete(snapshot.documents.map { doc ->
                    val local = doc.getLong("localPoints")?.toInt() ?: doc.getLong("points")?.toInt() ?: 0
                    val global = doc.getLong("globalPoints")?.toInt() ?: 0
                    CloudRanking(doc.id, doc.getString("name") ?: "Player", local, global, local + global, doc.getLong("weeklyPoints")?.toInt() ?: 0, doc.getLong("monthlyPoints")?.toInt() ?: 0, doc.getString("avatar") ?: "avatar_neon_runner")
                }.sortedByDescending { it.totalPoints }.take(10))
            }
            .addOnFailureListener { onComplete(emptyList()) }
    }
    fun listenRankings(onComplete: (List<CloudRanking>) -> Unit): com.google.firebase.firestore.ListenerRegistration =
        db.collection("leaderboards").whereEqualTo("publicProfile", true).addSnapshotListener { snapshot, _ ->
            onComplete(snapshot?.documents?.map { doc ->
                val local = doc.getLong("localPoints")?.toInt() ?: doc.getLong("points")?.toInt() ?: 0
                val global = doc.getLong("globalPoints")?.toInt() ?: 0
                CloudRanking(doc.id, doc.getString("name") ?: "Player", local, global, local + global, doc.getLong("weeklyPoints")?.toInt() ?: 0, doc.getLong("monthlyPoints")?.toInt() ?: 0, doc.getString("avatar") ?: "avatar_neon_runner")
            }?.sortedByDescending { it.totalPoints }?.take(10).orEmpty())
        }
}

private object FriendsStore {
    private val db = FirebaseFirestore.getInstance()
    fun search(name: String, onComplete: (List<FriendProfile>) -> Unit) {
        FirebaseFunctions.getInstance().getHttpsCallable("searchPublicProfiles")
            .call(mapOf("name" to name.trim()))
            .addOnSuccessListener { result ->
                val data = result.data as? Map<*, *>
                val players = data?.get("players") as? List<*> ?: emptyList<Any>()
                onComplete(players.mapNotNull { raw ->
                    val player = raw as? Map<*, *> ?: return@mapNotNull null
                    FriendProfile(player["uid"]?.toString() ?: return@mapNotNull null, player["name"]?.toString() ?: "Player", player["avatar"]?.toString() ?: "avatar_neon_runner")
                })
            }
            .addOnFailureListener { onComplete(emptyList()) }
    }
    fun loadFriends(user: FirebaseUser, onComplete: (List<FriendProfile>) -> Unit) {
        db.collection("friends").document(user.uid).collection("list").get()
            .addOnSuccessListener { snapshot ->
                val docs = snapshot.documents
                if (docs.isEmpty()) { onComplete(emptyList()); return@addOnSuccessListener }
                val loaded = mutableListOf<FriendProfile>()
                var remaining = docs.size
                docs.forEach { friendDoc ->
                    db.collection("presence").document(friendDoc.id).get().addOnCompleteListener { task ->
                        val lastSeen = task.result?.getLong("lastSeenAt") ?: 0L
                        loaded += FriendProfile(friendDoc.id, friendDoc.getString("name") ?: "Player", friendDoc.getString("avatar") ?: "avatar_neon_runner", friendDoc.getLong("matchesPlayed")?.toInt() ?: 0, System.currentTimeMillis() - lastSeen < 90_000L, friendDoc.getLong("sharedPoints")?.toInt() ?: 0)
                        remaining--
                        if (remaining == 0) onComplete(loaded.sortedByDescending { it.online })
                    }
                }
            }
            .addOnFailureListener { onComplete(emptyList()) }
    }
    fun loadRequests(user: FirebaseUser, onComplete: (List<FriendRequest>) -> Unit) {
        db.collection("friendRequests").document(user.uid).collection("incoming").get()
            .addOnSuccessListener { snapshot -> onComplete(snapshot.documents.map { FriendRequest(it.id, it.getString("name") ?: "Player", it.getString("avatar") ?: "avatar_neon_runner") }) }
            .addOnFailureListener { onComplete(emptyList()) }
    }
    fun loadInvites(user: FirebaseUser, onComplete: (List<RoomInvite>) -> Unit) {
        db.collection("roomInvites").document(user.uid).collection("inbox").get()
            .addOnSuccessListener { snapshot -> onComplete(snapshot.documents.map { RoomInvite(it.id, it.getString("roomCode") ?: "", it.getString("fromName") ?: "A friend") }.filter { it.code.isNotBlank() }) }
            .addOnFailureListener { onComplete(emptyList()) }
    }
    fun sendRequest(user: FirebaseUser, target: FriendProfile, context: Context, onComplete: (String?) -> Unit) {
        db.collection("friendRequests").document(target.uid).collection("incoming").document(user.uid).set(mapOf("name" to ProfileStore.name(context), "avatar" to ProfileStore.avatar(context), "fromUid" to user.uid, "toUid" to target.uid))
            .addOnSuccessListener { onComplete(null) }.addOnFailureListener { onComplete(friendlyError(it, "Could not send the friend request. Please try again.")) }
    }
    fun loadPublicProfile(uid: String, onComplete: (PublicProfile?) -> Unit) {
        FirebaseFunctions.getInstance().getHttpsCallable("getPublicProfile")
            .call(mapOf("uid" to uid))
            .addOnSuccessListener { result ->
                val data = result.data as? Map<*, *>
                onComplete(data?.let { PublicProfile(
                    uid = uid,
                    name = it["name"]?.toString() ?: "Player",
                    avatar = it["avatar"]?.toString() ?: "avatar_neon_runner",
                    age = it["age"]?.toString() ?: "",
                    location = it["location"]?.toString() ?: "",
                    bio = it["bio"]?.toString() ?: "",
                    points = (it["points"] as? Number)?.toInt() ?: 0,
                    level = (it["level"] as? Number)?.toInt() ?: 1,
                    localGames = (it["localGames"] as? Number)?.toInt() ?: 0,
                    globalGames = (it["globalGames"] as? Number)?.toInt() ?: 0,
                    localPoints = (it["localPoints"] as? Number)?.toInt() ?: 0,
                    globalPoints = (it["globalPoints"] as? Number)?.toInt() ?: 0,
                    correct = (it["correct"] as? Number)?.toInt() ?: 0,
                    answered = (it["answered"] as? Number)?.toInt() ?: 0,
                    streak = (it["streak"] as? Number)?.toInt() ?: 0,
                    xp = (it["xp"] as? Number)?.toInt() ?: 0,
                    isAdmin = it["isAdmin"] == true
                ) })
            }
            .addOnFailureListener { onComplete(null) }
    }
    fun isFriend(user: FirebaseUser, uid: String, onComplete: (Boolean) -> Unit) {
        db.collection("friends").document(user.uid).collection("list").document(uid).get()
            .addOnSuccessListener { onComplete(it.exists()) }.addOnFailureListener { onComplete(false) }
    }
    fun loadFriendship(user: FirebaseUser, uid: String, onComplete: (FriendProfile?) -> Unit) {
        db.collection("friends").document(user.uid).collection("list").document(uid).get()
            .addOnSuccessListener { doc -> onComplete(if (doc.exists()) FriendProfile(uid, doc.getString("name") ?: "Player", doc.getString("avatar") ?: "avatar_neon_runner", doc.getLong("matchesPlayed")?.toInt() ?: 0, false, doc.getLong("sharedPoints")?.toInt() ?: 0) else null) }
            .addOnFailureListener { onComplete(null) }
    }
    fun recordSharedMatch(user: FirebaseUser, players: List<RoomPlayer>, points: Int = 0) {
        players.filter { it.uid != user.uid }.forEach { player ->
            val ref = db.collection("friends").document(user.uid).collection("list").document(player.uid)
            ref.get().addOnSuccessListener { existing ->
                if (existing.exists()) {
                    ref.set(mapOf("name" to player.name, "avatar" to player.avatar, "matchesPlayed" to com.google.firebase.firestore.FieldValue.increment(1), "sharedPoints" to com.google.firebase.firestore.FieldValue.increment(points.toLong()), "lastPlayedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()), SetOptions.merge())
                }
            }
        db.collection("friendActivity").document(player.uid).collection("feed").add(mapOf("uid" to user.uid, "name" to (user.displayName ?: "A friend"), "text" to "scored $points points with you", "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()))
        }
    }
    fun loadActivity(user: FirebaseUser, onComplete: (List<FriendActivity>) -> Unit) {
        db.collection("friendActivity").document(user.uid).collection("feed").orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING).limit(10).get()
            .addOnSuccessListener { snapshot -> onComplete(snapshot.documents.map { FriendActivity(it.getString("name") ?: "A friend", it.getString("text") ?: "played a match", it.getTimestamp("createdAt")?.toDate()?.time ?: 0L) }) }
            .addOnFailureListener { onComplete(emptyList()) }
    }
    fun accept(user: FirebaseUser, request: FriendRequest, context: Context, onComplete: (String?) -> Unit) {
        FirebaseFunctions.getInstance().getHttpsCallable("acceptFriendRequest")
            .call(mapOf("fromUid" to request.uid))
            .addOnSuccessListener { onComplete(null) }
            .addOnFailureListener { onComplete(friendlyError(it, "Could not accept the friend request. Please try again.")) }
    }
    fun invite(user: FirebaseUser, friendUid: String, roomCode: String, context: Context, onComplete: (String?) -> Unit) {
        val inviteId = "${roomCode}_${System.currentTimeMillis()}"
        db.collection("roomInvites").document(friendUid).collection("inbox").document(inviteId).set(mapOf("roomCode" to roomCode, "fromUid" to user.uid, "fromName" to ProfileStore.name(context)))
            .addOnSuccessListener { onComplete(null) }
            .addOnFailureListener { onComplete(friendlyError(it, "Could not send the invite. Please try again.")) }
    }
    fun consumeInvite(user: FirebaseUser, inviteId: String) {
        db.collection("roomInvites").document(user.uid).collection("inbox").document(inviteId).delete()
    }
    fun reportQuestion(user: FirebaseUser, roomCode: String, questionIndex: Int, question: String, submittedAnswer: String, reason: String, onComplete: (String?) -> Unit) {
        db.collection("questionReports").add(mapOf(
            "uid" to user.uid, "roomCode" to roomCode, "questionIndex" to questionIndex,
            "question" to question, "submittedAnswer" to submittedAnswer, "reason" to reason,
            "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(), "status" to "open"
        )).addOnSuccessListener { onComplete(null) }.addOnFailureListener { onComplete(friendlyError(it, "Could not send the report. Please try again.")) }
    }
    fun isBlocked(user: FirebaseUser, uid: String, onComplete: (Boolean) -> Unit) {
        db.collection("blocks").document(user.uid).collection("list").document(uid).get()
            .addOnSuccessListener { onComplete(it.exists()) }.addOnFailureListener { onComplete(false) }
    }
    fun block(user: FirebaseUser, uid: String, onComplete: (String?) -> Unit) {
        db.collection("blocks").document(user.uid).collection("list").document(uid)
            .set(mapOf("uid" to uid, "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()))
            .addOnSuccessListener { onComplete(null) }.addOnFailureListener { onComplete(friendlyError(it, "Could not block this player.")) }
    }
    fun reportPlayer(user: FirebaseUser, uid: String, name: String, reason: String, onComplete: (String?) -> Unit) {
        db.collection("playerReports").add(mapOf(
            "reporterUid" to user.uid, "reportedUid" to uid, "reportedName" to name,
            "reason" to reason, "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(), "status" to "open"
        )).addOnSuccessListener { onComplete(null) }.addOnFailureListener { onComplete(friendlyError(it, "Could not send the player report.")) }
    }
}

private object RoomStore {
    private val db = FirebaseFirestore.getInstance()

    fun create(user: FirebaseUser, name: String, avatar: String, visibility: String, onComplete: (String?, String?) -> Unit) {
        val code = buildString { repeat(6) { append(('A'..'Z').random()) } }
        val roomRef = db.collection("rooms").document(code)
        val playerRef = roomRef.collection("players").document(user.uid)
        val batch = db.batch()
        batch.set(roomRef, mapOf("hostUid" to user.uid, "status" to "waiting", "visibility" to visibility, "packId" to "general", "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()))
        batch.set(playerRef, mapOf("name" to name, "avatar" to if (avatar.startsWith("uri:")) "avatar_neon_runner" else avatar, "lastSeenAt" to System.currentTimeMillis()), SetOptions.merge())
        batch.commit()
            .addOnSuccessListener { onComplete(code, null) }
            .addOnFailureListener { onComplete(null, friendlyError(it, "Could not create the room. Please try again.")) }
    }

    fun join(code: String, user: FirebaseUser, name: String, avatar: String, onComplete: (String?, String?) -> Unit) {
        val normalized = code.trim().uppercase()
        val roomRef = db.collection("rooms").document(normalized)
        roomRef.get().addOnSuccessListener { room ->
            if (!room.exists()) {
                onComplete(null, "Room not found.")
            } else if (room.getString("status") !in listOf("waiting", "playing")) {
                onComplete(null, "That room is not accepting players right now.")
            } else {
                roomRef.collection("players").document(user.uid).set(mapOf("name" to name, "avatar" to if (avatar.startsWith("uri:")) "avatar_neon_runner" else avatar, "lastSeenAt" to System.currentTimeMillis()), SetOptions.merge())
                    .addOnSuccessListener { onComplete(normalized, null) }
                    .addOnFailureListener { onComplete(null, friendlyError(it, "Could not join the room. Please try again.")) }
            }
        }.addOnFailureListener { onComplete(null, friendlyError(it, "Could not check that room. Please try again.")) }
    }

    fun heartbeat(code: String, user: FirebaseUser) {
        db.collection("rooms").document(code).collection("players").document(user.uid).update("lastSeenAt", System.currentTimeMillis())
    }

    fun sendChat(code: String, user: FirebaseUser, playerName: String, text: String, announcement: Boolean = false, reaction: Boolean = false, onComplete: (String?) -> Unit = {}) {
        db.collection("rooms").document(code).collection("chat").add(mapOf(
            "uid" to user.uid, "name" to playerName, "text" to text.trim(), "announcement" to announcement, "reaction" to reaction,
            "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(), "createdAtClient" to System.currentTimeMillis()
        )).addOnSuccessListener { onComplete(null) }.addOnFailureListener { onComplete(friendlyError(it, "Could not send that message.")) }
    }

    fun listenChat(code: String, onComplete: (List<RoomChatMessage>) -> Unit): com.google.firebase.firestore.ListenerRegistration =
        db.collection("rooms").document(code).collection("chat").orderBy("createdAtClient", com.google.firebase.firestore.Query.Direction.ASCENDING).limit(40).addSnapshotListener { snapshot, _ ->
            onComplete(snapshot?.documents?.map { doc -> RoomChatMessage(doc.getString("uid") ?: "", doc.getString("name") ?: "Player", doc.getString("text") ?: "", doc.getBoolean("announcement") == true, doc.getBoolean("reaction") == true, doc.getLong("createdAtClient") ?: 0L) }.orEmpty())
        }

    fun setPack(code: String, user: FirebaseUser, packId: String, onComplete: (String?) -> Unit) {
        db.collection("rooms").document(code).update("packId", packId)
            .addOnSuccessListener { onComplete(null) }
            .addOnFailureListener { onComplete(friendlyError(it, "Could not update the room pack. Please try again.")) }
    }

    fun setGameSettings(code: String, user: FirebaseUser, questionsPerRound: Int, rounds: Int, onComplete: (String?) -> Unit) {
        db.collection("rooms").document(code).update(mapOf("questionsPerRound" to questionsPerRound, "rounds" to rounds))
            .addOnSuccessListener { onComplete(null) }
            .addOnFailureListener { onComplete(friendlyError(it, "Could not update the game settings. Please try again.")) }
    }

    fun claimGlobalHost(code: String, user: FirebaseUser, expectedHost: String): com.google.android.gms.tasks.Task<Void?> {
        val roomRef = db.collection("rooms").document(code)
        return db.runTransaction { transaction ->
            val room = transaction.get(roomRef)
            if (room.getString("visibility") == "global" && room.getString("hostUid").orEmpty() == expectedHost) {
                val players = roomRef.collection("players")
                val oldHostSeenAt = if (expectedHost.isBlank()) null else
                    transaction.get(players.document(expectedHost)).getLong("lastSeenAt")
                if ((oldHostSeenAt == null || System.currentTimeMillis() - oldHostSeenAt >= 90_000L) &&
                    transaction.get(players.document(user.uid)).exists()) {
                    transaction.update(roomRef, "hostUid", user.uid)
                }
            }
            null
        }
    }

    fun recoverGlobal(code: String, user: FirebaseUser, onComplete: (String?) -> Unit) {
        FirebaseFunctions.getInstance().getHttpsCallable("recoverGlobalMix")
            .call(mapOf("roomId" to code))
            .addOnSuccessListener { onComplete(null) }
            .addOnFailureListener { onComplete(friendlyError(it, "Could not resync the live room. Please try again.")) }
    }

    fun listen(code: String, currentUid: String, onPlayers: (List<RoomPlayer>) -> Unit): com.google.firebase.firestore.ListenerRegistration =
        db.collection("rooms").document(code).collection("players").addSnapshotListener { snapshot, _ ->
            val now = System.currentTimeMillis()
            onPlayers(snapshot?.documents?.mapNotNull { doc ->
                val lastSeen = doc.getLong("lastSeenAt")
                if (doc.id == currentUid || (lastSeen != null && now - lastSeen < 90_000L)) {
                    RoomPlayer(doc.id, doc.getString("name") ?: "Player",
                        doc.getString("avatar") ?: "avatar_neon_runner", doc.getLong("firstQuestionIndex")?.toInt() ?: 0,
                        doc.getLong("points")?.toInt() ?: 0, lastSeen ?: 0L)
                } else null
            } ?: emptyList())
        }

    fun listenSession(code: String, serverOnly: Boolean = false, onError: (String) -> Unit = {}, onSession: (RoomSession?) -> Unit): com.google.firebase.firestore.ListenerRegistration =
        db.collection("rooms").document(code).addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) {
                onError(friendlyError(error, "Reconnecting to the live room…"))
                onSession(null)
                return@addSnapshotListener
            }
            if (serverOnly && snapshot != null && (snapshot.metadata.isFromCache || snapshot.metadata.hasPendingWrites())) return@addSnapshotListener
            if (snapshot == null || !snapshot.exists()) {
                onError("This room is no longer available.")
                onSession(null)
            } else {
                val questions = (snapshot.get("questions") as? List<*>)?.mapNotNull { raw ->
                    (raw as? Map<*, *>)?.let { map -> MultiplayerQuestion(map["category"]?.toString() ?: "General", map["text"]?.toString() ?: "", map["answer"]?.toString() ?: "", map["source"]?.toString() ?: "High NRG Trivia") }
                } ?: emptyList()
                onSession(RoomSession(snapshot.getString("hostUid") ?: "", snapshot.getString("status") ?: "waiting", snapshot.getLong("questionIndex")?.toInt() ?: 0, snapshot.getLong("startedAt") ?: 0L, questions, snapshot.getString("packId") ?: "general", snapshot.getLong("questionsPerRound")?.toInt() ?: 5, snapshot.getLong("rounds")?.toInt() ?: 1))
            }
        }

    fun listenAnswers(code: String, questionIndex: Int, onAnswers: (Set<String>) -> Unit): com.google.firebase.firestore.ListenerRegistration =
        db.collection("rooms").document(code).collection("answers").whereEqualTo("questionIndex", questionIndex).addSnapshotListener { snapshot, _ ->
            onAnswers(snapshot?.documents?.mapNotNull { it.getString("uid") }?.toSet().orEmpty())
        }

    fun start(code: String, user: FirebaseUser, questions: List<Question>, packId: String = "general", questionsPerRound: Int = 5, rounds: Int = 1, onComplete: (String?) -> Unit) {
        val packed = questions.map { mapOf("category" to it.category, "text" to it.text, "source" to it.source) }
        val roomRef = db.collection("rooms").document(code)
        val batch = db.batch()
        batch.update(roomRef, mapOf("status" to "playing", "questionIndex" to 0, "startedAt" to System.currentTimeMillis(), "questions" to packed, "packId" to packId, "questionsPerRound" to questionsPerRound, "rounds" to rounds))
        questions.forEachIndexed { index, question ->
            batch.set(roomRef.collection("answerKeys").document(index.toString()), mapOf(
                "answer" to question.answers[question.correct],
                "acceptedAnswers" to question.acceptedAnswers
            ))
        }
        batch.commit().addOnSuccessListener { onComplete(null) }.addOnFailureListener { onComplete(friendlyError(it, "Could not start the match. Please try again.")) }
    }

    fun rematch(code: String, user: FirebaseUser, questions: List<Question>, packId: String = "general", questionsPerRound: Int = 5, rounds: Int = 1, onComplete: (String?) -> Unit) {
        start(code, user, questions, packId, questionsPerRound, rounds, onComplete)
    }

    fun advance(code: String, session: RoomSession): com.google.android.gms.tasks.Task<Void?> {
        val roomRef = db.collection("rooms").document(code)
        return db.runTransaction { transaction ->
            val current = transaction.get(roomRef)
            val index = session.questionIndex
            if (current.getString("status") == "playing" &&
                current.getString("hostUid") == session.hostUid &&
                (current.getLong("questionIndex") ?: 0L) == index.toLong() &&
                (current.getLong("startedAt") ?: 0L) == session.startedAt) {
                val last = index >= session.questions.lastIndex
                transaction.update(roomRef, mapOf(
                    "status" to if (last) "results" else "playing",
                    "questionIndex" to if (last) index else index + 1,
                    "startedAt" to System.currentTimeMillis()
                ))
            }
            null
        }
    }

    fun submitAnswer(code: String, user: FirebaseUser, questionIndex: Int, answer: String, onComplete: (Boolean, Int, String, String?) -> Unit) {
        FirebaseFunctions.getInstance().getHttpsCallable("submitAnswer")
            .call(mapOf("roomId" to code, "questionIndex" to questionIndex, "answer" to answer))
            .addOnSuccessListener { result ->
                val data = result.data as? Map<*, *>
                onComplete(data?.get("correct") == true, (data?.get("points") as? Number)?.toInt() ?: 0, data?.get("correctAnswer")?.toString() ?: "", null)
            }
            .addOnFailureListener { onComplete(false, 0, "", friendlyError(it, "Could not submit your answer. Please try again.")) }
    }

    fun revealGlobalAnswer(code: String, questionIndex: Int, onComplete: (String, String?) -> Unit) {
        FirebaseFunctions.getInstance().getHttpsCallable("revealGlobalAnswer")
            .call(mapOf("roomId" to code, "questionIndex" to questionIndex))
            .addOnSuccessListener { result ->
                val data = result.data as? Map<*, *>
                onComplete(data?.get("correctAnswer")?.toString().orEmpty(), null)
            }
            .addOnFailureListener { onComplete("", friendlyError(it, "The answer is still syncing. Please try again.")) }
    }

    fun joinGlobal(name: String, avatar: String, questions: List<Question>, forceNew: Boolean = false, onComplete: (GlobalRoomEntry?, String?) -> Unit) {
        val packed = questions.map { question ->
            mapOf("category" to question.category, "text" to question.text,
                "answer" to question.answers[question.correct], "source" to question.source,
                "acceptedAnswers" to question.acceptedAnswers)
        }
        FirebaseFunctions.getInstance().getHttpsCallable("joinGlobalMix")
            .call(mapOf("name" to name, "avatar" to if (avatar.startsWith("uri:")) "avatar_neon_runner" else avatar, "questions" to packed, "forceNew" to forceNew))
            .addOnSuccessListener { result ->
                val data = result.data as? Map<*, *>
                val roomId = data?.get("roomId") as? String
                val firstQuestion = (data?.get("firstQuestionIndex") as? Number)?.toInt()
                if (roomId.isNullOrBlank() || firstQuestion == null) {
                    onComplete(null, "Could not confirm your Global Mix starting question.")
                } else {
                    onComplete(GlobalRoomEntry(roomId, firstQuestion), null)
                }
            }
            .addOnFailureListener { onComplete(null, friendlyError(it, "Could not join Global Mix. Please try again.")) }
    }

    fun leave(code: String, user: FirebaseUser) {
        if (code.startsWith("GLOBAL-MIX-")) {
            FirebaseFunctions.getInstance().getHttpsCallable("leaveGlobalMix").call(mapOf("roomId" to code))
            return
        }
        val roomRef = db.collection("rooms").document(code)
        roomRef.collection("players").document(user.uid).delete().addOnSuccessListener {
            if (code == "GLOBAL-MIX") {
                roomRef.collection("players").limit(1).get().addOnSuccessListener { remaining ->
                    if (remaining.isEmpty) roomRef.update(mapOf("status" to "paused", "hostUid" to ""))
                }
            }
        }
    }

    fun listPublic(onComplete: (List<PublicRoom>) -> Unit) {
        db.collection("rooms").whereEqualTo("visibility", "public").whereEqualTo("status", "waiting").limit(20).get()
            .addOnSuccessListener { snapshot -> onComplete(snapshot.documents.map { PublicRoom(it.id, 0) }) }
            .addOnFailureListener { onComplete(emptyList()) }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 7, 11)
        window.navigationBarColor = android.graphics.Color.rgb(8, 7, 11)
        window.decorView.setBackgroundColor(android.graphics.Color.rgb(8, 7, 11))
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)
        FirebasePerformance.getInstance().isPerformanceCollectionEnabled = true
        FirebaseAuth.getInstance().currentUser?.let { user ->
            val db = FirebaseFirestore.getInstance()
            if (SettingsStore.read(this).notifications) {
                FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                    db.collection("profiles").document(user.uid).set(mapOf("notificationToken" to token), SetOptions.merge())
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
            val uid = user.uid
            FirebaseCrashlytics.getInstance().setUserId(uid)
        }
        setContent { HighNRGTriviaApp() }
    }

    override fun onPause() {
        MenuMusic.pause()
        GameMusic.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        MenuMusic.resume(this)
        GameMusic.resume(this)
    }

}

@Composable
fun HighNRGTriviaApp() {
    val context = LocalContext.current
    val activity = LocalContext.current as? Activity
    val signedInUser = FirebaseAuth.getInstance().currentUser
    var appReady by remember { mutableStateOf(false) }
    var screen by remember { mutableStateOf("home") }
    var tab by remember { mutableStateOf("home") }
    var selectedPack by remember { mutableStateOf("general") }
    var profileUid by remember { mutableStateOf("") }
    var invitedCode by remember { mutableStateOf("") }
    var viewingAdminProfile by remember { mutableStateOf(false) }
    var resultScore by remember { mutableIntStateOf(0) }
    var resultCorrect by remember { mutableIntStateOf(0) }
    var resultTotal by remember { mutableIntStateOf(0) }
    var resultBonus by remember { mutableIntStateOf(0) }
    var dailyChallenge by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(4000)
        appReady = true
    }
    LaunchedEffect(screen, profileUid) {
        if (screen == "publicProfile" && profileUid.isNotBlank()) {
            FriendsStore.loadPublicProfile(profileUid) { viewingAdminProfile = it?.isAdmin == true || profileUid == ADMIN_UID }
        } else viewingAdminProfile = false
    }
    DisposableEffect(appReady, screen, tab, profileUid, viewingAdminProfile) {
        val menuMusicAllowed = appReady && screen != "game" && screen != "rooms" && screen != "global"
        val gameMusicAllowed = appReady && (screen == "game" || screen == "rooms" || screen == "global")
        val visitingAdmin = screen == "publicProfile" && viewingAdminProfile
        val profileMusicAllowed = menuMusicAllowed && visitingAdmin
        if (profileMusicAllowed && visitingAdmin && profileUid != signedInUser?.uid) EasterEggStore.unlockBananaPancakes(context)
        MenuMusic.update(context, menuMusicAllowed, if (profileMusicAllowed) R.raw.profile_chilll else R.raw.menu_music)
        GameMusic.update(context, gameMusicAllowed)
        onDispose {
            if (!menuMusicAllowed) MenuMusic.stop()
            if (!gameMusicAllowed) GameMusic.stop()
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            FirebaseAuth.getInstance().currentUser?.let { ProfileCloudStore.heartbeat(it) }
            delay(30_000)
        }
    }
    BackHandler(enabled = appReady) {
        if (screen == "game" || screen == "rooms" || screen == "global") {
            showExitDialog = true
        } else if (screen != "home") {
            screen = "home"
        } else if (tab != "home") {
            tab = "home"
        } else {
            showExitDialog = true
        }
    }
    Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding(), color = Canvas) {
        if (!appReady) {
            LaunchScreen()
        } else when (screen) {
            "game" -> GameScreen(pack = selectedPack, daily = dailyChallenge, onBack = { screen = "home" }, onFinish = { score, correct, total, bonus -> resultScore = score; resultCorrect = correct; resultTotal = total; resultBonus = bonus; screen = "results" })
            "results" -> ResultsScreen(score = resultScore, correct = resultCorrect, total = resultTotal, mode = if (dailyChallenge) "daily" else "local", bonusXp = resultBonus, onReplay = { screen = "game" }, onHome = { dailyChallenge = false; screen = "home" })
            "settings" -> SettingsScreen(onBack = { screen = "home" }, onWhatsNew = { screen = "whatsNew" })
            "whatsNew" -> WhatsNewScreen(onBack = { screen = "settings" })
            "packs" -> PackStoreScreen(onBack = { screen = "home" })
            "avatar" -> AvatarScreen(onBack = { screen = "home" })
            "auth" -> AuthScreen(onBack = { screen = "home" })
            "friends" -> FriendsScreen(onBack = { screen = "home" }, onProfile = { profileUid = it; screen = "publicProfile" }, onRoomInvite = { invitedCode = it; screen = "rooms" })
            "publicProfile" -> PublicProfileScreen(uid = profileUid, onBack = { screen = "home" })
            "admin" -> AdminToolsScreen(onBack = { screen = "home" })
            "rooms" -> RoomScreen(onBack = { screen = "home" }, onAccount = { screen = "auth" }, onGlobalMix = { screen = "global" }, onProfile = { profileUid = it; screen = "publicProfile" }, initialCode = invitedCode)
            "global" -> GlobalMixScreen(onBack = { screen = "home" }, onProfile = { profileUid = it; screen = "publicProfile" })
            else -> when (tab) {
                "rankings" -> RankingsScreen(onTab = { tab = it }, onProfile = { profileUid = it; screen = "publicProfile" })
            "profile" -> ProfileScreen(onTab = { tab = it }, onSettings = { screen = "settings" }, onAvatar = { screen = "avatar" }, onAccount = { screen = "auth" }, onFriends = { screen = "friends" }, onAdmin = { screen = "admin" })
                else -> HomeScreen(onPlay = { selectedPack = it; dailyChallenge = false; screen = "game" }, onDaily = { selectedPack = "general"; dailyChallenge = true; screen = "game" }, onTab = { tab = it }, onSettings = { screen = "settings" }, onPackStore = { screen = "packs" }, onRooms = { screen = "rooms" }, onGlobalMix = { screen = "global" })
            }
        }
        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                title = { Text(if (screen == "game" || screen == "rooms" || screen == "global") "Leave this game?" else "Exit High NRG Trivia?", color = Ink, fontWeight = FontWeight.Black) },
                text = { Text(if (screen == "game" || screen == "rooms" || screen == "global") "Your current progress will not be saved." else "Are you sure you want to exit?", color = Muted) },
                confirmButton = { TextButton(onClick = { showExitDialog = false; if (screen == "rooms" || screen == "global") screen = "home" else if (screen == "game") screen = "home" else activity?.finish() }) { Text(if (screen == "game" || screen == "rooms" || screen == "global") "LEAVE" else "EXIT", color = Neon, fontWeight = FontWeight.Bold) } },
                dismissButton = { TextButton(onClick = { showExitDialog = false }) { Text("STAY", color = Ink, fontWeight = FontWeight.Bold) } },
                containerColor = Surface
            )
        }
    }
}

@Composable
private fun LaunchScreen() {
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        repeat(40) {
            delay(100)
            progress = (it + 1) / 40f
        }
    }
    Column(Modifier.fillMaxSize().padding(30.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painter = painterResource(com.worldtrivia.app.R.drawable.high_nrg_icon), contentDescription = "High NRG Trivia", modifier = Modifier.size(210.dp))
        Spacer(Modifier.height(28.dp)); Text("HIGH NRG TRIVIA", color = Neon, fontWeight = FontWeight.Black, letterSpacing = 2.2.sp, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp)); Text(when { progress < .35f -> "WARMING UP THE QUESTION ENGINE"; progress < .75f -> "CHARGING THE LIVE ROOMS"; else -> "ALMOST READY TO PLAY" }, color = Muted, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, fontSize = 11.sp)
        Spacer(Modifier.height(30.dp)); LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Neon, trackColor = DarkPurple)
    }
}

@Composable
private fun NrgButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(18.dp)
    val view = LocalView.current
    val context = LocalContext.current
    Box(
        modifier
            .height(56.dp)
            .shadow(if (enabled) 9.dp else 2.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (enabled) Color(0xFF4A2A5C) else Color(0xFF211A26),
                        Color(0xFF0C090F)
                    )
                )
            )
            .border(1.dp, if (enabled) Color(0xFFC04DFF) else Color(0xFF514957), shape)
            .clickable(enabled = enabled) {
                if (SettingsStore.read(context).haptics) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                Feedback.tap(context)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (enabled) Neon else Muted, fontWeight = FontWeight.Black, letterSpacing = .8.sp, fontSize = 13.sp)
    }
}

@Composable
fun HomeScreen(onPlay: (String) -> Unit, onDaily: () -> Unit, onTab: (String) -> Unit, onSettings: () -> Unit, onPackStore: () -> Unit, onRooms: () -> Unit, onGlobalMix: () -> Unit) {
    val context = LocalContext.current
    val signedInUser = FirebaseAuth.getInstance().currentUser
    var showOnboarding by remember { mutableStateOf(!context.getSharedPreferences("high_nrg_onboarding", Context.MODE_PRIVATE).getBoolean("seen", false)) }
    var onboardingStep by remember { mutableIntStateOf(0) }
    var inboxCount by remember { mutableIntStateOf(0) }
    var dailyRemaining by remember { mutableLongStateOf(0L) }
    val liveRankings by produceState<List<CloudRanking>>(initialValue = emptyList()) {
        ProfileCloudStore.loadRankings { value = it }
    }
    LaunchedEffect(signedInUser?.uid) {
        if (signedInUser != null) {
            while (true) {
                var requests = 0
                var invites = 0
                FriendsStore.loadRequests(signedInUser) { requests = it.size; inboxCount = requests + invites }
                FriendsStore.loadInvites(signedInUser) { invites = it.size; inboxCount = requests + invites }
                delay(10_000)
            }
        } else inboxCount = 0
    }
    LaunchedEffect(Unit) {
        while (true) {
            val next = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            dailyRemaining = (next - System.currentTimeMillis()).coerceAtLeast(0L)
            delay(1_000)
        }
    }
    Box(Modifier.fillMaxSize()) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp).padding(bottom = 105.dp)) {
        item {
            Spacer(Modifier.height(50.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painter = painterResource(com.worldtrivia.app.R.drawable.high_nrg_icon), contentDescription = "High NRG Trivia logo", contentScale = ContentScale.Crop, modifier = Modifier.shadow(12.dp, RoundedCornerShape(17.dp), ambientColor = Neon.copy(alpha = .45f), spotColor = Color(0xFFC04DFF).copy(alpha = .8f)).size(64.dp).clip(RoundedCornerShape(17.dp)))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("HIGH NRG", fontWeight = FontWeight.Black, letterSpacing = 2.5.sp, color = Neon, fontSize = 20.sp)
                    Text("TRIVIA", fontWeight = FontWeight.ExtraBold, letterSpacing = 4.6.sp, color = Ink, fontSize = 15.sp)
                    Text("BETA • v0.12.5", color = Muted, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp, fontSize = 8.sp, modifier = Modifier.padding(top = 2.dp))
                }
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Muted, modifier = Modifier.size(22.dp).clickable { onSettings() })
            }
            Spacer(Modifier.height(34.dp))
            Text("Think fast.\nPlay worldwide.", fontWeight = FontWeight.ExtraBold, fontSize = 38.sp, lineHeight = 42.sp, color = Ink)
            Spacer(Modifier.height(12.dp))
            Text("Quick local matches, private rooms, and an always-open Global Mix.", color = Muted, fontSize = 16.sp)
            Spacer(Modifier.height(26.dp))
            NrgButton(text = "PLAY LOCAL MATCH  →", onClick = { onPlay("general") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            val dailyDone = DailyChallengeStore.completedToday(context)
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Purple), modifier = Modifier.fillMaxWidth()) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("DAILY CHALLENGE", color = Neon, fontWeight = FontWeight.Black, fontSize = 12.sp); Text(if (dailyDone) "Completed today ✓" else "One General round · +250 bonus XP", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp); Text("${if (dailyDone) "New challenge" else "Resets"} in ${dailyRemaining / 3_600_000L}h ${((dailyRemaining / 60_000L) % 60).toString().padStart(2, '0')}m", color = Muted, fontSize = 11.sp) }; TextButton(onClick = onDaily) { Text(if (dailyDone) "REPLAY" else "PLAY", color = Neon, fontWeight = FontWeight.Black) } } }
            Spacer(Modifier.height(28.dp))
            Text("GLOBAL MULTIPLAYER", fontWeight = FontWeight.Bold, color = Muted, fontSize = 12.sp, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(10.dp))
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Purple), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Groups, contentDescription = "Global multiplayer", tint = Neon)
                        Spacer(Modifier.width(8.dp)); Text("GLOBAL MIX", color = Neon, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(Modifier.weight(1f)); Text("LIVE NOW", color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(12.dp)); Text("Play with everyone around the world", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(Modifier.height(5.dp)); Text("Join instantly. No code, no waiting room, and late players can jump in.", color = Muted)
                    Spacer(Modifier.height(14.dp)); NrgButton(text = "JOIN GLOBAL MIX", onClick = onGlobalMix, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(12.dp)); NrgButton(text = "CREATE OR JOIN A ROOM", onClick = onRooms, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp)); NrgButton(text = "BROWSE QUESTION PACKS", onClick = onPackStore, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(28.dp)); Text("TOP PLAYERS", fontWeight = FontWeight.Bold, color = Muted, fontSize = 12.sp, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(10.dp))
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    if (liveRankings.isEmpty()) {
                        Text("No public players yet.", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp))
                        Text("Sign in and finish a round to start the real leaderboard.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
                    } else liveRankings.take(3).forEachIndexed { index, entry ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(listOf("🥇", "🥈", "🥉")[index], fontSize = 22.sp)
                            Spacer(Modifier.width(14.dp))
                            PlayerAvatar(entry.avatar, Modifier.size(34.dp).clip(CircleShape))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(entry.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${entry.totalPoints} pts", color = Muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(24.dp)); Text("No account needed to try it. Sign in later to keep your streak.", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(20.dp))
        }
    }
    Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 10.dp)) { BottomNav(selected = "home", onTab = onTab, badgeCount = inboxCount) }
    if (showOnboarding) {
        AlertDialog(
            onDismissRequest = { /* Keep the welcome message until LET’S PLAY is pressed. */ },
            title = { Text("Welcome to High NRG Trivia", color = Ink, fontWeight = FontWeight.Black) },
            text = {
                val tutorial = listOf(
                    "⚡|LOCAL|Play solo with a question pack and build your local score.",
                    "🌎|GLOBAL MIX|Join the worldwide game. Questions move automatically every 30 seconds.",
                    "👥|PRIVATE ROOMS|Create a room, invite friends, and answer together.",
                    "🎯|DAILY CHALLENGE|Play one fresh round each day for bonus XP."
                )[onboardingStep]
                val parts = tutorial.split("|")
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(parts[0], fontSize = 42.sp, modifier = Modifier.padding(bottom = 8.dp))
                    Text(parts[1], color = Neon, fontWeight = FontWeight.Black, fontSize = 15.sp, letterSpacing = 1.2.sp)
                    Text(parts[2], color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    Text("${onboardingStep + 1} / 4", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 16.dp))
                }
            },
            confirmButton = { TextButton(onClick = { if (onboardingStep < 3) onboardingStep++ else { context.getSharedPreferences("high_nrg_onboarding", Context.MODE_PRIVATE).edit().putBoolean("seen", true).apply(); showOnboarding = false } }) { Text(if (onboardingStep < 3) "NEXT" else "LET’S PLAY", color = Neon, fontWeight = FontWeight.Black) } },
            containerColor = Surface
        )
    }
    }
}

@Composable
private fun BottomNav(selected: String, onTab: (String) -> Unit, badgeCount: Int = 0) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("home" to "⌂  Home", "rankings" to "♛  Rankings", "profile" to "◉  Profile").forEach { (id, label) ->
                val active = id == selected
                Box {
                    Text(label, color = if (active) Black else Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.clip(RoundedCornerShape(15.dp)).background(if (active) Neon else Color.Transparent).clickable { onTab(id) }.padding(horizontal = 14.dp, vertical = 12.dp))
                    if (id == "profile" && badgeCount > 0) {
                        Box(Modifier.align(Alignment.TopEnd).size(18.dp).clip(CircleShape).background(Coral), contentAlignment = Alignment.Center) {
                            Text(if (badgeCount > 9) "9+" else badgeCount.toString(), color = Black, fontWeight = FontWeight.Black, fontSize = 8.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationBadge(count: Int) {
    Box(Modifier.size(18.dp).clip(CircleShape).background(Coral), contentAlignment = Alignment.Center) {
        Text(if (count > 9) "9+" else count.toString(), color = Black, fontWeight = FontWeight.Black, fontSize = 8.sp)
    }
}

@Composable
fun RankingsScreen(onTab: (String) -> Unit, onProfile: (String) -> Unit) {
    var rankings by remember { mutableStateOf<List<CloudRanking>>(emptyList()) }
    DisposableEffect(Unit) {
        val registration = ProfileCloudStore.listenRankings { rankings = it }
        onDispose { registration.remove() }
    }
    var selected by remember { mutableStateOf("overall") }
    var query by remember { mutableStateOf("") }
    val visibleRankings = (when (selected) {
        "local" -> rankings.sortedByDescending { it.localPoints }
        "global" -> rankings.sortedByDescending { it.globalPoints }
        "weekly" -> rankings.sortedByDescending { it.weeklyPoints }
        "monthly" -> rankings.sortedByDescending { it.monthlyPoints }
        else -> rankings.sortedByDescending { it.totalPoints }
    }).filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val position = visibleRankings.indexOfFirst { it.uid == currentUserId }.takeIf { it >= 0 }?.plus(1)
    val scoreFor = { entry: CloudRanking -> when (selected) { "local" -> entry.localPoints; "global" -> entry.globalPoints; "weekly" -> entry.weeklyPoints; "monthly" -> entry.monthlyPoints; else -> entry.totalPoints } }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp).navigationBarsPadding().imePadding()) {
        Spacer(Modifier.height(32.dp)); Text("PLAYER RANKINGS", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp)
        Text("Top players\nby season and mode.", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp, lineHeight = 40.sp)
        Spacer(Modifier.height(18.dp)); Text("Track Local, Global Mix, Overall, weekly, and monthly points.", color = Muted)
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("local" to "LOCAL", "global" to "GLOBAL", "overall" to "OVERALL", "weekly" to "WEEK", "monthly" to "MONTH").forEach { (id, label) ->
                val active = selected == id
                Text(label, color = if (active) Black else Muted, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(if (active) Neon else Surface).clickable { selected = id }.padding(vertical = 12.dp))
            }
        }
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search players") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Purple), modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("YOUR POSITION", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp); Text(position?.let { "#$it" } ?: "#—", color = Ink, fontWeight = FontWeight.Black, fontSize = 32.sp) }; Text(if (currentUserId == null) "SIGN IN TO RANK" else if (position == null) "KEEP PLAYING" else "TOP PLAYER", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
        }
        LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp), modifier = Modifier.weight(1f).padding(top = 14.dp)) {
            item {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                        if (rankings.isEmpty()) {
                            Text("No public scores yet.", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 18.dp))
                            Text(if (currentUserId == null) "Create an account and finish a round to appear here." else "Finish a round to claim your first score.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))
                        } else visibleRankings.forEachIndexed { index, entry ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onProfile(entry.uid) }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) { Text((index + 1).toString(), color = if (index == 0) Neon else Muted, fontWeight = FontWeight.Black, fontSize = 20.sp, modifier = Modifier.width(32.dp)); PlayerAvatar(entry.avatar, Modifier.size(34.dp).clip(CircleShape)); Spacer(Modifier.width(12.dp)); Text(entry.name, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("${scoreFor(entry)} pts", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                        }
                    }
                }
            }
        }
        BottomNav(selected = "rankings", onTab = onTab); Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun PlayerAvatar(id: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    if (id.startsWith("uri:")) {
        val bitmap = remember(id) {
            runCatching {
                val uri = Uri.parse(id.removePrefix("uri:"))
                context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it) }
            }.getOrNull()
        }
        if (bitmap != null) {
            Image(bitmap = bitmap.asImageBitmap(), contentDescription = "Player avatar", contentScale = ContentScale.Crop, modifier = modifier)
        } else {
            Image(painter = painterResource(avatarResource("avatar_neon_runner")), contentDescription = "Player avatar", contentScale = ContentScale.Crop, modifier = modifier)
        }
    } else {
        Image(painter = painterResource(avatarResource(id)), contentDescription = "Player avatar", contentScale = ContentScale.Crop, modifier = modifier)
    }
}

@Composable
private fun FriendsScreen(onBack: () -> Unit, onProfile: (String) -> Unit, onRoomInvite: (String) -> Unit) {
    val context = LocalContext.current
    val user = FirebaseAuth.getInstance().currentUser
    var searchName by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<FriendProfile>>(emptyList()) }
    var friends by remember { mutableStateOf<List<FriendProfile>>(emptyList()) }
    var requests by remember { mutableStateOf<List<FriendRequest>>(emptyList()) }
    var invites by remember { mutableStateOf<List<RoomInvite>>(emptyList()) }
    var activity by remember { mutableStateOf<List<FriendActivity>>(emptyList()) }
    var message by remember { mutableStateOf("") }
    var friendFilter by remember { mutableStateOf("") }
    LaunchedEffect(user?.uid) {
        if (user != null) {
            while (true) {
                FriendsStore.loadFriends(user) { friends = it }
                FriendsStore.loadRequests(user) { requests = it }
                FriendsStore.loadInvites(user) { invites = it }
                FriendsStore.loadActivity(user) { activity = it }
                delay(10_000)
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() }); Spacer(Modifier.width(14.dp)); Text("FRIENDS & INVITES", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
        if (user == null) {
            Text("Sign in to add friends.", color = Ink, fontWeight = FontWeight.Black, fontSize = 32.sp, modifier = Modifier.padding(top = 24.dp))
        } else {
            Text("Build your squad.", color = Ink, fontWeight = FontWeight.Black, fontSize = 34.sp, modifier = Modifier.padding(top = 22.dp))
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) { OutlinedTextField(value = searchName, onValueChange = { searchName = it }, label = { Text("Search exact player name") }, singleLine = true, modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink)); Spacer(Modifier.width(8.dp)); TextButton(onClick = { FriendsStore.search(searchName) { results = it } }) { Text("FIND", color = Neon, fontWeight = FontWeight.Bold) } }
            if (message.isNotBlank()) Text(message, color = Neon, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            OutlinedTextField(value = friendFilter, onValueChange = { friendFilter = it }, label = { Text("Filter your friends") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
            val visibleFriends = friends.filter { friendFilter.isBlank() || it.name.contains(friendFilter.trim(), ignoreCase = true) }
            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp), modifier = Modifier.weight(1f).padding(top = 12.dp)) {
                if (invites.isNotEmpty()) {
                    item { Row(verticalAlignment = Alignment.CenterVertically) { Text("ROOM INVITES", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp); Spacer(Modifier.width(8.dp)); NotificationBadge(invites.size) } }
                    items(invites) { invite ->
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) { Text("${invite.fromName} invited you", color = Ink, fontWeight = FontWeight.Bold); Text("ROOM ${invite.code}", color = Neon, fontSize = 11.sp) }
                                TextButton(onClick = { user?.let { FriendsStore.consumeInvite(it, invite.id) }; onRoomInvite(invite.code) }) { Text("JOIN", color = Neon, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
                if (requests.isNotEmpty()) {
                    item { Row(verticalAlignment = Alignment.CenterVertically) { Text("FRIEND REQUESTS", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp); Spacer(Modifier.width(8.dp)); NotificationBadge(requests.size) } }
                    items(requests) { request ->
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(request.name, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                TextButton(onClick = { FriendsStore.accept(user, request, context) { message = it ?: "Friend added!" }; requests = requests.filterNot { it.uid == request.uid }; FriendsStore.loadFriends(user) { friends = it } }) { Text("ACCEPT", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                            }
                        }
                    }
                }
                if (activity.isNotEmpty()) {
                    item { Text("FRIEND ACTIVITY", color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 14.dp)) }
                    items(activity.take(5)) { event -> Text("${event.name} ${event.text}", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) }
                }
                if (results.isNotEmpty()) {
                    item { Text("PLAYER SEARCH", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 14.dp)) }
                    items(results) { result ->
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(Modifier.weight(1f).clickable { onProfile(result.uid) }, verticalAlignment = Alignment.CenterVertically) { PlayerAvatar(result.avatar, Modifier.size(38.dp).clip(CircleShape)); Spacer(Modifier.width(10.dp)); Text(result.name, color = Ink, fontWeight = FontWeight.Bold) }; TextButton(onClick = { FriendsStore.sendRequest(user, result, context) { message = it ?: "Friend request sent!" } }) { Text("ADD", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                            }
                        }
                    }
                }
                if (friends.isNotEmpty()) {
                    item {
                        Text("FRIENDS LEADERBOARD", color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 14.dp))
                        visibleFriends.sortedByDescending { it.sharedPoints }.take(3).forEachIndexed { index, friend ->
                            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) { Text("#${index + 1}", color = Muted, fontWeight = FontWeight.Black, modifier = Modifier.width(30.dp)); PlayerAvatar(friend.avatar, Modifier.size(28.dp).clip(CircleShape)); Spacer(Modifier.width(8.dp)); Text(friend.name, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("${friend.sharedPoints} pts", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                        }
                    }
                }
                item { Text("YOUR FRIENDS", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 18.dp)) }
                if (visibleFriends.isEmpty()) item { Text(if (friends.isEmpty()) "No friends yet. Search for a player above." else "No friends match that filter.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp)) }
                else items(visibleFriends) { friend ->
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Row(Modifier.fillMaxWidth().clickable { onProfile(friend.uid) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) { PlayerAvatar(friend.avatar, Modifier.size(38.dp).clip(CircleShape)); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(friend.name, color = Ink, fontWeight = FontWeight.Bold); Text("LEVEL ${friend.friendshipLevel} • ${friend.matchesPlayed} shared matches", color = Muted, fontSize = 10.sp) }; Text(if (friend.online) "● ONLINE" else "○ OFFLINE", color = if (friend.online) Neon else Muted, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ProfileScreen(onTab: (String) -> Unit, onSettings: () -> Unit, onAvatar: () -> Unit, onAccount: () -> Unit, onFriends: () -> Unit, onAdmin: () -> Unit = {}) {
    val context = LocalContext.current
    val stats = StatsStore.read(context)
    var playerName by remember { mutableStateOf(ProfileStore.name(context)) }
    var age by remember { mutableStateOf(ProfileStore.age(context)) }
    var location by remember { mutableStateOf(ProfileStore.location(context)) }
    var bio by remember { mutableStateOf(ProfileStore.bio(context)) }
    var avatarId by remember { mutableStateOf(ProfileStore.avatar(context)) }
    val accountUser = remember { FirebaseAuth.getInstance().currentUser }
    val matchHistory by produceState<List<MatchRecord>>(initialValue = emptyList(), key1 = accountUser?.uid) {
        accountUser?.let { user -> ProfileCloudStore.loadMatches(user) { value = it } }
    }
    LaunchedEffect(accountUser?.uid) {
        accountUser?.let { user ->
            ProfileCloudStore.load(context, user) { loadedAvatar ->
                if (loadedAvatar != null) {
                    playerName = ProfileStore.name(context)
                    age = ProfileStore.age(context)
                    location = ProfileStore.location(context)
                    bio = ProfileStore.bio(context)
                    avatarId = loadedAvatar
                }
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Text("YOUR PROFILE", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp, modifier = Modifier.weight(1f)); Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Muted, modifier = Modifier.size(22.dp).clickable { onSettings() }) }
        LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp), modifier = Modifier.weight(1f)) {
            item {
                Spacer(Modifier.height(18.dp)); Row(verticalAlignment = Alignment.CenterVertically) { PlayerAvatar(avatarId, Modifier.size(96.dp).clip(CircleShape).border(3.dp, packColor(if (stats.level >= 5) "movies" else "general"), CircleShape).clickable { onAvatar() }); Spacer(Modifier.width(16.dp)); Column { Text(playerName, color = Ink, fontWeight = FontWeight.Black, fontSize = 24.sp); Text(profileTitle(stats), color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text("Tap avatar to change", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold) } }
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(48.dp).clip(CircleShape).border(2.dp, Neon, CircleShape).background(Purple), contentAlignment = Alignment.Center) { Text("⚡", fontSize = 23.sp) }; Spacer(Modifier.width(12.dp)); Column { Text("PROFILE DECORATION PREVIEW", color = Neon, fontWeight = FontWeight.Black, fontSize = 10.sp); Text("${profileTitle(stats)} · Level ${stats.level}", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text("Badges and titles appear on your public profile.", color = Muted, fontSize = 10.sp) } } }
                OutlinedTextField(value = playerName, onValueChange = { playerName = it }, label = { Text("Player name") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 18.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = age, onValueChange = { age = it.filter(Char::isDigit).take(3) }, label = { Text("Age") }, singleLine = true, modifier = Modifier.weight(0.35f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true, modifier = Modifier.weight(0.65f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
                }
                OutlinedTextField(value = bio, onValueChange = { bio = it.take(120) }, label = { Text("Short bio") }, placeholder = { Text("Tell players about you") }, minLines = 2, maxLines = 3, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
                NrgButton(text = "SAVE PROFILE", onClick = { ProfileStore.saveProfile(context, playerName, age, location, bio); accountUser?.let { ProfileCloudStore.save(context, it, avatarId) } }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
                accountUser?.let { NrgButton(text = "SHARE PROFILE / INVITE TO PLAY", onClick = { shareProfile(context, it.uid, playerName) }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) }
                NrgButton(text = if (FirebaseAuth.getInstance().currentUser == null) "CREATE PLAYER ACCOUNT" else "MANAGE PLAYER ACCOUNT", onClick = onAccount, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
                NrgButton(text = "FRIENDS & INVITES", onClick = onFriends, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
                if (isAdminAccount(accountUser)) NrgButton(text = "ADMIN QUESTION TOOLS", onClick = onAdmin, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Purple), modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) { Column(Modifier.padding(20.dp)) { Text("CURRENT STREAK", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp); Text("${stats.streak} games", color = Ink, fontWeight = FontWeight.Black, fontSize = 32.sp); Text("Keep playing to build your streak.", color = Muted); LinearProgressIndicator(progress = { (stats.streak.coerceAtMost(10) / 10f) }, modifier = Modifier.fillMaxWidth().padding(top = 14.dp).height(8.dp).clip(CircleShape), color = Neon, trackColor = DarkPurple) } }
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) { Column(Modifier.padding(18.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("PLAYER LEVEL", color = Neon, fontWeight = FontWeight.Black, fontSize = 12.sp); Text("LEVEL ${stats.level}", color = Ink, fontWeight = FontWeight.Black, fontSize = 28.sp); Text("${stats.xp} XP", color = Muted, fontSize = 12.sp) }; Text("${(stats.levelProgress * 100).toInt()}%", color = Neon, fontWeight = FontWeight.Black, fontSize = 20.sp) }; LinearProgressIndicator(progress = { stats.levelProgress }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(8.dp).clip(CircleShape), color = Neon, trackColor = DarkPurple) } }
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) { listOf(stats.points.toString() to "Total points", (if (stats.answered == 0) 0 else stats.correct * 100 / stats.answered).toString() + "%" to "Accuracy").forEach { (value, label) -> Card(Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Surface)) { Column(Modifier.padding(16.dp)) { Text(value, color = Neon, fontWeight = FontWeight.Black, fontSize = 22.sp); Text(label, color = Muted, fontSize = 11.sp) } } } }
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Purple)) { Column(Modifier.padding(16.dp)) { Text("LOCAL", color = Neon, fontWeight = FontWeight.Black, fontSize = 11.sp); Text("${stats.localPoints} pts", color = Ink, fontWeight = FontWeight.Black, fontSize = 20.sp); Text("${stats.localGames} games", color = Muted, fontSize = 11.sp) } }
                    Card(Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Purple)) { Column(Modifier.padding(16.dp)) { Text("ONLINE", color = Neon, fontWeight = FontWeight.Black, fontSize = 11.sp); Text("${stats.globalPoints} pts", color = Ink, fontWeight = FontWeight.Black, fontSize = 20.sp); Text("${stats.globalGames} games", color = Muted, fontSize = 11.sp) } }
                }
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                    Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                        Text("BADGES & ACHIEVEMENTS", color = Neon, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.2.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                            items(achievements(stats, PackHistoryStore.recent(context).toSet(), EasterEggStore.bananaPancakes(context))) { achievement ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(76.dp).alpha(if (achievement.unlocked) 1f else 0.38f)) {
                                    Box(Modifier.size(50.dp).clip(CircleShape).background(if (achievement.unlocked) Purple else DarkPurple), contentAlignment = Alignment.Center) { Text(achievement.badge, fontSize = 24.sp) }
                                    Text(achievement.title, color = if (achievement.unlocked) Ink else Muted, fontWeight = FontWeight.Bold, fontSize = 9.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(top = 5.dp))
                                }
                            }
                        }
                        achievements(stats, PackHistoryStore.recent(context).toSet(), EasterEggStore.bananaPancakes(context)).forEach { achievement ->
                            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) { Text(achievement.badge, fontSize = 18.sp, modifier = Modifier.width(30.dp).alpha(if (achievement.unlocked) 1f else 0.35f)); Column { Text(achievement.title, color = if (achievement.unlocked) Ink else Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp); Text(achievement.detail, color = Muted, fontSize = 11.sp) } }
                        }
                    }
                }
                if (accountUser != null) {
                    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                        Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                            Text("RECENT MATCHES", color = Neon, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.2.sp)
                            if (matchHistory.isEmpty()) Text("Finish a match to build your history.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
                            else matchHistory.take(5).forEach { match ->
                                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(match.mode.uppercase(), color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                    Text("${match.score} pts", color = Neon, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                    Spacer(Modifier.width(12.dp)); Text("${match.correct}/${match.total}", color = Muted, fontSize = 12.sp); Spacer(Modifier.width(10.dp)); Text(matchDate(match.createdAt), color = Muted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        BottomNav(selected = "profile", onTab = onTab); Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun AuthScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    var errorMessage by remember { mutableStateOf("") }
    val googleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        runCatching { task.result.idToken }.onSuccess { token ->
            if (!token.isNullOrBlank()) auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).addOnCompleteListener { signIn ->
                if (signIn.isSuccessful) { PrivacyStore.setPublicProfile(context, true); auth.currentUser?.let { ProfileCloudStore.save(context, it) }; onBack() }
                else errorMessage = friendlyError(signIn.exception, "Google sign-in failed. Please try again.")
            } else errorMessage = "Google sign-in did not return an account."
        }.onFailure { errorMessage = friendlyError(it, "Google sign-in was cancelled.") }
    }
    val googleClient = remember(context) {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, options)
    }
    var isSignUp by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf(false) }
    var deleteBusy by remember { mutableStateOf(false) }
    var deleteMessage by remember { mutableStateOf("") }
    val currentUser = auth.currentUser
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() }); Spacer(Modifier.width(14.dp)); Text("PLAYER ACCOUNT", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
        if (currentUser != null) {
            Text("Account connected.", color = Ink, fontWeight = FontWeight.Black, fontSize = 34.sp, lineHeight = 38.sp, modifier = Modifier.padding(top = 22.dp))
            Text(currentUser.email ?: "Signed-in player", color = Neon, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
            Text("Your account identity is ready for cloud profiles and global rankings.", color = Muted, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(24.dp)); NrgButton(text = "SIGN OUT", onClick = { auth.signOut(); onBack() }, modifier = Modifier.fillMaxWidth())
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 18.dp)) {
                Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Text("Account data", color = Neon, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    Text("Delete your cloud profile, scores, friends, invites, and account login.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp, bottom = 10.dp))
                    if (deleteMessage.isNotBlank()) Text(deleteMessage, color = Coral, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                    NrgButton(text = if (deleteBusy) "DELETING…" else "DELETE ACCOUNT", enabled = !deleteBusy, onClick = { deleteDialog = true }, modifier = Modifier.fillMaxWidth())
                    TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/tschires/high-nrg-trivia/blob/main/docs/account-deletion.md"))) }, modifier = Modifier.fillMaxWidth()) { Text("ACCOUNT DELETION HELP", color = Neon, fontWeight = FontWeight.Bold) }
                }
            }
            if (deleteDialog) {
                AlertDialog(
                    onDismissRequest = { if (!deleteBusy) deleteDialog = false },
                    title = { Text("Delete account?", color = Ink, fontWeight = FontWeight.Black) },
                    text = { Text("This permanently removes your profile, scores, friends, invites, and login. This cannot be undone.", color = Muted) },
                    confirmButton = { TextButton(enabled = !deleteBusy, onClick = { deleteBusy = true; AccountStore.delete(context) { message -> deleteBusy = false; if (message == null) { deleteDialog = false; onBack() } else deleteMessage = message } }) { Text("DELETE", color = Coral, fontWeight = FontWeight.Bold) } },
                    dismissButton = { TextButton(enabled = !deleteBusy, onClick = { deleteDialog = false }) { Text("CANCEL", color = Ink, fontWeight = FontWeight.Bold) } },
                    containerColor = Surface
                )
            }
        } else {
            Text(if (isSignUp) "Create your account." else "Welcome back.", color = Ink, fontWeight = FontWeight.Black, fontSize = 34.sp, lineHeight = 38.sp, modifier = Modifier.padding(top = 22.dp))
            Text(if (isSignUp) "Save your player identity across devices." else "Sign in to continue your High NRG journey.", color = Muted, modifier = Modifier.padding(top = 8.dp))
            OutlinedTextField(value = email, onValueChange = { email = it; errorMessage = "" }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 24.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
            OutlinedTextField(value = password, onValueChange = { password = it; errorMessage = "" }, label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
            if (isSignUp) OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it; errorMessage = "" }, label = { Text("Confirm password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
            if (errorMessage.isNotBlank()) Text(errorMessage, color = Coral, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
            Spacer(Modifier.height(14.dp)); NrgButton(text = if (busy) "PLEASE WAIT…" else if (isSignUp) "CREATE ACCOUNT" else "SIGN IN", enabled = !busy, onClick = {
                when {
                    !email.contains("@") -> errorMessage = "Enter a valid email address."
                    password.length < 6 -> errorMessage = "Password must be at least 6 characters."
                    isSignUp && password != confirmPassword -> errorMessage = "Passwords do not match."
                    else -> {
                        busy = true
                        val task = if (isSignUp) auth.createUserWithEmailAndPassword(email.trim(), password) else auth.signInWithEmailAndPassword(email.trim(), password)
                        task.addOnCompleteListener { result ->
                            busy = false
                            if (result.isSuccessful) {
                                PrivacyStore.setPublicProfile(context, true)
                                FirebaseAuth.getInstance().currentUser?.let { ProfileCloudStore.save(context, it) }
                                onBack()
                            } else errorMessage = friendlyError(result.exception, "Account action failed. Please check your details and try again.")
                        }
                    }
                }
            }, modifier = Modifier.fillMaxWidth())
            Text("OR CONTINUE WITH", color = Muted, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.2.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 18.dp))
            OutlinedButton(onClick = {
                busy = true
                googleLauncher.launch(googleClient.signInIntent)
                busy = false
            }, enabled = !busy, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)) { Text("CONTINUE WITH GOOGLE", fontWeight = FontWeight.Bold) }
            TextButton(onClick = { isSignUp = !isSignUp; errorMessage = "" }, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)) { Text(if (isSignUp) "Already have an account? Sign in" else "Need an account? Create one", color = Neon, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.weight(1f)); Text("Accounts are protected by Firebase Authentication.", color = Muted, fontSize = 12.sp); Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun AvatarScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf(ProfileStore.avatar(context)) }
    val uploadLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            ProfileStore.saveAvatar(context, "uri:$uri")
            onBack()
        }
    }
    val avatars = listOf("avatar_neon_runner", "avatar_neon_glasses", "avatar_robot", "avatar_fox") + (5..27).map { "avatar_%02d".format(it) }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() }); Spacer(Modifier.width(14.dp)); Text("CHOOSE AVATAR", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
        Text("Show your energy.", color = Ink, fontWeight = FontWeight.Black, fontSize = 34.sp, modifier = Modifier.padding(top = 22.dp)); Text("Pick a High NRG avatar or upload your own image.", color = Muted, modifier = Modifier.padding(top = 8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 24.dp, bottom = 18.dp), modifier = Modifier.weight(1f)) {
            items(avatars.chunked(2)) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { id ->
                        val active = selected == id
                        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = if (active) Purple else Surface), modifier = Modifier.weight(1f).clickable { selected = id; ProfileStore.saveAvatar(context, id); FirebaseAuth.getInstance().currentUser?.let { ProfileCloudStore.save(context, it, id) } }) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(14.dp)) { PlayerAvatar(id, Modifier.size(112.dp).clip(CircleShape).border(if (active) 3.dp else 1.dp, if (active) Neon else DarkPurple, CircleShape)); Text(if (id == "avatar_neon_runner") "Neon Runner" else if (id == "avatar_neon_glasses") "Neon Vision" else if (id == "avatar_robot") "Trivia Bot" else if (id == "avatar_fox") "NRG Fox" else if (id == "avatar_25") "T. Rex" else if (id == "avatar_26") "Triceratops" else if (id == "avatar_27") "Raptor" else "NRG Avatar ${id.removePrefix("avatar_")}", color = if (active) Neon else Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) }
                        }
                    }
                }
            }
        }
        Text("Custom images stay on this phone for now.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(20.dp)); NrgButton(text = "UPLOAD YOUR IMAGE", onClick = { uploadLauncher.launch(arrayOf("image/*")) }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.weight(1f)); Text("Your avatar is saved on this phone.", color = Muted, fontSize = 12.sp); Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PublicProfileScreen(uid: String, onBack: () -> Unit) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    val context = LocalContext.current
    var profile by remember(uid) { mutableStateOf<PublicProfile?>(null) }
    var loading by remember(uid) { mutableStateOf(true) }
    var isFriend by remember(uid) { mutableStateOf(false) }
    var friendship by remember(uid) { mutableStateOf<FriendProfile?>(null) }
    var message by remember(uid) { mutableStateOf("") }
    var loadAttempt by remember(uid) { mutableIntStateOf(0) }
    var blocked by remember(uid) { mutableStateOf(false) }
    var blockDialog by remember(uid) { mutableStateOf(false) }
    var reportDialog by remember(uid) { mutableStateOf(false) }
    LaunchedEffect(uid, loadAttempt) {
        FriendsStore.loadPublicProfile(uid) { profile = it; loading = false }
        currentUser?.let { FriendsStore.isFriend(it, uid) { isFriend = it }; FriendsStore.loadFriendship(it, uid) { friendship = it }; FriendsStore.isBlocked(it, uid) { blocked = it } }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() }); Spacer(Modifier.width(14.dp)); Text("PLAYER PROFILE", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
        if (loading) {
            Text("Loading profile…", color = Ink, fontWeight = FontWeight.Black, fontSize = 30.sp, modifier = Modifier.padding(top = 30.dp))
            androidx.compose.material3.CircularProgressIndicator(color = Neon, modifier = Modifier.padding(top = 16.dp))
        } else if (profile == null) {
            Text("Profile unavailable", color = Ink, fontWeight = FontWeight.Black, fontSize = 30.sp, modifier = Modifier.padding(top = 30.dp))
            Text("This profile may be private, or there may be a connection problem. Please try again.", color = Muted, modifier = Modifier.padding(top = 8.dp))
            NrgButton(text = "TRY AGAIN", onClick = { loading = true; loadAttempt++ }, modifier = Modifier.fillMaxWidth().padding(top = 18.dp))
        } else {
            val player = profile!!
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(22.dp)) {
                    PlayerAvatar(player.avatar, Modifier.size(112.dp).clip(CircleShape))
                    Text(player.name, color = Ink, fontWeight = FontWeight.Black, fontSize = 30.sp, modifier = Modifier.padding(top = 14.dp))
                    Text("LEVEL ${player.level} • ${player.points} POINTS", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.1.sp, modifier = Modifier.padding(top = 5.dp))
                    Text(profileTitle(PlayerStats(player.localGames, player.localPoints, player.correct, player.answered, player.globalGames, player.globalPoints, 0, 0, player.streak, player.xp)), color = Neon, fontWeight = FontWeight.Black, fontSize = 10.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 7.dp))
                    friendship?.let { Text("FRIENDSHIP LEVEL ${it.friendshipLevel} • ${it.matchesPlayed} SHARED MATCHES", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp)) }
                    if (player.age.isNotBlank() || player.location.isNotBlank()) Text(listOf(player.age.takeIf { it.isNotBlank() }?.let { "$it yrs" }, player.location.takeIf { it.isNotBlank() }).filterNotNull().joinToString(" • "), color = Muted, modifier = Modifier.padding(top = 12.dp))
                    if (player.bio.isNotBlank()) Text(player.bio, color = Ink, modifier = Modifier.padding(top = 12.dp))
                }
            }
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("GAME STATS", color = Neon, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.2.sp)
                    Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("${player.localGames}" to "LOCAL GAMES", "${player.globalGames}" to "ONLINE GAMES", "${player.streak}" to "STREAK").forEach { (value, label) ->
                            Column(Modifier.weight(1f)) { Text(value, color = Ink, fontWeight = FontWeight.Black, fontSize = 20.sp); Text(label, color = Muted, fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("${player.localPoints}" to "LOCAL PTS", "${player.globalPoints}" to "ONLINE PTS", "${player.xp}" to "XP").forEach { (value, label) ->
                            Column(Modifier.weight(1f)) { Text(value, color = Neon, fontWeight = FontWeight.Black, fontSize = 18.sp); Text(label, color = Muted, fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                        }
                    }
                    val accuracy = if (player.answered == 0) 0 else player.correct * 100 / player.answered
                    Text("$accuracy% accuracy • ${player.correct}/${player.answered} correct", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp))
                }
            }
            val publicStats = PlayerStats(player.localGames, player.localPoints,  player.correct, player.answered, player.globalGames, player.globalPoints, 0, 0, player.streak, player.xp)
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                Column(Modifier.padding(18.dp)) {
                    Text("BADGES", color = Neon, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.2.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                        items(achievements(publicStats)) { achievement ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(70.dp).alpha(if (achievement.unlocked) 1f else 0.3f)) {
                                Box(Modifier.size(44.dp).clip(CircleShape).background(if (achievement.unlocked) Purple else DarkPurple), contentAlignment = Alignment.Center) { Text(achievement.badge, fontSize = 22.sp) }
                                Text(achievement.title, color = if (achievement.unlocked) Ink else Muted, fontWeight = FontWeight.Bold, fontSize = 8.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
            }
            NrgButton(text = "SHARE PROFILE / INVITE TO PLAY", onClick = { shareProfile(context, player.uid, player.name) }, modifier = Modifier.fillMaxWidth().padding(top = 14.dp))
            if (currentUser != null && currentUser.uid != uid) {
                if (blocked) Text("PLAYER BLOCKED", color = Coral, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 18.dp))
                else if (isFriend) Text("FRIENDS • PLAY TO GROW YOUR BOND", color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 18.dp))
                else NrgButton(text = "ADD FRIEND", onClick = { FriendsStore.sendRequest(currentUser, FriendProfile(player.uid, player.name, player.avatar), context) { message = it ?: "Friend request sent!" } }, modifier = Modifier.fillMaxWidth().padding(top = 18.dp))
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { blockDialog = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Coral)) { Text(if (blocked) "BLOCKED" else "BLOCK") }
                    OutlinedButton(onClick = { reportDialog = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Muted)) { Text("REPORT") }
                }
            }
            if (message.isNotBlank()) Text(message, color = Neon, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
            if (blockDialog) AlertDialog(onDismissRequest = { blockDialog = false }, title = { Text("Block ${player.name}?") }, text = { Text("You will stop seeing this player in your social views.") }, confirmButton = { TextButton(onClick = { FriendsStore.block(currentUser!!, player.uid) { message = it ?: "Player blocked."; blocked = it == null; blockDialog = false } }) { Text("BLOCK", color = Coral) } }, dismissButton = { TextButton(onClick = { blockDialog = false }) { Text("CANCEL") } })
            if (reportDialog) AlertDialog(onDismissRequest = { reportDialog = false }, title = { Text("Report player") }, text = { Text("Report this player for harassment, spam, cheating, or inappropriate content?") }, confirmButton = { TextButton(onClick = { FriendsStore.reportPlayer(currentUser!!, player.uid, player.name, "Player profile or behavior") { message = it ?: "Report sent."; reportDialog = false } }) { Text("REPORT", color = Coral) } }, dismissButton = { TextButton(onClick = { reportDialog = false }) { Text("CANCEL") } })
        }
        Spacer(Modifier.weight(1f)); Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun GlobalMixScreen(onBack: () -> Unit, onProfile: (String) -> Unit) {
    val context = LocalContext.current
    val user = FirebaseAuth.getInstance().currentUser
    var players by remember { mutableStateOf<List<RoomPlayer>>(emptyList()) }
    var session by remember { mutableStateOf<RoomSession?>(null) }
    var roomEntry by remember { mutableStateOf<GlobalRoomEntry?>(null) }
    var joinAttempt by remember { mutableIntStateOf(0) }
    var startFreshNextGame by remember { mutableStateOf(false) }
    var syncAttempt by remember { mutableIntStateOf(0) }
    val roomCode = roomEntry?.code
    var errorMessage by remember { mutableStateOf("") }
    var connectionSeconds by remember(joinAttempt, syncAttempt, roomCode) { mutableIntStateOf(0) }
    BackHandler {
        roomCode?.let { code -> user?.let { RoomStore.leave(code, it) } }
        onBack()
    }
    LaunchedEffect(user?.uid, joinAttempt) {
        if (user != null) {
            val attempt = joinAttempt
            roomEntry = null
            session = null
            errorMessage = ""
            val forceNew = startFreshNextGame
            QuestionBank.loadIncludingPublished(context, "general", limit = 100) { questions ->
                if (attempt != joinAttempt) return@loadIncludingPublished
                RoomStore.joinGlobal(ProfileStore.name(context), ProfileStore.avatar(context), questions, forceNew = forceNew) { entry, error ->
                    if (attempt != joinAttempt) return@joinGlobal
                    roomEntry = entry
                    errorMessage = error ?: ""
                    if (error == null) startFreshNextGame = false
                }
            }
        }
    }
    LaunchedEffect(user?.uid, joinAttempt, syncAttempt, roomCode, session == null, errorMessage) {
        if (user == null || session != null || errorMessage.isNotBlank()) return@LaunchedEffect
        repeat(20) {
            delay(1000)
            connectionSeconds++
        }
        errorMessage = if (roomCode == null) "Matchmaking timed out." else "The room hasn’t sent a live question."
    }
    DisposableEffect(roomCode, syncAttempt) {
        val playerRegistration = roomCode?.let { code -> RoomStore.listen(code, user?.uid ?: "") { players = it } }
        val sessionRegistration = roomCode?.let { code ->
            RoomStore.listenSession(code, serverOnly = true, onError = { errorMessage = it }) {
                if (it != null) errorMessage = ""
                session = it
            }
        }
        onDispose { playerRegistration?.remove(); sessionRegistration?.remove() }
    }
    LaunchedEffect(roomCode, user?.uid) {
        val code = roomCode
        if (code != null && user != null) {
            while (true) {
                RoomStore.heartbeat(code, user)
                delay(20_000)
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { roomCode?.let { code -> user?.let { RoomStore.leave(code, it) } }; onBack() }); Spacer(Modifier.width(14.dp)); Text("GLOBAL MIX", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
        if (user == null) {
            Text("Sign in to join worldwide play.", color = Ink, fontWeight = FontWeight.Black, fontSize = 32.sp, modifier = Modifier.padding(top = 24.dp))
            Text("Global Mix is always open—no room code required.", color = Muted, modifier = Modifier.padding(top = 8.dp))
        } else if (roomCode == null || session == null) {
            Text("Joining the live game…", color = Ink, fontWeight = FontWeight.Black, fontSize = 30.sp, modifier = Modifier.padding(top = 24.dp))
            val phase = if (roomCode == null) "Finding a room" else "Syncing the question clock"
            Text(errorMessage.ifBlank { if (connectionSeconds >= 5) "$phase · reconnecting…" else "$phase · ${connectionSeconds}s elapsed" },
                color = if (errorMessage.isBlank()) Muted else Coral, modifier = Modifier.padding(top = 8.dp))
            if (errorMessage.isBlank()) {
                Spacer(Modifier.height(20.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Neon, trackColor = DarkPurple)
            }
            if (errorMessage.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                NrgButton(text = "TRY AGAIN", onClick = {
                    val retrySync = roomCode != null && connectionSeconds >= 20
                    errorMessage = ""
                    if (retrySync) syncAttempt++ else {
                        roomEntry = null
                        players = emptyList()
                        joinAttempt++
                    }
                }, modifier = Modifier.fillMaxWidth())
            }
        } else {
            session?.let { current ->
                MultiplayerMatchScreen(code = roomCode, user = user, players = players, session = current,
                    global = true, onProfile = onProfile, onLeave = { RoomStore.leave(roomCode, user); onBack() },
                    firstQuestionIndex = roomEntry?.firstQuestionIndex ?: 0, onSync = {
                        RoomStore.recoverGlobal(roomCode, user) { recoveryError ->
                            if (!recoveryError.isNullOrBlank()) errorMessage = recoveryError
                            syncAttempt++
                        }
                    }, onNextGame = {
                        RoomStore.leave(roomCode, user)
                        roomEntry = null
                        session = null
                        players = emptyList()
                        errorMessage = ""
                        startFreshNextGame = true
                        joinAttempt++
                    })
            }
        }
        Spacer(Modifier.weight(1f)); Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun RoomScreen(onBack: () -> Unit, onAccount: () -> Unit, onGlobalMix: () -> Unit, onProfile: (String) -> Unit, initialCode: String = "") {
    val context = LocalContext.current
    val user = remember { FirebaseAuth.getInstance().currentUser }
    var roomCode by remember { mutableStateOf<String?>(null) }
    var codeInput by remember { mutableStateOf(initialCode) }
    var players by remember { mutableStateOf<List<RoomPlayer>>(emptyList()) }
    var session by remember { mutableStateOf<RoomSession?>(null) }
    var copied by remember { mutableStateOf(false) }
    var friends by remember { mutableStateOf<List<FriendProfile>>(emptyList()) }
    var errorMessage by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var selectedPack by remember { mutableStateOf("general") }
    var questionsPerRoundText by remember { mutableStateOf("5") }
    var roundsText by remember { mutableStateOf("1") }
    var syncAttempt by remember { mutableIntStateOf(0) }
    val privatePacks = listOf("general", "movies", "music", "sports", "science", "history", "gaming")
    LaunchedEffect(user?.uid) { user?.let { FriendsStore.loadFriends(it) { friends = it } } }
    LaunchedEffect(initialCode) { if (initialCode.isNotBlank() && roomCode == null) codeInput = initialCode }
    LaunchedEffect(session?.packId, session?.questionsPerRound, session?.rounds) {
        session?.packId?.let { selectedPack = it }
        session?.let { questionsPerRoundText = it.questionsPerRound.toString(); roundsText = it.rounds.toString() }
    }
    val questionsPerRound = questionsPerRoundText.toIntOrNull()?.coerceIn(1, 100) ?: 5
    val rounds = roundsText.toIntOrNull()?.coerceIn(1, 20) ?: 1
    DisposableEffect(roomCode, syncAttempt) {
        val playerRegistration = roomCode?.let { code -> RoomStore.listen(code, user?.uid ?: "") { players = it } }
        val sessionRegistration = roomCode?.let { code -> RoomStore.listenSession(code, onError = { errorMessage = it }) { session = it } }
        onDispose { playerRegistration?.remove(); sessionRegistration?.remove() }
    }
    LaunchedEffect(roomCode, user?.uid) {
        val code = roomCode
        if (code != null && user != null) {
            while (true) {
                RoomStore.heartbeat(code, user)
                delay(20_000)
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp).navigationBarsPadding().imePadding()) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() }); Spacer(Modifier.width(14.dp)); Text("MULTIPLAYER ROOMS", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
        if (user == null) {
            Text("Sign in to play together.", color = Ink, fontWeight = FontWeight.Black, fontSize = 34.sp, lineHeight = 38.sp, modifier = Modifier.padding(top = 22.dp))
            Text("Create a room or join friends with a code after connecting your player account.", color = Muted, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(24.dp)); NrgButton(text = "SIGN IN OR CREATE ACCOUNT", onClick = onAccount, modifier = Modifier.fillMaxWidth())
        } else if (roomCode == null) {
            Text("Play with your people.", color = Ink, fontWeight = FontWeight.Black, fontSize = 34.sp, lineHeight = 38.sp, modifier = Modifier.padding(top = 22.dp))
            Text("Create a private room or join one with a code.", color = Muted, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(20.dp)); NrgButton(text = if (busy) "CREATING…" else "CREATE PRIVATE ROOM", enabled = !busy, onClick = {
                busy = true; errorMessage = ""
                RoomStore.create(user, ProfileStore.name(context), ProfileStore.avatar(context), "private") { code, error -> busy = false; roomCode = code; code?.let { ActiveRoomStore.save(context, it) }; errorMessage = error ?: "" }
            }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp)); NrgButton(text = "JOIN GLOBAL MIX", onClick = onGlobalMix, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(18.dp)); Text("OR JOIN WITH A CODE", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp)
            OutlinedTextField(value = codeInput, onValueChange = { codeInput = it.uppercase().take(6); errorMessage = "" }, label = { Text("Room code") }, placeholder = { Text("ABC123") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
            Spacer(Modifier.height(10.dp)); NrgButton(text = if (busy) "JOINING…" else "JOIN ROOM", enabled = !busy && codeInput.length == 6, onClick = {
                busy = true; errorMessage = ""
                RoomStore.join(codeInput, user, ProfileStore.name(context), ProfileStore.avatar(context)) { code, error -> busy = false; roomCode = code; code?.let { ActiveRoomStore.save(context, it) }; errorMessage = error ?: "" }
            }, modifier = Modifier.fillMaxWidth())
            if (errorMessage.isNotBlank()) Text(errorMessage, color = Coral, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
        } else if (roomCode != null && session == null) {
            Text("Reconnecting to your room…", color = Ink, fontWeight = FontWeight.Black, fontSize = 32.sp, modifier = Modifier.padding(top = 24.dp))
            Text(errorMessage.ifBlank { "Checking the live game connection." }, color = if (errorMessage.isBlank()) Muted else Coral, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(18.dp)); NrgButton(text = "TRY AGAIN", onClick = { errorMessage = ""; syncAttempt++ }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp)); NrgButton(text = "LEAVE ROOM", onClick = { RoomStore.leave(roomCode ?: "", user); ActiveRoomStore.clear(context); roomCode = null; players = emptyList(); session = null }, modifier = Modifier.fillMaxWidth())
        } else if (session?.status == "playing" || session?.status == "results") {
            MultiplayerMatchScreen(code = roomCode ?: "", user = user, players = players, session = session ?: RoomSession(user.uid, "waiting", 0, 0L, emptyList()), global = false, onProfile = onProfile, onLeave = { roomCode?.let { RoomStore.leave(it, user) }; ActiveRoomStore.clear(context); roomCode = null; players = emptyList(); session = null }, privatePack = session?.packId ?: selectedPack)
        } else {
            Text("Room ready.", color = Ink, fontWeight = FontWeight.Black, fontSize = 34.sp, modifier = Modifier.padding(top = 22.dp))
            Text("Share this code with your friends.", color = Muted, modifier = Modifier.padding(top = 8.dp))
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Purple), modifier = Modifier.fillMaxWidth().padding(top = 22.dp)) { Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(22.dp)) { Text("ROOM CODE", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.4.sp); Text(roomCode ?: "", color = Ink, fontWeight = FontWeight.Black, fontSize = 42.sp, letterSpacing = 8.sp, modifier = Modifier.padding(top = 8.dp)); Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) { TextButton(onClick = { val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager; clipboard.setPrimaryClip(android.content.ClipData.newPlainText("High NRG room code", roomCode ?: "")); copied = true }) { Text(if (copied) "COPIED" else "COPY CODE", color = Neon, fontWeight = FontWeight.Bold) }; TextButton(onClick = { shareRoomInvite(context, roomCode ?: "") }) { Text("SHARE INVITE", color = Neon, fontWeight = FontWeight.Bold) } } } }
            Text("${players.size} player${if (players.size == 1) "" else "s"} connected", color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 22.dp))
            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp), modifier = Modifier.weight(1f).padding(top = 8.dp)) { items(players) { player -> Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onProfile(player.uid) }) { Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) { PlayerAvatar(player.avatar, Modifier.size(42.dp).clip(CircleShape)); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Row(verticalAlignment = Alignment.CenterVertically) { Text(player.name, color = Ink, fontWeight = FontWeight.Bold); if (player.uid == session?.hostUid) Text("  HOST", color = Neon, fontWeight = FontWeight.Black, fontSize = 9.sp) }; Text(if (System.currentTimeMillis() - player.lastSeenAt < 90_000L) "● ONLINE" else "○ OFFLINE", color = if (System.currentTimeMillis() - player.lastSeenAt < 90_000L) Neon else Muted, fontSize = 9.sp) }; Text("VIEW", color = Neon, fontWeight = FontWeight.Bold, fontSize = 10.sp) } } } }
            if (friends.isNotEmpty()) { Text("INVITE FRIENDS", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(bottom = 4.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { friends.take(3).forEach { friend -> TextButton(onClick = { FriendsStore.invite(user, friend.uid, roomCode ?: "", context) { errorMessage = it ?: "Invite sent to ${friend.name}." } }) { Text("INVITE ${friend.name.take(10)}", color = Neon, fontWeight = FontWeight.Bold, fontSize = 10.sp) } } } }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) { Text("${packIcon(session?.packId ?: selectedPack)}  PACK: ${packLabel(session?.packId ?: selectedPack)}", color = packColor(session?.packId ?: selectedPack), fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.weight(1f)); Text(if (SettingsStore.read(context).sound) "♫ MUSIC ON" else "♫ MUSIC OFF", color = if (SettingsStore.read(context).sound) Neon else Muted, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
            if (session?.hostUid == user.uid) {
                Text("CHOOSE YOUR PACK", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.4.sp, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items(privatePacks) { id ->
                        val active = selectedPack == id
                        Text("${packIcon(id)} ${packLabel(id)}", color = if (active) Black else packColor(id), fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(if (active) Neon else Surface).clickable { selectedPack = id; RoomStore.setPack(roomCode ?: "", user, id) { errorMessage = it ?: "" } }.padding(horizontal = 14.dp, vertical = 13.dp))
                    }
                }
                Text("GAME SETTINGS", color = Muted, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = questionsPerRoundText, onValueChange = { questionsPerRoundText = it.filter(Char::isDigit).take(3) }, label = { Text("Questions / round") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
                    OutlinedTextField(value = roundsText, onValueChange = { roundsText = it.filter(Char::isDigit).take(2) }, label = { Text("Rounds") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
                }
                Text("Use 1–100 questions per round and 1–20 rounds.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                NrgButton(text = "SAVE GAME SETTINGS", enabled = questionsPerRoundText.isNotBlank() && roundsText.isNotBlank(), onClick = { questionsPerRoundText = questionsPerRound.toString(); roundsText = rounds.toString(); RoomStore.setGameSettings(roomCode ?: "", user, questionsPerRound, rounds) { errorMessage = it ?: "Game settings saved." } }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
                Text("${packLabel(selectedPack)} pack · $questionsPerRound questions × $rounds ${if (rounds == 1) "round" else "rounds"} · ${questionsPerRound * rounds} total", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp, bottom = 10.dp))
                NrgButton(text = "START ${selectedPack.uppercase()} MATCH", onClick = {
                    PackHistoryStore.mark(context, selectedPack)
                    QuestionBank.loadIncludingPublished(context, selectedPack, questionsPerRound * rounds) { questions ->
                        RoomStore.start(roomCode ?: "", user, questions, selectedPack, questionsPerRound, rounds) { errorMessage = it ?: "" }
                    }
                }, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp))
            }
            Text("The host starts the shared five-question round.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))
            NrgButton(text = "LEAVE ROOM", onClick = { roomCode?.let { RoomStore.leave(it, user) }; ActiveRoomStore.clear(context); roomCode = null; players = emptyList(); session = null }, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.weight(1f)); Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MultiplayerMatchScreen(code: String, user: FirebaseUser, players: List<RoomPlayer>, session: RoomSession, global: Boolean, onProfile: (String) -> Unit, onLeave: () -> Unit, firstQuestionIndex: Int = 0, onSync: () -> Unit = {}, onNextGame: () -> Unit = {}, privatePack: String = "general") {
    val context = LocalContext.current
    var typedAnswer by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var answerCorrect by remember { mutableStateOf<Boolean?>(null) }
    var correctAnswer by remember { mutableStateOf("") }
    var score by remember { mutableIntStateOf(0) }
    fun remainingSeconds() = (30L - (System.currentTimeMillis() - session.startedAt) / 1000L).coerceIn(0L, 30L).toInt()
    var timeLeft by remember(code, session.startedAt) { mutableIntStateOf(remainingSeconds()) }
    var stalled by remember(code, session.questionIndex, session.startedAt) { mutableStateOf(false) }
    var answeredPlayers by remember(code, session.startedAt, session.questionIndex) { mutableStateOf(emptySet<String>()) }
    var rematching by remember { mutableStateOf(false) }
    var nextQuestionCountdown by remember(code, session.questionIndex, session.startedAt) { mutableIntStateOf(0) }
    var nextGameSeconds by remember(code, session.status) { mutableIntStateOf(10) }
    var errorMessage by remember { mutableStateOf("") }
    var progressionError by remember(code, session.startedAt, session.hostUid) { mutableStateOf("") }
    var reportOpen by remember { mutableStateOf(false) }
    var reportMessage by remember { mutableStateOf("") }
    var leaveDialog by remember { mutableStateOf(false) }
    var chatMessages by remember(code) { mutableStateOf<List<RoomChatMessage>>(emptyList()) }
    var chatInput by remember(code) { mutableStateOf("") }
    var announcementInput by remember(code) { mutableStateOf("") }
    var chatUnread by remember(code) { mutableIntStateOf(0) }
    var chatSeenCount by remember(code) { mutableIntStateOf(0) }
    var playerNotice by remember(code) { mutableStateOf("") }
    var knownPlayerIds by remember(code) { mutableStateOf<Set<String>>(emptySet()) }
    val isHost = session.hostUid == user.uid
    val roomRank = players.filter { it.firstQuestionIndex <= session.questionIndex }.sortedByDescending { it.points }.indexOfFirst { it.uid == user.uid }.takeIf { it >= 0 }?.plus(1)
    val revealAlpha by animateFloatAsState(if (submitted) 1f else 0f, animationSpec = tween(450), label = "answer reveal")
    DisposableEffect(code) {
        val registration = RoomStore.listenChat(code) { messages ->
            if (messages.size > chatSeenCount && messages.lastOrNull()?.uid != user.uid) chatUnread += messages.size - chatSeenCount
            chatMessages = messages
            chatSeenCount = messages.size
        }
        onDispose { registration.remove() }
    }
    LaunchedEffect(players.map { it.uid }.toSet()) {
        val currentIds = players.map { it.uid }.toSet()
        val leftCount = (knownPlayerIds - currentIds).size
        if (knownPlayerIds.isNotEmpty() && leftCount > 0) {
            playerNotice = if (leftCount == 1) "A player left the Global Mix." else "$leftCount players left the Global Mix."
        }
        knownPlayerIds = currentIds
    }
    val shouldClaimHost = global && session.status == "playing" &&
        players.none { it.uid == session.hostUid } && players.minOfOrNull { it.uid } == user.uid
    LaunchedEffect(code, session.hostUid, shouldClaimHost) {
        if (shouldClaimHost) {
            while (true) {
                progressionError = RoomStore.claimGlobalHost(code, user, session.hostUid)
                    .awaitErrorMessage("Could not reconnect to the room host.")
                delay(3_000)
            }
        }
    }
    LaunchedEffect(session.questionIndex) { typedAnswer = ""; submitted = false; answerCorrect = null; correctAnswer = ""; errorMessage = "" }
    LaunchedEffect(session.questionIndex, session.startedAt, session.status) {
        if (session.status == "playing") {
            while (true) {
                timeLeft = remainingSeconds()
                if (timeLeft == 0) break
                delay(250)
            }
            if (global) {
                delay(6_000)
                stalled = true
                onSync()
            }
        }
    }
    LaunchedEffect(code, session.questionIndex, session.startedAt, timeLeft) {
        if (session.status == "playing" && timeLeft == 0) {
            nextQuestionCountdown = 4
            repeat(4) {
                delay(1_000)
                nextQuestionCountdown = (3 - it).coerceAtLeast(0)
            }
        }
    }
    DisposableEffect(code, session.startedAt, session.questionIndex, session.status) {
        val registration = if (session.status == "playing") RoomStore.listenAnswers(code, session.questionIndex) { answeredPlayers = it } else null
        onDispose { registration?.remove() }
    }
    val eligiblePlayers = players.filter { it.firstQuestionIndex <= session.questionIndex }
    val everyoneAnswered = eligiblePlayers.isNotEmpty() && eligiblePlayers.all { it.uid in answeredPlayers }
    val shouldAdvance = isHost && session.status == "playing" &&
        session.questions.isNotEmpty() && (everyoneAnswered || timeLeft == 0)
    LaunchedEffect(code, session.startedAt, session.questionIndex, shouldAdvance) {
        if (shouldAdvance) {
            delay(4_000)
            while (true) {
                progressionError = RoomStore.advance(code, session)
                    .awaitErrorMessage("Could not advance the match.")
                delay(3_000)
            }
        }
    }
    LaunchedEffect(session.status) {
        if (session.status == "results") {
            // Private rooms are online matches too, so their points count toward
            // the player's online/overall score just like Global Mix.
            StatsStore.recordOnlineGame(context)
            FriendsStore.recordSharedMatch(user, players, score)
            FirebaseAuth.getInstance().currentUser?.let { ProfileCloudStore.save(context, it); ProfileCloudStore.recordMatch(it, if (global) "global" else "private", score, score / 100, session.questions.size) }
        }
    }
    LaunchedEffect(code, global, session.status) {
        if (global && session.status == "results") {
            nextGameSeconds = 10
            repeat(10) {
                delay(1_000)
                nextGameSeconds = (9 - it).coerceAtLeast(0)
            }
            onNextGame()
        }
    }
    if (global && session.status == "paused") {
        Column(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(34.dp)); Text("GLOBAL MIX PAUSED", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp)
            Text("Waiting for players…", color = Ink, fontWeight = FontWeight.Black, fontSize = 32.sp, modifier = Modifier.padding(top = 14.dp))
            Text("The game resumes as soon as someone joins.", color = Muted, modifier = Modifier.padding(top = 8.dp))
        }
        return
    }
    if (session.status == "results") {
        Column(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp)); Text("MATCH COMPLETE", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp)
            Text(if (global) "Global Mix" else "Room $code", color = Ink, fontWeight = FontWeight.Black, fontSize = 30.sp, modifier = Modifier.padding(top = 12.dp))
            Text("${packIcon(if (global) "general" else privatePack)}  ${packLabel(if (global) "general" else privatePack)} PACK", color = packColor(if (global) "general" else privatePack), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
            Text("Your score", color = Muted, modifier = Modifier.padding(top = 24.dp)); Text(score.toString(), color = Neon, fontWeight = FontWeight.Black, fontSize = 48.sp)
            val finalRank = players.sortedByDescending { it.points }.indexOfFirst { it.uid == user.uid }.takeIf { it >= 0 }?.plus(1)
            finalRank?.let { Text("FINAL RANK #$it OF ${players.size}", color = Ink, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp)) }
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) { Text("${score / 100}", color = Neon, fontWeight = FontWeight.Black, fontSize = 20.sp); Text("CORRECT", color = Muted, fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) { Text("${session.questions.size}", color = Ink, fontWeight = FontWeight.Black, fontSize = 20.sp); Text("QUESTIONS", color = Muted, fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) { Text("+${if (players.size > 1) 25 else 0}", color = Neon, fontWeight = FontWeight.Black, fontSize = 20.sp); Text("FRIEND XP", color = Muted, fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                }
            }
            Spacer(Modifier.height(12.dp)); NrgButton(text = "SHARE RESULTS", onClick = { shareResults(context, score, score / 100, session.questions.size, if (global) "Global Mix" else "Private Room") }, modifier = Modifier.fillMaxWidth())
            if (global) {
                Text("Next Global Mix starts in ${nextGameSeconds}s", color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 18.dp))
                Spacer(Modifier.height(12.dp)); NrgButton(text = "JOIN NEXT GAME", onClick = onNextGame, modifier = Modifier.fillMaxWidth())
            } else if (isHost) {
                Spacer(Modifier.height(24.dp)); NrgButton(text = if (rematching) "STARTING…" else "REMATCH", enabled = !rematching, onClick = {
                    rematching = true; PackHistoryStore.mark(context, privatePack)
                    QuestionBank.loadIncludingPublished(context, privatePack, session.questionsPerRound * session.rounds) { questions ->
                        RoomStore.rematch(code, user, questions, privatePack, session.questionsPerRound, session.rounds) { errorMessage = it ?: ""; rematching = false }
                    }
                }, modifier = Modifier.fillMaxWidth())
            }
            if (!global && isHost) Spacer(Modifier.height(10.dp)); NrgButton(text = "LEAVE MATCH", onClick = { leaveDialog = true }, modifier = Modifier.fillMaxWidth())
        }
        return
    }
    if (global && session.questionIndex < firstQuestionIndex) {
        Text("QUESTION ${session.questionIndex + 1} / ${session.questions.size}", color = Neon, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 28.dp))
        Text("0:${timeLeft.toString().padStart(2, '0')}", color = Ink, fontWeight = FontWeight.Black, fontSize = 52.sp)
        Text(when {
            stalled -> "Still waiting for the room to advance."
            timeLeft == 0 -> "Time’s up. Waiting for the next question…"
            else -> "Time left on this question. You’ll play question ${firstQuestionIndex + 1}."
        }, color = Muted, modifier = Modifier.padding(top = 8.dp))
        Text("You joined on question ${firstQuestionIndex + 1}.", color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
        if (stalled) NrgButton(text = "SYNC ROOM", onClick = onSync, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
        LinearProgressIndicator(progress = { timeLeft / 30f }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp), color = Neon, trackColor = DarkPurple)
        if (progressionError.isNotBlank()) Text("$progressionError Retrying…", color = Coral, modifier = Modifier.padding(top = 8.dp))
        return
    }
    val question = session.questions.getOrNull(session.questionIndex)
    if (question == null) {
        Text("Waiting for the host to start…", color = Muted, modifier = Modifier.padding(top = 32.dp))
        return
    }
    LaunchedEffect(code, session.questionIndex, timeLeft, global) {
        if (timeLeft == 0 && !submitted) {
            submitted = true
            answerCorrect = false
            if (global) correctAnswer = question.answer
            RoomStore.revealGlobalAnswer(code, session.questionIndex) { answer, error ->
                if (answer.isNotBlank()) correctAnswer = answer
                if (!error.isNullOrBlank() && correctAnswer.isBlank()) errorMessage = error
            }
        }
    }
    Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
        if (progressionError.isNotBlank() || errorMessage.contains("Connection", ignoreCase = true) || errorMessage.contains("reconnect", ignoreCase = true)) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Purple), modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text("CONNECTION LOST", color = Coral, fontWeight = FontWeight.Black, fontSize = 11.sp); Text(if (progressionError.isNotBlank()) progressionError else "Reconnecting to the live room…", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp)) }
                    TextButton(onClick = onSync) { Text("RETRY", color = Neon, fontWeight = FontWeight.Black, fontSize = 10.sp) }
                }
            }
        }
        Spacer(Modifier.height(22.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Text(if (global) "GLOBAL MIX" else "ROOM $code", color = Neon, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, fontSize = 12.sp, modifier = Modifier.weight(1f)); MusicToggle(); roomRank?.let { Text("LIVE #$it", color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp); Spacer(Modifier.width(10.dp)) }; Text("${session.questionIndex + 1} / ${session.questions.size}", color = Muted, fontWeight = FontWeight.Bold); Spacer(Modifier.width(12.dp)); Text("$score pts", color = Ink, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(18.dp)); LinearProgressIndicator(progress = { (session.questionIndex + 1f) / session.questions.size }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = Neon, trackColor = DarkPurple)
        Text("PLAYING NOW · ${players.size} PLAYER${if (players.size == 1) "" else "S"}", color = Muted, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 14.dp))
        if (playerNotice.isNotBlank()) Text(playerNotice, color = Neon, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
        if (global && firstQuestionIndex > 0) Text("You joined on question ${firstQuestionIndex + 1}.", color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 7.dp)) { items(players) { player -> Row(Modifier.clip(RoundedCornerShape(14.dp)).background(Surface).clickable { onProfile(player.uid) }.padding(horizontal = 9.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) { PlayerAvatar(player.avatar, Modifier.size(26.dp).clip(CircleShape)); Spacer(Modifier.width(6.dp)); Text(player.name.take(12), color = Ink, fontWeight = FontWeight.Bold, fontSize = 11.sp) } } }
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text("ROOM CHAT", color = Neon, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.2.sp)
                    if (chatMessages.isEmpty()) Text("Say hi to the room.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                    else LazyColumn(modifier = Modifier.fillMaxWidth().height(112.dp).padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        items(chatMessages) { message ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (message.announcement) "📣 ${message.name}" else message.name, color = if (message.announcement) Neon else Muted, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                Spacer(Modifier.width(5.dp)); Text(message.text, color = if (message.reaction) Neon else Ink, fontWeight = if (message.reaction || message.announcement) FontWeight.Bold else FontWeight.Normal, fontSize = if (message.reaction) 18.sp else 11.sp, modifier = Modifier.weight(1f))
                                Text(chatTime(message.createdAt), color = Muted, fontSize = 8.sp)
                            }
                        }
                    }
                    if (chatUnread > 0) TextButton(onClick = { chatUnread = 0 }) { Text("${chatUnread.coerceAtMost(9)} NEW MESSAGE${if (chatUnread == 1) "" else "S"}", color = Neon, fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("QUICK CHAT", color = Muted, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        listOf("⚡", "🔥", "👏", "😅").forEach { emoji ->
                            TextButton(onClick = { RoomStore.sendChat(code, user, ProfileStore.name(context), emoji, reaction = true) }) { Text(emoji, fontSize = 18.sp) }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = chatInput, onValueChange = { chatInput = it.take(240) }, label = { Text("Message") }, singleLine = true, modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
                        TextButton(enabled = chatInput.isNotBlank(), onClick = { RoomStore.sendChat(code, user, ProfileStore.name(context), chatInput) { if (it == null) chatInput = "" } }) { Text("SEND", color = Neon, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
                    }
                    if (isHost && !global) Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = announcementInput, onValueChange = { announcementInput = it.take(240) }, label = { Text("Host announcement") }, singleLine = true, modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Coral, unfocusedBorderColor = Muted, focusedLabelColor = Coral, cursorColor = Coral, focusedTextColor = Ink, unfocusedTextColor = Ink))
                        TextButton(enabled = announcementInput.isNotBlank(), onClick = { RoomStore.sendChat(code, user, "HOST", announcementInput, announcement = true) { if (it == null) announcementInput = "" } }) { Text("POST", color = Coral, fontWeight = FontWeight.Bold, fontSize = 10.sp) }
                    }
                }
        }
        Spacer(Modifier.height(30.dp)); Text(question.category, color = Coral, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp); Spacer(Modifier.height(10.dp)); Text(question.text, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 27.sp, lineHeight = 33.sp)
        Spacer(Modifier.height(22.dp)); OutlinedTextField(value = typedAnswer, onValueChange = { typedAnswer = it }, enabled = !submitted && timeLeft > 0, modifier = Modifier.fillMaxWidth(), label = { Text("Type your answer") }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink))
        Spacer(Modifier.height(12.dp)); NrgButton(text = if (submitted) "ANSWER SUBMITTED" else "SUBMIT ANSWER", enabled = !submitted && typedAnswer.isNotBlank() && timeLeft > 0, onClick = { submitted = true; RoomStore.submitAnswer(code, user, session.questionIndex, typedAnswer.trim()) { correct, points, serverAnswer, error -> if (error != null) { submitted = false; errorMessage = error } else { answerCorrect = correct; correctAnswer = serverAnswer; score += points; StatsStore.recordOnlineAnswer(context, points, correct); SeasonStore.add(context, points); FirebaseAuth.getInstance().currentUser?.let { ProfileCloudStore.save(context, it) } } } }, modifier = Modifier.fillMaxWidth())
        if (submitted) {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (answerCorrect == true) Color(0xFF163D18) else Purple), modifier = Modifier.fillMaxWidth().padding(top = 12.dp).alpha(revealAlpha)) {
                Column(Modifier.padding(16.dp)) {
                    Text(if (answerCorrect == null) "CHECKING ANSWER…" else if (answerCorrect == true) "CORRECT! +100 POINTS" else "NOT QUITE", color = if (answerCorrect == true) Neon else Coral, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    if (answerCorrect != true && correctAnswer.isNotBlank()) Text("Correct answer: $correctAnswer", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
        Spacer(Modifier.height(14.dp)); LinearProgressIndicator(progress = { timeLeft / 30f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = if (timeLeft <= 5) Coral else Neon, trackColor = DarkPurple); Text("$timeLeft seconds remaining", color = if (timeLeft <= 5) Coral else Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)); if (nextQuestionCountdown > 0) Text("NEXT QUESTION IN $nextQuestionCountdown", color = Neon, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        if (errorMessage.isNotBlank()) Text(errorMessage, color = Coral, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        TextButton(onClick = { reportOpen = true }, modifier = Modifier.align(Alignment.End)) { Text("REPORT QUESTION", color = Muted, fontSize = 11.sp) }
        if (progressionError.isNotBlank()) Text("$progressionError Retrying…", color = Coral, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        if (stalled) NrgButton(text = "SYNC ROOM", onClick = onSync, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
        Spacer(Modifier.height(22.dp)); if (global) Text(if (everyoneAnswered || timeLeft == 0) "Waiting for the next question…" else "The next question starts when everyone answers or time runs out.", color = Muted, fontSize = 12.sp) else if (isHost) NrgButton(text = if (session.questionIndex == session.questions.lastIndex) "FINISH MATCH" else "NEXT QUESTION", onClick = {
            RoomStore.advance(code, session).addOnFailureListener { errorMessage = it.localizedMessage ?: "Could not advance the match." }
        }, modifier = Modifier.fillMaxWidth()) else Text("Waiting for the host to advance the round…", color = Muted, fontSize = 12.sp)
        NrgButton(text = "LEAVE MATCH", onClick = { leaveDialog = true }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
        if (reportOpen) {
            AlertDialog(
                onDismissRequest = { reportOpen = false },
                title = { Text("Report this question", color = Ink, fontWeight = FontWeight.Black) },
                text = { Text("Report this question or answer as incorrect.", color = Muted) },
                confirmButton = { TextButton(onClick = {
                    reportOpen = false
                    FriendsStore.reportQuestion(user, code, session.questionIndex, question.text, typedAnswer, "Question or answer may be incorrect") { reportMessage = it ?: "Report sent. Thanks!" }
                }) { Text("SEND REPORT", color = Neon, fontWeight = FontWeight.Bold) } },
                dismissButton = { TextButton(onClick = { reportOpen = false }) { Text("CANCEL", color = Ink) } },
                containerColor = Surface
            )
        }
        if (reportMessage.isNotBlank()) Text(reportMessage, color = Neon, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
        if (leaveDialog) AlertDialog(
            onDismissRequest = { leaveDialog = false },
            title = { Text("Leave this match?", color = Ink, fontWeight = FontWeight.Black) },
            text = { Text("Your current progress will not be saved, and you may not be able to rejoin this question.", color = Muted) },
            confirmButton = { TextButton(onClick = { leaveDialog = false; onLeave() }) { Text("LEAVE", color = Coral, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { leaveDialog = false }) { Text("STAY", color = Ink, fontWeight = FontWeight.Bold) } },
            containerColor = Surface
        )
    }
}

private suspend fun com.google.android.gms.tasks.Task<*>.awaitErrorMessage(fallback: String): String =
    suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            continuation.resume(if (task.isSuccessful) "" else task.exception?.localizedMessage ?: fallback)
        }
    }

@Composable
fun SettingsScreen(onBack: () -> Unit, onWhatsNew: () -> Unit) {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(SettingsStore.read(context)) }
    var privacy by remember { mutableStateOf(PrivacyStore.read(context)) }
    var deleteDialog by remember { mutableStateOf(false) }
    var deleteBusy by remember { mutableStateOf(false) }
    var deleteMessage by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp).verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() }); Spacer(Modifier.width(14.dp)); Text("SETTINGS", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
        Text("Make it yours.", color = Ink, fontWeight = FontWeight.Black, fontSize = 34.sp, modifier = Modifier.padding(top = 22.dp))
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 22.dp)) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Sound effects and music", color = Ink, fontWeight = FontWeight.Bold); Text("Button taps, menu music, and in-game music", color = Muted, fontSize = 12.sp) }; Switch(checked = settings.sound, onCheckedChange = { SettingsStore.setSound(context, it); settings = settings.copy(sound = it); MenuMusic.update(context, it); GameMusic.update(context, it) }, colors = SwitchDefaults.colors(checkedThumbColor = Black, checkedTrackColor = Neon, uncheckedThumbColor = Muted, uncheckedTrackColor = DarkPurple)) }
                Text("Music volume  ${(settings.musicVolume * 100).toInt()}%", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                Slider(value = settings.musicVolume, onValueChange = { SettingsStore.setMusicVolume(context, it); settings = settings.copy(musicVolume = it); MenuMusic.update(context, true) }, enabled = settings.sound, valueRange = 0f..1f, colors = SliderDefaults.colors(thumbColor = Neon, activeTrackColor = Neon, inactiveTrackColor = DarkPurple, disabledThumbColor = Muted, disabledActiveTrackColor = DarkPurple, disabledInactiveTrackColor = DarkPurple))
                Text("Effects volume  ${(settings.effectsVolume * 100).toInt()}%", color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Slider(value = settings.effectsVolume, onValueChange = { SettingsStore.setEffectsVolume(context, it); settings = settings.copy(effectsVolume = it) }, enabled = settings.sound, valueRange = 0f..1f, colors = SliderDefaults.colors(thumbColor = Neon, activeTrackColor = Neon, inactiveTrackColor = DarkPurple, disabledThumbColor = Muted, disabledActiveTrackColor = DarkPurple, disabledInactiveTrackColor = DarkPurple))
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { MenuMusic.preview(context) }, enabled = settings.sound && settings.musicVolume > 0f, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Neon)) { Text("PREVIEW MUSIC", fontSize = 10.sp) }
                    OutlinedButton(onClick = { Feedback.preview(context) }, enabled = settings.sound && settings.effectsVolume > 0f, modifier = Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Neon)) { Text("PREVIEW EFFECT", fontSize = 10.sp) }
                }
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Haptic feedback", color = Ink, fontWeight = FontWeight.Bold); Text("Vibration for taps and answers", color = Muted, fontSize = 12.sp) }; Switch(checked = settings.haptics, onCheckedChange = { SettingsStore.setHaptics(context, it); settings = settings.copy(haptics = it) }, colors = SwitchDefaults.colors(checkedThumbColor = Black, checkedTrackColor = Neon, uncheckedThumbColor = Muted, uncheckedTrackColor = DarkPurple)) }
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Notifications", color = Ink, fontWeight = FontWeight.Bold); Text("Friend requests and private-room invites", color = Muted, fontSize = 12.sp) }; Switch(checked = settings.notifications, onCheckedChange = { enabled -> SettingsStore.setNotifications(context, enabled); settings = settings.copy(notifications = enabled); FirebaseAuth.getInstance().currentUser?.let { user -> if (enabled) FirebaseMessaging.getInstance().token.addOnSuccessListener { token -> FirebaseFirestore.getInstance().collection("profiles").document(user.uid).set(mapOf("notificationToken" to token), SetOptions.merge()) } else { FirebaseMessaging.getInstance().deleteToken(); FirebaseFirestore.getInstance().collection("profiles").document(user.uid).set(mapOf("notificationToken" to com.google.firebase.firestore.FieldValue.delete()), SetOptions.merge()) } } }, colors = SwitchDefaults.colors(checkedThumbColor = Black, checkedTrackColor = Neon, uncheckedThumbColor = Muted, uncheckedTrackColor = DarkPurple)) }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("NEW IN HIGH NRG", color = Neon, fontWeight = FontWeight.Black, fontSize = 16.sp)
                Text("See the latest features and polish updates.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
                NrgButton(text = "WHAT’S NEW", onClick = onWhatsNew, modifier = Modifier.fillMaxWidth())
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                Text("Profile privacy", color = Neon, fontWeight = FontWeight.Black, fontSize = 16.sp, modifier = Modifier.padding(top = 10.dp))
                Text("Choose what can be visible when online profiles arrive.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 4.dp))
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Public profile", color = Ink, fontWeight = FontWeight.Bold); Text("Allow your profile in global features", color = Muted, fontSize = 12.sp) }; Switch(checked = privacy.publicProfile, onCheckedChange = { PrivacyStore.setPublicProfile(context, it); privacy = privacy.copy(publicProfile = it); FirebaseAuth.getInstance().currentUser?.let { user -> ProfileCloudStore.save(context, user) } }, colors = SwitchDefaults.colors(checkedThumbColor = Black, checkedTrackColor = Neon, uncheckedThumbColor = Muted, uncheckedTrackColor = DarkPurple)) }
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Show age", color = Ink, fontWeight = FontWeight.Bold); Text("Keep your age hidden by default", color = Muted, fontSize = 12.sp) }; Switch(checked = privacy.showAge, onCheckedChange = { PrivacyStore.setShowAge(context, it); privacy = privacy.copy(showAge = it); FirebaseAuth.getInstance().currentUser?.let { user -> ProfileCloudStore.save(context, user) } }, colors = SwitchDefaults.colors(checkedThumbColor = Black, checkedTrackColor = Neon, uncheckedThumbColor = Muted, uncheckedTrackColor = DarkPurple)) }
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Show location", color = Ink, fontWeight = FontWeight.Bold); Text("Share only a general location if desired", color = Muted, fontSize = 12.sp) }; Switch(checked = privacy.showLocation, onCheckedChange = { PrivacyStore.setShowLocation(context, it); privacy = privacy.copy(showLocation = it); FirebaseAuth.getInstance().currentUser?.let { user -> ProfileCloudStore.save(context, user) } }, colors = SwitchDefaults.colors(checkedThumbColor = Black, checkedTrackColor = Neon, uncheckedThumbColor = Muted, uncheckedTrackColor = DarkPurple)) }
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Show bio", color = Ink, fontWeight = FontWeight.Bold); Text("Control whether your bio appears publicly", color = Muted, fontSize = 12.sp) }; Switch(checked = privacy.showBio, onCheckedChange = { PrivacyStore.setShowBio(context, it); privacy = privacy.copy(showBio = it); FirebaseAuth.getInstance().currentUser?.let { user -> ProfileCloudStore.save(context, user) } }, colors = SwitchDefaults.colors(checkedThumbColor = Black, checkedTrackColor = Neon, uncheckedThumbColor = Muted, uncheckedTrackColor = DarkPurple)) }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                Text("Legal", color = Neon, fontWeight = FontWeight.Black, fontSize = 16.sp)
                Text("Review how High NRG Trivia handles data and account use.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                NrgButton(text = "PRIVACY POLICY", onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/tschires/high-nrg-trivia/blob/main/docs/privacy-policy.md")))
                }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NrgButton(text = "TERMS OF SERVICE", onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/tschires/high-nrg-trivia/blob/main/docs/terms-of-service.md")))
                }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                NrgButton(text = "REPORT A PROBLEM", onClick = {
                    context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:tschires@gmail.com?subject=High%20NRG%20Trivia%20problem")))
                }, modifier = Modifier.fillMaxWidth())
            }
        }
        Spacer(Modifier.height(24.dp)); Text("Settings are saved on this phone.", color = Muted, fontSize = 12.sp); Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WhatsNewScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp).verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(32.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() })
            Spacer(Modifier.width(14.dp)); Text("WHAT’S NEW", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp)
        }
        Text("Fresh energy.", color = Ink, fontWeight = FontWeight.Black, fontSize = 36.sp, modifier = Modifier.padding(top = 24.dp))
        Text("The latest High NRG Trivia improvements.", color = Muted, fontSize = 15.sp, modifier = Modifier.padding(top = 6.dp))
        listOf(
            "💬" to ("Quick reactions in chat" to "Reactions now appear in the room chat with the sender’s name."),
            "🛡️" to ("Safer social play" to "Block and report players directly from public profiles."),
            "✏️" to ("Better question tools" to "Admin question editing now catches duplicates and incomplete answers."),
            "🎵" to ("Sound previews" to "Preview music and effects from Settings before starting a game."),
            "⚡" to ("Smoother live games" to "Improved reconnecting, answer reveals, and player status updates.")
        ).forEach { (icon, item) ->
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                    Text(icon, fontSize = 25.sp, modifier = Modifier.semantics { contentDescription = item.first })
                    Spacer(Modifier.width(14.dp)); Column { Text(item.first, color = Ink, fontWeight = FontWeight.Black, fontSize = 16.sp); Text(item.second, color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) }
                }
            }
        }
        Spacer(Modifier.height(30.dp))
    }
}

@Composable
private fun AdminToolsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val user = FirebaseAuth.getInstance().currentUser
    val db = remember { FirebaseFirestore.getInstance() }
    var tab by remember { mutableStateOf("questions") }
    var message by remember { mutableStateOf("") }
    var drafts by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var publishedQuestions by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var builtInQuestions by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var selectedDraftId by remember { mutableStateOf("") }
    var selectedPublishedId by remember { mutableStateOf("") }
    var selectedPublishedSourceDraftId by remember { mutableStateOf("") }
    var selectedAssetKey by remember { mutableStateOf("") }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val editScope = androidx.compose.runtime.rememberCoroutineScope()
    var deleteBuiltIn by remember { mutableStateOf<Map<String, String>?>(null) }
    var pack by remember { mutableStateOf("general") }
    var category by remember { mutableStateOf("General") }
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var aliases by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("High NRG Trivia") }
    var packName by remember { mutableStateOf("General") }
    var packDescription by remember { mutableStateOf("Mixed trivia for everyone") }
    var packEnabled by remember { mutableStateOf(true) }
    var questionFilter by remember { mutableStateOf("") }
    val standardPacks = listOf("general", "movies", "music", "sports", "science", "history", "gaming")
    val fieldColors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Neon, unfocusedBorderColor = Muted, focusedLabelColor = Neon, cursorColor = Neon, focusedTextColor = Ink, unfocusedTextColor = Ink)
    val filteredDrafts = drafts.filter { questionFilter.isBlank() || it["question"].orEmpty().contains(questionFilter.trim(), ignoreCase = true) }
    val filteredBuiltInQuestions = builtInQuestions.filter { questionFilter.isBlank() || it["question"].orEmpty().contains(questionFilter.trim(), ignoreCase = true) }
    val filteredPublishedQuestions = publishedQuestions.filter { questionFilter.isBlank() || it["question"].orEmpty().contains(questionFilter.trim(), ignoreCase = true) }

    fun loadDrafts() {
        db.collection("questionDrafts").get().addOnSuccessListener { snapshot ->
            drafts = snapshot.documents.map { doc ->
                mapOf(
                    "id" to doc.id,
                    "pack" to (doc.getString("pack") ?: "general"),
                    "category" to (doc.getString("category") ?: "General"),
                    "question" to (doc.getString("question") ?: ""),
                    "answer" to (doc.getString("answer") ?: ""),
                    "aliases" to (doc.getString("aliases") ?: ""),
                    "source" to (doc.getString("source") ?: "High NRG Trivia"),
                    "status" to (doc.getString("status") ?: "draft")
                )
            }.sortedByDescending { it["id"] }
        }.addOnFailureListener { message = friendlyError(it, "Could not load question drafts.") }
        db.collection("publishedQuestions").get().addOnSuccessListener { snapshot ->
            publishedQuestions = snapshot.documents.map { doc ->
                mapOf(
                    "id" to doc.id,
                    "sourceDraftId" to (doc.getString("sourceDraftId") ?: ""),
                    "sourceKey" to (doc.getString("sourceKey") ?: ""),
                    "pack" to (doc.getString("pack") ?: "general"),
                    "category" to (doc.getString("category") ?: "General"),
                    "question" to (doc.getString("question") ?: ""),
                    "answer" to (doc.getString("answer") ?: ""),
                    "aliases" to (doc.getString("aliases") ?: ""),
                    "source" to (doc.getString("source") ?: "High NRG Trivia"),
                    "status" to (if (doc.getBoolean("deleted") == true) "deleted" else "published")
                )
            }.sortedByDescending { it["id"] }
        }.addOnFailureListener { message = friendlyError(it, "Could not load published questions.") }
    }

    fun loadPackConfig(id: String) {
        pack = id
        packName = packLabel(id)
        packDescription = "Mixed trivia for ${packLabel(id)} fans"
        packEnabled = true
        db.collection("packCatalog").document(id).get().addOnSuccessListener { doc ->
            packName = doc.getString("name") ?: packLabel(id)
            packDescription = doc.getString("description") ?: "Mixed trivia for ${packLabel(id)} fans"
            packEnabled = doc.getBoolean("enabled") ?: true
        }
    }

    LaunchedEffect(tab, pack) {
        if (tab == "questions") {
            loadDrafts()
            builtInQuestions = runCatching { QuestionBank.builtInForAdmin(context, pack) }.getOrDefault(emptyList())
        } else loadPackConfig(pack)
    }

    if (deleteBuiltIn != null && isAdminAccount(user)) {
        val entry = deleteBuiltIn!!
        AlertDialog(onDismissRequest = { deleteBuiltIn = null }, title = { Text("Delete question?") }, text = { Text("Remove this question from the pack?") }, confirmButton = {
            TextButton(onClick = {
                val key = entry["sourceKey"].orEmpty()
                val packId = entry["pack"].orEmpty()
                db.collection("publishedQuestions").document(QuestionBank.sourceDocumentId(packId, key.substringAfter(":"))).set(mapOf("pack" to packId, "sourceKey" to key, "status" to "published", "deleted" to true)).addOnSuccessListener { message = "Question removed from the pack."; loadDrafts() }.addOnFailureListener { message = friendlyError(it, "Could not delete the question.") }
                deleteBuiltIn = null
            }) { Text("DELETE") }
        }, dismissButton = { TextButton(onClick = { deleteBuiltIn = null }) { Text("CANCEL") } })
    }
    if (!isAdminAccount(user)) {
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() }); Spacer(Modifier.width(14.dp)); Text("ADMIN TOOLS", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
            Text("Admin access required.", color = Ink, fontWeight = FontWeight.Black, fontSize = 28.sp, modifier = Modifier.padding(top = 28.dp)); Text("This account is not allowed to manage packs or questions.", color = Muted, modifier = Modifier.padding(top = 8.dp))
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() }); Spacer(Modifier.width(14.dp)); Text("ADMIN TOOLS", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
        Text("Run the trivia desk.", color = Ink, fontWeight = FontWeight.Black, fontSize = 32.sp, modifier = Modifier.padding(top = 22.dp)); Text("Draft questions, publish reviewable entries, and tune pack details.", color = Muted, modifier = Modifier.padding(top = 6.dp))
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("questions" to "QUESTIONS", "packs" to "PACK MANAGER").forEach { (id, label) -> Text(label, color = if (tab == id) Black else Neon, fontWeight = FontWeight.Black, fontSize = 11.sp, modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(if (tab == id) Neon else Surface).clickable { tab = id }.padding(horizontal = 14.dp, vertical = 12.dp)) }
        }
        if (tab == "questions") {
            LazyColumn(state = listState, contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 28.dp), modifier = Modifier.weight(1f).padding(top = 12.dp)) {
                item {
                    Text("PACK", color = Muted, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp, bottom = 8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(standardPacks) { id -> Text("${packIcon(id)} ${packLabel(id)}", color = if (pack == id) Black else packColor(id), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(if (pack == id) Neon else Surface).clickable { pack = id }.padding(horizontal = 10.dp, vertical = 10.dp)) } }
                    OutlinedTextField(value = questionFilter, onValueChange = { questionFilter = it }, label = { Text("Search questions") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = fieldColors)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 14.dp), colors = fieldColors)
                    OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Question") }, minLines = 3, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = fieldColors)
                    val normalizedQuestion = question.trim().lowercase()
                    val duplicateQuestion = builtInQuestions.any { it["question"].orEmpty().trim().lowercase() == normalizedQuestion } || drafts.any { it["question"].orEmpty().trim().lowercase() == normalizedQuestion && it["id"] != selectedDraftId }
                    if (normalizedQuestion.length >= 12 && duplicateQuestion) Text("This question already exists in this pack.", color = Coral, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                    OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("Correct answer") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = fieldColors)
                    if (answer.trim().length < 2 && answer.isNotBlank()) Text("Add a complete correct answer.", color = Coral, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                    OutlinedTextField(value = aliases, onValueChange = { aliases = it }, label = { Text("Accepted answers") }, placeholder = { Text("telegraph, the telegraph") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = fieldColors)
                    OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Source / note") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = fieldColors)
                    Spacer(Modifier.height(12.dp)); Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        NrgButton(text = if (selectedPublishedId.isNotBlank()) "UPDATE PUBLISHED" else if (selectedAssetKey.isNotBlank()) "PUBLISH EDIT" else if (selectedDraftId.isBlank()) "SAVE DRAFT" else "UPDATE DRAFT", enabled = question.trim().length >= 12 && answer.trim().length >= 2 && !duplicateQuestion, onClick = {
                            user.let { current ->
                                val data = mapOf("pack" to pack, "category" to category.trim(), "question" to question.trim(), "answer" to answer.trim(), "aliases" to aliases.trim(), "source" to source.trim(), "updatedBy" to current!!.uid, "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp())
                                if (selectedPublishedId.isNotBlank()) {
                                    db.collection("publishedQuestions").document(selectedPublishedId).set(data + mapOf("status" to "published", "deleted" to false), SetOptions.merge()).addOnSuccessListener {
                                        val sourceDraft = selectedPublishedSourceDraftId
                                        val finish = { message = "Published question updated."; selectedPublishedId = ""; selectedPublishedSourceDraftId = ""; question = ""; answer = ""; aliases = ""; category = "General"; source = "High NRG Trivia"; loadDrafts() }
                                        if (sourceDraft.isBlank()) finish() else db.collection("questionDrafts").document(sourceDraft).set(data + mapOf("status" to "published"), SetOptions.merge()).addOnCompleteListener { finish() }
                                    }.addOnFailureListener { message = friendlyError(it, "Could not update the published question.") }
                                } else if (selectedAssetKey.isNotBlank()) {
                                    val overrideData = data + mapOf("sourceKey" to selectedAssetKey, "status" to "published", "publishedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(), "publishedBy" to current.uid)
                                    db.collection("publishedQuestions").document(QuestionBank.sourceDocumentId(pack, selectedAssetKey.substringAfter(":"))).set(overrideData).addOnSuccessListener {
                                        message = "Built-in question updated and live in the pack."; selectedAssetKey = ""; question = ""; answer = ""; aliases = ""; category = "General"; source = "High NRG Trivia"; loadDrafts()
                                    }.addOnFailureListener { message = friendlyError(it, "Could not publish the question edit.") }
                                } else {
                                    val draftData = data + mapOf("createdBy" to current.uid, "status" to "draft")
                                    val task = if (selectedDraftId.isBlank()) db.collection("questionDrafts").add(draftData) else db.collection("questionDrafts").document(selectedDraftId).set(draftData, SetOptions.merge())
                                    task.addOnSuccessListener { message = if (selectedDraftId.isBlank()) "Draft saved." else "Draft updated."; selectedDraftId = ""; question = ""; answer = ""; aliases = ""; category = "General"; source = "High NRG Trivia"; loadDrafts() }.addOnFailureListener { message = friendlyError(it, "Could not save the draft.") }
                                }
                            }
                        }, modifier = Modifier.weight(1f))
                        if (selectedDraftId.isNotBlank() || selectedPublishedId.isNotBlank() || selectedAssetKey.isNotBlank()) OutlinedButton(onClick = { selectedDraftId = ""; selectedPublishedId = ""; selectedPublishedSourceDraftId = ""; selectedAssetKey = ""; question = ""; answer = ""; aliases = ""; message = "New draft ready." }, modifier = Modifier.weight(.7f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Neon)) { Text("CANCEL") }
                    }
                    if (message.isNotBlank()) Text(message, color = Neon, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
                    Text("QUESTION DRAFTS", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 22.dp, bottom = 6.dp))
                }
                if (drafts.isEmpty()) item { Text("No drafts yet. Add the first question above.", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(vertical = 12.dp)) }
                items(filteredDrafts) { draft ->
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) { Text("${packIcon(draft["pack"].orEmpty())} ${packLabel(draft["pack"].orEmpty())}", color = packColor(draft["pack"].orEmpty()), fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f)); Text(draft["status"].orEmpty().uppercase(), color = if (draft["status"] == "published") Neon else Muted, fontWeight = FontWeight.Black, fontSize = 10.sp) }
                            Text(draft["question"].orEmpty(), color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)); Text("Answer: ${draft["answer"].orEmpty()}", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(top = 10.dp)) {
                                TextButton(onClick = { selectedAssetKey = ""; selectedPublishedId = ""; selectedDraftId = draft["id"].orEmpty(); pack = draft["pack"] ?: "general"; category = draft["category"] ?: "General"; question = draft["question"] ?: ""; answer = draft["answer"] ?: ""; aliases = draft["aliases"] ?: ""; source = draft["source"] ?: "High NRG Trivia"; editScope.launch { listState.animateScrollToItem(0) } }) { Text("EDIT", color = Neon, fontWeight = FontWeight.Bold) }
                                TextButton(onClick = { db.collection("questionDrafts").document(draft["id"].orEmpty()).delete().addOnSuccessListener { message = "Draft deleted."; loadDrafts() }.addOnFailureListener { message = friendlyError(it, "Could not delete the draft.") } }) { Text("DELETE", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold) }
                                if (draft["status"] != "published") TextButton(onClick = {
                                    val published: Map<String, Any> = mapOf("sourceDraftId" to draft["id"].orEmpty(), "pack" to draft["pack"].orEmpty(), "category" to draft["category"].orEmpty(), "question" to draft["question"].orEmpty(), "answer" to draft["answer"].orEmpty(), "aliases" to draft["aliases"].orEmpty(), "source" to draft["source"].orEmpty(), "status" to "published", "publishedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(), "publishedBy" to user!!.uid)
                                    db.collection("publishedQuestions").document(draft["id"].orEmpty()).set(published, SetOptions.merge()).addOnSuccessListener {
                                        db.collection("questionDrafts").document(draft["id"].orEmpty()).update("status", "published").addOnSuccessListener { message = "Question published and added to the pack."; loadDrafts() }
                                    }.addOnFailureListener { message = friendlyError(it, "Could not publish the question.") }
                                }) { Text("PUBLISH", color = Neon, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
                item {
                    Text("BUILT-IN ${packLabel(pack).uppercase()} QUESTIONS", color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 22.dp, bottom = 6.dp))
                    Text("These are the questions currently bundled in this pack. Edit one to publish a live override.", color = Muted, fontSize = 11.sp)
                }
                items(filteredBuiltInQuestions) { builtIn ->
                    val override = publishedQuestions.firstOrNull { it["sourceKey"] == builtIn["sourceKey"] }
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) { Text("BUILT-IN", color = Muted, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.weight(1f)); if (override != null) Text(if (override["status"] == "deleted") "REMOVED" else "LIVE OVERRIDE", color = Neon, fontWeight = FontWeight.Black, fontSize = 10.sp) }
                            Text(builtIn["question"].orEmpty(), color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)); Text("Answer: ${builtIn["answer"].orEmpty()}", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                            TextButton(onClick = {
                                val record = override?.takeUnless { it["status"] == "deleted" } ?: builtIn
                                selectedDraftId = ""
                                selectedPublishedId = override?.get("id").orEmpty()
                                selectedPublishedSourceDraftId = override?.get("sourceDraftId").orEmpty()
                                selectedAssetKey = if (override == null) builtIn["sourceKey"].orEmpty() else ""
                                pack = record["pack"] ?: pack; category = record["category"] ?: "General"; question = record["question"] ?: ""; answer = record["answer"] ?: ""; aliases = record["aliases"] ?: ""; source = record["source"] ?: "High NRG Trivia"
                                editScope.launch { listState.animateScrollToItem(0) }
                            }) { Text(if (override == null) "EDIT QUESTION" else "EDIT LIVE VERSION", color = Neon, fontWeight = FontWeight.Bold) }
                            TextButton(onClick = { deleteBuiltIn = builtIn }) { Text("DELETE", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold) }
                        }
                    }
                }
                if (publishedQuestions.isNotEmpty()) item {
                    Text("PUBLISHED QUESTIONS", color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 22.dp, bottom = 6.dp))
                }
                items(filteredPublishedQuestions.filter { it["status"] != "deleted" }) { published ->
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Column(Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) { Text("${packIcon(published["pack"].orEmpty())} ${packLabel(published["pack"].orEmpty())}", color = packColor(published["pack"].orEmpty()), fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.weight(1f)); Text("PUBLISHED", color = Neon, fontWeight = FontWeight.Black, fontSize = 10.sp) }
                            Text(published["question"].orEmpty(), color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)); Text("Answer: ${published["answer"].orEmpty()}", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(top = 10.dp)) {
                                TextButton(onClick = { selectedAssetKey = ""; selectedDraftId = ""; selectedPublishedId = published["id"].orEmpty(); selectedPublishedSourceDraftId = published["sourceDraftId"].orEmpty(); pack = published["pack"] ?: "general"; category = published["category"] ?: "General"; question = published["question"] ?: ""; answer = published["answer"] ?: ""; aliases = published["aliases"] ?: ""; source = published["source"] ?: "High NRG Trivia"; editScope.launch { listState.animateScrollToItem(0) } }) { Text("EDIT", color = Neon, fontWeight = FontWeight.Bold) }
                                TextButton(onClick = {
                                    val sourceDraft = published["sourceDraftId"].orEmpty()
                                    db.collection("publishedQuestions").document(published["id"].orEmpty()).delete().addOnSuccessListener {
                                        val finish = { message = "Published question deleted from the pack."; loadDrafts() }
                                        if (sourceDraft.isBlank()) finish() else db.collection("questionDrafts").document(sourceDraft).update("status", "draft").addOnCompleteListener { finish() }
                                    }.addOnFailureListener { message = friendlyError(it, "Could not delete the published question.") }
                                }) { Text("DELETE", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 12.dp)) {
                Text("PACK CATALOG", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 8.dp, bottom = 8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(standardPacks) { id -> Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = if (pack == id) Neon else Surface), modifier = Modifier.width(112.dp).clickable { loadPackConfig(id) }) { Column(Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) { Text(packIcon(id), fontSize = 18.sp); Text(packLabel(id), color = if (pack == id) Black else packColor(id), fontWeight = FontWeight.Bold, fontSize = 10.sp); Text(if (pack == id) "EDITING" else "EDIT", color = if (pack == id) Black else Muted, fontWeight = FontWeight.Black, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp)) } } } }
                OutlinedTextField(value = packName, onValueChange = { packName = it }, label = { Text("Display name") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 16.dp), colors = fieldColors)
                OutlinedTextField(value = packDescription, onValueChange = { packDescription = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), colors = fieldColors)
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Available to players", color = Ink, fontWeight = FontWeight.Bold); Text("Disabled packs remain in the catalog but cannot be selected.", color = Muted, fontSize = 12.sp) }; Switch(checked = packEnabled, onCheckedChange = { packEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = Black, checkedTrackColor = Neon, uncheckedThumbColor = Muted, uncheckedTrackColor = DarkPurple)) }
                NrgButton(text = "SAVE PACK SETTINGS", onClick = { db.collection("packCatalog").document(pack).set(mapOf("id" to pack, "name" to packName.trim(), "description" to packDescription.trim(), "enabled" to packEnabled, "updatedBy" to user!!.uid, "updatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()), SetOptions.merge()).addOnSuccessListener { message = "Pack settings saved." }.addOnFailureListener { message = friendlyError(it, "Could not save pack settings.") } }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
                if (message.isNotBlank()) Text(message, color = Neon, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 18.dp)) { Column(Modifier.padding(16.dp)) { Text("HOW PACKS GO LIVE", color = Neon, fontWeight = FontWeight.Black, fontSize = 13.sp); Text("Use the Questions tab to draft and publish questions. Published questions now appear in the selected pack for local, private, and Global Mix games. Pack settings control the catalog name, description, and availability.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) } }
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
fun PackStoreScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val packs = listOf("general", "movies", "music", "history", "sports", "science", "gaming")
    val recent = PackHistoryStore.recent(context)
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        Spacer(Modifier.height(32.dp)); Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() }); Spacer(Modifier.width(14.dp)); Text("PACK STORE", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp) }
        Text("Choose your energy.", color = Ink, fontWeight = FontWeight.Black, fontSize = 34.sp, lineHeight = 38.sp, modifier = Modifier.padding(top = 22.dp)); Text("Pick a pack for local play or private rooms.", color = Muted, modifier = Modifier.padding(top = 8.dp))
        LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp), modifier = Modifier.padding(top = 18.dp)) {
            if (recent.isNotEmpty()) item { Text("RECENTLY PLAYED", color = Neon, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.3.sp, modifier = Modifier.padding(bottom = 4.dp)) }
            if (recent.isNotEmpty()) items(recent) { id -> PackStoreCard(id, id in packs) }
            item { Text("ALL PACKS", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.3.sp, modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)) }
            items(packs) { id -> PackStoreCard(id, id in packs) }
        }
    }
}

@Composable
private fun PackStoreCard(id: String, available: Boolean) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = if (available) Surface else DarkPurple), modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(packIcon(id), fontSize = 24.sp); Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text(packLabel(id), color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text(if (available) "Ready to play" else "Coming soon", color = Muted, fontSize = 12.sp) }
            Text(if (available) "READY" else "SOON", color = if (available) packColor(id) else Muted, fontWeight = FontWeight.Black, fontSize = 11.sp)
        }
    }
}

@Composable
fun ResultsScreen(score: Int, correct: Int, total: Int, mode: String, bonusXp: Int = 0, onReplay: () -> Unit, onHome: () -> Unit) {
    val context = LocalContext.current
    val statsBeforeSave = StatsStore.read(context)
    val xpEarned = score + (correct * 25) + (if (correct == total && total > 0) 100 else 0) + bonusXp
    val projectedXp = statsBeforeSave.xp + xpEarned
    val levelAfter = (projectedXp / 1000) + 1
    val leveledUp = levelAfter > statsBeforeSave.level
    val animatedScore by animateIntAsState(score, animationSpec = tween(900), label = "score count")
    val animatedXp by animateIntAsState(xpEarned, animationSpec = tween(900), label = "xp count")
    val animatedStreak by animateIntAsState(statsBeforeSave.streak + 1, animationSpec = tween(900), label = "streak count")
    LaunchedEffect(score, correct, total) {
        StatsStore.record(context, score, correct, total, mode)
        if (bonusXp > 0) StatsStore.addBonusXp(context, bonusXp)
        if (mode == "daily") DailyChallengeStore.markCompleted(context)
        SeasonStore.add(context, score)
        FirebaseAuth.getInstance().currentUser?.let { ProfileCloudStore.save(context, it); ProfileCloudStore.recordMatch(it, mode, score, correct, total) }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(62.dp)); Text("ROUND COMPLETE", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp)
        Text("You brought the\nenergy.", color = Ink, fontWeight = FontWeight.Black, fontSize = 38.sp, lineHeight = 42.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(28.dp)); Box(Modifier.size(140.dp).clip(CircleShape).background(Neon), contentAlignment = Alignment.Center) { Text(animatedScore.toString(), color = Black, fontWeight = FontWeight.Black, fontSize = 42.sp) }
        Text("POINTS", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.5.sp)
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 26.dp)) { Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.SpaceEvenly) { Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) { Text("$correct / $total", color = Neon, fontWeight = FontWeight.Black, fontSize = 22.sp); Text("Correct", color = Muted, fontSize = 12.sp) }; Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) { Text("${if (total == 0) 0 else correct * 100 / total}%", color = Neon, fontWeight = FontWeight.Black, fontSize = 22.sp); Text("Accuracy", color = Muted, fontSize = 12.sp) } } }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Surface), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text("PROGRESS UPDATE", color = Neon, fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 1.2.sp)
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("+${animatedXp} XP", color = Ink, fontWeight = FontWeight.Black, fontSize = 20.sp); Text("EARNED THIS GAME", color = Muted, fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                    Column(horizontalAlignment = Alignment.End) { Text("${statsBeforeSave.level} → $levelAfter", color = Neon, fontWeight = FontWeight.Black, fontSize = 20.sp); Text("RANK LEVEL", color = Muted, fontWeight = FontWeight.Bold, fontSize = 9.sp) }
                }
                Text("STREAK: ${statsBeforeSave.streak} → $animatedStreak", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 14.dp))
                if (leveledUp) Text("LEVEL UP! You reached level $levelAfter.", color = Neon, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                if (bonusXp > 0) Text("DAILY BONUS +$bonusXp XP", color = Neon, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                Text(if (mode == "local" || mode == "daily") "Friendship XP is earned in multiplayer matches." else "Friendship XP added for playing together.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
        if (correct == total && total > 0) Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Purple), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Text("💎", fontSize = 26.sp); Spacer(Modifier.width(10.dp)); Column { Text("ACHIEVEMENT UNLOCKED", color = Neon, fontWeight = FontWeight.Black, fontSize = 11.sp); Text("PERFECT ROUND", color = Ink, fontWeight = FontWeight.Black, fontSize = 16.sp) } } }
        Spacer(Modifier.height(14.dp)); NrgButton(text = "SHARE RESULTS", onClick = { shareResults(context, score, correct, total, mode) }, modifier = Modifier.fillMaxWidth()); Spacer(Modifier.weight(1f)); NrgButton(text = "PLAY AGAIN", onClick = onReplay, modifier = Modifier.fillMaxWidth()); Spacer(Modifier.height(10.dp)); NrgButton(text = "RETURN TO MAIN MENU", onClick = onHome, modifier = Modifier.fillMaxWidth()); Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun GameScreen(pack: String, daily: Boolean = false, onBack: () -> Unit, onFinish: (Int, Int, Int, Int) -> Unit) {
    val context = LocalContext.current
    BackHandler { onBack() }
    var questions by remember(pack) { mutableStateOf<List<Question>>(emptyList()) }
    LaunchedEffect(pack) {
        questions = withContext(Dispatchers.Default) { QuestionBank.load(context, pack).take(5) }
        QuestionBank.loadIncludingPublished(context, pack, 5) { questions = it }
    }
    var loadingProgress by remember { mutableFloatStateOf(0.08f) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var typedAnswer by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }

    LaunchedEffect(pack) {
        PackHistoryStore.mark(context, pack)
        while (loadingProgress < 0.9f) {
            delay(120)
            loadingProgress = (loadingProgress + 0.025f).coerceAtMost(0.9f)
        }
    }
    LaunchedEffect(questions.isNotEmpty()) {
        if (questions.isNotEmpty()) loadingProgress = 1f
    }

    LaunchedEffect(questionIndex, submitted, questions.isNotEmpty()) {
        if (questions.isNotEmpty() && !submitted) {
            timeLeft = 30
            while (timeLeft > 0 && !submitted) {
                delay(1000)
                timeLeft--
            }
            if (timeLeft == 0 && !submitted) submitted = true
        }
    }

    if (questions.isEmpty()) {
        val packName = pack.replaceFirstChar { it.uppercase() }
        Column(Modifier.fillMaxSize().padding(30.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(72.dp).clip(RoundedCornerShape(22.dp)).background(Neon), contentAlignment = Alignment.Center) { Text("?", color = Black, fontWeight = FontWeight.Black, fontSize = 42.sp) }
            Spacer(Modifier.height(24.dp)); Text("LOADING $packName", color = Neon, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.6.sp, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp)); Text("Opening the question vault…", color = Ink, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.height(8.dp)); Text("Getting your pack ready for play.", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(26.dp)); LinearProgressIndicator(progress = { loadingProgress }, modifier = Modifier.fillMaxWidth().height(9.dp).clip(CircleShape), color = Neon, trackColor = DarkPurple)
            Spacer(Modifier.height(10.dp)); Text("${(loadingProgress * 100).toInt()}%", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        return
    }

    val question = questions[questionIndex]
    val correctAnswer = question.answers[question.correct]
    val answered = submitted
    val normalizedAnswer = normalizeTriviaAnswer(typedAnswer)
    val isCorrect = normalizedAnswer.isNotEmpty() &&
        (normalizedAnswer == normalizeTriviaAnswer(correctAnswer) ||
            question.acceptedAnswers.any { normalizeTriviaAnswer(it) == normalizedAnswer })
    val view = LocalView.current
    val feedbackContext = LocalContext.current
    val revealAlpha by animateFloatAsState(if (answered) 1f else 0f, animationSpec = tween(450), label = "local answer reveal")
    var nextQuestionCountdown by remember(questionIndex, submitted) { mutableIntStateOf(0) }

    LaunchedEffect(questionIndex, submitted) {
        if (submitted) {
            if (isCorrect) {
                if (SettingsStore.read(feedbackContext).haptics) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                Feedback.correct(feedbackContext)
            } else {
                if (SettingsStore.read(feedbackContext).haptics) view.performHapticFeedback(HapticFeedbackConstants.REJECT)
                Feedback.incorrect(feedbackContext)
            }
        }
    }
    LaunchedEffect(questionIndex, submitted) {
        if (submitted) {
            nextQuestionCountdown = 4
            repeat(4) {
                delay(1_000)
                nextQuestionCountdown = (3 - it).coerceAtLeast(0)
            }
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 22.dp).navigationBarsPadding().imePadding()) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink, modifier = Modifier.size(24.dp).clickable { onBack() })
            Spacer(Modifier.weight(1f)); MusicToggle(); if (combo > 1) Text("COMBO x$combo", color = Neon, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.padding(end = 8.dp)); Text("ROUND ${questionIndex + 1} / ${questions.size}", color = Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(Modifier.width(14.dp)); Icon(Icons.Default.EmojiEvents, contentDescription = "Current score", tint = Coral); Spacer(Modifier.width(5.dp)); Text("$score", fontWeight = FontWeight.Bold, color = Ink)
        }
        Spacer(Modifier.height(22.dp)); LinearProgressIndicator(progress = { (questionIndex + 1f) / questions.size }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = Neon, trackColor = DarkPurple)
        Spacer(Modifier.height(42.dp)); Text(question.category, color = Coral, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.8.sp, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp)); Text(question.text, fontWeight = FontWeight.ExtraBold, fontSize = 29.sp, lineHeight = 34.sp, color = Ink)
        Spacer(Modifier.height(28.dp))
        if (!answered) {
            OutlinedTextField(
                value = typedAnswer,
                onValueChange = { typedAnswer = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Type your answer") },
                placeholder = { Text("What do you think?") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Neon,
                    unfocusedBorderColor = Muted,
                    focusedLabelColor = Neon,
                    cursorColor = Neon,
                    focusedTextColor = Ink,
                    unfocusedTextColor = Ink
                )
            )
            Spacer(Modifier.height(14.dp))
            NrgButton(text = "SUBMIT ANSWER", onClick = { submitted = true }, enabled = typedAnswer.isNotBlank(), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            NrgButton(text = "SKIP QUESTION", onClick = {
                combo = 0
                if (questionIndex < questions.lastIndex) {
                    questionIndex++
                    typedAnswer = ""
                    submitted = false
                } else onFinish(score, correctCount, questions.size, if (daily) 250 else 0)
            }, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.weight(1f))
        if (answered) {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (isCorrect) Color(0xFF163D18) else Purple), modifier = Modifier.fillMaxWidth().alpha(revealAlpha)) {
                Column(Modifier.padding(16.dp)) {
                    Text(if (isCorrect) "CORRECT ANSWER" else "ANSWER REVEAL", color = if (isCorrect) Neon else Coral, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Text(correctAnswer, color = Ink, fontWeight = FontWeight.Black, fontSize = 20.sp, modifier = Modifier.padding(top = 6.dp))
                    Text(if (isCorrect) "You got it! +${100 + combo * 25} points" else if (typedAnswer.isBlank()) "Time’s up — keep the energy going." else "Not quite this time.", color = if (isCorrect) Neon else Muted, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
                }
            }
            Spacer(Modifier.height(8.dp)); Text("From ${question.source} · ${question.category}", color = Muted, fontSize = 11.sp)
            if (nextQuestionCountdown > 0) Text("NEXT QUESTION IN $nextQuestionCountdown", color = Neon, fontWeight = FontWeight.Black, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(12.dp))
            NrgButton(text = if (nextQuestionCountdown > 0) "NEXT QUESTION IN $nextQuestionCountdown" else if (questionIndex < questions.lastIndex) "NEXT QUESTION" else "SEE RESULTS", enabled = nextQuestionCountdown == 0, onClick = {
                if (isCorrect) { score += 100 + combo * 25; correctCount++; combo++ } else combo = 0
                if (questionIndex < questions.lastIndex) {
                    questionIndex++
                    typedAnswer = ""
                    submitted = false
                } else onFinish(score, correctCount, questions.size, if (daily) 250 else 0)
            }, modifier = Modifier.fillMaxWidth())
        } else {
            LinearProgressIndicator(progress = { timeLeft / 30f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = if (timeLeft <= 5) Coral else Neon, trackColor = DarkPurple)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Timer, contentDescription = "Time remaining", tint = if (timeLeft <= 5) Coral else Neon, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("$timeLeft seconds", color = if (timeLeft <= 5) Coral else Muted, fontWeight = if (timeLeft <= 5) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp); Spacer(Modifier.weight(1f)); Text("LOCAL ROUND", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(24.dp))
    }
}
