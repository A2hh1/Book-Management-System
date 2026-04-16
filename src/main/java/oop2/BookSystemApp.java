package oop2;

public class BookSystemApp {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            LoginScreen loginScreen = new LoginScreen();
            loginScreen.setVisible(true);
            loginScreen.setSize(400, 310);
        });
    }
}