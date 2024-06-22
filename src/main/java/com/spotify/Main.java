package com.spotify;

import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Playlist;
import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.user.User;
import com.spotify.util.Action;

import java.time.LocalDate;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Main.loadData();

        Scanner input;
        Action action = new Action();
        Account currentAccount = null;

        while (true) {
            // clear screen

            while (currentAccount == null) {
                action.setList(List.of("Connect", "Create a new account", "End program"));
                System.out.println("Welcome to Spotify !");
                for (int i = 0; i < action.size(); i++)
                    System.out.println("\t" + ((action.get(i).equals("Connect") && Account.getList().isEmpty()) ? "-" : i + 1) + " : " + action.get(i));
                System.out.print("-> ");
                input = new Scanner(System.in);

                int index = -1;
                try {
                    index = input.nextInt() - 1;
                    System.out.println();

                    if (index < 0 || index >= action.size()) throw new InputMismatchException();
                } catch (InputMismatchException _) {
                    System.out.println("please enter a valid index, between 1 and " + action.size());
                    index = -1;
                } finally {
                    switch (index) {
                        case 0 -> {
                            if (Account.getList().isEmpty()) System.out.println("No account to log in to");
                            else currentAccount = Account.connectSelect();
                        }
                        case 1 -> currentAccount = Account.create();
                        case 2 -> {
                            Main.saveData();
                            System.exit(0);
                        }
                    }
                    System.out.println();
                }
            }
            // clear screen

            action.setMessage("Select an action :");
            if (currentAccount.getClass() == Admin.class) {
                action.setList(List.of("Create Element", "Modify Element", "Modify profile", "Log out"));

                int index = action.select();
                switch (index) {
                    case 0 -> ((Admin) currentAccount).createElement();
                    case 1 -> ((Admin) currentAccount).modifyElement();
                    case 2 -> currentAccount.modify();
                    case 3 -> currentAccount = null;
                }
            }

            //

            if (currentAccount != null && currentAccount.getClass() == Artist.class) {
                action.setList(List.of("Create Single", "Create Album", "Modify Album", "Modify profile", "Log out"));

                int index = action.select();
                switch (index) {
                    case 0 -> ((Artist) currentAccount).createSingle();
                    case 1 -> ((Artist) currentAccount).createAlbum();
                    case 2 -> ((Artist) currentAccount).modifyAlbum();
                    case 3 -> currentAccount.modify();
                    case 4 -> currentAccount = null;
                }
            }

            //

            if (currentAccount != null && currentAccount.getClass() == User.class) {
                action.setList(List.of("Listen song", "Create a Playlist", "Modify a Playlist", "Modify profile", "Log out"));
                // add search music
                int index = action.select();
                switch (index) {
                    case 0 -> ((User) currentAccount).listen();
                    case 1 -> ((User) currentAccount).createPlaylist();
                    case 2 -> ((User) currentAccount).modifyPlaylist();
                    case 3 -> currentAccount.modify();
                    case 4 -> currentAccount = null;
                }
            }

        }
    }

    public static void main2(String[] args) {
        createData();

        User.save();
        Admin.save();
        Artist.save();
        Playlist.save();
        Album.save();
        Music.save();
    }

    private static void loadData() {
        createData();
    }

    private static void saveData() {
        User.save();
        Admin.save();
        Artist.save();
        Playlist.save();
        Album.save();
        Music.save();
    }

    private static void createData() {
        User user1 = new User("user", null, null);
        User user2 = new User("user2", null, null);
        Admin admin = new Admin("admin", null, null);
        Admin admin2 = new Admin("admin2", null, null);

        Artist billie_eilish = new Artist("Billie Eilish", null, null, null, "young artist");
        Artist artist1 = new Artist("Jsp 1", null, null, null, "artiste de teste n°1");
        Artist artist2 = new Artist("Jsp 2", null, null, null, null);

        Album album2 = new Album("JSP", artist1, List.of(artist2), null, LocalDate.of(2020, 4, 14));
        Album album3 = new Album("First", artist1, null, null, LocalDate.of(2012, 7, 14));

        Music music1 = new Music("Chihiro", List.of(billie_eilish), null, Music.Genre.POP, 303, LocalDate.of(2024, 5, 17));
        Music music7 = new Music("music2", List.of(billie_eilish), null, Music.Genre.POP, 303, LocalDate.of(2024, 5, 17));

        Music music2 = new Music("music1", List.of(artist1), album2, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));
        Music music3 = new Music("Jsp1", List.of(artist1), album2, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));
        Music music4 = new Music("Jsp2", List.of(artist1), album2, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));
        Music music5 = new Music("Jsp3", List.of(artist1), album3, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));
        Music music6 = new Music("Jsp4", List.of(artist1), album3, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));

        Album album1 = new Album("HIT ME HARD AND SOFT", billie_eilish, null, List.of(music1), LocalDate.of(2020, 4, 14));

        Playlist playlist = new Playlist("playTest", user1, List.of(user2), List.of(music1, music2, music3));
    }

}
