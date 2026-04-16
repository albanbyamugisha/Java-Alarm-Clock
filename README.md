# ⏰ Java Alarm Clock

A feature-rich alarm clock application built using Java with both **Console** and **GUI** interfaces.
This project demonstrates Object-Oriented Programming, multithreading, and audio handling in Java.

## 👨‍💻 Author

**BYAMUGISHA ALBAN**

## 🚀 Features

* ✅ Set alarm using `HH:MM:SS` format
* ✅ Real-time clock display
* ✅ Continuous alarm sound until stopped
* ✅ Input validation
* ✅ Multithreading support
* ✅ **NEW: Graphical User Interface (Swing-based)**
* ✅ **NEW: GUI with real-time updates and status messages**

## 📁 Project Structure

```
JavaAlarmClock/
├── src/
│   ├── javaalarmclock/
│   │   ├── Main.java              (Console version)
│   │   ├── AlarmClock.java        (Core engine)
│   │   └── AlarmGUI.java          (GUI version - NEW)
│   └── sounds/
│       └── alarm.wav
├── build/                          (Compiled classes)
├── build.xml                       (Ant configuration)
├── README.md                       (This file)
└── GUI_SETUP_GUIDE.md             (Detailed setup guide)
```

## ▶️ How to Run

### **Console Version (Original)**
```bash
javac -d build/classes src/javaalarmclock/*.java
cp src/sounds/alarm.wav build/classes/sounds/
java -cp build/classes javaalarmclock.Main
```

### **GUI Version (NEW - Recommended)**
```bash
javac -d build/classes src/javaalarmclock/*.java
cp src/sounds/alarm.wav build/classes/sounds/
java -cp build/classes javaalarmclock.AlarmGUI
```

### **Using NetBeans**
```bash
ant build          # Build the project
ant run-gui        # Run GUI version
ant run            # Run console version
```

## 🎨 GUI Features

- 🕐 Real-time clock display (updates every 500ms)
- 📝 Easy time input field with validation
- 🔔 Visual alarm status indicator (color-coded)
- 🛑 Stop alarm button (enabled when alarm is active)
- 💬 Status message log with timestamps
- ⌨️ Keyboard support (Press ENTER to set alarm)
- 🎙️ Seamless audio integration

## 📚 Documentation

For detailed setup, compilation instructions, and troubleshooting, see:
**[GUI_SETUP_GUIDE.md](GUI_SETUP_GUIDE.md)**

## 🔊 Prerequisites

* Ensure `alarm.wav` is placed in `src/sounds/`
* Java 11 or higher
* System with audio capability

## 🛠 Technologies Used

* **Language**: Java
* **UI Framework**: Swing (for GUI)
* **Audio API**: Java Sound API
* **Build Tool**: Ant / Apache NetBeans
* **Concurrency**: Java Threads
* Multithreading
