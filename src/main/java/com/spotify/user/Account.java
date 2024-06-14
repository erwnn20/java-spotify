package com.spotify.user;


import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Playlist;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class Account {
    private String name;
    private String email;
    private String password;

    private static final List<Account> list = new ArrayList<>(); // switch to set
    private static final String defaultPassword = "123";

    public Account() {
        list.add(this);
    }

    public Account(boolean isActive) {
        if (isActive) list.add(this);
    }

    protected Account(String name, String email, String password) {
        this.name = name;
        this.email = email != null && !email.isEmpty() ? email : formatEmail(name);
        this.password = !password.isEmpty() ? password : defaultPassword;

        list.add(this);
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

    public static List<Account> getList() {
        return Account.list;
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

    public String toStringFull() {
        return this.getClass().getSimpleName() + " : " + getName() + '\n' +
                "E-mail : " + getEmail() + '\n';
    }

    //

    public boolean getRight(Playlist playlist) {
        return (this.equals(playlist.getOwner()) || playlist.getCollaborators().contains(this) || this instanceof Admin);
    }

    public boolean getRight(Album album) {
        return (this.equals(album.getOwner()) || this instanceof Admin);
    }

    public boolean getRight(Class<Music> musicClass) {
        return (this instanceof Admin || this instanceof Artist);
    }

    public boolean getRight(Account account) {
        return (this.equals(account) || this instanceof Admin);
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
        } while (checkUsernameFormat(username));

        String password;
        do {
            System.out.print("Password : ");
            Scanner scanner = new Scanner(System.in);
            password = scanner.nextLine();
        } while (checkPasswordFormat(password));

        String email = formatEmail(username);

        return new HashMap<>(Map.of("username", username, "password", password, "email", email));
    }

    protected static boolean checkUsernameFormat(String username) {
        if (username == null || username.isEmpty()) return true;
        for (Account account : list) {
            if (account.getName().equals(username)) {
                System.out.println("Username already exists\n");
                return true;
            }
        }
        return false;
    }

    protected static String formatEmail(String username) {
        return (!username.isEmpty() ? username : "default") + "@spotify.com";
    }

    protected static boolean checkEmailFormat(String email) {
        if (email == null || email.isEmpty()) return true;

        final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

        Matcher matcher = EMAIL_PATTERN.matcher(email);
        if (!matcher.matches()) System.out.println("Invalid email format");
        return !matcher.matches();
    }

    protected static boolean checkPasswordFormat(String password) {
        if (password == null || password.isEmpty()) return true;
        /**/
        return false;
    }

    public static Account connectSelect() {
        Account account = null;

        do {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Select an Account ?");
            for (int i = 0; i < list.size(); i++) {
                System.out.println("\t" + (i + 1) + " : " + list.get(i) + " (" + list.get(i).getClass().getSimpleName() + ")");
            }
            System.out.print("-> ");

            int index = -1;
            try {
                index = scanner.nextInt() - 1;

                if (index < 0 || index >= list.size())
                    System.out.println("Please enter a valid index, between 1 and " + list.size());

            } catch (InputMismatchException _) {
                System.out.println("please enter a valid index, between 1 and " + list.size());
            } finally {
                System.out.println();
                if (0 <= index && index < list.size()) account = list.get(index);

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
                System.out.println("Connected to " + this.getName());
                return this;
            } else {
                System.out.println("Incorrect password, " + attemptsLimit + " attempts left");
            }
        }
        System.out.println("Account connection aborted");
        return null;
    }

    public abstract void modify();

    protected void changeName() {
        String newUser;
        do {
            System.out.println("Current user name : " + this.getName());
            System.out.print("Enter new user name : ");

            Scanner input = new Scanner(System.in);
            newUser = input.nextLine();

            System.out.println();
        } while (checkUsernameFormat(newUser));
        this.setName(newUser);
    }

    protected void changeEmail() {
        String newEmail;
        do {
            System.out.println("Current email : " + this.getEmail());
            System.out.print("Enter new email address : ");

            Scanner input = new Scanner(System.in);
            newEmail = input.nextLine();

            System.out.println();
        } while (checkEmailFormat(newEmail));
        this.setEmail(newEmail);
    }

    protected void changePassword() {
        boolean switchPassword = false;
        for (int attemptsRemaining = 3; attemptsRemaining > 0; attemptsRemaining--) {
            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter current password (enter '//forget' if you forget it) : ");
            String password = scanner.nextLine();

            if (password.equals("//forget") || password.equals(this.getPassword())) {
                switchPassword = true;
                break;
            } else System.out.println("Invalid password, " + (attemptsRemaining) + " remaining attempts\n");
        }

        if (switchPassword) {
            do {
                Scanner scanner = new Scanner(System.in);
                System.out.print("Enter new password : ");
                this.setPassword(scanner.nextLine());
            } while (checkPasswordFormat(this.getPassword()));
        } else System.out.println("Change password failed");
    }

}
