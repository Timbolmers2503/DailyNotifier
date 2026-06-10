
import java.awt.*;
import java.time.*;
import java.util.concurrent.*;

public class DailyNotifier {

    private static TrayIcon trayIcon;
    private static final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    public static void main(String[] args) {

        if (!SystemTray.isSupported()) {
            System.out.println("System tray is not supported.");
            return;
        }

        try {
            setupTrayIcon();

            trayIcon.displayMessage(
                    "Daily Notifier",
                    "Notifier started. Reminder scheduled for 23:00.",
                    TrayIcon.MessageType.INFO
            );

            scheduleNextNotification();

            System.out.println("Daily notifier started.");

            Thread.currentThread().join();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void setupTrayIcon() throws Exception {

        SystemTray tray = SystemTray.getSystemTray();

        Image image = Toolkit.getDefaultToolkit().getImage(
                DailyNotifier.class.getResource("/ears.png")
        );

        PopupMenu popup = new PopupMenu();

        MenuItem statusItem = new MenuItem("Show Status");
        MenuItem exitItem = new MenuItem("Exit");

        popup.add(statusItem);
        popup.addSeparator();
        popup.add(exitItem);

        trayIcon = new TrayIcon(image, "Daily Notifier", popup);
        trayIcon.setImageAutoSize(true);

        statusItem.addActionListener(e ->
                trayIcon.displayMessage(
                        "Daily Notifier",
                        "Notifier is running normally.",
                        TrayIcon.MessageType.INFO
                )
        );

        trayIcon.addActionListener(e ->
                trayIcon.displayMessage(
                        "Daily Notifier",
                        "Notifier is running normally.",
                        TrayIcon.MessageType.INFO
                )
        );

        exitItem.addActionListener(e -> {
            scheduler.shutdownNow();
            tray.remove(trayIcon);
            System.exit(0);
        });

        tray.add(trayIcon);
    }

    private static void scheduleNextNotification() {

        LocalDateTime now = LocalDateTime.now();

        LocalDateTime nextRun =
                now.toLocalDate().atTime(23, 3);

        if (!now.isBefore(nextRun)) {
            nextRun = nextRun.plusDays(1);
        }

        long delay =
                Duration.between(now, nextRun).toMillis();

        System.out.println("Next notification: " + nextRun);

        scheduler.schedule(() -> {
            sendNotification();
            scheduleNextNotification();
        }, delay, TimeUnit.MILLISECONDS);
    }

    private static void sendNotification() {

        String message =
                "Hey sukkel, waarom ben je nog wakker. Ga slapen kanker sukkel.";

        trayIcon.displayMessage(
                "Daily Reminder",
                message,
                TrayIcon.MessageType.INFO
        );

        System.out.println(
                "Notification sent at: " + LocalDateTime.now()
        );
        System.out.println("VERSION 1");
    }
}