Here is a clean, modern console-based Java alarm clock using the java.time API and ScheduledExecutorService. It takes a target time from the user, calculates the exact delay, plays a system beep, and prints a message when the time arrives.
java
import java.awt.Toolkit;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AlarmClock {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        System.out.print("Enter alarm time (24-hour format HH:mm:ss, e.g., 14:30:00): ");
        String input = scanner.nextLine().trim();

        try {
            LocalTime alarmTime = LocalTime.parse(input, formatter);
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime nextAlarm = now.with(alarmTime);

            // If the entered time has already passed today, schedule for tomorrow
            if (nextAlarm.isBefore(now) || nextAlarm.isEqual(now)) {
                nextAlarm = nextAlarm.plusDays(1);
            }

            long delayInSeconds = Duration.between(now, nextAlarm).getSeconds();
            System.out.println("Alarm set for: " + nextAlarm.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

            Runnable alarmTask = () -> {
                System.out.println("\n⏰ WAKE UP! Your alarm is ringing!");
                // Triggers the default system beep 3 times
                for (int i = 0; i < 3; i++) {
                    Toolkit.getDefaultToolkit().beep();
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                scheduler.shutdown();
            };

            scheduler.schedule(alarmTask, delayInSeconds, TimeUnit.SECONDS);

        } catch (DateTimeParseException e) {
            System.out.println("Invalid format. Please restart and use HH:mm:ss (e.g., 07:15:00).");
        } finally {
            scanner.close();
        }
    }
}
Use code with caution.

How It Works

• Modern Time Handling. Uses LocalTime and LocalDateTime instead of older Date/Calendar classes to avoid timezone bugs and automatically roll the alarm to the next day if the entered time has already passed.
• Non-Blocking Delay. Uses ScheduledExecutorService to wait efficiently without freezing your CPU (unlike a while(true) loop).
• Audio Alert. Uses Toolkit.getDefaultToolkit().beep() so it works out of the box without needing an external .wav file.
If you'd like to expand this project, let me know if you want:
A Swing/JavaFX GUI with buttons and a live ticking displaySupport for playing a custom .wav audio fileSnooze or multiple alarms functionality
