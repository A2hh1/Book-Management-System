package oop2;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class WishlistPage extends JFrame {
    private String username;

    public WishlistPage(String username) {
        this.username = username;

        setTitle("Wishlist - " + username);
        setSize(600, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Table setup
        String[] columnNames = {"Title", "Author", "Price"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable wishlistTable = new JTable(tableModel);
        wishlistTable.setFont(new Font("Arial", Font.PLAIN, 14));
        wishlistTable.setRowHeight(30);
        wishlistTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16));
        wishlistTable.getTableHeader().setBackground(new Color(29, 104, 144)); // Steel Blue
        wishlistTable.getTableHeader().setForeground(Color.WHITE);

        // Center-align the table data
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < columnNames.length; i++) {
            wishlistTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Alternate row colors
        wishlistTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 240, 240)); // Alternate row colors
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(wishlistTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton removeButton = new JButton("Remove");
        JButton addToCartButton = new JButton("Add to Cart");

        styleButton(removeButton, new Color(220, 20, 60)); // Crimson
        styleButton(addToCartButton, new Color(34, 139, 34)); // Green

        buttonPanel.add(removeButton);
        buttonPanel.add(addToCartButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Fetch Wishlist Data
        loadWishlistData(tableModel);

        // Button actions
        removeButton.addActionListener(e -> {
            int selectedRow = wishlistTable.getSelectedRow();
            if (selectedRow != -1) {
                String title = (String) wishlistTable.getValueAt(selectedRow, 0);
                int productId = getProductIdFromTitle(title); // Implement this method to fetch product ID
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to remove this item?", "Confirm Remove", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    removeFromWishlist(productId); // Remove from wishlist in the database
                    tableModel.removeRow(selectedRow); // Remove from table view
                    JOptionPane.showMessageDialog(this, title + " removed from wishlist.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        addToCartButton.addActionListener(e -> {
            int selectedRow = wishlistTable.getSelectedRow();
            if (selectedRow != -1) {
                String title = (String) wishlistTable.getValueAt(selectedRow, 0);
                int productId = getProductIdFromTitle(title); // Implement this method to fetch product ID
                addToCart(productId); // Add to cart
                removeFromWishlist(productId); // Remove from wishlist after adding to cart
                tableModel.removeRow(selectedRow); // Remove from table
                JOptionPane.showMessageDialog(this, title + " added to cart and removed from wishlist.");
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item to add to cart.", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    // Helper method to style buttons
    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(120, 40));
    }

    // Helper method to load wishlist data from the database
    private void loadWishlistData(DefaultTableModel tableModel) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "SELECT b.title, b.author, b.price, b.id FROM wishlist w JOIN books b ON w.product_id = b.id WHERE w.username = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, username);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                String title = rs.getString("title");
                String author = rs.getString("author");
                double price = rs.getDouble("price");
                tableModel.addRow(new Object[]{title, author, "$" + price});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Helper method to get the product ID from the book title
    private int getProductIdFromTitle(String title) {
        int productId = -1;
        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "SELECT id FROM books WHERE title = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, title);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                productId = rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return productId;
    }

    // Method to remove a book from the wishlist
    private void removeFromWishlist(int productId) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "DELETE FROM wishlist WHERE username = ? AND product_id = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, username);
            statement.setInt(2, productId);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Item removed from wishlist successfully.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to add a book to the cart
    private void addToCart(int productId) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "SELECT price FROM books WHERE id = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setInt(1, productId);
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                double price = rs.getDouble("price");
                // Assuming quantity is 1 for simplicity
                String insertQuery = "INSERT INTO cart (username, product_id, quantity, price) VALUES (?, ?, ?, ?)";
                PreparedStatement insertStatement = connection.prepareStatement(insertQuery);
                insertStatement.setString(1, username);
                insertStatement.setInt(2, productId);
                insertStatement.setInt(3, 1); // Assuming quantity is 1
                insertStatement.setDouble(4, price);
                int rowsAffected = insertStatement.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Item added to cart successfully.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
