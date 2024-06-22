package com.spotify.user;

import com.spotify.music.Album;
import com.spotify.music.Playlist;
import com.spotify.util.Action;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class Account {
    private int id = -1;
    private String name;
    private String email;
    private String password;

    private static final List<Account> list = new ArrayList<>(); // switch to set
    private static final String defaultPassword = "12345";

    public Account() {
        list.add(this);
    }

    public Account(boolean isActive) {
        if (isActive) list.add(this);
    }

    protected Account(@NotNull String name, String email, String password) {
        this.setName(name);
        this.setEmail(email);
        this.setPassword(password);

        list.add(this);
        this.setId(Account.getList().size());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(@NotNull String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null && !email.isEmpty() ? email : formatDefaultEmail(this.getName());
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password != null && !password.isEmpty() ? password : defaultPassword;
    }

    public static List<Account> getList() {
        return Account.list;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return getId() == account.getId() && Objects.equals(getName(), account.getName()) && Objects.equals(getEmail(), account.getEmail()) && Objects.equals(getPassword(), account.getPassword());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getName(), getEmail(), getPassword());
    }

    // format methods

    @Override
    public String toString() {
        return this.getName();
    }

    public String toStringFull() {
        return this.getClass().getSimpleName() + " : " + this.getName() + '\n' +
                "E-mail : " + this.getEmail() + '\n';
    }

    // utils methods

    public static @Nullable Account create() {
        System.out.println("Creating new account");

        Action action = new Action("What type of user do you want to create ?",
                List.of("Admin", "Artist", "User"));
        int index = action.select();

        return switch (index) {
            case 0 -> Admin.create();
            case 1 -> Artist.create(new Admin(false));
            case 2 -> User.create(new Admin(false));
            default -> null;
        };
    }

    private @Nullable Account connect() {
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

    // static methods

    @Contract(" -> new")
    protected static @NotNull Map<String, String> accountInfo() {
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

        String email;
        do {
            System.out.print("Email : ");
            Scanner scanner = new Scanner(System.in);
            email = scanner.nextLine();
        } while (checkEmailFormat(email));

        return new HashMap<>(Map.of("username", username, "password", password, "email", email));
    }

    protected static boolean checkUsernameFormat(String username) {
        if (username == null || username.isEmpty()) return true;
        for (Account account : getList())
            if (account.getName().equals(username)) {
                System.out.println("Username already exists");
                return true;
            }
        return false;
    }

    protected static boolean checkPasswordFormat(String password) {
        if (password == null || password.isEmpty()) return true;
        /**/
        return false;
    }

    protected static boolean checkEmailFormat(String email) {
        if (email == null || email.isEmpty()) return true;

        final String EMAIL_REGEX = "^[a-zA-Z0-9._-]+@[a-zA-Z]+\\.(com|fr)$";
        final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

        Matcher matcher = EMAIL_PATTERN.matcher(email);
        if (!matcher.matches()) System.out.println("Invalid email format");
        return !matcher.matches();
    }

    @Contract(pure = true)
    protected static @NotNull String formatDefaultEmail(@NotNull String username) {
        return (!username.isEmpty() ? username.toLowerCase().replace(' ', '_') : "default") + "@spotify.com";
    }

    public static Account connectSelect() {
        Action action = new Action("Select an Account :");
        for (Account account : getList()) action.add(account + " (" + account.getClass().getSimpleName() + ")");
        int index = action.select();

        return getList().get(index).connect();
    }

    public static @Nullable Account getById(int id) {
        for (Account account : getList())
            if (account.getId() == id) return account;
        return null;
    }

    // right methods

    public boolean hasPlaylistRight(@NotNull Playlist playlist) {
        return (this.equals(playlist.owner()) || playlist.collaborators().contains(this) || this instanceof Admin);
    }

    public boolean hasAlbumRight(@NotNull Album album) {
        return (this.equals(album.owner()) || this instanceof Admin);
    }

    public boolean hasAccountRight(Account account) {
        return (this.equals(account) || this instanceof Admin);
    }

    public boolean hasMusicRight() {
        return (this instanceof Admin || this instanceof Artist);
    }

    public boolean hasAdminRight() {
        return this instanceof Admin;
    }

}
