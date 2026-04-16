package oop2;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {
    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Use GridBagLayout for better positioning
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Padding around components

        // Set a light background color for the frame
        getContentPane().setBackground(new Color(245, 245, 245));

        // Title label
        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(70, 130, 180)); // Steel Blue color
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(titleLabel, gbc);

        // Manage Books Button
        JButton manageBooksButton = new JButton("Manage Books");
        styleButton(manageBooksButton, new Color(70, 130, 180)); // Steel Blue
        manageBooksButton.setToolTipText("Manage the books in the inventory");
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(manageBooksButton, gbc);

        // View Orders Button
        JButton viewOrdersButton = new JButton("View Orders");
        styleButton(viewOrdersButton, new Color(34, 139, 34)); // Forest Green
        viewOrdersButton.setToolTipText("View and manage orders");
        gbc.gridx = 1;
        gbc.gridy = 1;
        add(viewOrdersButton, gbc);

        // View Analytics Button
        JButton analyticsButton = new JButton("View Analytics");
        styleButton(analyticsButton, new Color(220, 20, 60)); // Crimson
        analyticsButton.setToolTipText("View system analytics and statistics");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        add(analyticsButton, gbc);

        // Button Actions
        manageBooksButton.addActionListener(e -> {
            ManageBooksPage manageBooksPage = new ManageBooksPage();
            manageBooksPage.setVisible(true);
        });

        viewOrdersButton.addActionListener(e -> {
            ViewOrdersPage viewOrdersPage = new ViewOrdersPage();
            viewOrdersPage.setVisible(true);
        });

        analyticsButton.addActionListener(e -> {
            // Analytics functionality can be added here
            JOptionPane.showMessageDialog(this, "View Analytics clicked");
        });
    }

    // Helper method to style buttons with color, font, and rounded corners
    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(200, 40));
        button.setBorder(BorderFactory.createLineBorder(color.darker(), 2));
    }
}
