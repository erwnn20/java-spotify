package com.spotify.music;

import com.spotify.data.Data;
import com.spotify.user.Account;
import com.spotify.user.AccountRightException;
import com.spotify.user.Artist;
import com.spotify.util.Action;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Represents an {@code Album}, which extends {@link Playlist} and adds specific attributes related to albums,
 * such as a release date.
 *
 * <p>An Album is a specialized type of {@link Playlist} that typically contains a collection of music tracks
 * and may have additional properties like a release date associated with it.
 */
public class Album extends Playlist {
    private Map<String, Integer> releaseDateMap = new HashMap<>();

    private static final List<Album> list = new ArrayList<>();
    private static final String resourcesFile = "album.json";

    /**
     * Default constructor for a new {@link Album}.
     */
    public Album() {
        super();
        list.add(this);
    }

    /**
     * Constructs a new {@link Album} with the specified details.
     *
     * @param title         the title of the album (must not be null).
     * @param artist        the main artist of the album (must not be null).
     * @param collaborators the list of collaborating artists (can be null if there are none).
     * @param musicList     the list of music tracks on the album (can be null if there are none).
     * @param releaseDate   the release date of the album (must not be null).
     */
    public Album(@NotNull String title, @NotNull Artist artist, List<Artist> collaborators, List<Music> musicList, @NotNull LocalDate releaseDate) {
        super(title, artist, collaborators != null ? new ArrayList<>(collaborators) : null, musicList != null ? new ArrayList<>(musicList) : null);
        this.setReleaseDate(releaseDate);

        artist.newAlbum(this, false, artist);
        for (Music music : this.playlist()) music.setAlbum(this);

        list.add(this);
    }

    /**
     * @return A map containing the release date in this form {@code {year=2024, month=6, day=24}}
     */
    public Map<String, Integer> getReleaseDateMap() {
        return releaseDateMap;
    }

    /**
     * Sets the release date map. If the provided map is null, a new empty map is assigned.
     *
     * @param releaseDateMap A map containing the release date with keys "day", "month", and "year".
     */
    public void setReleaseDateMap(Map<String, Integer> releaseDateMap) {
        this.releaseDateMap = releaseDateMap != null ? releaseDateMap : new HashMap<>();
    }

    /**
     * Gets the release date as a LocalDate object.
     * If any of the keys "day", "month", or "year" are missing, returns LocalDate of (1, 1, 1).
     *
     * @return The release date as a {@link LocalDate} object.
     */
    public LocalDate releaseDate() {
        Map<String, Integer> map = this.getReleaseDateMap();
        if (map.get("day") != null && map.get("month") != null && map.get("year") != null)
            return LocalDate.of(map.get("year"), map.get("month"), map.get("day"));
        return LocalDate.of(1, 1, 1);
    }

    /**
     * Sets the release date from a LocalDate object.
     *
     * @param releaseDate The release date to set as a LocalDate object.
     *                    Must not be null.
     */
    public void setReleaseDate(@NotNull LocalDate releaseDate) {
        this.getReleaseDateMap().put("day", releaseDate.getDayOfMonth());
        this.getReleaseDateMap().put("month", releaseDate.getMonthValue());
        this.getReleaseDateMap().put("year", releaseDate.getYear());
    }

    /**
     * @return a list containing all albums.
     */
    public static List<Album> getAlbumList() {
        return list;
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * <p>
     * This method checks if the given object is an instance of {@link Album} and compares their release dates
     * for equality. It overrides the {@code equals} method defined in {@code Object}.
     * </p>
     *
     * @param o the reference object with which to compare.
     * @return {@code true} if this object is the same as the {@code o} argument; {@code false} otherwise.
     * @see Object#equals(Object)
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Album album = (Album) o;
        return Objects.equals(getReleaseDateMap(), album.getReleaseDateMap());
    }

    /**
     * Returns a hash code value for the object. This method is supported for the benefit of hash tables
     * such as those provided by {@link HashMap}.
     * <p>
     * The hash code calculation includes the result of {@link Object#hashCode()} from the superclass and
     * the hash code of the release date of the album. It ensures that equal objects have equal hash codes.
     * </p>
     *
     * @return a hash code value for this object.
     * @see Object#hashCode()
     * @see HashMap
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getReleaseDateMap());
    }

    // format methods

    /**
     * Returns a string representation of the album suitable for selection purposes.
     * <p>
     * Example of output:
     * <pre>{@code
     * My Album - 14 apr. 2005 (10 titles, 45:30)
     * }</pre>
     * </p>
     *
     * @return a string containing the title, formatted release date, number of titles on the album,
     * and total time of the album in a concise format
     */
    @Override
    public String toSelect() {
        return this.getTitle() +
                " - " + this.formatReleaseDate() +
                " (" + this.getSize() + " title" + (this.getSize() > 1 ? "s" : "") +
                ", " + this.formatTime() + ")";
    }

    /**
     * Returns a detailed string representation of the album.
     * <p>
     * Example of output:
     * <pre>{@code
     * Title: My Album
     * Playlist (10) 45:30 :
     *     - Song 1 (3:45) - with Artist A, Artist B
     *     - Song 2 (4:15) - with Artist C, Artist D
     *     ...
     * Owner: John Doe
     * Collaborators: Jane Smith, Michael Brown
     * Release Date: 14 apr. 2020
     * }</pre>
     * </p>
     *
     * @return a string containing the title, playlist details including size and total time,
     * list of collaborators, owner's name, release date, and other relevant information
     */
    @Override
    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(this.getTitle()).append("\n");
        output.append("Playlist (").append(this.getSize()).append(") ").append(this.formatTime()).append(" : \n");
        if (this.playlist() != null && !this.playlist().isEmpty()) {
            for (Music music : this.playlist()) {
                output.append("\t- ");

                output.append(music.getTitle()).append(" (").append(String.format("%d:%02d", music.getTime() / 60, music.getTime() % 60)).append(")");
                if (music.artists().size() > 1) {
                    StringJoiner joiner = new StringJoiner(", ");
                    for (Artist collaborator : music.artists())
                        if (!collaborator.equals(this.owner())) joiner.add(collaborator.getName());
                    output.append(" - with ").append(joiner);
                }

                output.append("\n");
            }
        } else output.append("\tNo music in the playlist\n");

        output.append("Owner: ").append(this.owner() != null ? this.owner().getName() : "No owner").append("\n");
        if (this.collaborators() != null && !this.collaborators().isEmpty()) {
            output.append("Collaborators: ");
            StringJoiner joiner = new StringJoiner(", ");
            for (Account collaborator : collaborators()) joiner.add(collaborator.getName());
            output.append(joiner);
        } else output.append("No collaborators");
        output.append("\nRelease Date: ").append(this.formatReleaseDate());

        output.append("\n");

        return output.toString();
    }

    /**
     * Formats the release date of the album into a specific string representation.
     * <p>
     * Example of output:
     * <pre>{@code
     * 14 apr. 2005
     * }</pre>
     * </p>
     *
     * @return a string representation of the album's release date formatted as "dd MMM. yyyy",
     * in lowercase, or "No release date" if the release date is null
     */
    private @NotNull String formatReleaseDate() {
        return this.releaseDate() != null ? this.releaseDate().format(DateTimeFormatter.ofPattern("dd MMM. yyyy", Locale.ENGLISH)).toLowerCase() : "No release date";
    }

    // utils methods

    /**
     * Adds a selected music track to the album if it meets the criteria.
     * <p>
     * Prompts the user to select a music track to add. Checks if the track is authored
     * by the owner of this album and if the track is not already included in the album's playlist.
     * If the track passes these checks, it is added to the album's playlist.
     * </p>
     */
    private void add() {
        Music newMusic = Music.select(null);
        if (newMusic == null) return;

        if (!newMusic.artists().contains(((Artist) this.owner()))) {
            System.out.println(newMusic.getTitle() + " is not by " + this.owner());
            return;
        }
        if (this.playlist().contains(newMusic)) {
            System.out.println(newMusic.getTitle() + " is already in this album");
            return;
        }
        this.add(newMusic, false, this.owner());
        newMusic.setAlbum(this); // ?
        System.out.println();
    }

    /**
     * Modifies the current album based on the actions selected by the executor.
     * <p>
     * The executor must have the appropriate rights to modify this album. The method
     * presents a menu to the executor with options to add or remove music, add or remove
     * collaborators, or exit the modification process.
     * </p>
     *
     * @param executor the account executing the modification; must have the rights to modify this album
     */
    @Override
    public void modify(@NotNull Account executor) {
        try {
            executor.hasAlbumRight(this);
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return;
        }

        Action action = new Action(List.of("Add music", "Remove music", "Add a collaborator", "Remove a collaborator", "Exit"));
        while (true) {
            action.setMessage(this.toStringFull() + "\nWhat do you want to change ?");
            int index = action.select();

            switch (index) {
                case 0 -> this.add();
                case 1 -> this.remove();
                case 2 -> this.addCollaborator(executor);
                case 3 -> this.removeCollaborator();
                case 4 -> {
                    return;
                }
            }
        }
    }

    // static methods

    /**
     * Prompts the user to select an album from the list of available albums.
     *
     * @return the selected {@link Album} if the list is not empty;
     * {@code null} if there are no albums available
     */
    public static @Nullable Album select() {
        if (getAlbumList().isEmpty()) {
            System.out.println("No albums created");
            return null;
        }

        Action action = new Action("Choose an album :");
        for (Album album : getAlbumList()) action.add(album.toSelect());
        int index = action.select();

        return getAlbumList().get(index);
    }

    /**
     * Creates a new album with the specified artist and executor.
     * <p>
     * The executor must have music creation rights to create an album. The method
     * prompts the user to enter the album title, select or create an artist, and
     * optionally add collaborators and music tracks to the album.
     * </p>
     *
     * @param artist   the artist associated with the album; can be null, in which case
     *                 the user will be prompted to select or create an artist
     * @param executor the account executing the album creation; must have music creation rights
     * @return the created {@link Album} object if the executor has the rights and
     * the album is successfully created; {@code null} otherwise
     */
    public static @Nullable Album create(Artist artist, @NotNull Account executor) {
        try {
            executor.hasMusicRight();
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return null;
        }

        Scanner input;

        String title;
        do {
            System.out.print("Album title : ");
            input = new Scanner(System.in);
            title = input.nextLine();
        } while (title == null || title.isEmpty());

        Action action = new Action("Select an option :",
                List.of("Select an existing artist", "Create a new artist"));
        while (artist == null) {
            int index = action.select();
            switch (index) {
                case 0 -> artist = Artist.select(executor);
                case 1 -> artist = Artist.create(executor);
            }
        }

        List<Artist> collaborators = null;
        do {
            System.out.print("Are there any collaborators ? [y/N] : ");
            input = new Scanner(System.in);
            String choice = input.nextLine().toLowerCase();
            if (List.of("y", "yes").contains(choice))
                collaborators = Artist.createList(List.of(artist), executor);
            else if (List.of("n", "no", "").contains(choice))
                collaborators = new ArrayList<>();
            else System.out.println("Invalid input.\n");
        } while (collaborators == null);

        List<Music> musicList = Playlist.createMusicList(executor, false);

        LocalDate date = Music.createDate();

        System.out.println("\nNew album created : " + title);
        return new Album(title, artist, collaborators, musicList, date);
    }

    /**
     * Saves the current list of albums to a JSON file named "album.json".
     *
     * @see Data#save(List, String)
     */
    public static void save() {
        Data.save(new ArrayList<>(Album.getAlbumList()), resourcesFile);
        System.out.println("Albums saved to " + resourcesFile);
    }

    /**
     * Loads the list of Album objects from a JSON file.
     * This method loads Album objects from a file named "album.json" and updates the Album list.
     * It uses the Data.loadAlbum method to perform the loading operation.
     */
    public static void load() {
        List<Album> load = Data.loadAlbum(resourcesFile);
        if (load.size() == Album.getAlbumList().size())
            System.out.println("Albums loaded");
        else System.out.println("Error loading albums");
    }

}
