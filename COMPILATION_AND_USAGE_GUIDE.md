# Java Alarm Clock - Compilation & Usage Guide

## Project Overview

This is an enhanced Java Alarm Clock application with both **Console** and **GUI** modes. The GUI is built using Swing and provides a user-friendly interface for setting and managing alarms.

### Architecture

```
JavaAlarmClock/
├── src/
│   ├── javaalarmclock/
│   │   ├── Main.java              [Console entry point - legacy]
│   │   ├── AlarmClock.java        [Core alarm logic (reusable)]
│   │   └── AlarmGUI.java          [GUI implementation]
│   └── sounds/
│       └── alarm.wav              [Alarm sound file]
├── build/                         [Compiled classes]
├── build.xml                      [Ant build script]
└── manifest.mf                    [Jar manifest]
```

---

## Prerequisites

- **Java Development Kit (JDK)**: Version 11 or higher
- **Audio File**: `src/sounds/alarm.wav` (must be present)
- **Build Tool**: Ant or command-line javac

---

## Compilation Methods

### Method 1: Using Ant (Recommended)

Ant is already configured for this project.

```bash
cd d:\Projects\JavaAlarmClock
ant clean
ant build
```

This will compile all source files into `build/classes/`.

### Method 2: Manual Compilation with javac

```bash
cd d:\Projects\JavaAlarmClock
javac -d build/classes src/javaalarmclock/*.java
```

---

## Running the Application

### Option A: GUI Version (Recommended for Users)

**Launch the GUI application:**

#### Using Ant:
```bash
ant run
```

#### Using java command:
```bash
cd d:\Projects\JavaAlarmClock
java -cp build/classes javaalarmclock.AlarmGUI
```

#### From JAR:
```bash
ant jar
java -jar build/javaalarmclock.jar
```

---

### Option B: Console Version (Legacy)

**Launch the console application:**

```bash
java -cp build/classes javaalarmclock.Main
```

**Console Usage:**
1. Enter alarm time in `HH:MM:SS` format (e.g., `14:30:45`)
2. The console displays the current time every second
3. When alarm triggers, press **ENTER** to stop it

---

## GUI Features

### Main Components

1. **Current Time Display**
   - Real-time clock that updates every 500ms
   - Shows current time in HH:MM:SS format

2. **Alarm Time Input**
   - Text field accepting HH:MM:SS format
   - Validates time format automatically
   - Rejects past times

3. **Status Panel**
   - Displays alarm set time
   - Shows alarm status (Inactive/ALARM RINGING!)
   - Visual feedback with color changes:
     - **Gray**: Inactive
     - **Red**: Alarm is ringing

4. **Control Buttons**
   - **Set Alarm**: Creates and starts a new alarm thread
   - **Stop Alarm**: Stops the currently playing alarm

5. **Message Log**
   - Timestamped messages for all actions
   - Shows validation errors and status updates
   - Auto-scrolls to latest message

### GUI Usage Steps

1. **Launch the GUI**
   ```bash
   java -cp build/classes javaalarmclock.AlarmGUI
   ```

2. **Set an Alarm**
   - Enter time in format `HH:MM:SS` (e.g., `07:30:00`)
   - Click "Set Alarm" button OR press Enter
   - Confirmation message appears in the log

3. **Wait for Alarm**
   - Current time updates automatically
   - When alarm time is reached, status turns red and reads "ALARM RINGING!"
   - Alarm sound plays continuously

4. **Stop the Alarm**
   - Click the "Stop Alarm" button
   - Sound stops immediately
   - System is ready for the next alarm

5. **Error Handling**
   - Format errors: "Invalid format. Please use HH:MM:SS format"
   - Past times: "That time has already passed today"
   - Invalid input: Appropriate error dialogs

---

## Code Structure & Integration

### How GUI Connects to AlarmClock Logic

```java
// AlarmClock.java has callback interface for GUI integration
public interface AlarmCallback {
    void onTimeUpdate(LocalTime currentTime);
    void onAlarmTriggered();
    void onAlarmStopped();
}

// AlarmGUI implements the callback interface
public class AlarmGUI extends JFrame implements AlarmClock.AlarmCallback {
    @Override
    public void onAlarmTriggered() {
        // Update GUI when alarm triggers
    }
    
    @Override
    public void onAlarmStopped() {
        // Reset GUI when alarm stops
    }
}

// When setting alarm from GUI
AlarmClock alarmClock = new AlarmClock(alarmTime, this);  // 'this' = GUI callback
Thread alarmThread = new Thread(alarmClock);
alarmThread.start();
```

### Key Design Patterns

1. **Observer Pattern**: GUI implements `AlarmCallback` interface to receive alarm events
2. **Multithreading**: 
   - Time update thread: Updates clock display every 500ms
   - Alarm thread: Waits for alarm time, triggers sound
3. **Thread Safety**: `SwingUtilities.invokeLater()` ensures GUI updates from background threads
4. **Reusability**: `AlarmClock.java` works with both console and GUI without modification

---

## Threading Model

### GUI Application Threads

| Thread | Purpose | Type |
|--------|---------|------|
| Event Dispatch Thread (EDT) | GUI rendering & user interaction | Swing managed |
| Time Update Thread | Updates clock display every 500ms | Daemon |
| Alarm Clock Thread | Monitors time and plays alarm | User |

### Thread Safety Practices

- All GUI updates from background threads use `SwingUtilities.invokeLater()`
- `volatile` flags prevent race conditions
- Graceful shutdown on window close

---

## Troubleshooting

### Issue: Sound file not found

**Symptom**: "Sound file not found! Make sure it's in src/sounds/alarm.wav"

**Solution**:
1. Verify file exists at: `src/sounds/alarm.wav`
2. Ensure it's a valid WAV file
3. Rebuild the project:
   ```bash
   ant clean && ant build
   ```

### Issue: Port already in use (console mode)

**Symptom**: Multiple copies running simultaneously

**Solution**: Only one console version can use Scanner input at a time. Close other instances.

### Issue: GUI not updating

**Symptom**: Current time doesn't change

**Solution**: This is normal for the first display. Updates occur every 500ms (0.5 seconds).

### Issue: Alarm sound plays twice

**Symptom**: Two audio threads playing simultaneously

**Solution**: Click "Stop Alarm" to stop all playing sounds.

---

## Building a JAR File

### Create executable JAR

```bash
ant jar
```

This creates `build/javaalarmclock.jar` with:
- All compiled classes
- Manifest entry point: `javaalarmclock.AlarmGUI`
- Sound files bundled (if configured in build.xml)

### Run the JAR

```bash
java -jar build/javaalarmclock.jar
```

---

## Development Notes

### Extending the Application

To add new features:

1. **Add Snooze Functionality**:
   - Add snooze duration field to GUI
   - Modify `AlarmClock.run()` to support snooze logic

2. **Add Custom Sounds**:
   - Place additional WAV files in `src/sounds/`
   - Add dropdown to GUI for sound selection
   - Pass sound path to `AlarmClock`

3. **Add Persistent Storage**:
   - Save alarms to JSON/XML
   - Load on startup
   - Use Java's serialization

4. **Enhance GUI**:
   - Add alarm list panel
   - 12-hour format option
   - Theme customization (dark mode)

### Code Quality

- **OOP Principles**: Classes have single responsibilities
- **Thread Safety**: Proper synchronization and EDT usage
- **Resource Management**: Clips and streams properly closed
- **Documentation**: Comprehensive JavaDoc comments

---

## Performance Considerations

- **Time Update Frequency**: 500ms is optimal (visible without CPU overhead)
- **Alarm Check Frequency**: Continuous polling every 500ms (acceptable for single alarm)
- **Memory**: Minimal footprint (<50MB)
- **Audio**: Uses system audio subsystem (no external libraries)

---

## FAQ

**Q: Can I set multiple alarms?**  
A: Currently, only one alarm at a time. To set another, stop the current alarm first.

**Q: Does the application work in 12-hour format?**  
A: Currently uses 24-hour format. Modify `LocalTime` formatting to support 12-hour.

**Q: Can I run the console and GUI versions simultaneously?**  
A: Yes, they're independent processes. Run each in a separate terminal.

**Q: Is the audio synchronized with system time?**  
A: Yes, it uses `LocalTime.now()` which is synchronized with the system clock.

**Q: Can I use sounds other than WAV?**  
A: Java Sound API primarily supports WAV, AIFF, and AU formats. MP3 requires additional libraries.

---

## Version History

- **v1.0**: Console-based alarm clock
- **v2.0**: Added GUI with Swing, callback architecture
- **v2.1**: Enhanced error handling and status messages

---

## Support

For issues or questions:
1. Check the Troubleshooting section
2. Verify `alarm.wav` file exists and is valid
3. Ensure Java version is 11+
4. Check console output for detailed error messages

---

**Last Updated**: April 16, 2026  
**Author**: Alban (Enhanced with GUI)
