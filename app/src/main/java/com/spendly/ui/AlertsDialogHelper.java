package com.spendly.ui;

import android.app.AlertDialog;
import android.content.Context;
import com.spendly.NotificationHistory;
import com.spendly.Repository;
import java.util.List;

/**
 * Helper to display Spendly alerts and notification history in a clean dialog.
 */
public final class AlertsDialogHelper {

    private AlertsDialogHelper() {}

    public static void showAlertsDialog(Context context, Repository repository, @Nullable Runnable onDismiss) {
        repository.checkAndGenerateAlerts();
        List<NotificationHistory> notifications = repository.getAllNotifications();

        if (notifications.isEmpty()) {
            new AlertDialog.Builder(context)
                    .setTitle("Alerts & Notifications")
                    .setMessage("You're all caught up! No budget warnings, overspending alerts, or due bills right now.")
                    .setPositiveButton("OK", (d, w) -> {
                        if (onDismiss != null) onDismiss.run();
                    })
                    .show();
            return;
        }

        String[] items = new String[notifications.size()];
        for (int i = 0; i < notifications.size(); i++) {
            NotificationHistory n = notifications.get(i);
            String prefix = n.isRead() ? "" : "[NEW] ";
            items[i] = prefix + n.getTitle() + "\n" + n.getMessage() + "\n" + n.getTimestampFormatted();
        }

        new AlertDialog.Builder(context)
                .setTitle("Alerts & Notifications (" + notifications.size() + ")")
                .setItems(items, (dialog, which) -> {
                    NotificationHistory clicked = notifications.get(which);
                    repository.markNotificationRead(clicked.getId());
                    if (onDismiss != null) onDismiss.run();
                })
                .setNeutralButton("Mark All Read", (d, w) -> {
                    for (NotificationHistory n : notifications) {
                        if (!n.isRead()) {
                            repository.markNotificationRead(n.getId());
                        }
                    }
                    if (onDismiss != null) onDismiss.run();
                })
                .setNegativeButton("Clear All", (d, w) -> {
                    repository.clearAllNotifications();
                    if (onDismiss != null) onDismiss.run();
                })
                .setPositiveButton("Close", (d, w) -> {
                    if (onDismiss != null) onDismiss.run();
                })
                .show();
    }

    public @interface Nullable {}
}
