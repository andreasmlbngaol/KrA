package id.andreasmlbngaol.kra.agent.presentation.dto

import id.andreasmlbngaol.kra.core.enums.ChatStreamEventType
import kotlinx.serialization.Serializable

/** Request body for a chat turn: the session id plus the user's message. */
@Serializable
data class ChatRequest(
    val sessionId: String,
    val message: String
)

/**
 * One event line in the chat reply NDJSON stream. The [type] discriminator is an enum so
 * the server cannot emit an unknown event kind; the exact wire strings come from
 * [ChatStreamEventType]'s @SerialName.
 */
/** One persisted turn of a chat session, returned by GET /api/agent/chat/history. */
@Serializable
data class ChatHistoryTurnDto(
    val request: String,
    val response: String,
    val ts: String,
    val status: String
)

@Serializable
data class ChatStreamEvent(
    val type: ChatStreamEventType,
    val label: String? = null,
    val content: String? = null
)
