package com.spotify.music;

import com.spotify.user.*;
import com.spotify.data.Data;
import com.spotify.util.Action;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Represents a playlist that contains a collection of {@link Music}.
 * <p>
 * Playlists can be either public or private, and can have an owner and collaborators.
 * </p>
 */
public class Playlist implements Listenable {
    private int id = 0;
    private String title;
    private List<Integer> playlistIds;
    private Authorisation authorisation;
    private int ownerId;
    private List<Integer> collaboratorIds;
    private int size;
    private int time;

    private static final List<Playlist> list = new ArrayList<>();
    private static final List<Playlist> publicList = new ArrayList<>();
    private static final String resourcesFile = "playlist.json";

    /**
     * A thread that continuously updates "Discover of the week" playlist with random music.
     * <p>
     * The thread get the {@code "Discover of the week"} playlist (identified by ID -1) and, if found,
     * periodically updates it with a specified number of random music tracks from the
     * available music list.
     * </p>
     */
    private static final Thread discoverPlaylist = new Thread(() -> {
        Playlist discoverPlaylist = Playlist.getById(-1);

        if (discoverPlaylist != null)
            while (!Thread.currentThread().isInterrupted()) {
                int playlistSize = Math.min(10, Music.getList().size());

                try {
                    List<Music> newPlaylist = new ArrayList<>();
                    for (int i = 0; i < playlistSize; i++) {
                        int musicIndex = ThreadLocalRandom.current().nextInt(Music.getList().size());
                        Music music = Music.getList().get(musicIndex);
                        if (!newPlaylist.contains(music)) newPlaylist.add(music);
                        else i--;
                    }
                    discoverPlaylist.setPlaylist(newPlaylist);
                    Thread.sleep(1000 * 60 * 2);
                } catch (InterruptedException e) {
                    break;
                }
            }
    });

    /**
     * Enum representing the authorization level of the playlist.
     */
    public enum Authorisation {
        PUBLIC, PRIVATE
    }

    /**
     * Default constructor that initializes an empty playlist and adds it to the list of playlists.
     */
    public Playlist() {
        list.add(this);
    }

    /**
     * Constructor that initializes a playlist with specified parameters and adds it to the list of playlists.
     *
     * @param title         the title of the playlist
     * @param owner         the owner of the playlist
     * @param collaborators the collaborators of the playlist
     * @param musicList     the initial list of music tracks in the playlist
     */
    public Playlist(@NotNull String title, @NotNull Account owner, List<Account> collaborators, List<Music> musicList) {
        list.add(this);
        this.setId(Playlist.getList().size());

        this.setTitle(title);
        this.setPlaylist(musicList);
        this.setAuthorisation(Authorisation.PUBLIC);
        this.setOwner(owner);
        this.setCollaborators(collaborators);
    }

    /**
     * Gets the ID of the playlist.
     *
     * @return the playlist ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the ID of the playlist.
     * <p>
     * <b>Warning:</b> Manually setting the ID of the playlist may create conflicts with other playlists.
     *
     * @param id the new playlist ID.
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * @return the title of the playlist
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of the playlist.
     *
     * @param title new title of the playlist
     */
    public void setTitle(@NotNull String title) {
        this.title = title;
    }

    /**
     * @return the list of music IDs in the playlist.
     */
    public List<Integer> getPlaylistIds() {
        return playlistIds;
    }

    /**
     * Sets the list of music IDs in the playlist, then updates time and size value of this object.
     *
     * @param playlistIds the new list of music IDs.
     */
    public void setPlaylistIds(List<Integer> playlistIds) {
        this.playlistIds = playlistIds != null ? playlistIds : new ArrayList<>();
        this.updateSize();
        this.updateTime();
    }

    /**
     * @return the list of {@link Music} in the playlist.
     */
    public List<Music> playlist() {
        List<Music> playlist = new ArrayList<>();
        for (Integer id : this.getPlaylistIds())
            playlist.add(Music.getById(id));
        return playlist;
    }

    /**
     * Sets the list of music tracks in the playlist.
     * Updates the size and total time of the playlist accordingly.
     *
     * @param playlist the new list of music tracks in the playlist
     */
    public void setPlaylist(List<Music> playlist) {
        List<Integer> playlistIds = new ArrayList<>();
        if (playlist != null)
            for (Music music : playlist)
                playlistIds.add(music.getId());
        this.setPlaylistIds(playlistIds);

        this.updateSize();
        this.updateTime();
    }

    /**
     * @return the authorization level of the playlist
     */
    public Authorisation getAuthorisation() {
        return authorisation;
    }

    /**
     * Sets the authorization level (public or private) of the playlist.
     * Updates the public playlist list accordingly.
     *
     * @param authorisation the new {@link Authorisation} level of the playlist
     */
    public void setAuthorisation(@NotNull Playlist.Authorisation authorisation) {
        this.authorisation = authorisation;
        if (this.getAuthorisation().equals(Authorisation.PUBLIC)) publicList.add(this);
        else publicList.remove(this);
    }

    /**
     * @return the owner ID of the playlist.
     */
    public int getOwnerId() {
        return ownerId;
    }

    /**
     * Sets the owner ID of the playlist.
     *
     * @param ownerId the new owner ID.
     */
    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    /**
     * Gets the owner {@link Account} of the playlist.
     *
     * @return the owner {@link Account} of the playlist.
     */
    public Account owner() {
        return Account.getById(this.getOwnerId());
    }

    /**
     * Sets the owner of the playlist.
     * Updates the owner's playlist association accordingly.
     *
     * @param owner the new owner of the playlist
     */
    public void setOwner(@NotNull Account owner) {
        if (this.owner() instanceof User)
            ((User) this.owner()).removePlaylist(this, false, owner);
        this.setOwnerId(owner.getId());
        if (this.owner() instanceof User) ((User) this.owner()).addPlaylist(this, false, owner);
    }

    /**
     * @return the list of collaborator IDs of the playlist.
     */
    public List<Integer> getCollaboratorIds() {
        return collaboratorIds;
    }

    /**
     * Sets the list of collaborator IDs of the playlist.
     *
     * @param collaboratorIds the new list of collaborator IDs.
     */
    public void setCollaboratorIds(List<Integer> collaboratorIds) {
        this.collaboratorIds = collaboratorIds != null ? collaboratorIds : new ArrayList<>();
    }

    /**
     * @return the list of collaborators {@link Account} of the playlist
     */
    public List<Account> collaborators() {
        List<Account> collaborators = new ArrayList<>();
        if (this.getCollaboratorIds() != null)
            for (Integer id : this.getCollaboratorIds())
                collaborators.add(Account.getById(id));
        return collaborators;
    }

    /**
     * Sets the list of collaborators of the playlist.
     * Updates each collaborator's playlist association accordingly.
     *
     * @param collaborators the new list of collaborators of the playlist
     */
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

    /**
     * @return the size (number of tracks) of the playlist
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets the size (number of tracks) of the playlist.
     *
     * @param size the new size of the playlist
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * @return the total time (in seconds) of all tracks in the playlist
     */
    public int getTime() {
        return time;
    }

    /**
     * Sets the total time (in seconds) of all tracks in the playlist.
     *
     * @param time the new total time of the playlist in seconds
     */
    public void setTime(int time) {
        this.time = time;
    }

    /**
     * @return the list of all playlists
     */
    public static List<Playlist> getList() {
        return list;
    }

    /**
     * @return the list of all public playlists
     */
    public static List<Playlist> getPublicList() {
        return publicList;
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * Two playlists are considered equal if they have the same size, total time, title,
     * playlist content, authorization status, owner, and collaborators.
     *
     * @param o the reference object with which to compare
     * @return {@code true} if this playlist is equal to the object argument; {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Playlist playlist = (Playlist) o;
        return getId() == playlist.getId() && getOwnerId() == playlist.getOwnerId() && getSize() == playlist.getSize() && getTime() == playlist.getTime() && Objects.equals(getTitle(), playlist.getTitle()) && Objects.equals(getPlaylistIds(), playlist.getPlaylistIds()) && getAuthorisation() == playlist.getAuthorisation() && Objects.equals(getCollaboratorIds(), playlist.getCollaboratorIds());
    }

    /**
     * Returns a hash code value for the playlist.
     * The hash code is based on the title, playlist content, authorization status,
     * owner, collaborators, size, and total time of the playlist.
     *
     * @return a hash code value for this playlist
     */
    @Override
    public int hashCode() {
        return Objects.hash(getId(), getTitle(), getPlaylistIds(), getAuthorisation(), getOwnerId(), getCollaboratorIds(), getSize(), getTime());
    }

    // format methods

    /**
     * Returns a string representation of the playlist.
     * <p>
     * Example of output:
     * <pre>{@code
     * My Playlist (John Doe)
     * }</pre>
     * </p>
     *
     * @return a string containing the title of the playlist and the owner's name
     */
    @Override
    public String toString() {
        return this.getTitle() + " (" + this.owner() + ")";
    }

    /**
     * Returns a string representation of the playlist suitable for selection purposes.
     * <p>
     * Example of output:
     * <pre>{@code
     * My Playlist - John Doe (15 titles, 1:25:30)
     * }</pre>
     * </p>
     *
     * @return a string containing the title, owner, size, and total time of the playlist
     */
    @Override
    public String toSelect() {
        return this.getTitle() +
                " - " + this.owner() +
                " (" + this.getSize() + " title" + (this.getSize() > 1 ? "s" : "") +
                ", " + this.formatTime() + ")";
    }

    /**
     * Returns a detailed string representation of the playlist.
     * <p>
     * Example of output:
     * <pre>{@code
     * Title: My Playlist
     * Playlist (15) 1h25 :
     *     - Song 1 by Artist A, Artist B - 19 jun. 2024 (Album: Album Title)
     *     - Song 2 by Artist C, Artist D - 19 jun. 2024 (No album)
     *     ...
     * Authorisation: PUBLIC
     * Owner: John Doe
     * Collaborators: Jane Smith, Mike Johnson
     * }</pre>
     * </p>
     *
     * @return a detailed string representation of the playlist including title, playlist contents,
     * authorization status, owner, and collaborators
     */
    @Override
    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(this.getTitle()).append("\n");

        output.append("Playlist (").append(this.getSize()).append(") ").append(this.formatTime()).append(" : \n");
        if (this.playlist() != null && !this.playlist().isEmpty())
            for (Music music : this.playlist()) output.append("\t- ").append(music.toSelect()).append('\n');
        else output.append("\tNo music in the playlist\n");

        output.append("Authorisation: ").append(this.getAuthorisation() != null ? this.getAuthorisation().name() : "No authorisation").append("\n");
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

    /**
     * Formats the time duration in seconds into a human-readable format.
     * <p>
     * Example of output:
     * <pre>{@code
     * 1h30   // for 5400 seconds (1 hour 30 minutes)
     * 45:30  // for 2730 seconds (45 minutes 30 seconds)
     * }</pre>
     * </p>
     *
     * @return a string representation of the time duration formatted as hours and minutes,
     * or minutes and seconds if less than an hour
     */
    protected String formatTime() {
        return this.getTime() >= 3600 ? String.format("%dh%02d", this.getTime() / 3600, (this.getTime() % 3600) / 60) : String.format("%d:%02d", this.getTime() / 60, this.getTime() % 60);
    }

    // utils methods

    /**
     * Allows an account to listen to the playlist. If the playlist is private and the executor
     * does not have sufficient rights, access will be denied.
     *
     * <p>
     * The method prompts the user to select a song either randomly or by choice and plays it until the user decides to stop.
     * </p>
     *
     * @param executor the account trying to listen to the playlist
     * @param random   true to select a song randomly, false to select manually
     */
    @Override
    public void listen(Account executor, boolean random) {
        try {
            if (this.getAuthorisation().equals(Authorisation.PRIVATE))
                executor.hasPlaylistRight(this);
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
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

        System.out.println(executor.getName() + " stop listening to " + this.getTitle() + '\n');
    }

    /**
     * Allows the owner or authorized collaborator to modify the playlist. The method presents a menu
     * of options including changing the title, adding/removing music, adding/removing collaborators,
     * and changing the playlist's authorization status (public/private).
     *
     * @param executor the account attempting to modify the playlist
     */
    public void modify(@NotNull Account executor) {
        try {
            executor.hasPlaylistRight(this);
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return;
        }

        Action action = new Action();
        while (true) {
            action.setMessage(this.toStringFull() + "\nWhat do you want to change ?");
            action.setList(List.of("Title", "Add music", "Remove music", "Add a collaborator", "Remove a collaborator",
                    (this.getAuthorisation() == Authorisation.PUBLIC) ? "Make the playlist private" : "Make the playlist public", "Exit"));
            int index = action.select();

            switch (index) {
                case 0 -> this.setTitle(Music.newTitle(this.getTitle()));
                case 1 -> this.add();
                case 2 -> this.remove();
                case 3 -> this.addCollaborator(executor);
                case 4 -> this.removeCollaborator();
                case 5 -> {
                    this.switchAuthorisation();
                    System.out.println("Authorisation is now " + this.getAuthorisation() + '\n');
                }
                case 6 -> {
                    return;
                }
            }
        }
    }

    /**
     * Recalculates the total time of all music tracks in the playlist and updates the playlist's time attribute.
     */
    private void updateTime() {
        int newTime = 0;
        for (Music music : this.playlist()) if (music != null) newTime += music.getTime();
        this.setTime(newTime);
    }

    /**
     * Updates the size of the playlist based on the number of music tracks it contains.
     */
    private void updateSize() {
        this.setSize(this.playlist().size());
    }

    /**
     * Adds a music track to the playlist. If duplicates are allowed and the music track is already
     * in the playlist, it prompts the user for confirmation before adding.
     *
     * @param music      the music track to add
     * @param duplicates {@code true} to allow duplicates, {@code false} otherwise
     * @param executor   the account attempting to add music to the playlist
     */
    public void add(Music music, boolean duplicates, @NotNull Account executor) {
        try {
            executor.hasPlaylistRight(this);
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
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
                    else if (List.of("no", "n", "").contains(input)) return;
                    else System.out.println("Invalid input");
                    System.out.println();
                } while (true);
            else {
                System.out.println("Error: " + executor.getName() + " is already added to " + this);
                return;
            }
        System.out.println(music.getTitle() + " added to " + this.getTitle());
        this.playlistIds.add(music.getId());
        this.updateSize();
        this.updateTime();
    }

    /**
     * Prompts the user to select a music track to add to the playlist and adds it.
     */
    private void add() {
        Music newMusic = Music.select(null);
        if (newMusic == null) return;

        this.add(newMusic, true, this.owner());
        System.out.println();
    }

    /**
     * Removes a specific music track from the playlist.
     *
     * @param music    the music track to remove
     * @param executor the account attempting to remove music from the playlist
     */
    public void remove(Music music, @NotNull Account executor) {
        try {
            executor.hasPlaylistRight(this);
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return;
        }

        if (this.getPlaylistIds().contains(music.getId())) {
            int musicIndex = this.getPlaylistIds().indexOf(music.getId());
            this.playlistIds.remove(musicIndex);

            System.out.println(music + " removed from " + this.getTitle());
            this.updateSize();
            this.updateTime();
        } else System.out.println(music.getTitle() + " can't be removed from " + this);
    }

    /**
     * Prompts the user to select a music track to remove from the playlist and removes it.
     */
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
        System.out.println();
    }

    /**
     * Adds a collaborator to the playlist. The type of collaborator ({@link User} or {@link Artist}) is determined
     * based on the playlist's type.
     *
     * @param executor the account attempting to add a collaborator
     */
    protected void addCollaborator(Account executor) {
        Account newUser;
        if (this instanceof Album) newUser = Artist.select(executor);
        else newUser = User.select(executor);

        if (newUser == null) return;
        if (this.owner().equals(newUser) || this.collaborators().contains(newUser)) {
            System.out.println("Error: " + newUser.getName() + " is already a collaborator to " + this.getTitle() + '\n');
            return;
        }
        this.collaboratorIds.add(newUser.getId());
    }

    /**
     * Prompts the user to select a collaborator to remove from the playlist and removes them.
     */
    protected void removeCollaborator() {
        if (this.getCollaboratorIds().isEmpty()) {
            System.out.println(this.getTitle() + " as no collaborator\n");
            return;
        }

        Action action = new Action("Choose a collaborator to remove");
        for (Account collaborator : this.collaborators()) action.add(collaborator.toString());

        int index = action.select();
        this.collaboratorIds.remove(index);
    }

    /**
     * Toggles the authorization status of the playlist between public and private.
     */
    private void switchAuthorisation() {
        if (this.getAuthorisation() == Authorisation.PRIVATE) {
            this.setAuthorisation(Authorisation.PUBLIC);
            publicList.add(this);
        } else {
            this.setAuthorisation(Authorisation.PRIVATE);
            publicList.remove(this);
        }
    }

    // static methods

    /**
     * Creates a new playlist with the specified creator as the owner. Prompts the user to enter
     * a title for the playlist and optionally add collaborators and music tracks.
     *
     * @param creator the user creating the playlist
     * @return the newly created playlist
     */
    @Contract("_ -> new")
    public static @NotNull Playlist create(User creator) {
        Scanner input;

        String title;
        do {
            System.out.print("Playlist title : ");
            input = new Scanner(System.in);
            title = input.nextLine();
        } while (title == null || title.isEmpty());

        List<Account> collaborators = new ArrayList<>(Playlist.createCollaboratorsList(List.of(creator), creator));
        List<Music> musicList = Playlist.createMusicList(creator, true);

        return new Playlist(title, creator, collaborators, musicList);
    }

    /**
     * Creates a new playlist with the specified admin selecting the owner. Prompts the admin to enter
     * a title for the playlist, select an owner, and optionally add collaborators and music tracks.
     *
     * @param admin the admin creating the playlist
     * @return the newly created playlist
     */
    @Contract("_ -> new")
    public static @NotNull Playlist create(Admin admin) {
        Scanner input;

        String title;
        do {
            System.out.print("Playlist title : ");
            input = new Scanner(System.in);
            title = input.nextLine();
        } while (title == null || title.isEmpty());

        System.out.println("\nSelect owner of this playlist");
        User owner;
        do {
            owner = User.select(admin);
        } while (owner == null);

        List<Account> collaborators = new ArrayList<>(Playlist.createCollaboratorsList(List.of(owner), admin));
        List<Music> musicList = Playlist.createMusicList(admin, true);

        System.out.println("\nNew playlist created : " + title);
        return new Playlist(title, owner, collaborators, musicList);
    }

    /**
     * Allows a user to select a playlist from the public list. Displays a list of available playlists
     * and prompts the user to choose one.
     *
     * @return the selected playlist, or null if no public playlists are available
     */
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

    private static @NotNull List<User> createCollaboratorsList(List<User> excludes, Account executor) {
        Scanner input;
        List<User> userCollaborators = null;
        do {
            System.out.print("Are there any collaborators ? [y/N] : ");
            input = new Scanner(System.in);
            String choice = input.nextLine().toLowerCase();
            if (List.of("y", "yes").contains(choice))
                userCollaborators = User.createList(excludes, executor);
            else if (List.of("n", "no", "").contains(choice))
                userCollaborators = new ArrayList<>();
            else System.out.println("Invalid input.\n");
        } while (userCollaborators == null);
        return userCollaborators;
    }

    /**
     * Prompts the executor to decide whether to create a list of music tracks to add to the playlist.
     * If chosen, it invokes the {@link Music} class to create a list of music tracks.
     *
     * @param executor the account attempting to create the music list
     * @return a list of music tracks selected by the executor, or null if not chosen
     * @see Music#createList(List, boolean, Account)
     */
    protected static @Nullable List<Music> createMusicList(Account executor, boolean duplicates) {
        do {
            System.out.print("Do you already want to add music ? [y/N] : ");
            Scanner input = new Scanner(System.in);
            String choice = input.nextLine().toLowerCase();
            if (List.of("y", "yes").contains(choice))
                return Music.createList(null, duplicates, executor);
            else if (List.of("n", "no", "").contains(choice))
                return null;
            else System.out.println("Invalid input.\n");
        } while (true);
    }

    /**
     * Starts the Discover playlist thread.
     * <p>
     * This method initiates the {@code discoverPlaylist} thread, which will start
     * updating the "Discover of the week" playlist with random music tracks.
     * </p>
     *
     * @see Playlist#discoverPlaylist
     */
    public static void startDiscoverPlaylist() {
        Playlist.discoverPlaylist.start();
    }

    /**
     * Stops the Discover playlist thread.
     * <p>
     * This method interrupts the {@code discoverPlaylist} thread, causing it to
     * stop updating the "Discover" playlist.
     * </p>
     *
     * @see Playlist#discoverPlaylist
     */
    public static void stopDiscoverPlaylist() {
        Playlist.discoverPlaylist.interrupt();
    }

    /**
     * Gets a {@link Playlist} by its ID.
     *
     * @param id the ID of the playlist wanted
     * @return the {@link Playlist} object with the specified ID, or {@code null} if not found
     */
    public static @Nullable Playlist getById(int id) {
        for (Playlist playlist1 : Playlist.getList())
            if (playlist1.getId() == id) return playlist1;
        return null;
    }

    /**
     * Saves the current list of all non {@link Album} playlists  to a JSON file named "playlist.json".
     *
     * @see Data#save(List, String)
     */
    public static void save() {
        List<Playlist> playlists = new ArrayList<>();
        for (Playlist playlist : Playlist.getList())
            if (!(playlist instanceof Album)) playlists.add(playlist);
        Data.save(new ArrayList<>(playlists), resourcesFile);
        System.out.println("Playlists saved to " + resourcesFile);
    }

    /**
     * Loads the list of Playlist objects from a JSON file.
     * <p>
     * This method loads Playlist objects from a file named "playlist.json" and updates the Playlist list.
     * It uses the Data.loadPlaylist method to perform the loading operation.
     */
    public static void load() {
        List<Playlist> load = Data.loadPlaylist(resourcesFile);
        if (load.size() == Playlist.getList().size())
            System.out.println("Playlists loaded");
        else System.out.println("Error loading playlists");
    }

}