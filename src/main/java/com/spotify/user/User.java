package com.spotify.user;

import com.spotify.data.Data;
import com.spotify.music.Album;
import com.spotify.music.Listenable;
import com.spotify.music.Music;
import com.spotify.music.Playlist;
import com.spotify.util.Action;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Represents a user account in the system.
 * Inherits from the Account class and includes additional properties specific to users,
 * such as playlists and premium status.
 */
public class User extends Account {
    private Map<String, Integer> playlistIds = new HashMap<>();
    private boolean premium;

    private static final List<User> list = new ArrayList<>();
    private static final String resourcesFile = "user.json";

    /**
     * Default constructor for nes User
     * Adds the newly created User to the list of all users.
     */
    public User() {
        super();
        User.list.add(this);
    }

    /**
     * Constructs a new User with the specified name, email, and password.
     * Initializes the premium status to false and creates a private "Likes" {@link Playlist} for the user.
     * Adds the newly created User to the list of all users.
     *
     * @param name     the name of the user
     * @param email    the email of the user
     * @param password the password of the user
     */
    public User(String name, String email, String password) {
        super(name, email, password);
        this.setPremium(false);

        Playlist musicLike = new Playlist("Likes", this, null, null);
        musicLike.setAuthorisation(Playlist.Authorisation.PRIVATE);

        User.list.add(this);
    }

    /**
     * Retrieves the map of {@link Playlist} IDs associated with this user.
     *
     * @return a {@link Map} where keys are playlist titles and values are playlist IDs
     */
    public Map<String, Integer> getPlaylistIds() {
        return playlistIds;
    }

    /**
     * Sets the map of {@link Playlist} IDs associated with this user.
     *
     * @param playlistIds the map of playlist IDs to set
     */
    public void setPlaylistIds(Map<String, Integer> playlistIds) {
        this.playlistIds = playlistIds != null ? playlistIds : new HashMap<>();
    }

    /**
     * Retrieves the {@link Playlist} associated with this user.
     *
     * @return a map where keys are playlist titles and values are {@link Playlist} objects
     */
    public Map<String, Playlist> playlists() {
        Map<String, Playlist> playlists = new HashMap<>();
        for (String key : this.getPlaylistIds().keySet())
            playlists.put(key, Playlist.getById(this.getPlaylistIds().get(key)));
        return playlists;
    }

    /**
     * Checks if the user has a premium account.
     *
     * @return {@code true} if the user is premium, {@code false} otherwise
     */
    public boolean isPremium() {
        return premium;
    }

    /**
     * Sets the premium status of the user.
     *
     * @param premium the new premium status
     */
    public void setPremium(boolean premium) {
        this.premium = premium;
    }

    /**
     * @return a list of all users
     */
    public static List<User> getUserList() {
        return User.list;
    }

    /**
     * Compares this user to the specified object. The result is true if and only if the argument is not null and is a
     * User object that has the same properties as this user.
     *
     * @param o the object to compare this User against
     * @return true if the given object represents a User equivalent to this user, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        User user = (User) o;
        return isPremium() == user.isPremium() && Objects.equals(getPlaylistIds(), user.getPlaylistIds());
    }

    /**
     * Returns a hash code value for the user. This method is supported for the benefit of hash tables such as those
     * provided by HashMap.
     *
     * @return a hash code value for this user
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getPlaylistIds(), isPremium());
    }

    // format methods

    /**
     * Returns a detailed string representation of the user.
     * <p>
     * Example of output:
     * <pre>{@code
     * User : John Doe (Premium)
     * E-mail : john.doe@example.com
     * }</pre>
     * </p>
     *
     * @return a detailed string representation of the user including class name, name, premium status, and email
     */
    @Override
    public String toStringFull() {
        return this.getClass().getSimpleName() + " : " + this.getName() + " (" + (this.isPremium() ? "Premium" : "Free") + ")" + '\n' +
                "E-mail : " + this.getEmail() + '\n';
    }

    // utils methods

    /**
     * Modifies the attributes of the user. The user can change their {@code name}, {@code email},
     * {@code password}, and {@code premium} status. The changes are applied based on user input.
     */
    @Override
    public void modify() {
        Action action = new Action();

        while (true) {
            action.setMessage(this.toStringFull() + "\nWhat do you want to change ?");
            action.setList(List.of("Name", "Email", "Password", this.isPremium() ? "Cancel premium subscription" : "Pass to premium", "Exit"));
            int index = action.select();

            switch (index) {
                case 0 -> this.changeName();
                case 1 -> this.changeEmail();
                case 2 -> this.changePassword();
                case 3 -> {
                    this.setPremium(!this.isPremium());
                    if (this.isPremium()) System.out.println(this.getName() + " is now a premium user");
                    else System.out.println(this.getName() + " is no longer a premium user");
                    System.out.println();
                }
                case 4 -> {
                    return;
                }
            }
        }
    }

    /**
     * Adds a {@code playlist} to the user's playlist collection if the {@code executor} has the
     * appropriate rights and if the {@code playlist} meets the criteria for addition.
     *
     * @param playlist the {@link Playlist} to be added
     * @param message  whether to display a message after addition
     * @param executor the {@link Account} executing the action
     */
    public void addPlaylist(@NotNull Playlist playlist, boolean message, @NotNull Account executor) {
        try {
            executor.hasAccountRight(this);

            if (!(playlist.owner().equals(this) || playlist.collaborators().contains(this) || playlist.getAuthorisation().equals(Playlist.Authorisation.PUBLIC)))
                throw new AccountRightException("Playlist (" + playlist.getTitle() + " by " + playlist.owner() + ") can't be added to playlist List of " + this.getName());
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return;
        }
        if (this.playlists().get(playlist.getTitle().toLowerCase()) != null) {
            System.out.println("Error : Playlist (" + playlist.getTitle() + ") is already added");
            return;
        }

        this.playlistIds.put(playlist.getTitle().toLowerCase(), playlist.getId());
        if (message) System.out.println("Playlist " + playlist.getTitle() + " added to " + this.getName());
    }

    /**
     * Removes a {@code playlist} from the user's playlist collection if the {@code executor} has the
     * appropriate rights and if the {@code playlist} is in the user's collection.
     *
     * @param playlist the {@link Playlist} to be removed
     * @param message  whether to display a message after removal
     * @param executor the {@link Account} executing the action
     */
    public void removePlaylist(@NotNull Playlist playlist, boolean message, @NotNull Account executor) {
        try {
            executor.hasAccountRight(this);

            if (this.playlists().get(playlist.getTitle().toLowerCase()) == null)
                throw new AccountRightException("Playlist (" + playlist.getTitle() + ") is not in playlist list of " + this.getName());
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return;
        }

        this.playlistIds.remove(playlist.getTitle().toLowerCase());
        if (message) System.out.println("Playlist " + playlist.getTitle() + " removed to " + this.getName());
    }

    /**
     * Initiates the creation of a new {@link Playlist} by the user.
     */
    public void createPlaylist() {
        System.out.println(this.getName() + " creating a new playlist");
        Playlist.create(this);
        System.out.println();
    }

    /**
     * Modifies an existing {@link Playlist} owned by the user. If the playlist title is changed,
     * the playlist is updated in the user's collection.
     */
    public void modifyPlaylist() {
        final Playlist playlist = this.selectPlaylist(false);
        if (playlist != null) {
            final String exTitle = playlist.getTitle().toLowerCase();
            playlist.modify(this);
            if (!playlist.getTitle().toLowerCase().equals(exTitle)) {
                this.playlistIds.remove(exTitle);
                this.addPlaylist(playlist, false, this);
            }
        }
    }

    /**
     * Selects a playlist from the user's collection based on user input.
     * Optionally, the "Likes" playlist can be included in the selection.
     *
     * @param selectLike whether to include the "Likes" playlist in the selection
     * @return the selected {@link Playlist}, or {@code null} if no valid selection is made
     */
    public Playlist selectPlaylist(boolean selectLike) {
        if (!selectLike && this.getPlaylistIds().size() <= 1) {
            System.out.println("No playlist to select");
            return null;
        }

        while (true) {
            Scanner scanner = new Scanner(System.in);
            List<String> keys = new ArrayList<>(this.getPlaylistIds().keySet());

            System.out.println("Select an playlist :");
            for (int i = 0; i < keys.size(); i++)
                if (selectLike)
                    System.out.println("\t" + (i + 1) + " : " + this.playlists().get(keys.get(i)).toSelect());
                else if (!keys.get(i).equals("likes"))
                    System.out.println("\t" + (i + 1) + ": " + this.playlists().get(keys.get(i)).getTitle());

            System.out.print("Enter the name or index of the playlist -> ");
            String input = scanner.nextLine().toLowerCase();

            if (!selectLike && input.equals("likes")) input = "";
            if (this.playlists().containsKey(input)) return this.playlists().get(input);

            try {
                int index = Integer.parseInt(input) - 1;

                if (0 <= index && index < (keys.size())) {
                    if (!selectLike && keys.get(index).equals("likes")) throw new NumberFormatException();

                    String key = keys.get(index);
                    return this.playlists().get(key);
                } else throw new NumberFormatException();
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid name or index.");
            } finally {
                System.out.println();
            }
        }
    }

    /**
     * Asks the user if they want to follow a given playlist.
     * If the user agrees, the playlist is added to the user's collection.
     *
     * @param playlist the {@link Playlist} to be followed
     */
    public void askFollowPlaylist(Playlist playlist) {
        do {
            Scanner scanner = new Scanner(System.in);
            System.out.print("Do you want to follow this playlist ? [y/N] : ");
            String input = scanner.nextLine().toLowerCase();

            if (List.of("yes", "y").contains(input)) {
                this.addPlaylist(playlist, true, this);
                return;
            } else if (List.of("no", "n", "").contains(input)) return;
            else System.out.println("Invalid input.");
            System.out.println();
        } while (true);
    }

    /**
     * Performs a search across available {@link Music}, {@link Playlist} (including private playlists from the user, public playlists, and {@link Album}),
     * and {@link Artist} based on name or title.
     * <p>
     * The user is prompted to enter a search query, which is used to find matching
     * Music, Playlists, or Artists. Results are displayed and the user can select
     * an item to view detailed information and optionally listen to it.
     * </p>
     */
    public void search() {
        Scanner scanner;
        Action action = new Action();
        List<Listenable> results = new ArrayList<>();

        scanner = new Scanner(System.in);
        System.out.println("Elements will be searched by name or title");
        System.out.print("Enter a research : ");
        String input = scanner.nextLine().toLowerCase();

        for (Music music : Music.getList())
            if (music.getTitle().toLowerCase().contains(input) && !results.contains(music)) results.add(music);
        for (Playlist playlist : this.playlists().values())
            if (playlist.getTitle().toLowerCase().contains(input) && !results.contains(playlist)) results.add(playlist);
        for (Playlist playlist : Playlist.getPublicList())
            if (playlist.getTitle().toLowerCase().contains(input) && !results.contains(playlist)) results.add(playlist);
        for (Artist artist : Artist.getArtistList())
            if (artist.getName().toLowerCase().contains(input) && !results.contains(artist)) results.add(artist);

        System.out.println();
        if (results.isEmpty()) {
            System.out.println("No results found\n");
            return;
        }

        action.setMessage("Select an element :");
        for (Listenable item : results) action.add(item.toSelect());
        Listenable selected = results.get(action.select());

        do {
            scanner = new Scanner(System.in);
            System.out.println(selected.toStringFull());
            System.out.print("would you like to listen ? [Y/n] : ");
            input = scanner.nextLine().toLowerCase();

            if (List.of("yes", "y", "").contains(input)) this.listen(selected);
            if (List.of("no", "n", "yes", "y", "").contains(input)) return;
            else System.out.println("Invalid input.");
        } while (true);
    }

    // static methods

    /**
     * Creates a new user if the {@code executor} has admin rights. Prompts the executor
     * for account information and prints a message upon successful creation.
     *
     * @param executor the {@link Account} attempting to create a new user
     * @return the newly created {@link User}, or {@code null} if the {@code executor} lacks admin rights
     */
    public static @Nullable User create(@NotNull Account executor) {
        try {
            executor.hasAdminRight();
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return null;
        }

        System.out.println("Creating new user");
        Map<String, String> accountInfo = Account.accountInfo();

        System.out.println("New user created : " + accountInfo.get("username") + '\n');
        return new User(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"));
    }

    /**
     * Selects an existing user from the user list. If the list is empty and the {@code executor}
     * has admin rights, prompts the creation of a new user.
     *
     * @param executor the {@link Account} attempting to select a user
     * @return the selected {@link User}, or a newly created {@link User} if the list was empty and the {@code executor} has admin rights, or {@code null} otherwise
     */
    public static @Nullable User select(Account executor) {
        if (getUserList().isEmpty()) {
            System.out.println("Nothing to select, there is no user");
            try {
                executor.hasAdminRight();
                return User.create(executor);
            } catch (AccountRightException e) {
                System.out.println(e.getMessage());
                return null;
            }
        }

        Action action = new Action("Select a user");
        for (User user : getUserList()) action.add(user.toString());
        int index = action.select();

        return getUserList().get(index);
    }

    /**
     * Creates a list of users based on user input. Allows the executor to select existing users,
     * create new users, or finish the selection. Users in the exclusion list or already added
     * to the new list are not re-added.
     *
     * @param excludes the list of users to exclude from the selection
     * @param executor the {@link Account} attempting to create the list
     * @return the list of selected or newly created {@link User}
     */
    public static List<User> createList(List<User> excludes, Account executor) {
        if (excludes == null) excludes = new ArrayList<>();

        Action action = new Action("Select an option for new collaborator :",
                List.of("Select an existing user", "Create a new user", "Finish"));

        List<User> userList = new ArrayList<>();
        while (true) {
            User newUser = null;

            int index = action.select();
            switch (index) {
                case 0 -> newUser = User.select(executor);
                case 1 -> newUser = User.create(executor);
                case 2 -> {
                    return userList;
                }
            }
            if (newUser != null)
                if (excludes.contains(newUser) || userList.contains(newUser))
                    System.out.println(newUser + " can't be added to this list\n");
                else userList.add(newUser);
            else System.out.println();
        }
    }

    /**
     * Saves the current list of users to a JSON file named "user.json".
     *
     * @see Data#save(List, String)
     */
    public static void save() {
        Data.save(new ArrayList<>(User.getUserList()), resourcesFile);
        System.out.println("Users saved to " + resourcesFile);
    }

    /**
     * Loads the list of User objects from a JSON file.
     * <p>
     * This method loads User objects from a file named "user.json" and updates the User list.
     * It uses the Data.loadUser method to perform the loading operation.
     */
    public static void load() {
        List<User> load = Data.loadUser(resourcesFile);
        if (load.size() == User.getUserList().size())
            System.out.println("Users loaded");
        else System.out.println("Error loading users");
    }

    // listen methods

    /**
     * Directs the user to listen to the specified Listenable item.
     * <p>
     * Depending on the type of the item ({@link Music}, {@link Album}, {@link Playlist}, {@link Artist}),
     * the appropriate listen method is called.
     * </p>
     *
     * @param item the Listenable item to listen to.
     */
    private void listen(@NotNull Listenable item) {
        System.out.println();
        switch (item) {
            case Music music -> this.listen(music);
            case Album album -> this.listen(album);
            case Playlist playlist -> this.listen(playlist,
                    !this.getPlaylistIds().containsKey(playlist.getTitle().toLowerCase()));
            case Artist artist -> this.listen(artist);
            default ->
                    System.out.println("Error : " + item + " (" + item.getClass().getSimpleName() + ") can't be listened by " + this);
        }
    }

    /**
     * Listens to a specific music track. The user can choose to continue listening,
     * add the track to a playlist, remove the track from a playlist, or exit listening.
     *
     * @param music the {@link Music} to listen to
     */
    private void listen(Music music) {
        Action action = new Action("What's next ?",
                List.of("Continue listening", "Add to a playlist", "Remove from a playlist", "Exit listening"));
        while (true) {
            if (music == null) return;
            music.listen(this, false);
            System.out.println();

            while (true) {
                int index = action.select();
                switch (index) {
                    case 0 -> {
                        if (this.isPremium()) music = Music.select(this);
                        else music = Music.getList().get(ThreadLocalRandom.current().nextInt(Music.getList().size()));
                    }
                    case 1 -> {
                        Playlist playlist = this.selectPlaylist(true);
                        playlist.add(music, true, this);
                        System.out.println();
                    }
                    case 2 -> {
                        Playlist playlist2 = this.selectPlaylist(true);
                        playlist2.remove(music, this);
                        System.out.println();
                    }
                    case 3 -> {
                        return;
                    }
                }
                if (index == 0) break;
            }
        }
    }

    /**
     * Listens to a specific playlist. The user can choose to change the playlist
     * or exit listening. If the playlist is public, the user is prompted to follow it.
     *
     * @param playlist       the {@link Playlist} to listen to
     * @param publicPlaylist indicates whether the playlist comes from the public list
     */
    private void listen(Playlist playlist, boolean publicPlaylist) {
        Action action = new Action("What's next ?",
                List.of("Change playlist", "Exit listening"));

        while (true) {
            if (playlist == null) return;

            boolean random = true;
            if (this.isPremium()) {
                Scanner scanner = new Scanner(System.in);
                System.out.print("Listen to this playlist in random mode? [y/N] : ");
                String input = scanner.nextLine().toLowerCase();
                random = List.of("y", "yes").contains(input);
            }
            playlist.listen(this, random);
            if (publicPlaylist) {
                this.askFollowPlaylist(playlist);
                System.out.println();
            }

            int index = action.select();
            switch (index) {
                case 0 -> playlist = (publicPlaylist) ? Playlist.select() : this.selectPlaylist(true);
                case 1 -> {
                    return;
                }
            }
        }
    }

    /**
     * Listens to a specific album. The user can choose to change the album or exit listening.
     * The user is also prompted to follow the album.
     *
     * @param album the {@link Album} to listen to
     */
    private void listen(Album album) {
        Action action = new Action("What's next ?",
                List.of("Change album", "Exit listening"));

        while (true) {
            if (album == null) return;

            boolean random = true;
            if (this.isPremium()) {
                Scanner scanner = new Scanner(System.in);
                System.out.print("Listen to this album in random mode? [y/N] : ");
                String input = scanner.nextLine().toLowerCase();
                random = List.of("y", "yes").contains(input);
            }
            album.listen(this, random);
            this.askFollowPlaylist(album);
            System.out.println();

            int index = action.select();
            switch (index) {
                case 0 -> album = Album.select();
                case 1 -> {
                    return;
                }
            }
        }
    }

    /**
     * Listens to a specific artist. The user can choose to change the artist or exit listening.
     *
     * @param artist the {@link Artist} to listen to
     */
    private void listen(Artist artist) {
        Action action = new Action("What's next ?",
                List.of("Change artist", "Exit listening"));

        while (true) {
            if (artist == null) return;

            boolean random = true;
            if (this.isPremium()) {
                Scanner scanner = new Scanner(System.in);
                System.out.print("Listen to this artist in random mode? [y/N] : ");
                String input = scanner.nextLine().toLowerCase();
                random = List.of("y", "yes").contains(input);
            }
            artist.listen(this, random);
            System.out.println();

            int index = action.select();
            switch (index) {
                case 0 -> artist = Artist.select(this);
                case 1 -> {
                    return;
                }
            }
        }
    }

    /**
     * Prompts the user to select what they want to listen to: {@link Music}, a personal {@link Playlist},
     * a {@code public Playlist}, an {@link Album}, or an {@link Artist}. The appropriate listening method is then called.
     */
    public void listen() {
        Action action = new Action("What do you want to listen to?",
                List.of("Music", "Your Playlist", "Public Playlist", "Album", "Artist"));
        int index = action.select();

        switch (index) {
            case 0 -> this.listen(Music.select(this));
            case 1 -> this.listen(this.selectPlaylist(true), false);
            case 2 -> this.listen(Playlist.select(), true);
            case 3 -> this.listen(Album.select());
            case 4 -> this.listen(Artist.select(this));
        }
    }

}
