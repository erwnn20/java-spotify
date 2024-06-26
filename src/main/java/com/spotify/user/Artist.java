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
 * Represents an artist account in the system, extending the {@link Account} class and implementing the {@link Listenable} interface.
 * <p>
 * Each artist has a collection of albums, a playlist for singles, and a description. This class also maintains a static list
 * of all artist instances.
 * </p>
 */
public class Artist extends Account implements Listenable {
    private List<Integer> albumIds;
    private int singlesId;
    private String description;

    private static final List<Artist> list = new ArrayList<>();
    private static final String resourcesFile = "artist.json";

    /**
     * Default constructor for creating an Artist with default values.
     * <p>
     * Adds the newly created Artist to the static list of artists.
     * </p>
     */
    public Artist() {
        super();
        Artist.list.add(this);
    }

    /**
     * Constructs an Artist with specified name, email, password, albums, and description.
     * <p>
     * Initializes the artist's singles playlist and adds the artist to the static list of artists.
     * </p>
     *
     * @param name        the name of the artist
     * @param email       the email of the artist
     * @param password    the password for the artist account
     * @param albums      the list of albums released by the artist
     * @param description a brief description of the artist
     */
    public Artist(@NotNull String name, String email, String password, List<Album> albums, String description) {
        super(name, email, password);
        this.setAlbums(albums);
        this.setDescription(description);

        Playlist singlesInitiate = new Playlist("Singles", this, null, null);
        this.setSingles(singlesInitiate);

        Artist.list.add(this);
    }

    /**
     * @return a list of {@link Album} IDs associated with this artist.
     */
    public List<Integer> getAlbumIds() {
        return albumIds;
    }

    /**
     * Sets the list of album IDs associated with this artist.
     *
     * @param albumIds the list of {@link Album} IDs to set
     */
    public void setAlbumIds(List<Integer> albumIds) {
        this.albumIds = albumIds != null ? albumIds : new ArrayList<>();
    }

    /**
     * @return a list of {@link Album} associated with this artist.
     */
    public List<Album> albums() {
        List<Album> albums = new ArrayList<>();
        for (Integer id : this.getAlbumIds()) {
            Playlist album = Playlist.getById(id);
            if (album instanceof Album)
                albums.add((Album) album);
        }
        return albums;
    }

    /**
     * Sets the list of albums for the artist.
     * <p>
     * If the provided list is null, it initializes with an empty list.
     * </p>
     *
     * @param albums the list of albums to set
     */
    public void setAlbums(List<Album> albums) {
        List<Integer> albumIds = new ArrayList<>();
        if (albums != null)
            for (Album album : albums)
                albumIds.add(album.getId());
        this.setAlbumIds(albumIds);
    }

    /**
     * @return the artist's description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the artist.
     * <p>
     * If the provided description is null, it initializes with an empty string.
     * </p>
     *
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    /**
     * @return the ID of the singles {@link Playlist} containing singles of this artist.
     */
    public int getSinglesId() {
        return singlesId;
    }

    /**
     * Sets the ID of the {@link Playlist} containing singles of this artist.
     *
     * @param singlesId the ID of the singles playlist to set
     */
    public void setSinglesId(int singlesId) {
        this.singlesId = singlesId;
    }

    /**
     * @return the singles {@link Playlist} containing singles of this artist.
     */
    public Playlist singles() {
        return Playlist.getById(this.getSinglesId());
    }

    /**
     * Sets the singles playlist of this artist.
     *
     * @param singles the singles playlist to set
     */
    public void setSingles(Playlist singles) {
        if (singles != null)
            this.setSinglesId(singles.getId());
        else this.setSinglesId(-1);
    }

    /**
     * @return a list of all {@link Artist} instances in the system.
     */
    public static List<Artist> getArtistList() {
        return Artist.list;
    }

    /**
     * Compares this artist to the specified object for equality.
     * <p>
     * The result is {@code true} if and only if the argument is not {@code null} and is an {@code Artist} object that
     * represents the same artist as this object. The comparison includes the fields from the superclass {@code Account} as
     * well as the {@code albums}, {@code singles}, and {@code description} fields of the {@code Artist} class.
     * </p>
     *
     * @param o the object to compare this {@code Artist} against
     * @return {@code true} if the given object represents an {@code Artist} equivalent to this artist, {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Artist artist = (Artist) o;
        return getSinglesId() == artist.getSinglesId() && Objects.equals(getAlbumIds(), artist.getAlbumIds()) && Objects.equals(getDescription(), artist.getDescription());
    }

    /**
     * Returns a hash code value for this artist.
     * <p>
     * This method is supported for the benefit of hash tables such as those provided by {@code HashMap}.
     * The hash code is computed based on the hash codes of the fields in the superclass {@code Account} and the fields
     * {@code albums}, {@code singles}, and {@code description} in the {@code Artist} class.
     * </p>
     *
     * @return a hash code value for this artist
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getAlbumIds(), getSinglesId(), getDescription());
    }

    // format methods

    /**
     * Returns a string representation of the artist for selection purposes.
     * <p>
     * Example of output:
     * <pre>{@code
     * ArtistName - 1 album - 2 singles
     * ArtistName - No album - No single
     * }</pre>
     * </p>
     *
     * @return a string representation of the artist including their name, number of albums, and number of singles
     */
    @Override
    public String toSelect() {
        StringBuilder output = new StringBuilder();

        output.append(this.getName()).append(" - ");
        if (this.albums().isEmpty()) output.append("No album");
        else output.append(this.albums().size()).append(" album").append(this.albums().size() > 1 ? "s" : "");

        output.append(" - ");
        if (this.singles().playlist().isEmpty()) output.append("No single");
        else
            output.append(this.singles().playlist().size()).append(" single").append(this.singles().playlist().size() > 1 ? "s" : "");

        return output.toString();
    }

    /**
     * Returns a detailed string representation of the artist.
     * <p>
     * Example of output:
     * <pre>{@code
     * Artist : ArtistName
     * Albums (3) :
     *     - Album1 - 14 apr. 2005 (10 titles, 45:30)
     *     ...
     * Description :
     *      This is a sample artist description.
     * }</pre>
     * </p>
     *
     * @return a detailed string representation of the artist including their name, list of albums, and description
     */
    @Override
    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Artist : ").append(this.getName()).append('\n');

        if (!this.getAlbumIds().isEmpty()) {
            output.append("Album").append(this.albums().size() > 1 ? "s" : "")
                    .append(" (").append(this.albums().size()).append(") :\n");
            for (Album album : this.albums()) output.append("\t- ").append(album.toSelect()).append('\n');
        } else output.append("No albums\n");


        if (!this.getDescription().isEmpty()) output.append("Description : \n\t").append(this.getDescription());
        output.append('\n');

        return output.toString();
    }

    // utils methods

    /**
     * Plays music from the artist's albums or singles.
     * If random is true, selects a random album or single to play.
     *
     * @param executor the account that is executing the listen command
     * @param random   if true, selects random music to play; otherwise, prompts user to select music
     */
    @Override
    public void listen(Account executor, boolean random) {
        if (this.getAlbumIds().isEmpty() && this.singles().playlist().isEmpty()) {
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

    /**
     * Allows modification of the artist's information such as name, email, password, and description.
     */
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
                    System.out.println("\t" + this.getDescription() + '\n');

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

    /**
     * Adds a new album to the artist's collection if the executor has the necessary rights.
     *
     * @param album    the album to add
     * @param message  if true, prints a success message
     * @param executor the account that is executing the command
     */
    public void newAlbum(@NotNull Album album, boolean message, @NotNull Account executor) {
        try {
            executor.hasAccountRight(this);

            if (!album.owner().equals(this))
                throw new AccountRightException("Album (" + album.getTitle() + " by " + album.owner() + ") is not by this artist (" + this.getName() + ")");
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return;
        }
        if (this.albums().contains(album)) {
            System.out.println("Error : Album (" + album.getTitle() + ") already exists");
            return;
        }
        if (!album.owner().equals(this)) {
            System.out.println("Error : Album (" + album.getTitle() + " by " + album.owner() + ") is not by this artist (" + this.getName() + ")\n");
            return;
        }
        this.albumIds.add(album.getId());
        if (message) System.out.println("Album " + album.getTitle() + " added to " + this.getName());
    }

    /**
     * Prompts the user to select an album from the artist's collection and allows modification of the selected album.
     */
    public void modifyAlbum() {
        final Album album = this.selectAlbum();
        if (album != null) album.modify(this);
    }

    /**
     * Prompts the user to select an album from the artist's collection.
     *
     * @return the selected album, or null if no albums are available
     */
    public Album selectAlbum() {
        if (this.albums().isEmpty()) {
            System.out.println("No album to select\n");
            return null;
        }

        Action action = new Action("Select album :");
        for (Album album : this.albums()) action.add(album.toSelect());
        int index = action.select();

        return this.albums().get(index);
    }

    /**
     * Prompts the user to select a playlist from the artist's albums or singles.
     *
     * @return the selected playlist, or null if no playlists are available
     */
    public Playlist selectPlaylist() {
        if (this.getAlbumIds().isEmpty() && this.singles().playlist().isEmpty()) {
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

    /**
     * Initiates the creation of a new album by the artist.
     */
    public void createAlbum() {
        System.out.println(this.getName() + " creating a new album");
        Album.create(this, this);
        System.out.println();
    }

    /**
     * Creates a new single and adds it to the artist's singles playlist.
     */
    public void createSingle() {
        Music newSingle = Music.create(List.of(this), null, this);
        Playlist singles = Playlist.getById(this.getSinglesId());
        if (singles != null)
            singles.add(newSingle, false, this);
        else System.out.println("Error : No singles playlist for " + this.getName());
        System.out.println();
    }

    // static methods

    /**
     * Creates a new artist account if the executor has admin rights.
     * Prompts the user to input the artist's description.
     *
     * @param executor the account that is executing the creation command
     * @return the newly created Artist, or null if the executor lacks admin rights
     */
    public static @Nullable Artist create(@NotNull Account executor) {
        try {
            executor.hasAdminRight();
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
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

        System.out.println("New artist created : " + accountInfo.get("username"));
        return new Artist(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"), null, description.toString());
    }

    /**
     * Prompts the user to select an artist from the list of existing artists.
     * If no artists are available, allows the user to create a new artist if the executor has admin rights.
     *
     * @param executor the account that is executing the selection command
     * @return the selected Artist, or null if no artists are available and the executor lacks admin rights
     */
    public static @Nullable Artist select(Account executor) {
        if (getArtistList().isEmpty()) {
            System.out.println("Nothing to select, there is no artist");
            try {
                executor.hasAdminRight();
                return Artist.create(executor);
            } catch (AccountRightException e) {
                System.out.println(e.getMessage());
                return null;
            }
        }

        Action action = new Action("Select an artist :");
        for (Artist artist : getArtistList()) action.add(artist.toSelect());
        int index = action.select();

        return getArtistList().get(index);
    }

    /**
     * Prompts the user to select or create artists and returns a list of selected artists.
     * Ensures that selected artists are not in the excludes list and are unique in the artist list.
     *
     * @param excludes a list of artists to exclude from selection
     * @param executor the account that is executing the command
     * @return a list of selected artists
     */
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
                    System.out.println(newArtist + " can't be added as collaborator\n");
                else artistList.add(newArtist);
            else System.out.println();
        }
    }

    /**
     * Saves the current list of artists to a JSON file named "artist.json".
     *
     * @see Data#save(List, String)
     */
    public static void save() {
        Data.save(new ArrayList<>(Artist.getArtistList()), resourcesFile);
        System.out.println("Artists saved to " + resourcesFile);
    }

    /**
     * Loads the list of Artist objects from a JSON file.
     * <p>
     * This method loads Artist objects from a file named "artist.json" and updates the Artist list.
     * It uses the Data.loadArtist method to perform the loading operation.
     */
    public static void load() {
        List<Artist> load = Data.loadArtist(resourcesFile);
        if (load.size() == Artist.getArtistList().size())
            System.out.println("Artists loaded");
        else System.out.println("Error loading artists");
    }


}
