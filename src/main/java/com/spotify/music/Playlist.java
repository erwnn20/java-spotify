package com.spotify.music;

import com.spotify.data.Data;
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
    private int id = -1;
    private String title;
    private List<Integer> playlistIds;
    private Autorisation autorisation;
    private int ownerId;
    private List<Integer> collaboratorIds; // switch to set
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
        list.add(this);
        this.setId(Playlist.getList().size());

        this.setTitle(title);
        this.setPlaylist(musicList);
        this.setAutorisation(Autorisation.PUBLIC);
        this.setOwner(owner);
        this.setCollaborators(collaborators);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(@NotNull String title) {
        this.title = title;
    }

    public List<Integer> getPlaylistIds() {
        return playlistIds;
    }

    public void setPlaylistIds(List<Integer> playlistIds) {
        this.playlistIds = playlistIds != null ? playlistIds : new ArrayList<>();
        this.updateSize();
        this.updateTime();
    }

    public List<Music> playlist() {
        List<Music> playlist = new ArrayList<>();
        for (Integer id : this.getPlaylistIds())
            playlist.add(Music.getById(id));
        return playlist;
    }

    public void setPlaylist(List<Music> playlist) {
        List<Integer> playlistIds = new ArrayList<>();
        if (playlist != null)
            for (Music music : playlist)
                playlistIds.add(music.getId());
        this.setPlaylistIds(playlistIds);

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

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public Account owner() {
        return Account.getById(this.getOwnerId());
    }

    public void setOwner(@NotNull Account owner) {
        if (this.owner() instanceof User)
            ((User) this.owner()).removePlaylist(this, false, owner);
        this.setOwnerId(owner.getId());
        if (this.owner() instanceof User) ((User) this.owner()).addPlaylist(this, false, owner);
    }

    public List<Integer> getCollaboratorIds() {
        return collaboratorIds;
    }

    public void setCollaboratorIds(List<Integer> collaboratorIds) {
        this.collaboratorIds = collaboratorIds != null ? collaboratorIds : new ArrayList<>();
    }

    public List<Account> collaborators() {
        List<Account> collaborators = new ArrayList<>();
        if (this.getCollaboratorIds() != null)
            for (Integer id : this.getCollaboratorIds())
                collaborators.add(Account.getById(id));
        return collaborators;
    }

    public void setCollaborators(List<Account> collaborators) {
        List<Account> oldCollaborators = new ArrayList<>();
        if (this.getCollaboratorIds() != null)
            for (Integer accountId : this.getCollaboratorIds())
                oldCollaborators.add(Account.getById(accountId));
        for (Account collaborator : oldCollaborators)
            if (collaborator instanceof User)
                ((User) collaborator).removePlaylist(this, false, collaborator);

        List<Integer> newCollaboratorIds = new ArrayList<>();
        if (collaborators != null)
            for (Account collaborator : collaborators) {
                newCollaboratorIds.add(collaborator.getId());
                if (collaborator instanceof User)
                    ((User) collaborator).addPlaylist(this, false, collaborator);
            }
        this.setCollaboratorIds(newCollaboratorIds);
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
        Playlist playlist = (Playlist) o;
        return getId() == playlist.getId() && getOwnerId() == playlist.getOwnerId() && getSize() == playlist.getSize() && getTime() == playlist.getTime() && Objects.equals(getTitle(), playlist.getTitle()) && Objects.equals(getPlaylistIds(), playlist.getPlaylistIds()) && getAutorisation() == playlist.getAutorisation() && Objects.equals(getCollaboratorIds(), playlist.getCollaboratorIds());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getTitle(), getPlaylistIds(), getAutorisation(), getOwnerId(), getCollaboratorIds(), getSize(), getTime());
    }

    // format methods

    @Override
    public String toString() {
        return this.getTitle() + " (" + this.owner() + ")";
    }

    @Override
    public String toSelect() {
        return this.getTitle() +
                " - " + this.owner() +
                " (" + this.getSize() + " title" + (this.getSize() > 1 ? "s" : "") +
                ", " + this.formatTime() + ")";
    }

    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(this.getTitle()).append("\n");

        output.append("Playlist (").append(this.getSize()).append(") ").append(this.formatTime()).append(" : \n");
        if (this.playlist() != null && !this.playlist().isEmpty())
            for (Music music : this.playlist()) output.append("\t- ").append(music.toSelect()).append('\n');
        else output.append("\tNo music in the playlist\n");

        output.append("Autorisation: ").append(this.getAutorisation() != null ? this.getAutorisation().name() : "No autorisation").append("\n");
        output.append("Owner: ").append(this.owner() != null ? this.owner().toString() : "No owner").append("\n");
        output.append("Collaborators: ");
        if (this.collaborators() != null && !this.collaborators().isEmpty()) {
            StringJoiner joiner = new StringJoiner(", ");
            for (Account collaborator : this.collaborators()) joiner.add(collaborator.getName());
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
        if (this.playlist().isEmpty()) {
            System.out.println(this.getTitle() + " is empty, no music to listen");
            return;
        }

        int index;
        if (random) index = ThreadLocalRandom.current().nextInt(this.playlist().size());
        else {
            Action action = new Action("Select a song :");
            for (Music music : this.playlist()) action.add(music.toSelect());
            index = action.select();
        }

        while (true) {
            this.playlist().get(index).listen(executor, false);

            System.out.print("Stop listening to " + this.getTitle() + " ? [y/N] : ");

            Scanner scanner = new Scanner(System.in);
            String input = scanner.nextLine().toLowerCase();

            if (List.of("yes", "y").contains(input)) break;
            else {
                if (!List.of("no", "n", "").contains(input)) System.out.println("Invalid input, playlist continue...");
                if (random) index = ThreadLocalRandom.current().nextInt(this.playlist().size());
                else index = (index + 1) % this.playlist().size();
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
                case 0 -> this.setTitle(Music.newTitle(this.getTitle()));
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
        for (Music music : this.playlist()) if (music != null) newTime += music.getTime();
        this.setTime(newTime);
    }

    private void updateSize() {
        this.setSize(this.playlist().size());
    }

    public void add(Music music, boolean duplicates, @NotNull Account executor) {
        if (!executor.hasPlaylistRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to add to this playlist");
            return;
        }
        if (this.playlist().contains(music))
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
        this.playlistIds.add(music.getId());
        this.updateSize();
        this.updateTime();
    }

    private void add() {
        Music newMusic = Music.select(null);
        if (newMusic == null) return;

        this.add(newMusic, true, this.owner());
    }

    public void remove(Music music, @NotNull Account executor) {
        if (!executor.hasPlaylistRight(this)) {
            System.out.println("Error: " + executor.getName() + " is not allowed to remove from " + this);
            return;
        }

        if (this.getPlaylistIds().contains(music.getId())) {
            int musicIndex = this.getPlaylistIds().indexOf(music.getId());
            this.playlistIds.remove(musicIndex);

            System.out.println(music + " removed from " + this.getTitle());
            this.updateSize();
            this.updateTime();
        } else System.out.println(music.getTitle() + " can't be removed from " + this);
        System.out.println();
    }

    protected void remove() {
        if (this.playlist().isEmpty()) {
            System.out.println("Error: " + this.getTitle() + " is empty");
            return;
        }

        Action action = new Action("Choose a music to remove");
        for (Music music : this.playlist()) action.add(music.getTitle());

        int index = action.select();
        Integer musicId = this.playlistIds.remove(index);
        this.updateSize();
        this.updateTime();

        Music music = Music.getById(musicId);
        if (this instanceof Album && music != null) music.setAlbum(null);
    }

    protected void addCollaborator(Account executor) {
        Account newUser;
        if (this instanceof Album) newUser = Artist.select(executor);
        else newUser = User.select(executor);

        if (newUser == null) return;
        if (this.owner().equals(newUser) || this.collaborators().contains(newUser)) {
            System.out.println("Error: " + newUser.getName() + " is already a collaborator to " + this.getTitle() + "\n");
            return;
        }
        this.collaboratorIds.add(newUser.getId());
    }

    protected void removeCollaborator() {
        Action action = new Action("Choose a collaborator to remove");
        for (Account collaborator : this.collaborators()) action.add(collaborator.toString());

        int index = action.select();
        this.collaboratorIds.remove(index);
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

        List<Music> musicList = createMusicList(creator);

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

        List<Music> musicList = createMusicList(admin);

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

    private static @Nullable List<Music> createMusicList(Account executor) {
        System.out.print("Do you already want to add music ? [y/N] : ");
        Scanner input = new Scanner(System.in);
        String choice = input.nextLine().toLowerCase();
        return List.of("y", "yes").contains(choice) ? Music.createList(null, true, executor) : null;
    }

    public static @Nullable Playlist getById(int id) {
        for (Playlist playlist1 : Playlist.getList())
            if (playlist1.getId() == id) return playlist1;
        return null;
    }

    /**
     * Saves the list of Playlist objects, excluding those that are instances of Album, to a JSON file.
     * This method retrieves the current list of Playlist objects, filters out those that are instances of Album,
     * and saves the remaining playlists to a file named "playlist.json".
     * It uses the Data.save method to perform the saving operation.
     */
    public static void save() {
        List<Playlist> playlists = new ArrayList<>();
        for (Playlist playlist : Playlist.getList())
            if (!(playlist instanceof Album)) playlists.add(playlist);
        Data.save(new ArrayList<>(playlists), "playlist.json");
    }

    /**
     * Loads the list of Playlist objects from a JSON file.
     * <p>
     * This method loads Playlist objects from a file named "playlist.json" and updates the Playlist list.
     * It uses the Data.loadPlaylist method to perform the loading operation.
     */
    public static void load() {
        String resourcePath = "playlist.json";
        Data.loadPlaylist(resourcePath);
    }



}