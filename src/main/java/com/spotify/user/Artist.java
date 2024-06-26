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

public class Artist extends Account implements Listenable {
    private List<Integer> albumIds;
    private int singlesId;
    private String description;

    private static final List<Artist> list = new ArrayList<>();

    public Artist() {
        super();
        Artist.list.add(this);
    }

    public Artist(@NotNull String name, String email, String password, List<Album> albums, String description) {
        super(name, email, password);
        this.setAlbums(albums);
        this.setDescription(description);

        Playlist singlesInitiate = new Playlist("Singles", this, null, null);
        this.setSingles(singlesInitiate);

        Artist.list.add(this);
    }

    public List<Integer> getAlbumIds() {
        return albumIds;
    }

    public void setAlbumIds(List<Integer> albumIds) {
        this.albumIds = albumIds != null ? albumIds : new ArrayList<>();
    }

    public List<Album> albums() {
        List<Album> albums = new ArrayList<>();
        for (Integer id : this.getAlbumIds()) {
            Playlist album = Playlist.getById(id);
            if (album instanceof Album)
                albums.add((Album) album);
        }
        return albums;
    }

    public void setAlbums(List<Album> albums) {
        List<Integer> albumIds = new ArrayList<>();
        if (albums != null)
            for (Album album : albums)
                albumIds.add(album.getId());
        this.setAlbumIds(albumIds);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public int getSinglesId() {
        return singlesId;
    }

    public void setSinglesId(int singlesId) {
        this.singlesId = singlesId;
    }

    public Playlist singles() {
        return Playlist.getById(this.getSinglesId());
    }

    public void setSingles(Playlist singles) {
        if (singles != null)
            this.setSinglesId(singles.getId());
        else this.setSinglesId(-1);
    }

    public static List<Artist> getArtistList() {
        return Artist.list;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Artist artist = (Artist) o;
        return getSinglesId() == artist.getSinglesId() && Objects.equals(getAlbumIds(), artist.getAlbumIds()) && Objects.equals(getDescription(), artist.getDescription());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getAlbumIds(), getSinglesId(), getDescription());
    }

    // format methods

    @Override
    public String toSelect() {
        StringBuilder output = new StringBuilder();

        output.append(this.getName()).append(" - ");
        if (this.albums().isEmpty()) output.append("No albums");
        else output.append(this.albums().size()).append(" album").append(this.albums().size() > 1 ? "s" : "");

        output.append(" - ");
        if (this.singles().playlist().isEmpty()) output.append("No single");
        else
            output.append(this.singles().playlist().size()).append(" single").append(this.singles().playlist().size() > 1 ? "s" : "");

        return output.toString();
    }

    @Override
    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Artist : ").append(this.getName()).append('\n');

        if (!this.albums().isEmpty()) {
            output.append("Album").append(this.albums().size() > 1 ? "s" : "")
                    .append(" (").append(this.albums().size()).append(") :\n");
            for (Album album : this.albums()) output.append("\t- ").append(album.toSelect()).append('\n');
        } else output.append("No albums\n");


        if (!this.getDescription().isEmpty()) output.append("Description : ").append(this.getDescription());
        output.append('\n');

        return output.toString();
    }

    // utils methods

    @Override
    public void listen(Account executor, boolean random) {
        if (this.albums().isEmpty() && this.singles().playlist().isEmpty()) {
            System.out.println("No albums and singles for " + this.getName());
            return;
        }

        Playlist album;
        while (true) {
            if (random) {
                do {
                    final int albumIndex = ThreadLocalRandom.current().nextInt(this.albums().size() + 1);
                    if (albumIndex < this.albums().size()) album = this.albums().get(albumIndex);
                    else album = this.singles();
                } while (album.getSize() <= 0);

                final int musicIndex = ThreadLocalRandom.current().nextInt(album.getSize());
                album.playlist().get(musicIndex).listen(executor, false);
            } else {
                album = this.selectPlaylist();
                album.listen(executor, true);
            }

            Scanner scanner = new Scanner(System.in);
            System.out.print("Stop listening to " + this.getName() + " ? [y/N] : ");
            String input = scanner.nextLine().toLowerCase();

            if (List.of("yes", "y").contains(input)) return;
            else if (!List.of("no", "n", "").contains(input))
                System.out.println("Invalid input, continue to listening " + this.getName() + "...");
            System.out.println();
        }
    }

    @Override
    public void modify() {
        Action action = new Action(List.of("Name", "Email", "Password", "Description", "Exit"));
        while (true) {
            action.setMessage(this.toStringFull() + "\nWhat do you want to change ?");
            int index = action.select();

            switch (index) {
                case 0 -> this.changeName();
                case 1 -> this.changeEmail();
                case 2 -> this.changePassword();
                case 3 -> {
                    System.out.println("Current description :");
                    System.out.println(this.getDescription());
                    System.out.println();

                    Scanner scanner = new Scanner(System.in);
                    StringBuilder description = new StringBuilder();
                    String line;
                    System.out.println("Entre new description (press Enter on an empty line to finish):");
                    while (!(line = scanner.nextLine()).isEmpty()) {
                        description.append(line).append("\n");
                    }
                    this.setDescription(description.toString());
                }
                case 4 -> {
                    return;
                }
            }
        }
    }

    public void newAlbum(Album album, boolean message, @NotNull Account executor) {
        if (!executor.hasAccountRight(this)) {
            System.out.println("Error : " + executor.getName() + " not allowed to add an album to " + this.getName() + "\n");
            return;
        }
        if (this.albums().contains(album)) {
            System.out.println("Error : Album (" + album.getTitle() + ") already exists\n");
            return;
        }
        if (!album.owner().equals(this)) {
            System.out.println("Error : Album (" + album.getTitle() + " by " + album.owner() + ") is not by this artist (" + this.getName() + ")\n");
            return;
        }
        this.albumIds.add(album.getId());
        if (message) System.out.println("Album " + album.getTitle() + " added to " + this.getName() + "\n");
    }

    public void modifyAlbum() {
        final Album album = this.selectAlbum();
        if (album != null) album.modify(this);
    }

    public Album selectAlbum() {
        if (this.albums().isEmpty()) {
            System.out.println("No album to select");
            return null;
        }

        Action action = new Action("Select album :");
        for (Album album : this.albums()) action.add(album.toSelect());
        int index = action.select();

        return this.albums().get(index);
    }

    public Playlist selectPlaylist() {
        if (this.albums().isEmpty() && this.singles().playlist().isEmpty()) {
            System.out.println("No album to select");
            return null;
        }

        List<Playlist> playlists = new ArrayList<>(this.albums());
        playlists.add(this.singles());

        Action action = new Action("Select album :");
        for (Playlist playlist : playlists) action.add(playlist.toSelect());
        int index = action.select();

        return playlists.get(index);
    }

    public void createAlbum() {
        System.out.println(this.getName() + " creating a new album");
        Album.create(this, this);
    }

    public void createSingle() {
        Music newSingle = Music.create(List.of(this), null, this);
        Playlist singles = Playlist.getById(this.getSinglesId());
        if (singles != null)
            singles.add(newSingle, false, this);
        else System.out.println("Error : No singles playlist for " + this.getName());
    }

    // static methods

    public static @Nullable Artist create(@NotNull Account executor) {
        if (!executor.hasAdminRight()) {
            System.out.println(executor + " can't create artist");
            return null;
        }

        System.out.println("Creating new artist");

        Map<String, String> accountInfo = Account.accountInfo();

        Scanner scanner = new Scanner(System.in);
        StringBuilder description = new StringBuilder();
        String line;
        System.out.println("Description of the artist (press Enter on an empty line to finish):");
        while (!(line = scanner.nextLine()).isEmpty()) {
            description.append(line).append("\n");
        }

        System.out.println("New artist created : " + accountInfo.get("username") + "\n");
        return new Artist(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"), null, description.toString());
    }

    public static @Nullable Artist select(Account executor) {
        if (getArtistList().isEmpty()) {
            System.out.println("Nothing to select, there is no artist");
            if (executor.hasAdminRight()) return Artist.create(executor);
            return null;
        }

        Action action = new Action("Select an artist :");
        for (Artist artist : getArtistList()) action.add(artist.toSelect());
        int index = action.select();

        return getArtistList().get(index);
    }

    public static List<Artist> createList(List<Artist> excludes, Account executor) {
        if (excludes == null) excludes = new ArrayList<>();

        Action action = new Action("Select an option for new artist:",
                List.of("Select an existing artist", "Create a new artist", "Finish"));

        List<Artist> artistList = new ArrayList<>();
        while (true) {
            Artist newArtist = null;

            int index = action.select();
            switch (index) {
                case 0 -> newArtist = Artist.select(executor);
                case 1 -> newArtist = Artist.create(executor);
                case 2 -> {
                    return artistList;
                }
            }
            if (newArtist != null)
                if (excludes.contains(newArtist) || artistList.contains(newArtist))
                    System.out.println(newArtist + " can't be added as collaborator");
                else artistList.add(newArtist);
        }
    }

    /**
     * Saves the list of Artist objects to a JSON file.
     * <p>
     * This method retrieves the current list of Artist objects and saves them to a file named "artist.json".
     * It uses the Data.save method to perform the saving operation.
     */
    public static void save() {
        Data.save(new ArrayList<>(Artist.getArtistList()), "artist.json");
    }

    /**
     * Loads the list of Artist objects from a JSON file.
     * <p>
     * This method loads Artist objects from a file named "artist.json" and updates the Artist list.
     * It uses the Data.loadArtist method to perform the loading operation.
     */
    public static void load() {
        String resourcePath = "artist.json";
        Data.loadArtist(resourcePath);
    }




}
