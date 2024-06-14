package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.user.User;
import com.spotify.util.Action;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Playlist implements Listenable {
    private String title;
    private List<Music> playlist; // cant contain double music but need to demand before
    private Autorisation autorisation;
    private Account owner;
    private List<Account> collaborators; // switch to set
    private int size;
    private int time;

    private static final List<Playlist> list = new ArrayList<>(); // switch to set
    private static final List<Playlist> publicList = new ArrayList<>(); // switch to set

    public enum Autorisation {
        PUBLIC, PRIVATE;
    }

    public Playlist() {
        list.add(this);
    }

    public Playlist(String title, Account owner, List<Account> collaborators, List<Music> musicList) {
        this.title = title;
        this.playlist = musicList != null ? musicList : new ArrayList<>();
        this.autorisation = Autorisation.PUBLIC;

        this.owner = owner;
        if (owner.getClass() == User.class) ((User) owner).addPlaylist(this, false, owner);

        this.collaborators = collaborators != null ? collaborators : new ArrayList<>();
        this.size = musicList != null ? musicList.size() : 0;
        this.time = updateTime();

        list.add(this);
        publicList.add(this);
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
        if (this.autorisation.equals(Autorisation.PUBLIC)) publicList.add(this);
        else publicList.remove(this);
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

    public static List<Playlist> getList() {
        return list;
    }

    public static List<Playlist> getPublicList() {
        return publicList;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Playlist playlist1 = (Playlist) o;
        return getSize() == playlist1.getSize() && getTime() == playlist1.getTime() && Objects.equals(getTitle(), playlist1.getTitle()) && Objects.equals(getPlaylist(), playlist1.getPlaylist()) && getAutorisation() == playlist1.getAutorisation() && Objects.equals(getOwner(), playlist1.getOwner()) && Objects.equals(getCollaborators(), playlist1.getCollaborators());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTitle(), getPlaylist(), getAutorisation(), getOwner(), getCollaborators(), getSize(), getTime());
    }

    @Override
    public String toString() {
        return title + " (" + owner + ")";
    }

    //

    @Override
    public String toSelect() {
        StringBuilder output = new StringBuilder();

        if (playlist.isEmpty()) {
            output.append(title).append(" is empty\n");
            return output.toString();
        }

        output.append(this).append(" :\n");
        for (int i = 0; i < playlist.size(); i++) {
            final Music music = playlist.get(i);
            output.append('\t').append(i + 1).append(" : ").append(music.toSelect()).append('\n');
        }

        return output.toString();
    }

    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(title).append("\n");
        output.append("Playlist (").append(size).append(") ").append(time >= 3600 ? String.format("%dh%02d", time / 3600, (time % 3600) / 60) : String.format("%d:%02d", time / 60, time % 60) + " : \n");
        if (playlist != null && !playlist.isEmpty()) {
            for (Music music : playlist) {
                output.append("\t- ").append(music.toSelect()).append('\n');
            }
        } else {
            output.append("  No music in the playlist\n");
        }
        output.append("Autorisation: ").append(autorisation != null ? autorisation.toString() : "No autorisation").append("\n");
        output.append("Owner: ").append(owner != null ? owner.getName() : "No owner").append("\n");
        output.append("Collaborators: ");
        if (collaborators != null && !collaborators.isEmpty()) {
            StringJoiner joiner = new StringJoiner(", ");
            for (Account collaborator : collaborators) {
                joiner.add(collaborator.getName());
            }
            output.append(joiner);
        } else {
            output.append("No collaborators");
        }
        output.append("\n");

        return output.toString();
    }

    @Override
    public void listen(Account executor, boolean random) {
        if (autorisation.equals(Autorisation.PRIVATE) && !executor.getRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to listen this playlist");
            return;
        }
        if (playlist.isEmpty()) {
            System.out.println(this.getTitle() + " is empty, no music to listen");
            return;
        }

        int index;

        if (random) {
            index = ThreadLocalRandom.current().nextInt(playlist.size());
        } else {
            Action action = new Action("Select a song :");
            for (Music music : playlist) {
                action.add(music.toSelect());
            }
            index = action.select();
        }

        boolean stop = false;
        do {
            playlist.get(index).listen(executor, false);

            System.out.print("Stop listening to " + this.getTitle() + " ? [y/N] : ");

            Scanner scanner = new Scanner(System.in);
            String input = scanner.nextLine().toLowerCase();

            if (List.of("yes", "y").contains(input)) stop = true;
            else {
                if (!List.of("no", "n", "").contains(input)) System.out.println("Invalid input, playlist continue...");
                if (random) index = ThreadLocalRandom.current().nextInt(playlist.size());
                else index = (index + 1) % playlist.size();
            }
            System.out.println();
        } while (!stop);

        System.out.println(executor.getName() + " stop listening to " + this.title);
    }

    private int updateTime() {
        int newTime = 0;
        for (Music music : playlist) {
            newTime += music.getTime();
        }
        return newTime;
    }

    public String formatTime() {
        return getTime() >= 3600 ? String.format("%dh%02d", getTime() / 3600, (getTime() % 3600) / 60) : String.format("%d:%02d", getTime() / 60, getTime() % 60);
    }

    public void add(Music music, Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to add to this playlist\n");
            return;
        }
        if (playlist.contains(music)) {
            System.out.println("Error: " + executor.getName() + " is already added to this playlist\n");
            return;
        }
        this.playlist.add(music);
        this.size = playlist.size();
        this.time = updateTime();

        if (this.getClass().equals(Album.class)) {
            music.setAlbum((Album) this);
        }
    }

    public void addCollaborator(Account executor, Account collaborator) {
        if (!executor.equals(owner) && !(executor instanceof Admin)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to add collaborator to this playlist\n");
            return;
        }
        if (!collaborators.contains(collaborator) && !collaborator.equals(owner)) {
            collaborators.add(collaborator);
            System.out.println(collaborator.getName() + " is now a collaborator of " + title + "\n");
        } else {
            System.out.println("Error: " + collaborator.getName() + " can't be added as collaborator to this playlist\n");
        }
    }

    public static Playlist create(User creator) {
        Scanner input;

        String title;
        do {
            System.out.print("Playlist title : ");
            input = new Scanner(System.in);
            title = input.nextLine();
        } while (title == null || title.isEmpty());

        System.out.print("Are there any collaborators ? [y/N] : ");
        input = new Scanner(System.in);
        String choice = input.nextLine().toLowerCase();
        List<User> userCollaborators = List.of("y", "yes").contains(choice) ? User.createList(List.of(creator)) : new ArrayList<>();
        List<Account> collaborators = new ArrayList<>(userCollaborators);

        System.out.print("Do you already want to add music ? [y/N] : ");
        input = new Scanner(System.in);
        choice = input.nextLine().toLowerCase();
        List<Music> musicList = List.of("y", "yes").contains(choice) ? Music.createList(null, creator) : null;

        System.out.println();
        return new Playlist(title, creator, collaborators, musicList);
    }

    protected void addCollaborator() {
        User newUser = User.select();
        if (collaborators.contains(newUser) && newUser.equals(owner)) {
            System.out.println("Error: " + newUser.getName() + " is already added to this playlist\n");
            return;
        }
        collaborators.add(newUser);
    }

    protected void removeCollaborator() {
        Action action = new Action("Choose a collaborator to remove");
        for (Account collaborator : collaborators) {
            action.add(collaborator.toString());
        }

        int index = action.select();
        collaborators.remove(index);
    }

    protected void remove() {
        if (this.getPlaylist().isEmpty()) {
            System.out.println("Error: " + this.getTitle() + " is empty");
            return;
        }

        Action action = new Action("Choose a music to remove");
        for (Music music : playlist) {
            action.add(music.getTitle());
        }

        int index = action.select();
        Music music = this.playlist.remove(index);
        this.size = playlist.size();
        this.time = updateTime();

        if (this.getClass().equals(Album.class)) {
            music.setAlbum(null);
        }
    }

    public void remove(Music music, Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to remove from this playlist");
            return;
        }

        if (this.playlist.remove(music)) {
            this.size = playlist.size();
            this.time = updateTime();

            if (this.getClass().equals(Album.class)) {
                music.setAlbum(null);
            }
        } else System.out.println(music.getTitle() + " can't be removed from this playlist");
    }

    private void switchAutorisation() {
        if (this.getAutorisation() == Autorisation.PRIVATE) {
            this.setAutorisation(Autorisation.PUBLIC);
            publicList.add(this);
        } else {
            this.setAutorisation(Autorisation.PRIVATE);
            publicList.remove(this);
        }
    }

    public void modify(Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to modify this playlist\n");
            return;
        }

        Action action = new Action("What do you want to change ?",
                List.of("Title", "Remove music", "Add a collaborator", "Remove a collaborator", (this.getAutorisation() == Autorisation.PUBLIC) ? "Make the playlist private" : "Make the playlist public", "Exit"));

        while (true) {
            int index = action.select();

            switch (index) {
                case 0:
                    String newTitle;
                    do {
                        System.out.println("Current title : " + this.getTitle());
                        System.out.print("Enter new title : ");

                        Scanner input = new Scanner(System.in);
                        newTitle = input.nextLine();

                        System.out.println();
                    } while (newTitle == null || newTitle.isEmpty());
                    this.setTitle(newTitle);
                    break;
                case 1:
                    this.remove();
                    break;
                case 2:
                    this.addCollaborator();
                    break;
                case 3:
                    this.removeCollaborator();
                    break;
                case 4:
                    this.switchAutorisation();
                    System.out.println("Authorisation is now " + this.getAutorisation());
                    break;
                case 5:
                    return;
            }
        }
    }

    public static Playlist select() {
        Action action = new Action("Choose a playlist :");
        for (Playlist playlist : publicList) {
            action.add(playlist.getTitle() + " by " + playlist.getOwner());
        }
        int index = action.select();

        return publicList.get(index);
    }
}