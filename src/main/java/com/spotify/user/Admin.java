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

public class Admin extends Account {
    private static final String password = "admin";

    private static final List<Admin> list = new ArrayList<>();

    public Admin() {
        super();
        Admin.list.add(this);
    }

    public Admin(boolean isActive) {
        super(isActive);
        if (isActive) Admin.list.add(this);
    }

    public Admin(String name, String email, String password) {
        super(name, email, password);
        Admin.list.add(this);
    }

    public static List<Admin> getAdminList() {
        return list;
    }

    // utils methods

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

    private String selectElementType() {
        Action action = new Action("What type of element do you want to select ?",
                List.of("Music", "Playlist", "Album", "Artist"));
        return action.get(action.select());
    }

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
    }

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

    /**
     * Saves the list of Admin objects to a JSON file.
     * <p>
     * This method retrieves the current list of Admin objects and saves them to a file named "admin.json".
     * It uses the Data.save method to perform the saving operation.
     */
    public static void save() {
        Data.save(new ArrayList<>(Admin.getAdminList()), "admin.json");
    }

    /**
     * Loads the list of Admin objects from a JSON file.
     * <p>
     * This method loads Admin objects from a file named "admin.json" and updates the Admin list.
     * It uses the Data.loadAdmin method to perform the loading operation.
     */
    public static void load() {
        String resourcePath = "admin.json";
        Data.loadAdmin(resourcePath);
    }
}
