package javaalarmclock;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * AlarmGUI provides a graphical user interface for the Alarm Clock.
 * Uses Swing for cross-platform compatibility and responsiveness.
 * 
 * @author alban
 */
public class AlarmGUI extends JFrame implements AlarmClock.AlarmCallback {

    private JTextField hourField;
    private JTextField minuteField;
    private JTextField secondField;
    private JLabel currentTimeLabel;
    private JLabel alarmStatusLabel;
    private JLabel alarmTimeDisplayLabel;
    private JButton setAlarmButton;
    private JButton stopAlarmButton;
    private JTextArea statusTextArea;

    private AlarmClock alarmClock;
    private Thread alarmThread;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Color ALARM_ACTIVE_COLOR = new Color(255, 100, 100);
    private static final Color ALARM_INACTIVE_COLOR = new Color(200, 200, 200);

    public AlarmGUI() {
        setTitle("Java Alarm Clock");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        initializeComponents();
        startClockUpdateThread();

        setVisible(true);
    }

    /**
     * Initialize all GUI components
     */
    private void initializeComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title
        JLabel titleLabel = new JLabel("Java Alarm Clock");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        // Current time display
        currentTimeLabel = new JLabel("Current Time: --:--:--");
        currentTimeLabel.setFont(new Font("Courier New", Font.PLAIN, 18));
        currentTimeLabel.setHorizontalAlignment(JLabel.CENTER);

        // Input panel
        JPanel inputPanel = createInputPanel();

        // Status panel
        JPanel statusPanel = createStatusPanel();

        // Button panel
        JPanel buttonPanel = createButtonPanel();

        // Text area for messages
        statusTextArea = new JTextArea(6, 40);
        statusTextArea.setEditable(false);
        statusTextArea.setFont(new Font("Arial", Font.PLAIN, 11));
        statusTextArea.setLineWrap(true);
        statusTextArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(statusTextArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Messages"));

        // Add components to main panel
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(currentTimeLabel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(inputPanel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(statusPanel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(buttonPanel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(scrollPane);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    /**
     * Create the input panel for setting alarm time with three separate fields
     */
    private JPanel createInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel("Alarm Time:");
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(titleLabel);

        // Hour field
        JLabel hourLabel = new JLabel("HH");
        hourLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        hourField = createTimeInputField(2);
        JPanel hourPanel = createFieldPanel(hourLabel, hourField, "(0-23)");
        panel.add(hourPanel);

        // Separator
        JLabel separator1 = new JLabel(":");
        separator1.setFont(new Font("Courier New", Font.BOLD, 20));
        panel.add(separator1);

        // Minute field
        JLabel minuteLabel = new JLabel("MM");
        minuteLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        minuteField = createTimeInputField(2);
        JPanel minutePanel = createFieldPanel(minuteLabel, minuteField, "(0-59)");
        panel.add(minutePanel);

        // Separator
        JLabel separator2 = new JLabel(":");
        separator2.setFont(new Font("Courier New", Font.BOLD, 20));
        panel.add(separator2);

        // Second field
        JLabel secondLabel = new JLabel("SS");
        secondLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        secondField = createTimeInputField(2);
        JPanel secondPanel = createFieldPanel(secondLabel, secondField, "(0-59)");
        panel.add(secondPanel);

        return panel;
    }

    /**
     * Create a single time input field with auto-focus and length limiting
     */
    private JTextField createTimeInputField(int maxLength) {
        JTextField field = new JTextField(maxLength) {
            @Override
            public void processKeyEvent(KeyEvent e) {
                // Only allow digits
                if (!Character.isDigit(e.getKeyChar()) && e.getID() == KeyEvent.KEY_TYPED) {
                    e.consume();
                    return;
                }
                // Limit length to maxLength
                if (getText().length() >= maxLength && e.getID() == KeyEvent.KEY_TYPED) {
                    e.consume();
                    return;
                }
                super.processKeyEvent(e);

                // Auto-move to next field after maxLength digits
                if (getText().length() == maxLength) {
                    if (this == hourField) {
                        minuteField.requestFocus();
                    } else if (this == minuteField) {
                        secondField.requestFocus();
                    } else if (this == secondField) {
                        setAlarmAction();
                    }
                }
            }
        };
        field.setFont(new Font("Courier New", Font.BOLD, 18));
        field.setHorizontalAlignment(JTextField.CENTER);
        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    setAlarmAction();
                }
            }
        });
        return field;
    }

    /**
     * Create a panel for a single time field with label and range indicator
     */
    private JPanel createFieldPanel(JLabel label, JTextField field, String range) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(label);
        panel.add(field);
        JLabel rangeLabel = new JLabel(range);
        rangeLabel.setFont(new Font("Arial", Font.PLAIN, 8));
        rangeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rangeLabel.setForeground(new Color(100, 100, 100));
        panel.add(rangeLabel);
        return panel;
    }

    /**
     * Create the status display panel
     */
    private JPanel createStatusPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Alarm Status"));
        panel.setBackground(Color.WHITE);

        alarmTimeDisplayLabel = new JLabel("No alarm set");
        alarmTimeDisplayLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        alarmTimeDisplayLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        alarmStatusLabel = new JLabel("Status: Inactive");
        alarmStatusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        alarmStatusLabel.setOpaque(true);
        alarmStatusLabel.setBackground(ALARM_INACTIVE_COLOR);
        alarmStatusLabel.setForeground(Color.BLACK);
        alarmStatusLabel.setHorizontalAlignment(JLabel.CENTER);

        panel.add(Box.createVerticalStrut(5));
        panel.add(alarmTimeDisplayLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(alarmStatusLabel);
        panel.add(Box.createVerticalStrut(5));

        return panel;
    }

    /**
     * Create the button panel
     */
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));
        panel.setOpaque(false);

        setAlarmButton = new JButton("Set Alarm");
        setAlarmButton.setFont(new Font("Arial", Font.BOLD, 12));
        setAlarmButton.setPreferredSize(new Dimension(120, 35));
        setAlarmButton.setBackground(new Color(100, 200, 100));
        setAlarmButton.setForeground(Color.WHITE);
        setAlarmButton.setFocusPainted(false);
        setAlarmButton.addActionListener(e -> setAlarmAction());

        stopAlarmButton = new JButton("Stop Alarm");
        stopAlarmButton.setFont(new Font("Arial", Font.BOLD, 12));
        stopAlarmButton.setPreferredSize(new Dimension(120, 35));
        stopAlarmButton.setBackground(new Color(200, 100, 100));
        stopAlarmButton.setForeground(Color.WHITE);
        stopAlarmButton.setFocusPainted(false);
        stopAlarmButton.setEnabled(false);
        stopAlarmButton.addActionListener(e -> stopAlarmAction());

        panel.add(setAlarmButton);
        panel.add(stopAlarmButton);

        return panel;
    }

    /**
     * Handle Set Alarm button click
     * Reads from three separate time fields, validates, and creates alarm
     */
    private void setAlarmAction() {
        // Get values from fields
        String hourStr = hourField.getText().trim();
        String minuteStr = minuteField.getText().trim();
        String secondStr = secondField.getText().trim();

        // Validation: Check if any field is empty
        if (hourStr.isEmpty() || minuteStr.isEmpty() || secondStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All fields must be filled.\nPlease enter Hour, Minute, and Second.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            hourField.requestFocus();
            return;
        }

        try {
            // Parse values as integers
            int hour = Integer.parseInt(hourStr);
            int minute = Integer.parseInt(minuteStr);
            int second = Integer.parseInt(secondStr);

            // Validate ranges
            if (hour < 0 || hour > 23) {
                JOptionPane.showMessageDialog(this,
                        "Hour must be between 0 and 23.\nYou entered: " + hour,
                        "Invalid Hour",
                        JOptionPane.ERROR_MESSAGE);
                hourField.selectAll();
                hourField.requestFocus();
                return;
            }

            if (minute < 0 || minute > 59) {
                JOptionPane.showMessageDialog(this,
                        "Minute must be between 0 and 59.\nYou entered: " + minute,
                        "Invalid Minute",
                        JOptionPane.ERROR_MESSAGE);
                minuteField.selectAll();
                minuteField.requestFocus();
                return;
            }

            if (second < 0 || second > 59) {
                JOptionPane.showMessageDialog(this,
                        "Second must be between 0 and 59.\nYou entered: " + second,
                        "Invalid Second",
                        JOptionPane.ERROR_MESSAGE);
                secondField.selectAll();
                secondField.requestFocus();
                return;
            }

            // Combine fields into HH:MM:SS format
            String formattedTime = String.format("%02d:%02d:%02d", hour, minute, second);

            // Parse into LocalTime
            LocalTime alarmTime = LocalTime.parse(formattedTime, TIME_FORMATTER);

            // Check if time is in the future
            if (alarmTime.isBefore(LocalTime.now())) {
                JOptionPane.showMessageDialog(this,
                        "That time has already passed today.\nPlease enter a future time.",
                        "Time Error",
                        JOptionPane.WARNING_MESSAGE);
                hourField.selectAll();
                hourField.requestFocus();
                return;
            }

            // Stop any existing alarm
            if (alarmClock != null && alarmClock.isAlarmRunning()) {
                alarmClock.stop();
            }

            // Create and start new alarm
            alarmClock = new AlarmClock(alarmTime, this);
            alarmThread = new Thread(alarmClock);
            alarmThread.setDaemon(false);
            alarmThread.start();

            // Update UI
            alarmTimeDisplayLabel.setText("Alarm set for: " + formattedTime);
            setAlarmButton.setEnabled(false);
            hourField.setEnabled(false);
            minuteField.setEnabled(false);
            secondField.setEnabled(false);
            addStatusMessage("Alarm set for: " + formattedTime);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Each field must contain only numbers.\nPlease enter valid numbers.",
                    "Number Format Error",
                    JOptionPane.ERROR_MESSAGE);
            hourField.selectAll();
            hourField.requestFocus();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid time. Please check your entries.\n" + e.getMessage(),
                    "Time Parse Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Handle Stop Alarm button click
     */
    private void stopAlarmAction() {
        if (alarmClock != null) {
            alarmClock.stopAlarm();
            addStatusMessage("Alarm stopped.");
        }
    }

    /**
     * Start a thread that updates the current time every 500ms
     */
    private void startClockUpdateThread() {
        Thread clockThread = new Thread(() -> {
            while (true) {
                try {
                    LocalTime now = LocalTime.now();
                    SwingUtilities.invokeLater(() -> {
                        currentTimeLabel.setText(String.format("Current Time: %02d:%02d:%02d",
                                now.getHour(), now.getMinute(), now.getSecond()));
                    });
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        clockThread.setDaemon(true);
        clockThread.start();
    }

    // ============= AlarmCallback Implementation =============

    @Override
    public void onTimeUpdate(LocalTime currentTime) {
        // Currently not used in GUI (GUI updates on its own thread)
    }

    @Override
    public void onAlarmTriggered() {
        SwingUtilities.invokeLater(() -> {
            alarmStatusLabel.setText("Status: ALARM RINGING!");
            alarmStatusLabel.setBackground(ALARM_ACTIVE_COLOR);
            stopAlarmButton.setEnabled(true);
            addStatusMessage("ALARM! Wake up!");
        });
    }

    @Override
    public void onAlarmStopped() {
        SwingUtilities.invokeLater(() -> {
            alarmStatusLabel.setText("Status: Alarm Stopped");
            alarmStatusLabel.setBackground(ALARM_INACTIVE_COLOR);
            stopAlarmButton.setEnabled(false);
            setAlarmButton.setEnabled(true);
            hourField.setEnabled(true);
            minuteField.setEnabled(true);
            secondField.setEnabled(true);
            addStatusMessage("Alarm has been stopped.");
        });
    }

    /**
     * Add a message to the status text area
     */
    private void addStatusMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            String timestamp = java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            statusTextArea.append("[" + timestamp + "] " + message + "\n");
            statusTextArea.setCaretPosition(statusTextArea.getDocument().getLength());
        });
    }

    /**
     * Main entry point for GUI version
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(AlarmGUI::new);
    }
}
