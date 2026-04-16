package oop2;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;

public class ProfilePage extends JFrame {
    private String username;

    public ProfilePage(String username) {
        this.username = username;

        JPanel panel = new JPanel();

        setSize(400, 300);
        setTitle("User Profile - " + username);
        panel.setSize(400, 300);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        panel.setLayout(new BorderLayout(10, 10));
        GridBagConstraints gbc = new GridBagConstraints();

        // Header
        JLabel headerLabel = new JLabel("Profile Information", JLabel.CENTER);
        headerLabel.setFont(new Font("Serif", Font.BOLD, 24));
        panel.add(headerLabel, BorderLayout.NORTH);

        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(new GridLayout(3, 2, 0, 10));

        profilePanel.add(new JLabel("Username:"));
        profilePanel.add(new JLabel(username));

        profilePanel.add(new JLabel("Email:"));
        profilePanel.add(new JLabel("user@example.com")); // Placeholder for email

        profilePanel.add(new JLabel("Full Name:"));
        profilePanel.add(new JLabel("John Doe")); // Placeholder for full name

        panel.add(profilePanel, BorderLayout.CENTER);

        // Footer with a back button
        JPanel footerPanel = new JPanel();
        JButton backButton = new JButton("Back to Dashboard");
        backButton.setFont(new Font("Arial", Font.PLAIN, 14));
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setBackground(new Color(29, 104, 144));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.addActionListener(e -> {
            UserDashboard dashboard = new UserDashboard(username);
            dashboard.setVisible(true);
            dispose();
        });

        footerPanel.add(backButton);
        panel.add(footerPanel, BorderLayout.SOUTH);

        add(panel);
    }
}