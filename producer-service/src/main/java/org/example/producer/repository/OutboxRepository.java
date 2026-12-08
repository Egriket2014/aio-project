package org.example.producer.repository;

import org.example.producer.entity.OutboxMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxMessage, Long> {

    @Query("select message from OutboxMessage message where message.published = false order by message.id asc")
    List<OutboxMessage> findPending(Pageable pageable);

    @Modifying
    @Transactional
    @Query("""
            update OutboxMessage message
            set message.published = true, message.publishedAt = :publishedAt
            where message.id in :ids and message.published = false
            """)
    int markPublished(@Param("ids") Collection<Long> ids, @Param("publishedAt") OffsetDateTime publishedAt);
}
