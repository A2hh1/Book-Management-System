package oop2;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.awt.geom.Ellipse2D;

public class UserDashboard extends JFrame {
    private String username;

    public UserDashboard(String username) {
        this.username = username;

        // Frame setup
        setTitle("User Dashboard - Welcome " + username);
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header Panel with Welcome and Profile Photo
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel headerLabel = new JLabel("Welcome, " + username + "!", JLabel.LEFT);
        headerLabel.setFont(new Font("Serif", Font.BOLD, 24));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create a circular profile photo
        JLabel profilePhoto = new JLabel();
        ImageIcon profileIcon = new ImageIcon("Profile.jpg");
        profilePhoto.setIcon(getCircularIcon(profileIcon));
        profilePhoto.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Make profile photo clickable
        profilePhoto.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                ProfilePage profilePage = new ProfilePage(username);
                profilePage.setVisible(true);
            }
        });

        headerPanel.add(headerLabel, BorderLayout.WEST);
        headerPanel.add(profilePhoto, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Main Button Panel
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton catalogButton = new JButton("View Catalog");
        JButton cartButton = new JButton("View Cart");
        JButton orderHistoryButton = new JButton("Order History");
        JButton wishlistButton = new JButton("Wishlist");

        // Add tooltips
        catalogButton.setToolTipText("Browse and select books from the catalog.");
        cartButton.setToolTipText("View items in your shopping cart.");
        orderHistoryButton.setToolTipText("Review your past orders.");
        wishlistButton.setToolTipText("Check your saved books in the wishlist.");

        // Add icons (optional, placeholder for now)
        catalogButton.setIcon(UIManager.getIcon("FileView.directoryIcon"));
        cartButton.setIcon(UIManager.getIcon("FileView.fileIcon"));
        orderHistoryButton.setIcon(UIManager.getIcon("FileView.hardDriveIcon"));
        wishlistButton.setIcon(UIManager.getIcon("FileChooser.detailsViewIcon"));

        // Style buttons
        JButton[] buttons = {catalogButton, cartButton, orderHistoryButton, wishlistButton};
        for (JButton button : buttons) {
            button.setFont(new Font("Arial", Font.PLAIN, 16));
            button.setFocusPainted(false);
            button.setBackground(new Color(29, 104, 144));
            button.setForeground(Color.WHITE);
        }

        buttonPanel.add(catalogButton);
        buttonPanel.add(cartButton);
        buttonPanel.add(orderHistoryButton);
        buttonPanel.add(wishlistButton);

        add(buttonPanel, BorderLayout.CENTER);

        // Footer
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.PLAIN, 14));
        logoutButton.setBackground(new Color(220, 20, 60)); // Crimson
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);

        footerPanel.add(logoutButton);
        add(footerPanel, BorderLayout.SOUTH);

        // Button Actions
        catalogButton.addActionListener(e -> {
            CatalogPage catalogPage = new CatalogPage(username);
            catalogPage.setVisible(true);
        });

        cartButton.addActionListener(e -> {
            CartPage cartPage = new CartPage(username);
            cartPage.setVisible(true);
        });

        orderHistoryButton.addActionListener(e -> {
            OrderHistoryPage orderHistoryPage = new OrderHistoryPage(username);
            orderHistoryPage.setVisible(true);
        });

        wishlistButton.addActionListener(e -> {
            WishlistPage wishlistPage = new WishlistPage(username);
            wishlistPage.setVisible(true);
        });

        logoutButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "You have been logged out.");
            dispose();
        });
    }

    private ImageIcon getCircularIcon(ImageIcon originalIcon) {
        int diameter = 50;
        Image image = originalIcon.getImage();
        Image resizedImage = image.getScaledInstance(diameter, diameter, Image.SCALE_SMOOTH);
        BufferedImage circularImage = new BufferedImage(diameter, diameter, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = circularImage.createGraphics();
        g.setClip(new Ellipse2D.Double(0, 0, diameter, diameter));
        g.drawImage(resizedImage, 0, 0, null);
        g.dispose();

        return new ImageIcon(circularImage);
    }
}
