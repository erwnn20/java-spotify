package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.user.User;
import com.spotify.util.Action;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Playlist implements Listenable {
    private String title;
    private List<Music> playlist; // can contain double music but need to demand before
    private Autorisation autorisation;
    private Account owner;
    private List<Account> collaborators; // switch to set
    private int size;
    private int time;

    private static final List<Playlist> list = new ArrayList<>(); // switch to set
    private static final List<Playlist> publicList = new ArrayList<>(); // switch to set

    public enum Autorisation {
        PUBLIC, PRIVATE
    }

    public Playlist() {
        list.add(this);
    }

    public Playlist(@NotNull String title, @NotNull Account owner, List<Account> collaborators, List<Music> musicList) {
        this.setTitle(title);
        this.setPlaylist(musicList);
        this.setAutorisation(Autorisation.PUBLIC);
        this.setOwner(owner);
        this.setCollaborators(collaborators);

        list.add(this);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(@NotNull String title) {
        this.title = title;
    }

    public List<Music> getPlaylist() {
        return playlist;
    }

    public void setPlaylist(List<Music> playlist) {
        this.playlist = playlist != null ? new ArrayList<>(playlist) : new ArrayList<>();
        this.updateSize();
        this.updateTime();
    }

    public Autorisation getAutorisation() {
        return autorisation;
    }

    public void setAutorisation(@NotNull Autorisation autorisation) {
        this.autorisation = autorisation;
        if (this.getAutorisation().equals(Autorisation.PUBLIC)) publicList.add(this);
        else publicList.remove(this);
    }

    public Account getOwner() {
        return owner;
    }

    public void setOwner(@NotNull Account owner) {
        if (this.getOwner() != null && this.getOwner().getClass() == User.class)
            ((User) this.getOwner()).removePlaylist(this, false, owner);
        this.owner = owner;
        if (this.getOwner().getClass() == User.class) ((User) this.getOwner()).addPlaylist(this, false, owner);
    }

    public List<Account> getCollaborators() {
        return collaborators;
    }

    public void setCollaborators(List<Account> collaborators) {
        if (this.getCollaborators() != null)
            for (Account collaborator : this.getCollaborators())
                if (collaborator.getClass() == User.class)
                    ((User) collaborator).removePlaylist(this, false, collaborator);

        this.collaborators = collaborators != null ? collaborators : new ArrayList<>();

        for (Account collaborator : this.getCollaborators())
            if (collaborator.getClass() == User.class)
                ((User) collaborator).addPlaylist(this, false, collaborator);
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

    // format methods

    @Override
    public String toString() {
        return this.getTitle() + " (" + this.getOwner() + ")";
    }

    @Override
    public String toSelect() {
        return this.getTitle() +
                " - " + this.getOwner() +
                " (" + this.getSize() + " title" + (this.getSize() > 1 ? "s" : "") +
                ", " + this.formatTime() + ")";
    }

    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(this.getTitle()).append("\n");

        output.append("Playlist (").append(this.getSize()).append(") ").append(this.formatTime()).append(" : \n");
        if (this.getPlaylist() != null && !this.getPlaylist().isEmpty())
            for (Music music : this.getPlaylist()) output.append("\t- ").append(music.toSelect()).append('\n');
        else output.append("\tNo music in the playlist\n");

        output.append("Autorisation: ").append(this.getAutorisation() != null ? this.getAutorisation().name() : "No autorisation").append("\n");
        output.append("Owner: ").append(this.getOwner() != null ? this.getOwner().toString() : "No owner").append("\n");
        output.append("Collaborators: ");
        if (this.getCollaborators() != null && !this.getCollaborators().isEmpty()) {
            StringJoiner joiner = new StringJoiner(", ");
            for (Account collaborator : this.getCollaborators()) joiner.add(collaborator.getName());
            output.append(joiner);
        } else output.append("No collaborators");
        output.append("\n");

        return output.toString();
    }

    protected String formatTime() {
        return this.getTime() >= 3600 ? String.format("%dh%02d", this.getTime() / 3600, (this.getTime() % 3600) / 60) : String.format("%d:%02d", this.getTime() / 60, this.getTime() % 60);
    }

    // utils methods

    @Override
    public void listen(Account executor, boolean random) {
        if (this.getAutorisation().equals(Autorisation.PRIVATE) && !executor.hasPlaylistRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to listen this playlist");
            return;
        }
        if (this.getPlaylist().isEmpty()) {
            System.out.println(this.getTitle() + " is empty, no music to listen");
            return;
        }

        int index;
        if (random) index = ThreadLocalRandom.current().nextInt(this.getPlaylist().size());
        else {
            Action action = new Action("Select a song :");
            for (Music music : this.getPlaylist()) action.add(music.toSelect());
            index = action.select();
        }

        while (true) {
            this.getPlaylist().get(index).listen(executor, false);

            System.out.print("Stop listening to " + this.getTitle() + " ? [y/N] : ");

            Scanner scanner = new Scanner(System.in);
            String input = scanner.nextLine().toLowerCase();

            if (List.of("yes", "y").contains(input)) break;
            else {
                if (!List.of("no", "n", "").contains(input)) System.out.println("Invalid input, playlist continue...");
                if (random) index = ThreadLocalRandom.current().nextInt(this.getPlaylist().size());
                else index = (index + 1) % this.getPlaylist().size();
            }
            System.out.println();
        }

        System.out.println(executor.getName() + " stop listening to " + this.getTitle());
    }

    public void modify(@NotNull Account executor) {
        if (!executor.hasPlaylistRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to modify this playlist\n");
            return;
        }

        Action action = new Action();
        while (true) {
            action.setMessage(this.toStringFull() + "\nWhat do you want to change ?");
            action.setList(List.of("Title", "Add music", "Remove music", "Add a collaborator", "Remove a collaborator",
                    (this.getAutorisation() == Autorisation.PUBLIC) ? "Make the playlist private" : "Make the playlist public", "Exit"));
            int index = action.select();

            switch (index) {
                case 0 -> {
                    String newTitle;
                    do {
                        System.out.println("Current title : " + this.getTitle());
                        System.out.print("Enter new title : ");

                        Scanner input = new Scanner(System.in);
                        newTitle = input.nextLine();

                        System.out.println();
                    } while (newTitle == null || newTitle.isEmpty());
                    this.setTitle(newTitle);
                }
                case 1 -> this.add();
                case 2 -> this.remove();
                case 3 -> this.addCollaborator(executor);
                case 4 -> this.removeCollaborator();
                case 5 -> {
                    this.switchAutorisation();
                    System.out.println("Authorisation is now " + this.getAutorisation());
                }
                case 6 -> {
                    return;
                }
            }
        }
    }

    private void updateTime() {
        int newTime = 0;
        for (Music music : this.getPlaylist()) newTime += music.getTime();
        this.setTime(newTime);
    }

    private void updateSize() {
        this.setSize(this.getPlaylist().size());
    }

    public void add(Music music, boolean duplicates, @NotNull Account executor) {
        if (!executor.hasPlaylistRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to add to this playlist");
            return;
        }
        if (this.getPlaylist().contains(music))
            if (duplicates)
                do {
                    Scanner scanner = new Scanner(System.in);
                    System.out.println(music.getTitle() + " is already in this playlist");
                    System.out.print("Would you add it anyway ? [y/N] : ");
                    String input = scanner.nextLine().toLowerCase();
                    if (List.of("yes", "y").contains(input)) break;
                    else if (!List.of("no", "n", "").contains(input)) return;
                    else System.out.println("Invalid input");
                } while (true);
            else {
                System.out.println("Error: " + executor.getName() + " is already added to this playlist");
                return;
            }
        System.out.println(music.getTitle() + " added to the " + this.getTitle() + '\n');
        this.playlist.add(music);
        this.updateSize();
        this.updateTime();
    }

    private void add() {
        Music newMusic = Music.select(null);
        if (newMusic == null) return;

        this.add(newMusic, true, this.getOwner());
    }

    public void remove(Music music, @NotNull Account executor) {
        if (!executor.hasPlaylistRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to remove from " + this);
            return;
        }

        if (this.playlist.remove(music)) {
            System.out.println(music + " removed from " + this.getTitle());
            this.updateSize();
            this.updateTime();
        } else System.out.println(music.getTitle() + " can't be removed from " + this);
        System.out.println();
    }

    protected void remove() {
        if (this.getPlaylist().isEmpty()) {
            System.out.println("Error: " + this.getTitle() + " is empty");
            return;
        }

        Action action = new Action("Choose a music to remove");
        for (Music music : this.getPlaylist()) action.add(music.getTitle());

        int index = action.select();
        Music music = this.playlist.remove(index);
        this.updateSize();
        this.updateTime();

        if (this.getClass().equals(Album.class)) music.setAlbum(null);
    }

    protected void addCollaborator(Account executor) {
        Account newUser;
        if (this.getClass() == Album.class) newUser = Artist.select(executor);
        else newUser = User.select(executor);

        if (newUser == null) return;
        if (this.getOwner().equals(newUser) || this.getCollaborators().contains(newUser)) {
            System.out.println("Error: " + newUser.getName() + " is already a collaborator to " + this.getTitle() + "\n");
            return;
        }
        this.collaborators.add(newUser);
    }

    protected void removeCollaborator() {
        Action action = new Action("Choose a collaborator to remove");
        for (Account collaborator : this.getCollaborators()) action.add(collaborator.toString());

        int index = action.select();
        this.collaborators.remove(index);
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

    // static methods

    @Contract("_ -> new")
    public static @NotNull Playlist create(User creator) {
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
        List<User> userCollaborators = List.of("y", "yes").contains(choice) ? User.createList(List.of(creator), creator) : new ArrayList<>();
        List<Account> collaborators = new ArrayList<>(userCollaborators);

        System.out.print("Do you already want to add music ? [y/N] : ");
        input = new Scanner(System.in);
        choice = input.nextLine().toLowerCase();
        List<Music> musicList = List.of("y", "yes").contains(choice) ? Music.createList(null, true, creator) : null;

        System.out.println();
        return new Playlist(title, creator, collaborators, musicList);
    }

    @Contract("_ -> new")
    public static @NotNull Playlist create(Admin admin) {
        Scanner input;

        String title;
        do {
            System.out.print("Playlist title : ");
            input = new Scanner(System.in);
            title = input.nextLine();
        } while (title == null || title.isEmpty());

        System.out.println("Select owner of this playlist");
        User owner;
        do {
            owner = User.select(admin);
        } while (owner == null);

        System.out.print("Are there any collaborators ? [y/N] : ");
        input = new Scanner(System.in);
        String choice = input.nextLine().toLowerCase();
        List<User> userCollaborators = List.of("y", "yes").contains(choice) ? User.createList(null, admin) : new ArrayList<>();
        List<Account> collaborators = new ArrayList<>(userCollaborators);


        System.out.print("Do you already want to add music ? [y/N] : ");
        input = new Scanner(System.in);
        choice = input.nextLine().toLowerCase();
        List<Music> musicList = List.of("y", "yes").contains(choice) ? Music.createList(null, true, admin) : null;

        System.out.println();
        return new Playlist(title, owner, collaborators, musicList);
    }

    public static @Nullable Playlist select() {
        if (getPublicList().isEmpty()) {
            System.out.println("No playlist is currently in public");
            return null;
        }

        Action action = new Action("Choose a playlist :");
        for (Playlist playlist : getPublicList()) action.add(playlist.toSelect());
        int index = action.select();

        return getPublicList().get(index);
    }

}