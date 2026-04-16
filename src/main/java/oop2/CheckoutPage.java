package oop2;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CheckoutPage extends JFrame {
    private String username;
    private double totalAmount;

    public CheckoutPage(String username, double totalAmount) {
        this.username = username;
        this.totalAmount = totalAmount;

        setTitle("Checkout - Welcome, " + username);
        setSize(450, 350);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JLabel headerLabel = new JLabel("Checkout Summary", JLabel.CENTER);
        headerLabel.setFont(new Font("Serif", Font.BOLD, 22));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(headerLabel, BorderLayout.NORTH);

        // Content Panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Total Amount Label
        JLabel totalLabel = new JLabel("Total Amount: $" + totalAmount);
        totalLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        totalLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(totalLabel, gbc);

        // Add content panel to frame
        add(contentPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton payButton = new JButton("Pay Now");
        payButton.setFont(new Font("Arial", Font.BOLD, 16));
        payButton.setBackground(new Color(29, 104, 144));
        payButton.setForeground(Color.WHITE);
        payButton.setFocusPainted(false);
        buttonPanel.add(payButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Action Listener for the button
        payButton.addActionListener(e -> {
            processCheckout(); // Save to database and clear cart
        });
    }

    private void processCheckout() {
        String orderQuery = "INSERT INTO orders (username, order_date, total_amount) VALUES (?, ?, ?)";
        String orderItemQuery = "INSERT INTO order_items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";
        String getCartQuery = "SELECT product_id, quantity, price FROM cart WHERE username = ?";
        String clearCartQuery = "DELETE FROM cart WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false); // Start transaction

            // Step 1: Insert into orders table
            PreparedStatement orderStatement = connection.prepareStatement(orderQuery, Statement.RETURN_GENERATED_KEYS);
            orderStatement.setString(1, username);
            orderStatement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            orderStatement.setDouble(3, totalAmount);
            orderStatement.executeUpdate();

            // Get generated order_id
            ResultSet generatedKeys = orderStatement.getGeneratedKeys();
            if (!generatedKeys.next()) {
                throw new SQLException("Failed to retrieve order ID.");
            }
            int orderId = generatedKeys.getInt(1);

            // Step 2: Retrieve cart items and insert into order_items table
            PreparedStatement getCartStatement = connection.prepareStatement(getCartQuery);
            getCartStatement.setString(1, username);
            ResultSet cartItems = getCartStatement.executeQuery();

            PreparedStatement orderItemStatement = connection.prepareStatement(orderItemQuery);
            while (cartItems.next()) {
                int productId = cartItems.getInt("product_id");
                int quantity = cartItems.getInt("quantity");
                double price = cartItems.getDouble("price");

                orderItemStatement.setInt(1, orderId);
                orderItemStatement.setInt(2, productId);
                orderItemStatement.setInt(3, quantity);
                orderItemStatement.setDouble(4, price);
                orderItemStatement.addBatch(); // Add to batch
            }
            orderItemStatement.executeBatch();

            // Step 3: Clear cart
            PreparedStatement clearCartStatement = connection.prepareStatement(clearCartQuery);
            clearCartStatement.setString(1, username);
            clearCartStatement.executeUpdate();

            connection.commit(); // Commit transaction

            JOptionPane.showMessageDialog(this, "Payment Successful! Your order has been placed.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose(); // Close the checkout page

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred during checkout. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}