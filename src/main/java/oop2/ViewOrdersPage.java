package oop2;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ViewOrdersPage extends JFrame {
    private JTable ordersTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;

    public ViewOrdersPage() {
        setTitle("View Orders");
        setSize(1000, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top panel for filters
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel filterLabel = new JLabel("Filter by Status:");
        filterLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        String[] statuses = {"All", "Processing", "Shipped", "Delivered"};
        statusFilter = new JComboBox<>(statuses);
        statusFilter.setFont(new Font("Arial", Font.PLAIN, 14));
        JButton refreshButton = new JButton("Apply Filter");

        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshButton.setBackground(new Color(29, 104, 144));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);

        refreshButton.addActionListener(e -> loadOrders());

        topPanel.add(filterLabel);
        topPanel.add(statusFilter);
        topPanel.add(refreshButton);
        add(topPanel, BorderLayout.NORTH);

        // Table setup
        String[] columnNames = {"Order ID", "Customer", "Date", "Total Amount", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0);
        ordersTable = new JTable(tableModel);
        styleTable(ordersTable);
        ordersTable.getTableHeader().setBackground(new Color(29, 104, 144)); // Steel Blue
        ordersTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(ordersTable);
        add(scrollPane, BorderLayout.CENTER);

        // Update status button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton updateStatusButton = new JButton("Update Status");

        updateStatusButton.setFont(new Font("Arial", Font.BOLD, 14));
        updateStatusButton.setBackground(new Color(29, 104, 144));
        updateStatusButton.setForeground(Color.WHITE);
        updateStatusButton.setFocusPainted(false);

        updateStatusButton.addActionListener(e -> updateOrderStatus());
        buttonPanel.add(updateStatusButton);
        add(buttonPanel, BorderLayout.SOUTH);

        loadOrders();
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 240, 240));
                return c;
            }
        });
    }

    private void loadOrders() {
        String selectedStatus = (String) statusFilter.getSelectedItem();
        tableModel.setRowCount(0);

        String query = "SELECT order_id, username, order_date, total_amount, status FROM orders";
        if (!"All".equals(selectedStatus)) {
            query += " WHERE status = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            if (!"All".equals(selectedStatus)) {
                stmt.setString(1, selectedStatus);
            }
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String orderId = rs.getString("order_id");
                String username = rs.getString("username");
                String date = rs.getString("order_date");
                String totalAmount = String.format("$%.2f", rs.getDouble("total_amount"));
                String status = rs.getString("status");
                tableModel.addRow(new Object[]{orderId, username, date, totalAmount, status});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateOrderStatus() {
        int selectedRow = ordersTable.getSelectedRow();
        if (selectedRow != -1) {
            String orderId = (String) tableModel.getValueAt(selectedRow, 0);
            String currentStatus = (String) tableModel.getValueAt(selectedRow, 4);

            String[] statuses = {"Processing", "Shipped", "Delivered"};
            String newStatus = (String) JOptionPane.showInputDialog(this, "Select new status:", "Update Order Status", JOptionPane.QUESTION_MESSAGE, null, statuses, currentStatus);

            if (newStatus != null && !newStatus.equals(currentStatus)) {
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement("UPDATE orders SET status = ? WHERE order_id = ?")) {
                    stmt.setString(1, newStatus);
                    stmt.setString(2, orderId);
                    stmt.executeUpdate();

                    tableModel.setValueAt(newStatus, selectedRow, 4); // Update UI
                    JOptionPane.showMessageDialog(this, "Order status updated successfully.");
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Error updating status: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an order to update.", "No Selection", JOptionPane.ERROR_MESSAGE);
        }
    }
}
