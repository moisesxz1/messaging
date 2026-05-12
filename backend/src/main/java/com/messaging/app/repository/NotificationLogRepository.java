package com.messaging.app.repository;

import com.messaging.app.entity.NotificationLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

    @Query("""
            SELECT l FROM NotificationLog l
            JOIN FETCH l.category
            JOIN FETCH l.channelType
            JOIN FETCH l.user
            ORDER BY l.createdAt DESC
            """)
    List<NotificationLog> findAllOrderedNewestFirst();
}
