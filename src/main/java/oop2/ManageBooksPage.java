package oop2;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManageBooksPage extends JFrame {
    private JTable booksTable;
    private DefaultTableModel tableModel;
    private JButton addButton, updateButton, deleteButton, refreshButton;
    private Connection connection;

    public ManageBooksPage() {
        setTitle("Manage Books");
        setSize(900, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Initialize database connection
        try {
            connection = DatabaseConnection.getConnection();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error connecting to database: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        // Header
        JLabel headerLabel = new JLabel("Book Management", JLabel.CENTER);
        headerLabel.setFont(new Font("Serif", Font.BOLD, 26));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(headerLabel, BorderLayout.NORTH);

        // Table Setup
        String[] columnNames = {"ID", "Title", "Author", "Genre", "Price", "ISBN", "Stock"};
        tableModel = new DefaultTableModel(columnNames, 0);
        booksTable = new JTable(tableModel);

        // Table Styling
        booksTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        booksTable.setRowHeight(25);
        booksTable.setGridColor(new Color(200, 200, 200));
        booksTable.setShowVerticalLines(true);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        booksTable.getTableHeader().setBackground(new Color(29, 104, 144)); // Steel Blue
        booksTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(booksTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Books List"));
        add(scrollPane, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        addButton = createStyledButton("Add Book");
        updateButton = createStyledButton("Update Book");
        deleteButton = createStyledButton("Delete Book");
        refreshButton = createStyledButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load Books on Startup
        loadBooks();

        // Button Actions
        addButton.addActionListener(e -> openAddBookDialog());
        updateButton.addActionListener(e -> openUpdateBookDialog());
        deleteButton.addActionListener(e -> deleteSelectedBook());
        refreshButton.addActionListener(e -> loadBooks());
    }

    // Helper Method to Create Styled Buttons
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(29, 104, 144));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    // Method to Load Books from Database
    private void loadBooks() {
        tableModel.setRowCount(0); // Clear current table data
        String query = "SELECT * FROM books";

        try (PreparedStatement stmt = connection.prepareStatement(query); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Object[] row = {
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("genre"),
                        "$" + rs.getDouble("price"), // Adding the dollar sign when displaying
                        rs.getString("isbn"),
                        rs.getInt("stock")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Open Add Book Dialog
    private void openAddBookDialog() {
        BookDialog dialog = new BookDialog(this, "Add New Book", null);
        dialog.setVisible(true);
        if (dialog.isSucceeded()) {
            Book book = dialog.getBookData();
            addBookToDatabase(book); // Add book to the database
            loadBooks(); // Refresh the table
        }
    }

    // Add New Book to Database
    private void addBookToDatabase(Book book) {
        String query = "INSERT INTO books (title, author, genre, price, isbn, stock) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getGenre());
            stmt.setDouble(4, parsePrice(book.getPrice())); // Convert price to double
            stmt.setString(5, book.getIsbn());
            stmt.setInt(6, book.getStock());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Open Update Book Dialog
    private void openUpdateBookDialog() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow != -1) {
            // Retrieve current book details
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            String title = (String) tableModel.getValueAt(selectedRow, 1);
            String author = (String) tableModel.getValueAt(selectedRow, 2);
            String genre = (String) tableModel.getValueAt(selectedRow, 3);
            String price = (String) tableModel.getValueAt(selectedRow, 4); // Price includes dollar sign
            String isbn = (String) tableModel.getValueAt(selectedRow, 5);
            int stock = (int) tableModel.getValueAt(selectedRow, 6);

            Book book = new Book(id, title, author, genre, price, isbn, stock);
            BookDialog dialog = new BookDialog(this, "Update Book", book);
            dialog.setVisible(true);

            if (dialog.isSucceeded()) {
                // Get updated book from dialog
                Book updatedBook = dialog.getBookData();
                updatedBook.setId(id); // Ensure ID remains consistent
                updateBookInDatabase(updatedBook);
                loadBooks(); // Refresh the table
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a book to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Update Book in Database
    private void updateBookInDatabase(Book book) {
        String query = "UPDATE books SET title = ?, author = ?, genre = ?, price = ?, isbn = ?, stock = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getGenre());
            stmt.setDouble(4, parsePrice(book.getPrice())); // Convert price to double
            stmt.setString(5, book.getIsbn());
            stmt.setInt(6, book.getStock());
            stmt.setInt(7, book.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Delete Selected Book
    private void deleteSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow != -1) {
            int bookId = (int) tableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete the selected book?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                deleteBookFromDatabase(bookId);
                loadBooks(); // Refresh the table
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a book to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Delete Book from Database
    private void deleteBookFromDatabase(int bookId) {
        String query = "DELETE FROM books WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, bookId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Helper method to convert price with or without dollar sign to double
    private double parsePrice(String price) {
        price = price.replace("$", "").trim(); // Remove any dollar sign
        return Double.parseDouble(price);
    }
}
