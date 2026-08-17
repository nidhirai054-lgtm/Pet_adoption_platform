package com.petadoption.notification.repository;

import com.petadoption.notification.model.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    List<NotificationLog> findByRecipientOrderBySentAtDesc(String recipient);
    List<NotificationLog> findByTypeOrderBySentAtDesc(String type);
}
