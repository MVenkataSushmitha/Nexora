package com.nexora.repository;

import com.nexora.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {
    Page<Notification> findByArchivedFalse(Pageable pageable);

}