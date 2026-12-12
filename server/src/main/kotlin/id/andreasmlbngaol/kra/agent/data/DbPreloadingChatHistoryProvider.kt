package id.andreasmlbngaol.kra.agent.data

import ai.koog.agents.chatMemory.feature.ChatHistoryProvider
import ai.koog.agents.chatMemory.feature.InMemoryChatHistoryProvider
import ai.koog.prompt.message.Message
import ai.koog.prompt.message.RequestMetaInfo
import ai.koog.prompt.message.ResponseMetaInfo
import id.andreasmlbngaol.kra.agent.domain.repository.ChatHistoryRepository
import kotlin.time.Instant as KoogInstant

/**
 * Delegates to an in-memory Koog provider, but can preload a session's persisted turns
 * (from [ChatHistoryRepository]) into memory on first use after a restart, so the agent
 * recovers its conversation context. Preload is a no-op when memory already has the session.
 */
class DbPreloadingChatHistoryProvider(
    private val repository: ChatHistoryRepository,
    private val delegate: InMemoryChatHistoryProvider = InMemoryChatHistoryProvider()
) : ChatHistoryProvider {

    override suspend fun store(conversationId: String, messages: List<Message>) =
        delegate.store(conversationId, messages)

    override suspend fun load(conversationId: String): List<Message> = delegate.load(conversationId)

    /** Loads up to the 50 most recent final turns of ([nim], [sessionId]) if memory is empty. */
    suspend fun preload(nim: String, sessionId: String) {
        if (delegate.load(sessionId).isNotEmpty()) return
        val turns = repository.listBySession(nim, sessionId, 50).filter { it.status == "final" }
        if (turns.isEmpty()) return
        val messages = turns.flatMap { turn ->
            val at = KoogInstant.fromEpochMilliseconds(turn.ts.toEpochMilli())
            listOf(
                Message.User(turn.request, RequestMetaInfo(at)),
                Message.Assistant(turn.response, ResponseMetaInfo(at))
            )
        }
        delegate.store(sessionId, messages)
    }
}
