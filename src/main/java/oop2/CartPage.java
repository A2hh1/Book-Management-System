package oop2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CartPage extends JFrame {
    private String username;
    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JLabel totalLabel;

    public CartPage(String username) {
        this.username = username;

        setTitle("Shopping Cart - Welcome, " + username);
        setSize(700, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JLabel headerLabel = new JLabel("Your Shopping Cart", JLabel.CENTER);
        headerLabel.setFont(new Font("Serif", Font.BOLD, 24));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(headerLabel, BorderLayout.NORTH);

        // Table Configuration
        String[] columnNames = {"Title", "Quantity", "Price"};
        tableModel = new DefaultTableModel(columnNames, 0);
        cartTable = new JTable(tableModel);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 14));
        cartTable.setRowHeight(25);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.setGridColor(new Color(200, 200, 200));
        cartTable.setShowVerticalLines(true);
        cartTable.getTableHeader().setBackground(new Color(29, 104, 144)); // Steel Blue
        cartTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Cart Items"));
        add(scrollPane, BorderLayout.CENTER);

        // Footer Panel
        JPanel footerPanel = new JPanel(new BorderLayout());
        totalLabel = new JLabel("Total: $0", JLabel.RIGHT);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        footerPanel.add(totalLabel, BorderLayout.EAST);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton removeButton = new JButton("Remove");
        JButton checkoutButton = new JButton("Checkout");

        // Style Buttons
        styleButton(removeButton);
        styleButton(checkoutButton);

        buttonPanel.add(removeButton);
        buttonPanel.add(checkoutButton);
        footerPanel.add(buttonPanel, BorderLayout.CENTER);

        add(footerPanel, BorderLayout.SOUTH);

        // Fetch Cart Data
        loadCartData();
        updateTotal(); // Ensure the total is updated when the cart is first loaded

        // Button Actions
        removeButton.addActionListener(e -> {
            int selectedRow = cartTable.getSelectedRow();
            if (selectedRow != -1) {
                String title = (String) cartTable.getValueAt(selectedRow, 0);
                int productId = getProductIdFromTitle(title); // Fetch product ID
                new CartDAO().removeFromCart(username, productId);
                tableModel.removeRow(selectedRow);
                JOptionPane.showMessageDialog(this, title + " removed from cart!");
                updateTotal(); // Recalculate the total after removal
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item to remove.");
            }
        });

        checkoutButton.addActionListener(e -> {
            double total = 0;
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                int quantity = (int) tableModel.getValueAt(i, 1);
                String priceString = (String) tableModel.getValueAt(i, 2);
                priceString = priceString.replace("$", "");
                double price = Double.parseDouble(priceString);
                total += quantity * price;
            }

            CheckoutPage checkoutPage = new CheckoutPage(username, total);
            checkoutPage.setVisible(true);
            dispose();
        });
    }

    // Helper Method to Style Buttons
    private void styleButton(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // Helper Method to Update Total Price
    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int quantity = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
            String priceString = tableModel.getValueAt(i, 2).toString().replace("$", "");
            total += quantity * Double.parseDouble(priceString);
        }
        totalLabel.setText("Total: $" + String.format("%.2f", total));
    }

    // Load cart data from the database
    private void loadCartData() {
        CartDAO cartDAO = new CartDAO();
        ResultSet rs = cartDAO.getCartItems(username);

        try {
            while (rs.next()) {
                int productId = rs.getInt("product_id");
                int quantity = rs.getInt("quantity");
                double price = rs.getDouble("price");
                String title = getBookTitleById(productId); // Fetch book title using productId

                tableModel.addRow(new Object[]{title, quantity, "$" + price});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        updateTotal(); // Update the total after loading cart data
    }

    // Method to fetch book title by product ID
    private String getBookTitleById(int productId) {
        String sql = "SELECT title FROM books WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, productId);
            ResultSet rs = preparedStatement.executeQuery();
            if (rs.next()) {
                return rs.getString("title");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown Title"; // Return a default value if not found
    }

    // Method to fetch product_id by title
    private int getProductIdFromTitle(String title) {
        String sql = "SELECT id FROM books WHERE title = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, title);
            ResultSet rs = preparedStatement.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Return -1 if not found
    }
}
