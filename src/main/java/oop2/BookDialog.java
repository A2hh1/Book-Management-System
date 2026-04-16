package oop2;

import javax.swing.*;
import java.awt.*;

public class BookDialog extends JDialog {
    private JTextField titleField, authorField, genreField, priceField, isbnField, stockField;
    private JButton okButton, cancelButton;
    private boolean succeeded;
    private Book book;

    public BookDialog(JFrame parent, String title, Book book) {
        super(parent, title, true);
        this.book = book;
        this.succeeded = false;

        setSize(400, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Title:"));
        titleField = new JTextField(book != null ? book.getTitle() : "");
        formPanel.add(titleField);

        formPanel.add(new JLabel("Author:"));
        authorField = new JTextField(book != null ? book.getAuthor() : "");
        formPanel.add(authorField);

        formPanel.add(new JLabel("Genre:"));
        genreField = new JTextField(book != null ? book.getGenre() : "");
        formPanel.add(genreField);

        formPanel.add(new JLabel("Price:"));
        priceField = new JTextField(book != null ? book.getPrice().replace("$", "") : "");
        formPanel.add(priceField);

        formPanel.add(new JLabel("ISBN:"));
        isbnField = new JTextField(book != null ? book.getIsbn() : "");
        formPanel.add(isbnField);

        formPanel.add(new JLabel("Stock:"));
        stockField = new JTextField(book != null ? String.valueOf(book.getStock()) : "");
        formPanel.add(stockField);

        add(formPanel, BorderLayout.CENTER);

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        okButton = createStyledButton("OK");
        cancelButton = createStyledButton("Cancel");

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Button Actions
        okButton.addActionListener(e -> {
            if (validateInputs()) {
                this.book = new Book(
                        book != null ? book.getId() : -1, // Keep existing ID if updating
                        titleField.getText().trim(),
                        authorField.getText().trim(),
                        genreField.getText().trim(),
                        priceField.getText().trim(),
                        isbnField.getText().trim(),
                        Integer.parseInt(stockField.getText().trim())
                );
                succeeded = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Please fill all fields with valid data.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dispose());
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(new Color(29, 104, 144));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private boolean validateInputs() {
        try {
            if (titleField.getText().trim().isEmpty() ||
                    authorField.getText().trim().isEmpty() ||
                    genreField.getText().trim().isEmpty() ||
                    isbnField.getText().trim().isEmpty()) {
                return false;
            }
            Double.parseDouble(priceField.getText().trim());
            Integer.parseInt(stockField.getText().trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public Book getBookData() {
        return book;
    }
}
