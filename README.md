# Java Alarm Clock

An alarm clock in Java with a console version and a Swing window version. You enter a time, it shows the current time, and it plays a sound at the alarm time until you stop it. I wrote it to practise object-oriented design, threads and the Java Sound API.

## What it does

- Takes the alarm time in `HH:MM:SS` format and rejects bad input or a time that has already passed today.
- Shows the current time while it waits. The window version updates every 500 ms.
- Plays `alarm.wav` in a loop at the alarm time until you press ENTER (console) or click Stop Alarm (window).
- The window has separate hour, minute and second fields, an alarm status line and a message log with timestamps.

## Tech stack

<table>
  <tr>
    <td align="center"><img src="docs/icons/java.svg" width="36" height="36" alt=""><br>Java</td>
    <td align="center"><img src="docs/icons/apachenetbeanside.svg" width="36" height="36" alt=""><br>NetBeans</td>
  </tr>
</table>

- Java, with Swing for the window
- Java Sound API for the alarm sound
- Threads for the clock and the alarm
- NetBeans and Ant (the project is set to Java 25)

## How to run it

You need a JDK and a machine with audio. From the project folder:

```bash
mkdir -p out/sounds
javac -d out src/javaalarmclock/*.java
cp src/sounds/alarm.wav out/sounds/

java -cp out javaalarmclock.Main       # console version
java -cp out javaalarmclock.AlarmGUI   # window version
```

This puts the compiled files in an `out` folder, so the committed `build/` folder is not touched. Or open the folder in NetBeans and run it. `Main` is the main class.

I compiled it with JDK 25 and ran the console version with a bad time and then a valid one. It showed the clock and reached the alarm. The sound then failed because the machine I used has no audio device. I did not open the window version because that machine has no screen.

## How it works

```text
src/javaalarmclock/Main.java        console version
src/javaalarmclock/AlarmGUI.java    Swing window, implements AlarmClock.AlarmCallback
src/javaalarmclock/AlarmClock.java  alarm logic and sound, runs in its own thread
src/sounds/alarm.wav                alarm sound
```

`AlarmClock` does not depend on the user interface. The window passes it a callback with three methods (time update, alarm triggered, alarm stopped), and the console version passes it a `Scanner`.

More detail is in [GUI_SETUP_GUIDE.md](GUI_SETUP_GUIDE.md), [COMPILATION_AND_USAGE_GUIDE.md](COMPILATION_AND_USAGE_GUIDE.md) and [ARCHITECTURE_REFERENCE.md](ARCHITECTURE_REFERENCE.md).

## Known limits

- It sets one alarm at a time, for today only.
- There are no automated tests.
- The alarm sound is looked up as `/sounds/alarm.wav` on the classpath, so `alarm.wav` has to be copied next to the compiled classes.

## Author

Byamugisha Alban
