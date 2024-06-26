package com.spotify.user;

import com.spotify.data.Data;
import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Playlist;
import com.spotify.util.Action;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;


public class User extends Account {
    private Map<String, Integer> playlistIds = new HashMap<>();
    private boolean premium;

    private static final List<User> list = new ArrayList<>(); // switch to set

    public User() {
        super();
        User.list.add(this);
    }

    public User(String name, String email, String password) {
        super(name, email, password);
        this.setPremium(false);

        Playlist musicLike = new Playlist("Likes", this, null, null);
        musicLike.setAutorisation(Playlist.Autorisation.PRIVATE);

        User.list.add(this);
    }

    public Map<String, Integer> getPlaylistIds() {
        return playlistIds;
    }

    public void setPlaylistIds(Map<String, Integer> playlistIds) {
        this.playlistIds = playlistIds != null ? playlistIds : new HashMap<>();
    }

    public Map<String, Playlist> playlists() {
        Map<String, Playlist> playlists = new HashMap<>();
        for (String key : this.getPlaylistIds().keySet())
            playlists.put(key, Playlist.getById(this.getPlaylistIds().get(key)));
        return playlists;
    }

    public boolean isPremium() {
        return premium;
    }

    public void setPremium(boolean premium) {
        this.premium = premium;
    }

    public static List<User> getUserList() {
        return User.list;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        User user = (User) o;
        return isPremium() == user.isPremium() && Objects.equals(getPlaylistIds(), user.getPlaylistIds());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getPlaylistIds(), isPremium());
    }

    // format methods

    @Override
    public String toStringFull() {
        return this.getClass().getSimpleName() + " : " + this.getName() + " (" + (this.isPremium() ? "Premium" : "Free") + ")" + '\n' +
                "E-mail : " + this.getEmail() + '\n';
    }

    // utils methods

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
                }
                case 4 -> {
                    return;
                }
            }
        }
    }

    public void addPlaylist(Playlist playlist, boolean message, @NotNull Account executor) {
        if (!executor.hasAccountRight(this)) {
            System.out.println("Error : " + executor.getName() + " not allowed to add a playlist to " + this.getName() + "\n");
            return;
        }
        if (this.playlists().get(playlist.getTitle().toLowerCase()) != null) {
            System.out.println("Error : Playlist (" + playlist.getTitle() + ") is already added\n");
            return;
        }
        if (!(playlist.owner().equals(this) || playlist.collaborators().contains(this) || playlist.getAutorisation().equals(Playlist.Autorisation.PUBLIC))) {
            System.out.println("Error : Playlist (" + playlist.getTitle() + " by " + playlist.owner() + ") can't be added to playlist List (" + this.getName() + ")\n");
            return;
        }
        this.playlistIds.put(playlist.getTitle().toLowerCase(), playlist.getId());
        if (message) System.out.println("Playlist " + playlist.getTitle() + " added to " + this.getName());
    }

    public void removePlaylist(Playlist playlist, boolean message, @NotNull Account executor) {
        if (!executor.hasAccountRight(this)) {
            System.out.println("Error : " + executor.getName() + " not allowed to remove a playlist to " + this.getName() + "\n");
            return;
        }
        if (this.playlists().get(playlist.getTitle().toLowerCase()) == null) {
            System.out.println("Error : Playlist (" + playlist.getTitle() + ") is not in playlist list of " + this.getName() + "\n");
            return;
        }
        this.playlistIds.remove(playlist.getTitle().toLowerCase());
        if (message) System.out.println("Playlist " + playlist.getTitle() + " removed to " + this.getName());
    }

    public void createPlaylist() {
        System.out.println(this.getName() + " creating a new playlist");
        Playlist.create(this);
    }

    public void modifyPlaylist() {
        final Playlist playlist = this.selectPlaylist(false);
        if (playlist != null) {
            final String exTitle = playlist.getTitle().toLowerCase();
            System.out.println();
            playlist.modify(this);
            if (!playlist.getTitle().toLowerCase().equals(exTitle)) {
                this.playlistIds.remove(exTitle);
                this.addPlaylist(playlist, false, this);
            }
        }
    }

    public Playlist selectPlaylist(boolean selectLike) {
        if (!selectLike && this.playlists().size() <= 1) {
            System.out.println("No playlist to select");
            return null;
        }

        while (true) {
            Scanner scanner = new Scanner(System.in);
            List<String> keys = new ArrayList<>(this.playlists().keySet());

            System.out.println("Select an playlist :");
            for (int i = 0; i < keys.size(); i++)
                if (selectLike) System.out.println((i + 1) + ": " + this.playlists().get(keys.get(i)).toSelect());
                else if (!keys.get(i).equals("likes"))
                    System.out.println((i + 1) + ": " + this.playlists().get(keys.get(i)).getTitle());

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
                System.out.println("Invalid input. Please enter a valid name or index.\n");
            }
        }
    }

    public void askFollowPlaylist(Playlist playlist) {
        do {
            Scanner scanner = new Scanner(System.in);
            System.out.print("Do you want to follow this playlist ? [y/N] : ");
            String input = scanner.nextLine().toLowerCase();

            if (List.of("yes", "y").contains(input)) {
                this.addPlaylist(playlist, true, this);
                return;
            } else if (List.of("no", "n", "").contains(input)) return;
            else System.out.println("Invalid input.\n");

        } while (true);
    }

    // static methods

    public static @Nullable User create(@NotNull Account executor) {
        if (!executor.hasAdminRight()) {
            System.out.println(executor + " can't create user");
            return null;
        }

        System.out.println("Creating new user");
        Map<String, String> accountInfo = Account.accountInfo();

        System.out.println("New user created : " + accountInfo.get("username"));
        return new User(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"));
    }

    public static @Nullable User select(Account executor) {
        if (getUserList().isEmpty()) {
            System.out.println("Nothing to select, there is no user");
            if (executor.hasAdminRight()) return User.create(executor);
            return null;
        }

        Action action = new Action("Select a user");
        for (User user : getUserList()) action.add(user.toString());
        int index = action.select();

        return getUserList().get(index);
    }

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
                    System.out.println(newUser + " can't be added to this list");
                else userList.add(newUser);
        }
    }

    /**
     * Saves the list of User objects to a JSON file.
     * <p>
     * This method retrieves the current list of User objects and saves them to a file named "user.json".
     * It uses the Data.save method to perform the saving operation.
     */
    public static void save() {
        Data.save(new ArrayList<>(User.getUserList()), "user.json");
    }

    /**
     * Loads the list of User objects from a JSON file.
     * <p>
     * This method loads User objects from a file named "user.json" and updates the User list.
     * It uses the Data.loadUser method to perform the loading operation.
     */
    public static void load() {
        String resourcePath = "user.json";
        Data.loadUser(resourcePath);
    }

    // listen methods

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
                    }
                    case 2 -> {
                        Playlist playlist2 = this.selectPlaylist(true);
                        playlist2.remove(music, this);
                    }
                    case 3 -> {
                        return;
                    }
                }
                if (index == 0) break;
            }
        }
    }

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
            System.out.println();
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
            System.out.println();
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
