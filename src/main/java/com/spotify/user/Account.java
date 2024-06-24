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

/**
 * Abstract class representing an account with basic information such as name, email, and password.
 * This class serves as a base for creating specific types of accounts.
 */
public abstract class Account {
    private int id = -1;
    private String name;
    private String email;
    private String password;

    private static final List<Account> list = new ArrayList<>();
    private static final String defaultPassword = "12345";

    /**
     * Default constructor for an account and adds it to the list of accounts.
     */
    public Account() {
        list.add(this);
    }

    /**
     * Constructs an account and adds it to the list of accounts if isActive is {@code true}.
     *
     * @param isActive {@code true} if the account should be active and added to the list, {@code false} otherwise
     */
    public Account(boolean isActive) {
        if (isActive) list.add(this);
    }

    /**
     * Constructs an account with specified name, email, and password, and adds it to the list of accounts.
     *
     * @param name     the name of the account
     * @param email    the email associated with the account
     * @param password the password for the account
     */
    protected Account(@NotNull String name, String email, String password) {
        list.add(this);
        this.setId(Account.getList().size());

        this.setName(name);
        this.setEmail(email);
        this.setPassword(password);
    }

    /**
     * @return the ID of the account
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the account.
     * <p>
     * <b>Warning:</b> Manually setting the ID of the account can create conflicts with other accounts.
     * Ensure that the ID is unique to avoid unexpected behavior.
     * </p>
     *
     * @param id the unique identifier to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return the name of the account
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the account.
     *
     * @param name the name to set for the account
     */
    public void setName(@NotNull String name) {
        this.name = name;
    }

    /**
     * @return the email associated with the account
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email associated with the account. If the provided email is null or empty,
     * a default email format based on the account's name is set.
     *
     * @param email the email to set for the account
     */
    public void setEmail(String email) {
        this.email = email != null && !email.isEmpty() ? email : formatDefaultEmail(this.getName());
    }

    /**
     * @return the password of the account
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password for the account. If the provided password is null or empty,
     * a default password is set.
     *
     * @param password the password to set for the account
     */
    public void setPassword(String password) {
        this.password = password != null && !password.isEmpty() ? password : defaultPassword;
    }

    /**
     * @return the list of all accounts
     */
    public static List<Account> getList() {
        return Account.list;
    }

    /**
     * Compares this account with the specified object for equality.
     * Returns {@code true} if the given object is also an {@link Account} and both accounts have the same name,
     * email, and password; {@code false} otherwise.
     *
     * @param o the object to compare with this account
     * @return {@code true} if the objects are equal, {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return getId() == account.getId() && Objects.equals(getName(), account.getName()) && Objects.equals(getEmail(), account.getEmail()) && Objects.equals(getPassword(), account.getPassword());
    }

    /**
     * Returns a hash code value for the account based on its name, email, and password.
     * This method is overridden to ensure that equal accounts have the same hash code.
     *
     * @return a hash code value for this account
     */
    @Override
    public int hashCode() {
        return Objects.hash(getId(), getName(), getEmail(), getPassword());
    }

    // format methods

    /**
     * Returns a string representation of the account.
     * <p>
     * Example of output:
     * <pre>{@code
     * John Doe
     * }</pre>
     * </p>
     *
     * @return the name of the account
     */
    @Override
    public String toString() {
        return this.getName();
    }

    /**
     * Returns a detailed string representation of the account.
     * <p>
     * Example of output:
     * <pre>{@code
     * User : John Doe
     * E-mail : john.doe@example.com
     * }</pre>
     * </p>
     *
     * @return a detailed string containing the class name, name, and email of the account
     */
    public String toStringFull() {
        return this.getClass().getSimpleName() + " : " + this.getName() + '\n' +
                "E-mail : " + this.getEmail() + '\n';
    }

    // utils methods

    /**
     * Creates a new account based on user input.
     * <p>
     * Displays a menu to select the type of user to create ({@link Admin}, {@link Artist}, {@link User}).
     * </p>
     *
     * @return the newly created {@link Account} or {@code null} if creation fails
     */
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

    /**
     * Connects to the account using the password verification process.
     *
     * @return the connected {@link Account} or {@code null} if connection fails
     */
    private @Nullable Account connect() {
        for (int attemptsLimit = 2; attemptsLimit >= 0; attemptsLimit--) {
            System.out.print("Password : ");
            Scanner scanner = new Scanner(System.in);
            String password = scanner.nextLine();

            if (password.equals(this.getPassword())) {
                System.out.println("Connected to " + this.getName() + '\n');
                return this;
            }
            System.out.println("Incorrect password, " + attemptsLimit + " attempts left");
            if (attemptsLimit > 0) System.out.println();
        }
        System.out.println("Account connection aborted\n");
        return null;
    }

    /**
     * Abstract method to modify the account.
     */
    public abstract void modify();

    /**
     * Changes the name of the account.
     */
    protected void changeName() {
        String newUser;
        do {
            System.out.println("Current user name : " + this.getName());
            System.out.print("Enter new user name : ");

            Scanner input = new Scanner(System.in);
            newUser = input.nextLine();
        } while (checkUsernameFormat(newUser));
        this.setName(newUser);
        System.out.println();
    }

    /**
     * Changes the email address of the account.
     */
    protected void changeEmail() {
        String newEmail;
        do {
            System.out.println("Current email : " + this.getEmail());
            System.out.print("Enter new email address : ");

            Scanner input = new Scanner(System.in);
            newEmail = input.nextLine();
        } while (checkEmailFormat(newEmail));
        this.setEmail(newEmail);
        System.out.println();
    }

    /**
     * Changes the password of the account after verifying the current password.
     * <p>
     * Ask the current password before.
     * </p>
     */
    protected void changePassword() {
        boolean switchPassword = false;
        for (int attemptsRemaining = 2; attemptsRemaining >= 0; attemptsRemaining--) {
            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter current password (enter '//forget' if you forget it) : ");
            String password = scanner.nextLine();

            if (password.equals("//forget") || password.equals(this.getPassword())) {
                switchPassword = true;
                break;
            } else System.out.println("Invalid password, " + attemptsRemaining + " remaining attempts");
            if (attemptsRemaining > 0) System.out.println();
        }

        if (switchPassword) {
            do {
                Scanner scanner = new Scanner(System.in);
                System.out.print("Enter new password : ");
                this.setPassword(scanner.nextLine());
            } while (checkPasswordFormat(this.getPassword()));
        } else System.out.println("Change password failed");
        System.out.println();
    }

    // static methods

    /**
     * Retrieves account information from user input.
     * <p>
     * Prompts the user to enter a username, password, and email address. Each input
     * is validated against predefined format checks before accepting it. If any input
     * does not meet the format requirements, the user is prompted to re-enter the value.
     * </p>
     *
     * @return a new {@code Map<String, String>} containing the validated username, password,
     * and email address entered by the user
     */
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

    /**
     * Checks if the provided username meets the required format and uniqueness criteria.
     * Returns {@code true} if the username is null, empty, or already exists; {@code false} otherwise.
     *
     * @param username the username to be checked
     * @return {@code true} if username is incorrect {@code false} otherwise
     */
    protected static boolean checkUsernameFormat(String username) {
        if (username == null || username.isEmpty()) {
            System.out.println("Incorrect new username\n");
            return true;
        }
        for (Account account : Account.getList())
            if (account.getName().equals(username)) {
                System.out.println("Username already exists\n");
                return true;
            }
        return false;
    }

    /**
     * Checks if the given password meets the specified criteria.
     * <p>
     * The password must:
     * <ul>
     *   <li>Be at least 5 characters long</li>
     *   <li>Contain at least one letter (either lowercase or uppercase)</li>
     *   <li>Contain at least one digit</li>
     * </ul>
     * </p>
     *
     * @param password the password to check
     * @return {@code true} if password is incorrect, {@code false} otherwise
     */
    protected static boolean checkPasswordFormat(String password) {
        if (password == null || password.length() < 5) {
            System.out.println("Incorrect new password\n");
            return true;
        }

        boolean hasLetter = false;
        boolean hasDigit = false;

        for (char ch : password.toCharArray()) {
            if (Character.isLetter(ch)) hasLetter = true;
            if (Character.isDigit(ch)) hasDigit = true;
            if (hasLetter && hasDigit) return false;
        }
        System.out.println("Incorrect new password\n");
        return true;
    }

    /**
     * Checks if the provided email address meets the required format criteria.
     * <p>
     * This method verifies whether the email address is not null, not empty, and matches
     * the specified regular expression pattern for a basic email format.
     * </p>
     * <p>
     * The email format checked by this method must adhere to the pattern:
     * <pre>{@code "^[a-zA-Z0-9._-]+@[a-zA-Z]+\\.(com|fr)$"}</pre>
     * This pattern ensures that the email address:
     * - Starts with one or more alphanumeric characters, dots, underscores, or dashes before the '@' symbol.
     * - Follows with one or more alphabetic characters for the domain.
     * - Ends with either ".com" or ".fr".
     * </p>
     * <p>
     * {@code true} if the email is null, empty, or does not match the required format, @code false} otherwise
     * </p>
     *
     * @param email the email address to be checked
     * @return {@code true} if email is incorrect, {@code false} otherwise
     */
    protected static boolean checkEmailFormat(String email) {
        final String EMAIL_REGEX = "^[a-zA-Z0-9._-]+@[a-zA-Z]+\\.(com|fr)$";
        final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

        Matcher matcher = EMAIL_PATTERN.matcher(email);
        if (!matcher.matches()) System.out.println("Invalid email format\n");
        return !matcher.matches();
    }

    /**
     * Formats a default email address based on the provided username.
     * <p>
     * This method generates a default email address using the following rules: <br>
     * - If the provided username is not empty, it converts it to lowercase and replaces spaces with underscores. <br>
     * - If the username is empty or null, it defaults to "default@spotify.com".
     * </p>
     *
     * @param username the username to use for generating the default email address
     * @return a formatted default email address based on the username
     * @throws NullPointerException if {@code username} is {@code null}
     */
    @Contract(pure = true)
    protected static @NotNull String formatDefaultEmail(@NotNull String username) {
        return (!username.isEmpty() ? username.toLowerCase().replace(' ', '_') : "default") + "@spotify.com";
    }

    /**
     * Prompts the user to select an account from the list and connects to it by calling its {@link Account#connect()} method.
     *
     * @return the connected {@link Account} object selected by the user, or {@code null} if connection fails
     */
    public static Account connectSelect() {
        Action action = new Action("Select an Account :");
        for (Account account : getList()) action.add(account + " (" + account.getClass().getSimpleName() + ")");
        int index = action.select();

        return getList().get(index).connect();
    }

    /**
     * Gets a {@link Account} by its ID.
     *
     * @param id the ID of the account wanted
     * @return the {@link Account} object with the specified ID, or {@code null} if not found
     */
    public static @Nullable Account getById(int id) {
        for (Account account : getList())
            if (account.getId() == id) return account;
        return null;
    }

    // right methods

    /**
     * Checks if the account has rights to access or modify the given playlist.
     * <p>
     * An account has rights to a playlist if it is the owner of the playlist,
     * a collaborator on the playlist, or an instance of {@link Admin}.
     * </p>
     *
     * @param playlist the {@link Playlist} to check rights for
     * @throws AccountRightException if the account does not have rights to the playlist
     */
    public void hasPlaylistRight(@NotNull Playlist playlist) throws AccountRightException {
        if (!(this.equals(playlist.owner()) || playlist.collaborators().contains(this) || this instanceof Admin))
            throw new AccountRightException(this + " does not have rights to access or modify the playlist " + playlist + ".");
    }

    /**
     * Checks if the account has rights to access or modify the given album.
     * <p>
     * An account has rights to an album if it is the owner of the album or an instance of {@link Admin}.
     * </p>
     *
     * @param album the {@link Album} to check rights for
     * @throws AccountRightException if the account does not have rights to the album
     */
    public void hasAlbumRight(@NotNull Album album) throws AccountRightException {
        if (!(this.equals(album.owner()) || this instanceof Admin))
            throw new AccountRightException(this + " does not have rights to access or modify the album " + album + ".");
    }

    /**
     * Checks if the account has rights to access or modify the given account.
     * <p>
     * An account has rights to another account if it is the same account or an instance of Admin.
     * </p>
     *
     * @param account the {@link Account} to check rights for
     * @throws AccountRightException if the account does not have rights to the other account
     */
    public void hasAccountRight(Account account) throws AccountRightException {
        if (!(this.equals(account) || this instanceof Admin))
            throw new AccountRightException(this + " does not have rights to access or modify the account " + account + ".");
    }

    /**
     * Checks if the account has rights to access or modify {@link com.spotify.music.Music}.
     * <p>
     * An account has music rights if it is an instance of {@link Admin} or {@link Artist}.
     * </p>
     *
     * @throws AccountRightException if the account does not have music rights
     */
    public void hasMusicRight() throws AccountRightException {
        if (!(this instanceof Admin || this instanceof Artist))
            throw new AccountRightException(this + " does not have rights to access, create or modify musics.");
    }

    /**
     * Checks if the account has {@link Admin} rights
     *
     * @throws AccountRightException if the account is not an instance of {@link Admin}
     */
    public void hasAdminRight() throws AccountRightException {
        if (!(this instanceof Admin))
            throw new AccountRightException(this + " does not have admin rights.");

    }

}
