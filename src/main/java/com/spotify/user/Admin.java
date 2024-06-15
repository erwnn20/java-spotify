package com.spotify.user;

import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Scanner;

public class Admin extends Account {
    private static final String password = "admin";

    public Admin() {
        super();
    }

    public Admin(boolean isActive) {
        super(isActive);
    } // for temporary admin

    public Admin(String name, String email, String password) {
        super(name, email, password);
    }

    // format methods


    // utils methods

    @Override
    public void modify() {

    }

    // static methods

    public static String password() {
        return Admin.password;
    }

    public static @Nullable Admin create() {
        System.out.println("Creating new admin");

        for (int attemptsLimit = 2; attemptsLimit >= 0; attemptsLimit--) {
            System.out.print("Admin password : ");
            Scanner scanner = new Scanner(System.in);
            String adminPassword = scanner.nextLine();

            if (adminPassword.equals(Admin.password())) {
                Map<String, String> accountInfo = Account.accountInfo();
                System.out.println("New admin created : " + accountInfo.get("username"));
                return new Admin(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"));
            } else System.out.println("Incorrect password, " + attemptsLimit + " attempts left");
        }
        System.out.println("Account creation aborted");
        return null;
    }

}
