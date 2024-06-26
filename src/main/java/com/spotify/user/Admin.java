package com.spotify.user;

import com.spotify.data.Data;
import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Playlist;
import com.spotify.util.Action;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * The Admin class represents an administrative user in the system.
 * <p>
 * Admin accounts have elevated privileges compared to regular users,
 * allowing them to perform administrative tasks across the application.
 * </p>
 * <p>
 * Admin accounts inherit basic account functionality from the {@link Account} class,
 * including attributes such as name, email, and password.
 * </p>
 */
public class Admin extends Account {
    private static final String password = "admin";

    private static final List<Admin> list = new ArrayList<>();
    private static final String resourcesFile = "admin.json";

    /**
     * Default constructor for creating an Admin account.
     * The account will be added to the global list of accounts and the list of admins.
     */
    public Admin() {
        super();
        Admin.list.add(this);
    }

    /**
     * Constructor for creating an Admin account with specified activation status.
     * The account will be added to the global list of accounts and the list of admins if active.
     *
     * @param isActive {@code true} if the Admin account should be active, {@code false} otherwise
     */
    public Admin(boolean isActive) {
        super(isActive);
        if (isActive) Admin.list.add(this);
    }

    /**
     * Constructor for creating an Admin account with specified name, email, and password.
     * The account will be added to the global list of accounts.
     *
     * @param name     the name of the Admin
     * @param email    the email address of the Admin
     * @param password the password for the Admin
     */
    public Admin(String name, String email, String password) {
        super(name, email, password);
        Admin.list.add(this);
    }

    /**
     * @return a list of all {@link Admin} accounts in the system
     */
    public static List<Admin> getAdminList() {
        return list;
    }

    // utils methods

    /**
     * Allows the Admin to modify their own account details such as name, email, and password.
     * The Admin is presented with a menu to choose which information to modify.
     */
    @Override
    public void modify() {
        Action action = new Action();

        while (true) {
            action.setMessage(this.toStringFull() + "\nWhat do you want to change ?");
            action.setList(List.of("Name", "Email", "Password", "Exit"));
            int index = action.select();

            switch (index) {
                case 0 -> this.changeName();
                case 1 -> this.changeEmail();
                case 2 -> this.changePassword();
                case 3 -> {
                    return;
                }
            }
        }
    }

    /**
     * Prompts the Admin to select the type of element they want to create.
     *
     * @return the selected element type ({@link Music}, {@link Playlist}, {@link Album}, or {@link Artist}) in {@code String}
     */
    private String selectElementType() {
        Action action = new Action("What type of element do you want to select ?",
                List.of("Music", "Playlist", "Album", "Artist"));
        return action.get(action.select());
    }

    /**
     * Allows the Admin to create a new element based on their selected type ({@link Music}, {@link Playlist}, {@link Album}, or {@link Artist}).
     * <p>
     * The method uses {@link #selectElementType()} to determine which type of element the Admin wishes to create.
     * Depending on the selected type, the appropriate creation method is called:
     * <ul>
     *     <li>{@link Music#create(List, Album, Account)}</li>
     *     <li> {@link Playlist#create(Admin)}</li>
     *     <li>{@link Album#create(Admin)}</li>
     *     <li>{@link Artist#create(Account)}</li>
     * </ul>
     * </p>
     */
    public void createElement() {
        switch (selectElementType()) {
            case "Music" -> Music.create(null, null, this);
            case "Playlist" -> Playlist.create(this);
            case "Album" -> {
                Artist artist = Artist.select(this);
                Album.create(artist, this);
            }
            case "Artist" -> Artist.create(this);
        }
        System.out.println();
    }

    /**
     * Allows the Admin to modify an existing element based on their selected type ({@link Music}, {@link Playlist}, {@link Album}, or {@link Artist}).
     * <p>
     * The method uses {@link #selectElementType()} to determine which type of element the Admin wishes to modify.
     * Depending on the selected type, the appropriate modification method is called: <br>
     * - {@link Music#modify(Account)} <br>
     * - {@link Playlist#modify(Account)} <br>
     * - {@link Album#modify(Account)} <br>
     * - {@link Artist#modify()} <br>
     * </p>
     */
    public void modifyElement() {
        switch (selectElementType()) {
            case "Music" -> {
                Music music = Music.select(this);
                if (music != null) music.modify(this);
                else System.out.println("No Music selected");
            }
            case "Playlist" -> {
                Playlist playlist = Playlist.select();
                if (playlist != null) playlist.modify(this);
            }
            case "Album" -> {
                Album album = Album.select();
                if (album != null) album.modify(this);
            }
            case "Artist" -> {
                Artist artist = Artist.select(this);
                if (artist != null) artist.modify();
            }
        }
    }

    // static methods

    /**
     * @return the global admin password
     */
    public static String password() {
        return Admin.password;
    }

    /**
     * Creates a new Admin account after verifying the global admin password.
     *
     * @return the newly created Admin account, or null if the account creation is aborted
     */
    public static @Nullable Admin create() {
        System.out.println("Creating new admin");

        for (int attemptsLimit = 2; attemptsLimit >= 0; attemptsLimit--) {
            System.out.print("Admin password : ");
            Scanner scanner = new Scanner(System.in);
            String adminPassword = scanner.nextLine();

            if (adminPassword.equals(Admin.password())) {
                Map<String, String> accountInfo = Account.accountInfo();
                System.out.println("New admin created : " + accountInfo.get("username") + '\n');
                return new Admin(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"));
            } else System.out.println("Incorrect password, " + attemptsLimit + " attempts left");
            if (attemptsLimit > 0) System.out.println();
        }
        System.out.println("Account creation aborted\n");
        return null;
    }

    /**
     * Saves the current list of admins to a JSON file named "admin.json".
     *
     * @see Data#save(List, String)
     */
    public static void save() {
        Data.save(new ArrayList<>(Admin.getAdminList()), resourcesFile);
        System.out.println("Admins saved to " + resourcesFile);
    }

    /**
     * Loads the list of Admin objects from a JSON file.
     * <p>
     * This method loads Admin objects from a file named "admin.json" and updates the Admin list.
     * It uses the Data.loadAdmin method to perform the loading operation.
     */
    public static void load() {
        List<Admin> load = Data.loadAdmin(resourcesFile);
        if (load.size() == Admin.getAdminList().size())
            System.out.println("Admins loaded");
        else System.out.println("Error loading admins");
    }
}
