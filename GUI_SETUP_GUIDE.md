Java Alarm Clock - GUI Edition
================================

**Project Overview**
---
This is an enhanced version of the Java Alarm Clock that now includes both a console-based interface and a modern GUI using Swing. The GUI provides a user-friendly way to set alarms with real-time clock display, status updates, and visual feedback.

**Architecture**
---

### Class Overview

1. **AlarmClock.java** (Refactored Core Engine)
   - Implements `Runnable` for multithreaded alarm operations
   - Independent of UI (console or GUI)
   - Uses callback interface `AlarmCallback` for GUI integration
   - Handles:
     - Real-time countdown until alarm triggers
     - Sound playback using Java Sound API
     - Alarm start/stop control
     - Recursive alarm sound until manually stopped

2. **AlarmGUI.java** (New Swing-based GUI with Enhanced Input)
   - Extends `JFrame` and implements `AlarmClock.AlarmCallback`
   - Features:
     - **THREE separate input fields** for Hour, Minute, and Second
     - Digit-only input validation (no non-numeric characters)
     - Auto-focus advancement (after 2 digits, moves to next field)
     - Input length limiting (max 2 chars per field)
     - Range validation (Hour: 0-23, Minute/Second: 0-59)
     - Real-time clock display (updates every 500ms)
     - Alarm status indicator (inactive/active with color change)
     - Set Alarm and Stop Alarm buttons
     - Status message log with timestamps
     - Thread-safe UI updates using `SwingUtilities.invokeLater()`
     - Responsive design with proper component layout
     - Error dialogs for invalid input

3. **Main.java** (Console Entry Point)
   - Original console-based interface remains unchanged
   - Fully compatible with refactored `AlarmClock` class
   - Backward compatible for console users

**How the GUI Connects to Core Logic**
---

```
AlarmGUI (Swing UI Layer)
    ↓
AlarmClock.AlarmCallback Interface
    ↓
AlarmClock (Core Engine)
    ↓
Java Sound API + Threading
```

### Interaction Flow:

1. **User sets alarm in GUI** → `setAlarmAction()`
2. **Validation check** (format & future time)
3. **New AlarmClock created** with GUI callback reference
4. **AlarmClock runs in separate thread** (non-blocking UI)
5. **Clock updates trigger callback** → `onTimeUpdate()` (not used, GUI updates independently)
6. **Alarm triggers** → `onAlarmTriggered()` callback updates GUI & plays sound
7. **User clicks Stop** → GUI calls `alarmClock.stopAlarm()`
8. **AlarmClock stops sound & triggers** → `onAlarmStopped()` callback resets UI

**Key Design Decisions**
---

1. **Callback Pattern**: Decouples AlarmClock from UI implementation
   - Allows same engine to work with console OR GUI
   - Easy to add other UI frameworks in future

2. **Threading**:
   - Alarm countdown runs in separate thread (non-blocking)
   - Clock updates run in daemon thread (background)
   - All UI updates marshaled through `SwingUtilities.invokeLater()` for thread safety

3. **Resource Management**:
   - Audio clip stored in volatile variable for safe stopping
   - Proper cleanup in `stopAlarm()` method
   - Input validation before alarm creation

**Building the Project**
---

### Using NetBeans (Recommended)
Your project is already set up as a NetBeans project with `build.xml`.

```bash
# Build the project
ant build

# Clean build
ant clean build

# Run GUI version
ant run-gui

# Run console version
ant run
```

### Using Command Line (Javac + Java)

**Prerequisites:**
- JDK 11 or higher
- `alarm.wav` file in the proper location

**Step 1: Create directories**
```bash
cd d:\Projects\JavaAlarmClock
mkdir -p build\classes
```

**Step 2: Compile all Java files**
```bash
javac -d build\classes -cp src src\javaalarmclock\*.java
```

**Step 3: Copy sound file to build directory**
```bash
mkdir -p build\classes\sounds
copy src\sounds\alarm.wav build\classes\sounds\alarm.wav
```

**Step 4: Run GUI version**
```bash
java -cp build\classes javaalarmclock.AlarmGUI
```

**Or run console version**
```bash
java -cp build\classes javaalarmclock.Main
```

### Using IDE (Eclipse/IntelliJ)

1. **Create new Java project** with source folder: `src`
2. **Import all `.java` files** from `src/javaalarmclock/`
3. **Ensure sound file exists** at `src/sounds/alarm.wav`
4. **Set build output** to `build/classes`
5. **Run configurations:**
   - GUI: Main class = `javaalarmclock.AlarmGUI`
   - Console: Main class = `javaalarmclock.Main`

**Running the Application**
---

### GUI Version
```bash
java -cp build\classes javaalarmclock.AlarmGUI
```

**GUI Features:**
- ✓ Real-time clock display (HH:MM:SS)
- ✓ Text field for time input
- ✓ Set Alarm button
- ✓ Stop Alarm button (enabled only when alarm is ringing)
- ✓ Status panel showing alarm state
- ✓ Message log with timestamps
- ✓ Visual indicator: Status background changes RED when alarm is active
- ✓ Keyboard shortcut: Press ENTER in time field to set alarm

### Console Version
```bash
java -cp build\classes javaalarmclock.Main
```

**Console Prompts:**
```
Java Alarm Clock By BYAMUGISHA ALBAN
Enter alarm time (HH:MM:SS): 14:30:00
Alarm set for: 14:30:00
Alarm is running...
Current time: 14:29:55
[When time reaches 14:30:00]
ALARM! Wake up!
Press ENTER to stop the alarm...
```

**Code Examples**
---

### Using AlarmClock with Console:
```java
import javaalarmclock.*;
import java.time.LocalTime;
import java.util.Scanner;

Scanner scanner = new Scanner(System.in);
LocalTime alarmTime = LocalTime.of(14, 30, 0);
AlarmClock alarm = new AlarmClock(alarmTime, scanner);
Thread t = new Thread(alarm);
t.start();
```

### Using AlarmClock with GUI:
```java
LocalTime alarmTime = LocalTime.of(14, 30, 0);
AlarmClock.AlarmCallback callback = new AlarmClock.AlarmCallback() {
    @Override
    public void onAlarmTriggered() { /* handle trigger */ }
    @Override
    public void onAlarmStopped() { /* handle stop */ }
    @Override
    public void onTimeUpdate(LocalTime time) { /* handle update */ }
};
AlarmClock alarm = new AlarmClock(alarmTime, callback);
Thread t = new Thread(alarm);
t.start();
```

**Troubleshooting**
---

| Issue | Solution |
|-------|----------|
| "Sound file not found" | Ensure `alarm.wav` is in `build/classes/sounds/` or `src/sounds/` |
| GUI window not appearing | Check Java version (need 11+). Run: `java -version` |
| Alarm not making sound | Verify system volume is not muted. Check audio device is available. |
| "LineUnavailableException" | Another app may be using audio. Close other audio apps. |
| GUI buttons unresponsive | Normal during alarm countdown. Try after 3-5 seconds. |

**File Structure**
---
```
JavaAlarmClock/
├── src/
│   ├── javaalarmclock/
│   │   ├── AlarmClock.java        (Core engine - REFACTORED)
│   │   ├── AlarmGUI.java          (NEW - Swing GUI)
│   │   └── Main.java               (Console entry - unchanged)
│   └── sounds/
│       └── alarm.wav               (Alarm sound file)
├── build/
│   ├── classes/
│   │   ├── javaalarmclock/
│   │   │   ├── AlarmClock.class
│   │   │   ├── AlarmGUI.class
│   │   │   └── Main.class
│   │   └── sounds/
│   │       └── alarm.wav
├── nbproject/
│   └── (NetBeans configuration)
├── build.xml                        (Ant build script)
├── manifest.mf
└── README.md                        (This file)
```

**Requirements**
---
- **Java Version**: JDK 11 or higher
- **Libraries**: 
  - Java Swing (included in JDK)
  - Java Sound API (included in JDK)
- **Audio File**: `alarm.wav` in `src/sounds/` directory

**Enhancements Made**
---
✓ Added GUI using Swing (no external dependencies)
✓ Callback interface for decoupled UI/engine
✓ Thread-safe UI updates
✓ Real-time clock display in GUI
✓ Status messages with timestamps
✓ Visual alarm state indicator
✓ Backward compatible with console version
✓ Input validation in both UI modes
✓ Better error messages in GUI

**Future Enhancement Ideas**
---
- [ ] Snooze button (delay alarm 5-10 minutes)
- [ ] Multiple alarms
- [ ] Custom alarm sounds
- [ ] Alarm history logging
- [ ] JavaFX version for modern UI
- [ ] Recurring alarms (weekdays, weekends, etc.)
- [ ] Settings panel (sound volume, format, etc.)
- [ ] System tray integration

**License & Credits**
---
Original Project: BYAMUGISHA ALBAN
Enhanced with GUI: [Current Date]

---

**Questions or Issues?**
For more information on Java Sound API:
https://docs.oracle.com/javase/tutorial/sound/
