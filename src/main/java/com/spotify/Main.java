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
        Playlist.startDiscoverPlaylist();

        Scanner input;
        Action action = new Action();
        Account currentAccount = null;

        while (true) {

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

                    if (index < 0 || index >= action.size()) throw new InputMismatchException();
                } catch (InputMismatchException _) {
                    System.out.println("please enter a valid index, between 1 and " + action.size());
                    index = -1;
                } finally {
                    System.out.println();
                    switch (index) {
                        case 0 -> {
                            if (Account.getList().isEmpty()) System.out.println("No account to log in to");
                            else currentAccount = Account.connectSelect();
                        }
                        case 1 -> currentAccount = Account.create();
                        case 2 -> {
                            Playlist.stopDiscoverPlaylist();
                            Main.saveData();
                            System.exit(0);
                        }
                    }
                }
            }

            action.setMessage("Select an action :");
            if (currentAccount instanceof Admin) {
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

            if (currentAccount instanceof Artist) {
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

            if (currentAccount instanceof User) {
                action.setList(List.of("Search", "Listen song", "Create a Playlist", "Modify a Playlist", "Modify profile", "Log out"));

                int index = action.select();
                switch (index) {
                    case 0 -> ((User) currentAccount).search();
                    case 1 -> ((User) currentAccount).listen();
                    case 2 -> ((User) currentAccount).createPlaylist();
                    case 3 -> ((User) currentAccount).modifyPlaylist();
                    case 4 -> currentAccount.modify();
                    case 5 -> currentAccount = null;
                }
            }

        }
    }

    private static void loadData() {
        User.load();
        Admin.load();
        Artist.load();
        Music.load();
        Playlist.load();
        Album.load();

        System.out.println();
    }

    private static void saveData() {
        User.save();
        Admin.save();
        Artist.save();
        Music.save();
        Playlist.save();
        Album.save();
    }
}
