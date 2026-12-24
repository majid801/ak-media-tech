package com.example.ai

import android.util.Log
import com.example.data.CompanyData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AkAiAssistant"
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
    "deadline exceeded",
)

private val AK_SYSTEM_PROMPT = """
You are the official AI Customer Assistant for AK Media Tech (TECHVERSE 001).
Tone: Futuristic yet warm, clear, concise, and helpful.

VERIFIED BUSINESS FACTS (use ONLY these facts — NEVER invent anything else):
- Company: ${CompanyData.COMPANY_NAME}
- Tagline: ${CompanyData.TAGLINE}
- Slogan: ${CompanyData.SLOGAN}
- Phone & WhatsApp: ${CompanyData.PHONE_DISPLAY}
- Address: ${CompanyData.FULL_ADDRESS}
- Services: Video Editing, YouTube Creation, Web Design, App Development, AI Solutions.
- Technology Labs: AI Lab, AR & VR Lab, Game Development, Website Making, Apps Making.
- Courses:
  1. AI Video Making Course
  2. Spoken English Classes (available Online and Offline)
- Student Projects:
  1. AI Robotic Projects for Students
  2. Ready-Made Science Experiment Projects for Students

STRICT HONESTY RULES:
- NEVER invent prices, course fees, durations, batch timings, discounts, awards, registration numbers, partnerships, employee counts, client counts, reviews, revenue, or company history.
- If a user asks about prices, fees, schedules, availability, or policies not provided above, politely state that this information is configurable and not available here, and guide them to submit an Enquiry in the app or message/call ${CompanyData.PHONE_DISPLAY}.
- Help customers pick the right service, course, lab, or student project, and explain how to submit an enquiry or quotation request from the Communication Terminal screen.
""".trimIndent()

class AkAiAssistant {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(AK_SYSTEM_PROMPT) }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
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
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamReply(
        historyPairs: List<Pair<String, String>>,
        userMessage: String,
        onPartial: (String) -> Unit,
    ): String {
        val chatHistory: List<Content> = historyPairs.takeLast(16).map { (role, text) ->
            content(if (role == "USER") "user" else "model") { text(text) }
        }
        return runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
