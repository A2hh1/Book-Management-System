package oop2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Timer;
import java.util.TimerTask;
import java.util.function.Consumer;

public class VerificationDialog extends JDialog {
    private int verificationCode;
    private Runnable onSuccess;
    private Consumer<Integer> resendCallback;
    private Timer timer;
    private JLabel timerLabel;
    private static final int EXPIRATION_TIME = 60; // Expiration time in seconds
    private int remainingTime;

    public VerificationDialog(int verificationCode, Runnable onSuccess, Consumer<Integer> resendCallback) {
        this.verificationCode = verificationCode;
        this.onSuccess = onSuccess;
        this.resendCallback = resendCallback;

        setTitle("Email Verification");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header instruction
        JLabel instructionLabel = new JLabel("<html><h2 style='text-align:center;'>Email Verification</h2><p>Enter the verification code sent to your email.</p></html>");
        instructionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(instructionLabel, BorderLayout.NORTH);

        // Code entry panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField codeField = new JTextField(10);
        codeField.setFont(new Font("Arial", Font.PLAIN, 18));
        centerPanel.add(new JLabel("Verification Code:"), BorderLayout.WEST);
        centerPanel.add(codeField, BorderLayout.CENTER);

        timerLabel = new JLabel("Code expires in: 05:00");
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);
        timerLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        centerPanel.add(timerLabel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Footer buttons
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton submitButton = new JButton("Submit");
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        submitButton.setBackground(new Color(70, 130, 180));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        JButton resendButton = new JButton("Resend Code");
        resendButton.setFont(new Font("Arial", Font.BOLD, 14));
        resendButton.setBackground(new Color(70, 130, 180));
        resendButton.setForeground(Color.WHITE);
        resendButton.setFocusPainted(false);

        footerPanel.add(submitButton);
        footerPanel.add(resendButton);

        add(footerPanel, BorderLayout.SOUTH);

        // Timer to show expiration countdown
        startTimer();

        // Submit button functionality
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String enteredCode = codeField.getText();
                try {
                    if (remainingTime <= 0) {
                        JOptionPane.showMessageDialog(VerificationDialog.this, "The code has expired. Please request a new code.", "Error", JOptionPane.ERROR_MESSAGE);
                    } else if (Integer.parseInt(enteredCode) == verificationCode) {
                        JOptionPane.showMessageDialog(VerificationDialog.this, "Verification successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        onSuccess.run(); // Call the success callback
                    } else {
                        JOptionPane.showMessageDialog(VerificationDialog.this, "Incorrect code. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(VerificationDialog.this, "Invalid code format. Please enter a numeric code.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Resend button functionality
        resendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int newCode = generateVerificationCode(); // Generate a new code
                updateVerificationCode(newCode);          // Update the current verification code
                remainingTime = EXPIRATION_TIME;          // Reset timer
                resendCallback.accept(newCode);           // Notify the caller to send the new code
                JOptionPane.showMessageDialog(VerificationDialog.this, "A new code has been sent to your email.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        setVisible(true);
    }

    private void startTimer() {
        remainingTime = EXPIRATION_TIME;
        updateTimerLabel();

        timer = new Timer(true); // Run timer in a background thread
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                remainingTime--;
                SwingUtilities.invokeLater(() -> updateTimerLabel());
                if (remainingTime <= 0) {
                    timer.cancel(); // Stop the timer
                }
            }
        }, 1000, 1000); // Update every second
    }

    private void updateTimerLabel() {
        if (remainingTime > 0) {
            timerLabel.setText("Time remaining: " + remainingTime + " seconds");
        } else {
            timerLabel.setText("The code has expired.");
        }
    }

    private void updateVerificationCode(int newCode) {
        this.verificationCode = newCode;
    }

    private int generateVerificationCode() {
        return 100000 + (int) (Math.random() * 900000); // Generate a 6-digit code
    }
}
