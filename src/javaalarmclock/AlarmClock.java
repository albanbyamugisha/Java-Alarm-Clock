package javaalarmclock;

import javax.sound.sampled.*;
import java.io.IOException;
import java.time.LocalTime;
import java.util.Scanner;

/**
 *
 * @author alban
 */
public class AlarmClock implements Runnable {

    private final LocalTime alarmTime;
    private final Scanner scanner;

    public AlarmClock(LocalTime alarmTime, Scanner scanner) {
        this.alarmTime = alarmTime;
        this.scanner = scanner;
    }

    @Override
    public void run() {
        System.out.println("Alarm is running...");

        // Loop until alarm time
        while (LocalTime.now().isBefore(alarmTime)) {
            displayCurrentTime();
            sleep(1000);
        }

        System.out.println("\nALARM! Wake up!");
        playSound();
    }

    // Display current time in HH:mm:ss
    private void displayCurrentTime() {
        LocalTime now = LocalTime.now();
        System.out.printf("\rCurrent time: %02d:%02d:%02d", 
                          now.getHour(), now.getMinute(), now.getSecond());
    }

    // Sleep safely
    private void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            System.out.println("Clock interrupted.");
        }
    }

    // Play alarm sound continuously until user presses ENTER
    private void playSound() {
        String soundPath = "/sounds/alarm.wav";

        try (AudioInputStream stream = AudioSystem.getAudioInputStream(getClass().getResource(soundPath))) {

            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();

            System.out.println("Press ENTER to stop the alarm...");
            scanner.nextLine();

            clip.stop();
            clip.close();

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
}