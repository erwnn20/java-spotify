package com.spotify.user;


import com.spotify.music.Playlist;

import java.util.*;

public abstract class Account {
    private String name;
    private String email;
    private String password;

    private static List<Account> accounts = new ArrayList<>();
    private static final String defaultPassword = "123";

    public Account() {
        accounts.add(this);
    }

    public Account(boolean isActive) {
        if (isActive) accounts.add(this);
    }

    protected Account(String name, String email, String password) {
        this.name = name;
        this.email = email != null && !email.isEmpty() ? email : formatEmail(name);
        this.password = !password.isEmpty() ? password : defaultPassword;

        accounts.add(this);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public static List<Account> getAccounts() {
        return accounts;
    }

    public static void setAccounts(List<Account> accounts) {
        Account.accounts = accounts;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return Objects.equals(getName(), account.getName()) && Objects.equals(getEmail(), account.getEmail()) && Objects.equals(getPassword(), account.getPassword());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getEmail(), getPassword());
    }

    @Override
    public String toString() {
        return getName();
    }

    //

    public boolean getRight(Playlist playlist) {
        return (this.equals(playlist.getOwner()) || playlist.getCollaborators().contains(this) || this instanceof Admin);
    }

    public boolean getRight(Account account) {
        return (this.equals(account) || this instanceof Admin);
    }

    public String toStringFull() {
        return "Admin : " + getName() + '\n' +
                "E-mail : " + getEmail() + '\n';
    }

    public static Account create() {
        System.out.println("Creating new account");

        Map<String, Class<?>> classes = Map.of("admin", Admin.class, "artist", Artist.class, "user", User.class);
        List<String> classList = List.of("admin", "artist", "user");
        Class<?> userClass = null;

        do {
            Scanner scanner = new Scanner(System.in);
            System.out.println("What type of user do you want to create ?");
            for (int i = 0; i < classList.size(); i++) {
                System.out.println("\t" + (i + 1) + " : " + classList.get(i));
            }
            System.out.print("-> ");

            int index = -1;
            try {
                index = scanner.nextInt() - 1;

                if (index < 0 || index >= classList.size())
                    System.out.println("Please enter a valid index, between 1 and " + classList.size());

            } catch (InputMismatchException _) {
                System.out.println("please enter a valid index, between 1 and " + classList.size());
            } finally {
                System.out.println();
                if (0 <= index && index < classList.size()) userClass = classes.get(classList.get(index));

            }
        } while (userClass == null);

        if (userClass == Admin.class) {
            return Admin.create();
        } else if (userClass == Artist.class) {
            return Artist.create();
        } else if (userClass == User.class) {
            return User.create();
        }

        return null;
    }

    protected static Map<String, String> accountInfo() {
        String username;
        do {
            System.out.print("Username : ");
            Scanner scanner = new Scanner(System.in);
            username = scanner.nextLine();
        } while (!checkUsernameFormat(username));

        String password;
        do {
            System.out.print("Password : ");
            Scanner scanner = new Scanner(System.in);
            password = scanner.nextLine();
        } while (!checkPasswordFormat(password));

        String email = formatEmail(username);

        return new HashMap<>(Map.of("username", username, "password", password, "email", email));
    }

    protected static boolean checkUsernameFormat(String username) {
        if (username == null || username.isEmpty()) return false;
        for (Account account : accounts) {
            if (account.getName().equals(username)) {
                System.out.println("Username already exists\n");
                return false;
            }
        }
        return true;
    }

    protected static String formatEmail(String username) {
        return (!username.isEmpty() ? username : "default") + "@spotify.com";
    }

    protected static boolean checkPasswordFormat(String password) {
        if (password == null || password.isEmpty()) return false;
        /**/
        return true;
    }

    public static Account connectSelect() {
        Account account = null;

        do {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Select an Account ?");
            for (int i = 0; i < accounts.size(); i++) {
                System.out.println("\t" + (i + 1) + " : " + accounts.get(i) +" (" + accounts.get(i).getClass().getSimpleName() + ")");
            }
            System.out.print("-> ");

            int index = -1;
            try {
                index = scanner.nextInt() - 1;

                if (index < 0 || index >= accounts.size())
                    System.out.println("Please enter a valid index, between 1 and " + accounts.size());

            } catch (InputMismatchException _) {
                System.out.println("please enter a valid index, between 1 and " + accounts.size());
            } finally {
                System.out.println();
                if (0 <= index && index < accounts.size()) account = accounts.get(index);

            }
        } while (account == null);

        return account.connect();
    }

    private Account connect() {
        for (int attemptsLimit = 2; attemptsLimit >= 0; attemptsLimit--) {
            System.out.print("Password : ");
            Scanner scanner = new Scanner(System.in);
            String password = scanner.nextLine();

            if (password.equals(this.getPassword())) {
                System.out.println("Connected to " + this.getName() + "\n");
                return this;
            } else {
                System.out.println("Incorrect password, " + attemptsLimit + " attempts left");
            }
        }
        System.out.println("Account creation aborted\n");
        return null;
    }

}
