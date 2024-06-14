package com.spotify.user;

import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Playlist;
import com.spotify.util.Action;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class User extends Account {
    private Map<String, Playlist> playlists;
    private boolean premium;

    private static final List<User> list = new ArrayList<>(); // switch to set

    public User() {
        super();

        playlists = new HashMap<>();
        User.list.add(this);
    }

    public User(String name, String email, String password) {
        super(name, email, password);

        premium = false;
        playlists = new HashMap<>();

        Playlist musicLike = new Playlist("Likes", this, null, null);
        musicLike.setAutorisation(Playlist.Autorisation.PRIVATE);

        this.addPlaylist(musicLike, false, this);
        User.list.add(this);
    }

    public Map<String, Playlist> getPlaylists() {
        return playlists;
    }

    public void setPlaylists(Map<String, Playlist> playlists) {
        this.playlists = playlists;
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
        return isPremium() == user.isPremium() && Objects.equals(getPlaylists(), user.getPlaylists());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getPlaylists(), isPremium());
    }

    //

    public static User create() {
        System.out.println("Creating new user");

        Map<String, String> accountInfo = Account.accountInfo();

        System.out.println("New user created : " + accountInfo.get("username"));
        return new User(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"));
    }

    public static User select() {
        if (list.isEmpty()) {
            System.out.println("Nothing to select, there is no user");
            return create();
        }

        Action action = new Action("Select a user");
        for (User user : list) {
            action.add(user.toString());
        }
        int index = action.select();

        return list.get(index);
    }

    public static List<User> createList(List<User> excludes) {
        if (excludes == null) excludes = new ArrayList<>();

        List<User> users = new ArrayList<>();
        boolean end = false;
        while (!end) {
            Action action = new Action("Select an option for new collaborator :",
                    List.of("Select an existing user", "Create a new user", "Finish"));

            int index = action.select();

            User newUser = null;
            switch (index) {
                case 1:
                    newUser = User.select();
                    break;
                case 2:
                    newUser = User.create();
                    break;
                case 3:
                    end = true;
                    break;
                default:
                    System.out.println("Index out of bounds, please try again");
            }

            if (!end) {
                if (excludes.contains(newUser) || users.contains(newUser)) {
                    System.out.println(newUser + " can't be added to this list");
                } else {
                    users.add(newUser);
                }
            }
        }

        return users;
    }

    @Override
    public void modify() {
        Action action = new Action("What do you want to change ?",
                List.of("Name", "Email", "Password", premium ? "Cancel premium subscription" : "Pass to premium", "Exit"));

        while (true) {
            int index = action.select();

            switch (index) {
                case 0:
                    this.changeName();
                    break;
                case 1:
                    this.changeEmail();
                    break;
                case 2:
                    this.changePassword();
                    break;
                case 3:
                    premium = !premium;
                    if (premium) System.out.println(this.getName() + " is now a premium user");
                    else System.out.println(this.getName() + " is no longer a premium user");
                    break;
                case 4:
                    return;
            }
        }
    }

    public void addPlaylist(Playlist playlist, boolean message, Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error : " + executor.getName() + " not allowed to add a playlist to " + this.getName() + "\n");
            return;
        }
        if (playlists.get(playlist.getTitle().toLowerCase()) != null) {
            System.out.println("Error : Playlist (" + playlist.getTitle() + ") is already added\n");
            return;
        }
        if (!(playlist.getOwner().equals(this) || playlist.getCollaborators().contains(this) || playlist.getAutorisation().equals(Playlist.Autorisation.PUBLIC))) {
            System.out.println("Error : Playlist (" + playlist.getTitle() + " by " + playlist.getOwner() + ") can't be added to playlist List (" + this.getName() + ")\n");
            return;
        }
        this.playlists.put(playlist.getTitle().toLowerCase(), playlist);
        if (message) System.out.println("Playlist " + playlist.getTitle() + " added to " + this.getName());
    }

    public Playlist createPlaylist() {
        System.out.println(this.getName() + " creating a new playlist");
        return Playlist.create(this);
    }

    public Playlist selectPlaylist(boolean selectLike) {
        if (!selectLike && playlists.size() <= 1) {
            System.out.println("No playlist to select");
            return null;
        }

        while (true) {
            Scanner scanner = new Scanner(System.in);
            List<String> keys = new ArrayList<>(playlists.keySet());

            System.out.println("Select an playlist :");
            for (int i = 0; i < keys.size(); i++) {
                if (selectLike) System.out.println((i + 1) + ": " + playlists.get(keys.get(i)).getTitle());
                else if (!keys.get(i).equals("likes"))
                    System.out.println((i + 1) + ": " + playlists.get(keys.get(i)).getTitle());
            }

            System.out.print("\nEnter the name or index of the playlist : ");
            String input = scanner.nextLine().toLowerCase();

            if (!selectLike && input.equals("likes")) input = "";
            if (playlists.containsKey(input)) {
                return playlists.get(input);
            }

            try {
                int index = Integer.parseInt(input) - 1;

                if (0 <= index && index < (keys.size())) {
                    if (!selectLike && keys.get(index).equals("likes")) throw new NumberFormatException();

                    String key = keys.get(index);
                    return playlists.get(key);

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
            } else if (List.of("no", "n").contains(input)) return;
            else System.out.println("Invalid input.\n");

        } while (true);
    }

    public void listen() { // fragmenter en fonction de ce que t'écoute;
        Action action = new Action("What do you want to listen to?",
                List.of("Music", "Your Playlist", "Public Playlist", "Album", "Artist"));

        int index = action.select();

        switch (index) {
            case 0:
                boolean continueListening0 = true;
                Music music = Music.select(this);
                do {
                    music.listen(this, false);
                    System.out.println();

                    boolean continueLoop = true;
                    do {
                        action.setMessage("What's next ?");
                        action.setList(List.of("Continue listening", "Add to a playlist", "Remove from a playlist", "Exit listening"));
                        index = action.select();

                        switch (index) {
                            case 0:
                                continueLoop = false;
                                if (this.isPremium()) music = Music.select(this);
                                else
                                    music = Music.getList().get(ThreadLocalRandom.current().nextInt(Music.getList().size()));
                                break;
                            case 1:
                                Playlist playlist = this.selectPlaylist(true);
                                playlist.add(music, this);
                                break;
                            case 2:
                                Playlist playlist2 = this.selectPlaylist(true);
                                playlist2.remove(music, this);
                                break;
                            case 3:
                                continueLoop = false;
                                continueListening0 = false;
                                break;
                        }
                    } while (continueLoop);
                } while (continueListening0);
                break;
            case 1:
                boolean continueListening1 = true;
                Playlist playlist = this.selectPlaylist(true);
                do {
                    boolean random = true;
                    if (this.isPremium()) {
                        Scanner scanner = new Scanner(System.in);
                        System.out.print("Listen to this playlist in random mode? [y/N] : ");
                        String input = scanner.nextLine().toLowerCase();
                        random = List.of("y", "yes").contains(input);
                    }
                    playlist.listen(this, random);
                    System.out.println();

                    action.setMessage("What's next ?");
                    action.setList(List.of("Change playlist", "Exit listening"));
                    index = action.select();

                    switch (index) {
                        case 0:
                            playlist = this.selectPlaylist(true);
                            break;
                        case 1:
                            continueListening1 = false;
                            break;
                    }
                } while (continueListening1);
                break;
            case 2:
                boolean continueListening2 = true;
                Playlist playlist2 = Playlist.select();
                do {
                    boolean random = true;
                    if (this.isPremium()) {
                        Scanner scanner = new Scanner(System.in);
                        System.out.print("Listen to this playlist in random mode? [y/N] : ");
                        String input = scanner.nextLine().toLowerCase();
                        random = List.of("y", "yes").contains(input);
                    }
                    playlist2.listen(this, random);
                    System.out.println();
                    this.askFollowPlaylist(playlist2);
                    System.out.println();

                    action.setMessage("What's next ?");
                    action.setList(List.of("Change playlist", "Exit listening"));
                    index = action.select();

                    switch (index) {
                        case 0:
                            playlist2 = Playlist.select();
                            break;
                        case 1:
                            continueListening2 = false;
                            break;
                    }
                } while (continueListening2);
                break;
            case 3:
                boolean continueListening3 = true;
                Album album = Album.select();
                do {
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

                    action.setMessage("What's next ?");
                    action.setList(List.of("Change album", "Exit listening"));
                    index = action.select();

                    switch (index) {
                        case 0:
                            album = Album.select();
                            break;
                        case 1:
                            continueListening3 = false;
                            break;
                    }
                } while (continueListening3);
                break;
            case 4:
                boolean continueListening4 = true;
                Artist artist = Artist.select();
                do {
                    boolean random = true;
                    if (this.isPremium()) {
                        Scanner scanner = new Scanner(System.in);
                        System.out.print("Listen to this artist in random mode? [y/N] : ");
                        String input = scanner.nextLine().toLowerCase();
                        random = List.of("y", "yes").contains(input);
                    }
                    artist.listen(this, random);

                    action.setMessage("What's next ?");
                    action.setList(List.of("Change artist", "Exit listening"));
                    index = action.select();

                    switch (index) {
                        case 0:
                            artist = Artist.select();
                            break;
                        case 1:
                            continueListening4 = false;
                            break;
                    }
                } while (continueListening4);
                break;
        }
    }

}
