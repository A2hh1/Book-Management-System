package oop2;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CatalogPage extends JFrame {
    private String username;

    public CatalogPage(String username) {
        this.username = username;

        setTitle("Book Catalog - Welcome, " + username);
        setSize(800, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Create a header
        JLabel headerLabel = new JLabel("Explore Our Book Collection", JLabel.CENTER);
        headerLabel.setFont(new Font("Serif", Font.BOLD, 20));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(headerLabel, BorderLayout.NORTH);

        // Table setup
        String[] columnNames = {"Title", "Author", "Genre", "Price", "Stock"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
        JTable catalogTable = new JTable(tableModel);
        catalogTable.setFont(new Font("Arial", Font.PLAIN, 14));
        catalogTable.setRowHeight(25);
        catalogTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        catalogTable.setGridColor(new Color(200, 200, 200));
        catalogTable.setShowVerticalLines(true);
        catalogTable.getTableHeader().setBackground(new Color(29, 104, 144)); // Steel Blue
        catalogTable.getTableHeader().setForeground(Color.WHITE);

        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < catalogTable.getColumnCount(); i++) {
            catalogTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(catalogTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Available Books"));
        add(scrollPane, BorderLayout.CENTER);

        // Load book data from the database
        loadBookData(tableModel);

        // Bottom panel for actions
        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new BorderLayout());
        JButton addToCartButton = new JButton("Add to Cart");
        addToCartButton.setFont(new Font("Arial", Font.BOLD, 14));
        addToCartButton.setBackground(new Color(29, 104, 144));
        addToCartButton.setForeground(Color.WHITE);
        addToCartButton.setFocusPainted(false);
        actionPanel.add(addToCartButton, BorderLayout.EAST);

        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setBackground(new Color(29, 104, 144));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        actionPanel.add(backButton, BorderLayout.WEST);

        add(actionPanel, BorderLayout.SOUTH);

        JButton addToWishlistButton = new JButton("Add to Wishlist");
        addToWishlistButton.setFont(new Font("Arial", Font.BOLD, 14));
        addToWishlistButton.setBackground(new Color(55, 18, 165)); // Green
        addToWishlistButton.setForeground(Color.WHITE);
        addToWishlistButton.setFocusPainted(false);
        actionPanel.add(addToWishlistButton, BorderLayout.CENTER);

        add(actionPanel, BorderLayout.SOUTH);

        // Add listeners
        addToCartButton.addActionListener(e -> {
            int selectedRow = catalogTable.getSelectedRow();
            if (selectedRow != -1) {
                String selectedBook = (String) catalogTable.getValueAt(selectedRow, 0);

                // Strip '$' symbol from the price in the table
                String priceString = catalogTable.getValueAt(selectedRow, 3).toString().replace("$", "").trim();

                try {
                    double price = Double.parseDouble(priceString);  // Parsing price as a double
                    int stock = Integer.parseInt(catalogTable.getValueAt(selectedRow, 4).toString());

                    JOptionPane.showMessageDialog(this, "You added \"" + selectedBook + "\" to your cart!",
                            "Book Added", JOptionPane.INFORMATION_MESSAGE);

                    // Add book to user's cart in the database
                    addToCart(username, selectedBook, price, stock);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid price format for the selected book.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a book to add.",
                        "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        addToWishlistButton.addActionListener(e -> {
            int selectedRow = catalogTable.getSelectedRow();
            if (selectedRow != -1) {
                String title = (String) catalogTable.getValueAt(selectedRow, 0);
                int productId = getProductIdFromTitle(title);

                // Add the book to wishlist
                addToWishlist(username, productId);

                JOptionPane.showMessageDialog(this, "\"" + title + "\" added to your wishlist!", "Book Added", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a book to add to your wishlist.", "No Selection", JOptionPane.WARNING_MESSAGE);
            }
        });

        backButton.addActionListener(e -> {
            dispose(); // Close the catalog page
            // Navigate back to the previous page (if needed)
        });
    }
    private int getProductIdFromTitle(String title) {
        String sql = "SELECT id FROM books WHERE title = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, title);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Return an invalid ID if not found
    }

    private void addToWishlist(String username, int productId) {
        String sql = "INSERT INTO wishlist (username, product_id) VALUES (?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            preparedStatement.setInt(2, productId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Load books from the database into the table
    private void loadBookData(DefaultTableModel tableModel) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String query = "SELECT title, author, genre, price, stock FROM books";
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String title = resultSet.getString("title");
                String author = resultSet.getString("author");
                String genre = resultSet.getString("genre");
                double price = resultSet.getDouble("price");  // Getting the price as a double (without $)
                int stock = resultSet.getInt("stock");

                // Add price with a $ sign when displaying it
                tableModel.addRow(new Object[]{title, author, genre, "$" + price, stock});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Add selected book to the cart in the database
    private void addToCart(String username, String selectedBook, double price, int stock) {
        int productId = getProductIdByTitle(selectedBook);

        if (productId == -1) {
            JOptionPane.showMessageDialog(this, "Book not found in the catalog.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String checkQuery = "SELECT quantity FROM cart WHERE username = ? AND product_id = ?";
        String updateQuery = "UPDATE cart SET quantity = quantity + 1 WHERE username = ? AND product_id = ?";
        String insertQuery = "INSERT INTO cart (username, product_id, quantity, price) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {
            PreparedStatement checkStatement = connection.prepareStatement(checkQuery);
            checkStatement.setString(1, username);
            checkStatement.setInt(2, productId);
            ResultSet resultSet = checkStatement.executeQuery();

            if (resultSet.next()) {
                // If item exists in cart, update the quantity
                PreparedStatement updateStatement = connection.prepareStatement(updateQuery);
                updateStatement.setString(1, username);
                updateStatement.setInt(2, productId);
                updateStatement.executeUpdate();
            } else {
                // Otherwise, add a new entry
                PreparedStatement insertStatement = connection.prepareStatement(insertQuery);
                insertStatement.setString(1, username);
                insertStatement.setInt(2, productId);
                insertStatement.setInt(3, 1); // Default quantity is 1
                insertStatement.setDouble(4, price);
                insertStatement.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    // Method to get product_id by title
    private int getProductIdByTitle(String title) {
        String query = "SELECT id FROM books WHERE title = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, title);  // Set the title of the book to find the matching product_id
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("id");  // Return the product_id from the database
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;  // Return -1 if the book with the given title is not found
    }
}