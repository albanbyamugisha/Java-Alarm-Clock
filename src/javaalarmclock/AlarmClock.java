package javaalarmclock;

import javax.sound.sampled.*;
import java.io.IOException;
import java.time.LocalTime;
import java.util.Scanner;

/**
 * AlarmClock class handles the alarm logic and sound playback.
 * Can be used with console input (Scanner) or GUI callbacks.
 * 
 * @author alban
 */
public class AlarmClock implements Runnable {

    private final LocalTime alarmTime;
    private final Scanner scanner;
    private volatile boolean isRunning = true;
    private volatile boolean alarmTriggered = false;
    private Clip currentClip;
    private AlarmCallback callback;

    /**
     * Interface for GUI callbacks during alarm events
     */
    public interface AlarmCallback {
        void onTimeUpdate(LocalTime currentTime);
        void onAlarmTriggered();
        void onAlarmStopped();
    }

    public AlarmClock(LocalTime alarmTime, Scanner scanner) {
        this.alarmTime = alarmTime;
        this.scanner = scanner;
        this.callback = null;
    }

    /**
     * Constructor with GUI callback support
     */
    public AlarmClock(LocalTime alarmTime, AlarmCallback callback) {
        this.alarmTime = alarmTime;
        this.scanner = null;
        this.callback = callback;
    }

    @Override
    public void run() {
        System.out.println("Alarm is running...");

        // Loop until alarm time or stopped
        while (isRunning && LocalTime.now().isBefore(alarmTime)) {
            displayCurrentTime();
            sleep(500);
        }

        if (isRunning) {
            alarmTriggered = true;
            System.out.println("\nALARM! Wake up!");
            if (callback != null) {
                callback.onAlarmTriggered();
            }
            playSound();
        }
    }

    // Display current time in HH:mm:ss
    private void displayCurrentTime() {
        LocalTime now = LocalTime.now();
        if (callback != null) {
            callback.onTimeUpdate(now);
        } else {
            System.out.printf("\rCurrent time: %02d:%02d:%02d", 
                              now.getHour(), now.getMinute(), now.getSecond());
        }
    }

    // Sleep safely
    private void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            System.out.println("Clock interrupted.");
        }
    }

    // Play alarm sound continuously until user presses ENTER or stopAlarm() is called
    private void playSound() {
        String soundPath = "/sounds/alarm.wav";

        try (AudioInputStream stream = AudioSystem.getAudioInputStream(getClass().getResource(soundPath))) {

            currentClip = AudioSystem.getClip();
            currentClip.open(stream);
            currentClip.loop(Clip.LOOP_CONTINUOUSLY);
            currentClip.start();

            // For console mode, wait for user input
            if (scanner != null) {
                System.out.println("Press ENTER to stop the alarm...");
                scanner.nextLine();
                stopAlarm();
            }
            // For GUI mode, the stopAlarm() will be called from the GUI button

        } catch (NullPointerException e) {
            System.out.println("Sound file not found! Make sure it's in src/sounds/alarm.wav");
        } catch (UnsupportedAudioFileException e) {
            System.out.println("Unsupported audio format.");
        } catch (LineUnavailableException e) {
            System.out.println("Audio device unavailable.");
        } catch (IOException e) {
            System.out.println("Error loading audio file.");
        }
    }

    /**
     * Stop the alarm (allows external stopping from GUI)
     */
    public void stopAlarm() {
        if (currentClip != null && currentClip.isRunning()) {
            currentClip.stop();
            currentClip.close();
            currentClip = null;
        }
        isRunning = false;
        if (callback != null) {
            callback.onAlarmStopped();
        }
    }

    /**
     * Stop the alarm clock thread
     */
    public void stop() {
        isRunning = false;
        stopAlarm();
    }

    /**
     * Get alarm time
     */
    public LocalTime getAlarmTime() {
        return alarmTime;
    }

    /**
     * Check if alarm has been triggered
     */
    public boolean isAlarmTriggered() {
        return alarmTriggered;
    }

    /**
     * Check if alarm clock is still running
     */
    public boolean isAlarmRunning() {
        return isRunning;
    }
}