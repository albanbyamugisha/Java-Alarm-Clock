# Java Alarm Clock - Architecture Reference

## System Overview

```text
┌─────────────────────────────────────────────────────────┐
│                   User Interface Layer                   │
│                                                           │
│    ┌──────────────────────────────────────────────┐     │
│    │         AlarmGUI.java (JFrame)               │     │
│    │  ┌────────────────────────────────────────┐  │     │
│    │  │  Current Time Display (updating)       │  │     │
│    │  │  Alarm Time Input Field (HH:MM:SS)     │  │     │
│    │  │  "Set Alarm" Button                     │  │     │
│    │  │  "Stop Alarm" Button                    │  │     │
│    │  │  Status Display Panel                   │  │     │
│    │  │  Message Log TextArea                   │  │     │
│    │  └────────────────────────────────────────┘  │     │
│    │         ↓                          ↑          │     │
│    │  implements AlarmCallback interface           │     │
│    └──────────────────────────────────────────────┘     │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ↓ (creates instances)
┌──────────────────────────────────────────────────────────┐
│                   Business Logic Layer                    │
│                                                            │
│    ┌──────────────────────────────────────────────┐      │
│    │  AlarmClock.java (Runnable)                  │      │
│    │  ┌────────────────────────────────────────┐  │      │
│    │  │  - alarmTime: LocalTime                │  │      │
│    │  │  - isRunning: volatile boolean         │  │      │
│    │  │  - currentClip: Clip (audio)           │  │      │
│    │  │  - callback: AlarmCallback             │  │      │
│    │  │                                        │  │      │
│    │  │  Methods:                              │  │      │
│    │  │  + run(): void                         │  │      │
│    │  │  + stopAlarm(): void                   │  │      │
│    │  │  + stop(): void                        │  │      │
│    │  │  + playSound(): void                   │  │      │
│    │  │  + displayCurrentTime(): void          │  │      │
│    │  └────────────────────────────────────────┘  │      │
│    │         ↓                      ↑             │      │
│    │  Interface: AlarmCallback                    │      │
│    │    + onTimeUpdate(LocalTime)                 │      │
│    │    + onAlarmTriggered()                      │      │
│    │    + onAlarmStopped()                        │      │
│    └──────────────────────────────────────────────┘      │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ↓ (uses system resources)
┌──────────────────────────────────────────────────────────┐
│                System Integration Layer                   │
│                                                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │  Local Time  │  │  Java Sound  │  │  Threading   │   │
│  │              │  │  API         │  │              │   │
│  │ LocalTime    │  │ Clip         │  │ Thread       │   │
│  │.now()        │  │ AudioSystem  │  │ volatile     │   │
│  │              │  │ AudioInput   │  │ SwingThread  │   │
│  └──────────────┘  └──────────────┘  └──────────────┘   │
│                                                            │
│  ┌──────────────────────────────────────────────┐         │
│  │  Resource: src/sounds/alarm.wav              │         │
│  │  - Audio file loaded via ClassLoader        │         │
│  │  - Format: WAV (16-bit, mono/stereo)        │         │
│  └──────────────────────────────────────────────┘         │
└─────────────────────────────────────────────────────────┘
```

---

## Message Flow Diagram

### Setting an Alarm

```text
User
  │
  ├─ Enters time: "14:30:00"
  │
  ├─ Clicks "Set Alarm" button
  │       ↓
AlarmGUI.handleSetAlarm()
  │       (validates input)
  │
  ├─ Creates: new AlarmClock(alarmTime, this)
  │       ↓
AlarmClock constructor
  │       (stores alarmTime and callback reference)
  │
  ├─ Creates and starts: new Thread(alarmClock)
  │       ↓
AlarmClock.run()
  │       (on separate thread)
  │
  ├─ Loop: Check if LocalTime.now() >= alarmTime
  │   │    ├─ Yes: Proceed to alarm
  │   │    └─ No: Sleep 500ms, repeat
  │
  └─ When alarm time reached:
         ├─ Set alarmTriggered = true
         │
         ├─ Call: callback.onAlarmTriggered()
         │       ↓
         ├─ AlarmGUI.onAlarmTriggered()
         │       ├─ Update status to RED
         │       ├─ Change text to "ALARM RINGING!"
         │       └─ Enable "Stop Alarm" button
         │
         └─ Call: playSound()
                 ├─ Load alarm.wav from classpath
                 ├─ Create Clip object
                 ├─ Set to loop continuously
                 └─ Start playing
```

### Stopping an Alarm

```text
User
  │
  ├─ Clicks "Stop Alarm" button
  │       ↓
AlarmGUI.handleStopAlarm()
  │       ├─ Calls: alarmClock.stopAlarm()
  │       │
  │       └─ In AlarmClock:
  │           ├─ currentClip.stop()
  │           ├─ currentClip.close()
  │           ├─ isRunning = false
  │           │
  │           └─ Call: callback.onAlarmStopped()
  │                   ↓
  ├─ AlarmGUI.onAlarmStopped()
  │       ├─ Update status to GRAY
  │       ├─ Change text to "Status: Alarm Stopped"
  │       ├─ Disable "Stop Alarm" button
  │       ├─ Enable "Set Alarm" button
  │       └─ Clear time input field for next alarm
  │
  └─ System ready for next alarm
```

---

## Class Diagram

```text
┌─────────────────────────────────────────────────────────┐
│                    AlarmClock                            │
├─────────────────────────────────────────────────────────┤
│ - alarmTime: LocalTime                                  │
│ - scanner: Scanner                                      │
│ - isRunning: volatile boolean                           │
│ - alarmTriggered: volatile boolean                      │
│ - currentClip: Clip                                     │
│ - callback: AlarmCallback                              │
├─────────────────────────────────────────────────────────┤
│ + AlarmClock(LocalTime, Scanner)                        │
│ + AlarmClock(LocalTime, AlarmCallback)                  │
│ + run(): void                                           │
│ + stopAlarm(): void                                     │
│ + stop(): void                                          │
│ + getAlarmTime(): LocalTime                             │
│ + isAlarmTriggered(): boolean                           │
│ + isAlarmRunning(): boolean                             │
│ - playSound(): void                                     │
│ - displayCurrentTime(): void                            │
│ - sleep(int): void                                      │
└─────────────────────────────────────────────────────────┘
          △           △
          │           │
          │ implements
          │
    ┌─────────────────────────────────────────────────────┐
    │            AlarmCallback (Interface)               │
    ├─────────────────────────────────────────────────────┤
    │ + onTimeUpdate(LocalTime currentTime): void         │
    │ + onAlarmTriggered(): void                          │
    │ + onAlarmStopped(): void                            │
    └─────────────────────────────────────────────────────┘
          △
          │
          │ implements
          │
┌─────────────────────────────────────────────────────────┐
│                  AlarmGUI (extends JFrame)              │
├─────────────────────────────────────────────────────────┤
│ - timeInputField: JTextField                            │
│ - currentTimeLabel: JLabel                              │
│ - alarmStatusLabel: JLabel                              │
│ - setAlarmButton: JButton                               │
│ - stopAlarmButton: JButton                              │
│ - statusTextArea: JTextArea                             │
│ - alarmClock: AlarmClock                                │
│ - alarmThread: Thread                                   │
│ - TIME_FORMATTER: DateTimeFormatter                     │
├─────────────────────────────────────────────────────────┤
│ + AlarmGUI()                                            │
│ + onTimeUpdate(LocalTime): void                         │
│ + onAlarmTriggered(): void                              │
│ + onAlarmStopped(): void                                │
│ - setAlarmAction(): void                                │
│ - stopAlarmAction(): void                               │
│ - startClockUpdateThread(): void                        │
│ - initializeComponents(): void                          │
│ - createInputPanel(): JPanel                            │
│ - createStatusPanel(): JPanel                           │
│ - createButtonPanel(): JPanel                           │
│ - addStatusMessage(String): void                        │
│ + main(String[]): void                                  │
└─────────────────────────────────────────────────────────┘
```

---

## Data Flow

### Setting Alarm Input Validation

```text
User Input (String "14:30:00")
    ↓
[1] Empty Check
    ├─ Yes: Show error "Enter a time"
    └─ No: Continue
    ↓
[2] Format Validation
    ├─ Parse with DateTimeFormatter("HH:mm:ss")
    ├─ No: Show error "Invalid format"
    └─ Yes: Continue with LocalTime object
    ↓
[3] Future Time Check
    ├─ Compare with LocalTime.now()
    ├─ Is past: Show error "That time has passed"
    └─ Is future: Continue
    ↓
[4] Create Alarm
    ├─ Stop existing alarm (if any)
    ├─ Create AlarmClock instance
    ├─ Start alarm thread
    └─ Update GUI status
```

---

## Thread Model

### Active Threads in GUI Mode

```
┌────────────────────────────────────────┐
│  Main Application Thread               │
│  - Initializes GUI                     │
│  - Dispatcher for user events          │
└────────────────────────────────────────┘
           ↓
┌────────────────────────────────────────┐
│  Event Dispatch Thread (EDT)           │
│  - Handles all GUI updates             │
│  - Button click listeners              │
│  - Repaints components                 │
└────────────────────────────────────────┘
           ↓
┌────────────────────────────────────────┐
│  Time Update Thread (Daemon)           │
│  - Updates current time every 500ms    │
│  - Uses SwingUtilities.invokeLater()   │
│  - Runs continuously                   │
└────────────────────────────────────────┘
           ↓
┌────────────────────────────────────────┐
│  Alarm Clock Thread (User)             │
│  - Waits for alarm time                │
│  - Plays sound when triggered          │
│  - Can be stopped by GUI button        │
│  - Calls callback methods              │
└────────────────────────────────────────┘
```

---

## Key Design Decisions

### 1. Observer Pattern (AlarmCallback Interface)

- **Why**: Decouples `AlarmClock` from UI concerns
- **Benefit**: Same `AlarmClock` works with console or GUI
- **Trade-off**: Extra interface level

### 2. Callback-based Communication

- **Why**: Allows GUI to react to alarm events
- **Benefit**: Clean separation of concerns
- **Trade-off**: Must implement interface methods

### 3. Separate Time Update Thread

- **Why**: Don't block alarm thread for display updates
- **Benefit**: GUI remains responsive, accurate time display
- **Trade-off**: Extra thread overhead

### 4. Using SwingUtilities.invokeLater()

- **Why**: Ensures thread-safe GUI updates from background threads
- **Benefit**: Prevents race conditions in Swing
- **Trade-off**: Slight delay in UI updates

### 5. Daemon vs User Threads

- **Time Update**: Daemon (exits when main ends)
- **Alarm Clock**: User thread (must be explicitly stopped)
- **Benefit**: Proper resource cleanup

---

## Resource Management

### Audio Resources (Clip)

```text
AlarmClock.playSound()
    ├─ Load: AudioInputStream from /sounds/alarm.wav
    ├─ Create: Clip object
    ├─ Open: stream.getAudioFormat()
    ├─ Start: clip.start()
    │
    └─ On Stop:
        ├─ clip.stop()
        ├─ clip.close()
        └─ currentClip = null
```

### Exception Handling

```text
playSound() handles:
├─ NullPointerException: Sound file not found
├─ UnsupportedAudioFileException: Wrong format
├─ LineUnavailableException: Audio device busy
└─ IOException: File access error
```

---

## Backward Compatibility

### Console Version Still Works

- `Main.java` unchanged
- Uses `new AlarmClock(alarmTime, scanner)`
- Scanner waits for ENTER to stop alarm
- No GUI components involved

### Simultaneous Operation

```text
Can Run Together:
├─ java -cp build/classes javaalarmclock.Main           [Terminal 1]
└─ java -cp build/classes javaalarmclock.AlarmGUI       [Terminal 2]

- Both use separate alarm threads
- Independent sound playback
- No resource conflicts
```

---

## Performance Notes

- **Memory**: GUI adds ~5-10MB to base console app
- **CPU**: Time update thread uses minimal CPU (500ms sleep intervals)
- **Audio**: Handled by OS Audio Subsystem
- **Thread overhead**: 3 extra threads (acceptable for this scale)
- **Response time**: GUI updates within 16.7ms (60fps typical)

---

**Last Updated**: April 16, 2026

