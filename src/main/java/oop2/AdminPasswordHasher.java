package oop2;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
import java.util.Scanner;

public class AdminPasswordHasher {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the admin password: ");
        String password = scanner.nextLine();

        Argon2 argon2 = Argon2Factory.create();

        char[] passwordChars = password.toCharArray();
        String hashedPassword = argon2.hash(2, 65536, 1, passwordChars);

        System.out.println("Hashed Admin Password: " + hashedPassword);

        java.util.Arrays.fill(passwordChars, ' ');
    }
}