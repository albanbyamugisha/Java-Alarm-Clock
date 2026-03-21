package javaalarmclock;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 *
 * @author alban
 */

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        System.out.println("Java Alarm Clock By BYAMUGISHA ALBAN");

        LocalTime alarmTime = null;

        // Ask user for alarm time until valid
        while (alarmTime == null) {
            try {
                System.out.print("Enter alarm time (HH:MM:SS): ");
                String input = scanner.nextLine();
                alarmTime = LocalTime.parse(input, formatter);

                if (alarmTime.isBefore(LocalTime.now())) {
                    System.out.println("That time has already passed today. Enter a future time.");
                    alarmTime = null;
                } else {
                    System.out.println("Alarm set for: " + alarmTime);
                }

            } catch (DateTimeParseException e) {
                System.out.println("Invalid format. Example: 07:30:00");
            }
        }

        // Create and start the alarm thread
        AlarmClock alarmClock = new AlarmClock(alarmTime, scanner);
        Thread thread = new Thread(alarmClock);
        thread.start();
    }
}