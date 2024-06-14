package com.spotify.user;

import java.util.Map;
import java.util.Scanner;

public class Admin extends Account {
    private static final String password = "admin";

    public static String password() {
        return Admin.password;
    }

    public Admin() {
        super();
    }

    // for temporary admin
    public Admin(boolean isActive) {
        super(isActive);
    }

    public Admin(String name, String email, String password) {
        super(name, email, password);
    }

    //

    public static Admin create() {
        System.out.println("Creating new admin");

        Map<String, String> accountInfo = Account.accountInfo();

        for (int attemptsLimit = 2; attemptsLimit >= 0; attemptsLimit--) {
            System.out.print("Admin password : ");
            Scanner scanner = new Scanner(System.in);
            String adminPassword = scanner.nextLine();

            if (adminPassword.equals(Admin.password())) {
                System.out.println("New admin created : " + accountInfo.get("username"));
                return new Admin(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"));
            } else {
                System.out.println("Incorrect password, " + attemptsLimit + " attempts left");
            }
        }
        System.out.println("Account creation aborted");

        return null;
    }

    @Override
    public void modify() {

    }
}
