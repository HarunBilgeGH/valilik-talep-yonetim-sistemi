package com.staj.talepyonetimi.repository.postgres;

import com.staj.talepyonetimi.model.Notification;
import com.staj.talepyonetimi.repository.NotificationRepository;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface PostgresNotificationRepository extends NotificationRepository, Repository<Notification, String> {
    List<Notification> findByReceiverIdAndReadFalse(String receiverId);

    default List<Notification> findUnreadByReceiverId(String receiverId) {
        return findByReceiverIdAndReadFalse(receiverId);
    }
}
