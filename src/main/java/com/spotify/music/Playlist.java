package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Admin;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Playlist implements Listenable {
    private String title;
    private List<Music> playlist;
    private Autorisation autorisation;
    private Account owner;
    private List<Account> collaborators;
    private int size;
    private int time;

    public enum Autorisation {
        PUBLIC, PRIVATE;
    }

    public Playlist() {
    }

    public Playlist(String title, Account owner, List<Account> collaborators, List<Music> musicList) {
        this.title = title;
        this.playlist = musicList != null ? musicList : new ArrayList<>();
        this.autorisation = Autorisation.PUBLIC;
        this.owner = owner;
        this.collaborators = collaborators != null ? collaborators : new ArrayList<>();
        this.size = musicList != null ? musicList.size() : 0;
        this.time = updateTime();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Music> getPlaylist() {
        return playlist;
    }

    public void setPlaylist(List<Music> playlist) {
        this.playlist = playlist;
    }

    public Autorisation getAutorisation() {
        return autorisation;
    }

    public void setAutorisation(Autorisation autorisation) {
        this.autorisation = autorisation;
    }

    public Account getOwner() {
        return owner;
    }

    public void setOwner(Account owner) {
        this.owner = owner;
    }

    public List<Account> getCollaborators() {
        return collaborators;
    }

    public void setCollaborators(List<Account> collaborators) {
        this.collaborators = collaborators;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    //

    private int updateTime() {
        int newTime = 0;
        for (Music music : playlist) {
            newTime += music.getTime();
        }
        return newTime;
    }

    @Override
    public String toString() {
        StringBuilder output = new StringBuilder();

        if (playlist.isEmpty()) {
            output.append(title).append(" is empty\n");
            return output.toString();
        }

        output.append(title).append(" :\n");
        for (int i = 0; i < playlist.size(); i++) {
            final Music music = playlist.get(i);
            output.append('\t').append(i + 1).append(" : ").append(music);
        }

        return output.toString();
    }

    public String toStringMid() {
        StringBuilder output = new StringBuilder();

        if (playlist.isEmpty()) {
            output.append(title).append(" is empty\n");
            return output.toString();
        }

        output.append(title).append(" (").append(owner).append(") :\n");
        for (int i = 0; i < playlist.size(); i++) {
            final Music music = playlist.get(i);
            output.append('\t').append(i + 1).append(" : ").append(music.toStringMid());
        }

        return output.toString();
    }

    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(title).append("\n");
        output.append("Playlist (").append(size).append(") ").append(time >= 3600 ? String.format("%dh%02d", time / 3600, (time % 3600) / 60) : String.format("%d:%02d", time / 60, time % 60) + " : \n");
        if (playlist != null && !playlist.isEmpty()) {
            for (Music music : playlist) {
                output.append("\t- ").append(music.toStringMid());
            }
        } else {
            output.append("  No music in the playlist\n");
        }
        output.append("Autorisation: ").append(autorisation != null ? autorisation.toString() : "No autorisation").append("\n");
        output.append("Owner: ").append(owner != null ? owner.getUserName() : "No owner").append("\n");
        output.append("Collaborators: ");
        if (collaborators != null && !collaborators.isEmpty()) {
            StringJoiner joiner = new StringJoiner(", ");
            for (Account collaborator : collaborators) {
                joiner.add(collaborator.getUserName());
            }
            output.append(joiner);
        } else {
            output.append("No collaborators");
        }
        output.append("\n");

        return output.toString();
    }

    public void rename(String newName, Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error: " + executor.getUserName() + " is not allowed to rename this playlist\n");
            return;
        }
        this.setTitle(newName);
    }

    public void add(Music music, Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error: " + executor.getUserName() + " is not allowed to add to this playlist\n");
            return;
        }
        this.playlist.add(music);
        this.size = playlist.size();
        this.time = updateTime();
    }

    public void remove(Music music, Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error: " + executor.getUserName() + " is not allowed to remove to this playlist\n");
            return;
        }
        if (!this.playlist.remove(music))
            System.out.println("Error: could not remove " + music.getTitle() + " from " + this.title + "\n");
        else {
            this.size = playlist.size();
            this.time = updateTime();
        }
    }

    public void switchAutorisation(Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error: " + executor.getUserName() + " is not allowed to change autorisation to this playlist\n");
            return;
        }

        setAutorisation(getAutorisation() == Autorisation.PRIVATE ? Autorisation.PUBLIC : Autorisation.PRIVATE);
        System.out.println(title + " is now " + getAutorisation());
    }

    public void addCollaborator(Account executor, Account collaborator) {
        if (!executor.equals(owner) && !(executor instanceof Admin)) {
            System.out.println("Error: " + executor.getUserName() + " is not allowed to add collaborator to this playlist\n");
            return;
        }
        if (!collaborators.contains(collaborator) && !collaborator.equals(owner)) {
            collaborators.add(collaborator);
            System.out.println(collaborator.getUserName() + " is now a collaborator of " + title + "\n");
        } else {
            System.out.println("Error: " + collaborator.getUserName() + " can't be added as collaborator to this playlist\n");
        }
    }

    public void removeCollaborator(Account executor, Account collaborator) {
        if (!executor.equals(owner) && !(executor instanceof Admin)) {
            System.out.println("Error: " + executor.getUserName() + " is not allowed to remove collaborator to this playlist\n");
            return;
        }
        if (collaborators.remove(collaborator)) {
            System.out.println(collaborator.getUserName() + " is no longer a collaborator of " + title + "\n");
        } else {
            System.out.println("Error: " + collaborator.getUserName() + " wasn't already a collaborator of " + title + "\n");
        }
    }

    @Override
    public void listen(Account executor, boolean random) {
        if (autorisation.equals(Autorisation.PRIVATE) && !executor.getRight(this)) {
            System.out.println("Error: " + executor.getUserName() + " is not allowed to listen this playlist\n");
            return;
        }
        if (playlist.isEmpty()) {
            System.out.print(this);
            System.out.println("No playlist to listen\n");
            return;
        }

        int index = -1;

        if (random) {
            index = ThreadLocalRandom.current().nextInt(playlist.size());
        } else {
            do {

                System.out.print(this);
                System.out.print("what playlist would you like to hear? (enter index) : ");
                Scanner input = new Scanner(System.in);
                try {
                    index = input.nextInt() - 1;

                    if (index < 0 || index >= playlist.size()) {
                        System.out.println("please enter a valid index, between 1 and " + playlist.size());
                        index = -1;
                    }
                } catch (InputMismatchException e) {
                    System.out.println("please enter a valid index, between 1 and " + playlist.size());
                }
                System.out.println();
            } while (index == -1);
        }

        boolean stop = false;
        do {
            playlist.get(index).listen(executor, false);

            System.out.print("Stop ? [y/N] : ");

            Scanner input = new Scanner(System.in);
            String inputStr = input.nextLine().toLowerCase();

            if (List.of("yes", "y").contains(inputStr)) {
                stop = true;
            } else {
                if (!List.of("no", "n", "").contains(inputStr)) {
                    System.out.println("Invalid input, playlist continue...");
                }
                if (random) {
                    index = ThreadLocalRandom.current().nextInt(playlist.size());
                } else {
                    index = (index + 1) % playlist.size();
                }

            }

            System.out.println();

        } while (!stop);

        System.out.println(executor.getUserName() + " stop listening to " + this.title + "\n");
    }

}
