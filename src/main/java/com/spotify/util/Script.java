package com.spotify.util;

import com.spotify.music.Playlist;
import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.user.User;

import javax.swing.*;
import java.util.*;

public abstract class Script {
    public static void main(String[] args) {
        Scanner input;
        Action action = new Action();
        Account currentAccount = null;

        while (true) {
            // clear screen

            while (currentAccount == null) {
                action.setList(List.of("Connect", "Create a new account", "End program"));
                System.out.println("Welcome to Spotify !");
                for (int i = 0; i < action.size(); i++) {
                    System.out.println(((action.get(i).equals("Connect") && Account.getList().isEmpty()) ? "-" : i + 1) +
                            " : " + action.get(i));
                }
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
                        case 0:
                            if (Account.getList().isEmpty()) System.out.println("No account to log in to");
                            else currentAccount = Account.connectSelect();
                            break;
                        case 1:
                            currentAccount = Account.create();
                            break;
                        case 2:
                            System.exit(0);
                    }
                    System.out.println();
                }
            }
            // clear screen

            action.setMessage("Select an action :");
            if (currentAccount.getClass() == Admin.class) {
                action.setList(List.of("Modify profile", "Log out"));


            }

            //

            if (currentAccount != null && currentAccount.getClass() == Artist.class) {
                action.setList(List.of("Create Single", "Create Album", "Modify Album", "Modify profile", "Log out"));

                int index = action.select();
                switch (index) {
                    case 0:
                        break;

                    case 1:
                        break;

                    case 2:
                        ((Artist) currentAccount).modifyAlbum();
                        break;

                    case 3:
                        currentAccount.modify();
                        break;

                    case 4:
                        currentAccount = null;
                        break;
                }
            }

            //

            if (currentAccount != null && currentAccount.getClass() == User.class) {
                action.setList(List.of("Listen song", "Create a Playlist", "Modify a Playlist", "Modify profile", "Log out"));

                int index = action.select();
                switch (index) {
                    case 0:
                        ((User) currentAccount).listen();
                        break;

                    case 1:
                        ((User) currentAccount).createPlaylist();
                        break;

                    case 2:
                        final Playlist playlist = ((User) currentAccount).selectPlaylist(true);
                        if (playlist != null) {
                            playlist.modify(currentAccount);
                        }
                        break;

                    case 3:
                        currentAccount.modify();
                        break;

                    case 4:
                        currentAccount = null;
                        break;
                }
            }


        }
    }
}
