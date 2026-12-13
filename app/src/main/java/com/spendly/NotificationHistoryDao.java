package com.spendly;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface NotificationHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(NotificationHistory notificationHistory);

    @Query("DELETE FROM notification_history WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM notification_history ORDER BY timestamp DESC")
    List<NotificationHistory> getAllNotifications();

    @Query("SELECT * FROM notification_history WHERE isRead = 0 ORDER BY timestamp DESC")
    List<NotificationHistory> getUnreadNotifications();

    @Query("SELECT * FROM notification_history WHERE id = :id")
    NotificationHistory getNotificationById(int id);

    @Query("UPDATE notification_history SET isRead = :isRead WHERE id = :id")
    void markNotificationAsRead(int id, boolean isRead);

    @Query("DELETE FROM notification_history")
    void clearAllNotifications();
}
