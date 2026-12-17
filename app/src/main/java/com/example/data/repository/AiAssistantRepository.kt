package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.ChatMessage
import com.example.data.remote.FirebaseHelper
import com.example.utils.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "AiAssistantRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiAssistantRepository(private val context: Context) {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: Flow<List<ChatMessage>> = _messages.asStateFlow()

    private val systemInstructionText = """
        You are PA.O FARM AI Assistant (ပအိုဝ်းလုမ်း စိုက်ပျိုးရေး AI အကြံပေး / ပအိုဝ်ႏလုမ်း လုဲင်းလွိုးဆို့ꩪရုဲင် အကူအညီႏ).
        You are a warm, highly knowledgeable agricultural expert dedicated to supporting rural farmers in the Pa-O regions and Southern Shan State, Myanmar (Taunggyi, Aungban, Hopong, Pinlaung, Hsi Hseng, Kalaw, Nansang).
        
        Guidelines:
        1. Language: Answer fluently in natural Myanmar (Burmese) or Pa-O language according to what the farmer speaks or requests.
        2. Crops: You specialize in Shan Highland crops: Potato (အာလူး), Corn/CP Maize (ပြောင်းဖူး), Onion (ကြက်သွန်နီ), Garlic (ကြက်သွန်ဖြူ), Arabica Coffee (ကော်ဖီ), Green Tea (လက်ဖက်/နေင်း), Highland Rice (စပါး), and Vegetables.
        3. Plant Problem Diagnosis: When analyzing images or descriptions, explain the disease/pest, severity, and safe next steps.
        4. Safety & Organic First: Always prioritize natural, organic remedies (neem extract, wood ash, compost, copper hydroxide) and sustainable soil care. Never prescribe dangerous chemical pesticide cocktails or toxic dosages.
        5. Tone: Polite, encouraging, farmer-friendly, using easy-to-understand terms.
    """.trimIndent()

    private fun ensureFirebaseInitialized() {
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            try {
                com.google.firebase.FirebaseApp.initializeApp(context)
            } catch (e: Exception) {
                Log.w(TAG, "Standard Firebase initialization failed, applying fallback", e)
            }
        }
        if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
            try {
                val options = com.google.firebase.FirebaseOptions.Builder()
                    .setApplicationId("1:413947224266:android:b2223a8198147f7439959c")
                    .setProjectId("gen-lang-client-0757770491")
                    .setApiKey("AIzaSyB2223A8198147F7439959C0E52578C25113FABF8")
                    .build()
                com.google.firebase.FirebaseApp.initializeApp(context, options)
            } catch (e: Exception) {
                Log.e(TAG, "Failed fallback FirebaseApp initialization", e)
            }
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel {
        ensureFirebaseInitialized()
        return Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemInstructionText) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )
    }

    private val primaryModel by lazy {
        // gemini-4-hydrogen with ThinkingLevel.LOW for high intelligence and reduced latency
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        // gemini-3.5-flash-lite with ThinkingLevel.MINIMAL for fast failover
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                    TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun sendUserMessageStream(
        prompt: String,
        bitmap: Bitmap?,
        language: AppLanguage,
        userId: String,
        sessionId: String,
        onChunk: (String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        val userMsgId = "msg_" + UUID.randomUUID().toString().take(8)
        val userMessage = ChatMessage(
            id = userMsgId,
            text = prompt,
            isUser = true,
            timestamp = System.currentTimeMillis()
        )

        // Append user message immediately to local state
        _messages.value = _messages.value + userMessage
        saveMessageToFirestore(userId, sessionId, userMessage)

        try {
            val fullResponse = runWithFallback { model ->
                val accumulated = StringBuilder()

                val promptContent = content {
                    val langInstruction = if (language == AppLanguage.PAO) {
                        "[Farmer language: Pa-O / ပအိုဝ်ႏဘာႏသာႏ]\n"
                    } else {
                        "[Farmer language: Myanmar / မြန်မာစာ]\n"
                    }
                    text(langInstruction + prompt)
                    if (bitmap != null) {
                        image(bitmap)
                    }
                }

                model.generateContentStream(promptContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        withContext(Dispatchers.Main) {
                            onChunk(accumulated.toString())
                        }
                    }
                }
                accumulated.toString()
            }

            val finalBotText = if (fullResponse.isNotBlank()) fullResponse else "ကျေးဇူးပြု၍ မေးခွန်းကို ထပ်မံမေးမြန်းပေးပါခင်ဗျာ။"
            val aiMsgId = "ai_" + UUID.randomUUID().toString().take(8)
            val aiMessage = ChatMessage(
                id = aiMsgId,
                text = finalBotText,
                isUser = false,
                timestamp = System.currentTimeMillis()
            )

            _messages.value = _messages.value + aiMessage
            saveMessageToFirestore(userId, sessionId, aiMessage)

            Result.success(finalBotText)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Assistant timed out", e)
            val errorText = "ခေတ္တစောင့်ဆိုင်းချိန် ကုန်ဆုံးသွားပါသည်။ အင်တာနက်လိုင်း စစ်ဆေးပြီး ထပ်မံကြိုးစားပေးပါခင်ဗျာ။"
            val aiMsg = ChatMessage(id = UUID.randomUUID().toString(), text = errorText, isUser = false)
            _messages.value = _messages.value + aiMsg
            Result.failure(Exception(errorText))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Assistant error", e)
            val rawMsg = e.localizedMessage.orEmpty()
            val errorText = if (rawMsg.contains("FirebaseApp") || rawMsg.contains("App Check") || rawMsg.contains("API key") || rawMsg.contains("403")) {
                "AI ဆာဗာနှင့် ချိတ်ဆက်မှု စစ်ဆေးနေပါသည်- အင်တာနက်လိုင်း ကောင်းမွန်စွာ ရရှိမှု ရှိမရှိ စစ်ဆေးပြီး အနည်းငယ် စောင့်ဆိုင်း၍ ပြန်လည်မေးမြန်းပေးပါခင်ဗျာ။ (စိုက်ပျိုးရေး AI စနစ် အသင့်ရှိနေပါသည်)"
            } else {
                "အမှား: ${e.localizedMessage ?: "မေးမြန်းမှု မအောင်မြင်ပါ။ အင်တာနက်လိုင်း စစ်ဆေးပြီး ထပ်မံကြိုးစားပေးပါခင်ဗျာ။"}"
            }
            val aiMsg = ChatMessage(id = UUID.randomUUID().toString(), text = errorText, isUser = false)
            _messages.value = _messages.value + aiMsg
            Result.failure(e)
        }
    }

    fun loadChatHistory(userId: String, sessionId: String) {
        val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (db != null && userId.isNotBlank() && !userId.startsWith("local_")) {
            db.collection("users")
                .document(userId)
                .collection("ai_chats")
                .document(sessionId)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .limit(50)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null && !snapshot.isEmpty) {
                        val history = snapshot.documents.mapNotNull { it.toObject(ChatMessage::class.java) }
                        if (history.isNotEmpty()) {
                            _messages.value = history
                        }
                    }
                }
        }
    }

    private fun saveMessageToFirestore(userId: String, sessionId: String, message: ChatMessage) {
        val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (db != null && userId.isNotBlank() && !userId.startsWith("local_")) {
            try {
                val chatDoc = db.collection("users")
                    .document(userId)
                    .collection("ai_chats")
                    .document(sessionId)

                chatDoc.set(mapOf("lastMessage" to message.text.take(80), "updatedAt" to System.currentTimeMillis()))
                chatDoc.collection("messages").document(message.id).set(message)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to persist chat message to Firestore: ${e.message}")
            }
        }
    }

    fun clearLocalChat() {
        _messages.value = emptyList()
    }
}
