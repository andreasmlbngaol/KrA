package id.andreasmlbngaol.kra.agent.data.repository.jpa

import id.andreasmlbngaol.kra.agent.data.entity.ChatHistoryEntity
import id.andreasmlbngaol.kra.agent.data.entity.ChatHistoryId
import org.springframework.data.domain.Limit
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface ChatHistoryJpaRepository : JpaRepository<ChatHistoryEntity, ChatHistoryId> {
    fun findAllByOrderByTsDesc(limit: Limit): List<ChatHistoryEntity>

    fun findByNimAndSessionIdOrderByTsAsc(nim: String, sessionId: String): List<ChatHistoryEntity>

    /** The PK is composite (day, id); metrics look a turn up by id alone. */
    @Query("select c from ChatHistoryEntity c where c.id = :id")
    fun findByIdValue(@Param("id") id: UUID): ChatHistoryEntity?
}
