package id.andreasmlbngaol.kra.agent.data

import ai.koog.agents.chatMemory.feature.InMemoryChatHistoryProvider
import ai.koog.prompt.message.Message
import id.andreasmlbngaol.kra.agent.domain.model.ChatLogEntry
import id.andreasmlbngaol.kra.agent.domain.model.TurnMetrics
import id.andreasmlbngaol.kra.agent.domain.repository.ChatHistoryRepository
import id.andreasmlbngaol.kra.agent.domain.repository.ChatHistoryTurn
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class DbPreloadingChatHistoryProviderTest {

    private class FakeRepo(private val turns: List<ChatHistoryTurn>) : ChatHistoryRepository {
        override val isEnabled = true
        override fun record(nim: String, sessionId: String, request: String, response: String, status: String, streamed: Boolean, durationMs: Long, steps: List<String>, metrics: TurnMetrics, model: String?): String = ""
        override fun queryRecent(limit: Int): List<ChatLogEntry> = emptyList()
        override fun listBySession(nim: String, sessionId: String, limit: Int): List<ChatHistoryTurn> = turns.takeLast(limit)
    }

    @Test
    fun `preload loads final turns as user and assistant pairs`() = runBlocking {
        val delegate = InMemoryChatHistoryProvider()
        val provider = DbPreloadingChatHistoryProvider(
            FakeRepo(
                listOf(
                    ChatHistoryTurn("halo", "halo juga", Instant.parse("2026-01-01T00:00:00Z"), "final"),
                    ChatHistoryTurn("gagal", "error", Instant.parse("2026-01-01T00:01:00Z"), "error")
                )
            ),
            delegate
        )
        provider.preload("230001", "s1")
        val loaded = delegate.load("s1")
        assertEquals(2, loaded.size)
        assertTrue(loaded[0] is Message.User)
        assertEquals("halo", loaded[0].textContent())
        assertTrue(loaded[1] is Message.Assistant)
        assertEquals("halo juga", loaded[1].textContent())
    }

    @Test
    fun `preload is a no-op when memory already has the session`() = runBlocking {
        val delegate = InMemoryChatHistoryProvider()
        val provider = DbPreloadingChatHistoryProvider(
            FakeRepo(listOf(ChatHistoryTurn("halo", "jawaban", Instant.EPOCH, "final"))),
            delegate
        )
        provider.store("s1", listOf(Message.User("baru", ai.koog.prompt.message.RequestMetaInfo(kotlin.time.Instant.fromEpochMilliseconds(0)))))
        provider.preload("230001", "s1")
        assertEquals("baru", delegate.load("s1").single().textContent())
    }
}
