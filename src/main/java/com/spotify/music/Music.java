package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.AccountRightException;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.util.Action;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Represents a music.
 *
 * <p>{@code Music} objects encapsulate information such as title, artists, album, genre, duration,
 * release date, and listener statistics.
 */
public class Music implements Listenable {
    private String title;
    private List<Artist> artists;
    private Album album;
    private Genre genre;
    private int time;
    private int listeners;
    private LocalDate releaseDate;

    private static final List<Music> list = new ArrayList<>();

    /**
     * Enumeration of music genres.
     */
    public enum Genre {
        CLASSIC, POP, ROCK, HIP_HOP, RAP,
        HOUSE, TECHNO, FOLK, BLUES, COUNTRY,
        JAZZ
    }

    /**
     * Default constructor. Registers this Music instance to the static list.
     */
    public Music() {
        list.add(this);
    }

    /**
     * Constructs a Music object with specified attributes.
     *
     * @param title       the title of the music.
     * @param artists     the list of artists associated with the music.
     * @param album       the album that contains the music.
     * @param genre       the genre of the music.
     * @param time        the duration of the music in seconds.
     * @param releaseDate the release date of the music.
     */
    public Music(@NotNull String title, List<Artist> artists, Album album, @NotNull Genre genre, int time, @NotNull LocalDate releaseDate) {
        this.setTitle(title);
        this.setArtists(artists);
        this.setGenre(genre);
        this.setTime(time);
        this.setReleaseDate(releaseDate);
        this.setListeners(0);
        this.setAlbum(album);

        list.add(this);
    }

    /**
     * @return the title of the music.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of the music.
     *
     * @param title the title of the music to set.
     */
    public void setTitle(@NotNull String title) {
        this.title = title;
    }

    /**
     * @return the list of artists associated with the music.
     */
    public List<Artist> getArtists() {
        return artists;
    }

    /**
     * Sets the list of artists associated with the music.
     *
     * @param artists the list of artists to set.
     */
    public void setArtists(List<Artist> artists) {
        this.artists = artists != null ? new ArrayList<>(artists) : new ArrayList<>();
    }

    /**
     * @return the album that contains the music.
     */
    public Album getAlbum() {
        return album;
    }

    /**
     * Sets the album that contains the music.
     *
     * @param album the album to set.
     */
    public void setAlbum(Album album) {
        if (this.getAlbum() != null) this.album.remove(this, new Admin(false));
        this.album = album;
        if (this.getAlbum() != null) this.album.add(this, false, new Admin(false));
    }

    /**
     * @return the genre of the music.
     */
    public Genre getGenre() {
        return genre;
    }

    /**
     * Sets the genre of the music.
     *
     * @param genre the genre of the music to set.
     */
    public void setGenre(@NotNull Genre genre) {
        this.genre = genre;
    }

    /**
     * @return the duration of the music in seconds.
     */
    public int getTime() {
        return time;
    }

    /**
     * Sets the duration of the music in seconds.
     *
     * @param time the duration of the music to set.
     */
    public void setTime(int time) {
        this.time = time;
    }

    /**
     * @return the number of listeners of the music.
     */
    public int getListeners() {
        return listeners;
    }

    /**
     * Sets the number of listeners of the music.
     *
     * @param listeners the number of listeners to set.
     */
    public void setListeners(int listeners) {
        this.listeners = listeners;
    }

    /**
     * @return the release date of the music.
     */
    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    /**
     * Sets the release date of the music.
     *
     * @param releaseDate the release date of the music to set.
     */
    public void setReleaseDate(@NotNull LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    /**
     * @return the list of all Music objects.
     */
    public static List<Music> getList() {
        return list;
    }

    /**
     * Compare this {@link Music} object with another object for equality.
     * Two {@link Music} objects are considered equal if they have the same attributes:
     * title, artists, album, genre, time, listeners, and release date.
     *
     * @param o the object to compare with this Music object.
     * @return {@code true} if the objects are equal; {@code false} otherwise.
     * @see Object#equals(Object)
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Music music = (Music) o;
        return getTime() == music.getTime() && getListeners() == music.getListeners() && Objects.equals(getTitle(), music.getTitle()) && Objects.equals(getArtists(), music.getArtists()) && Objects.equals(getAlbum(), music.getAlbum()) && getGenre() == music.getGenre() && Objects.equals(getReleaseDate(), music.getReleaseDate());
    }

    /**
     * The hash code is computed based on the attributes:
     * title, artists, album, genre, time, listeners, and release date.
     *
     * @return a hash code value for this {@link Music} object.
     * @see Object#hashCode()
     * @see HashMap
     */
    @Override
    public int hashCode() {
        return Objects.hash(getTitle(), getArtists(), getAlbum(), getGenre(), getTime(), getListeners(), getReleaseDate());
    }

    // format methods

    /**
     * Returns a string representation of the music.
     * <p>
     * Example of output:
     * <pre>{@code
     * Song Title by Artist A, Artist B
     * }</pre>
     * </p>
     *
     * @return a string containing the title of the music followed by the formatted list of artists.
     */
    @Override
    public String toString() {
        return this.getTitle() + " by " + this.formatArtists();
    }

    /**
     * Returns a string representation of the music suitable for selection purposes.
     * <p>
     * Example of output:
     * <pre>{@code
     * Song Title by Artist A, Artist B - 19 jun. 2024 (Album: Album Title)
     * }</pre>
     * If there's no album associated:
     * <pre>{@code
     * Song Title by Artist A, Artist B - 19 jun. 2024 (No album)
     * }</pre>
     * </p>
     *
     * @return a string containing the title of the music, formatted list of artists,
     * formatted release date, and the title of the album if available.
     */
    @Override
    public String toSelect() {
        return this.getTitle() + " by " + this.formatArtists() + " - " + this.formatReleaseDate() + " (" + (this.getAlbum() != null ? "Album: " + this.getAlbum().getTitle() : "No album") + ")";
    }

    /**
     * Returns a detailed string representation of the music.
     * <p>
     * Example of output:
     * <pre>{@code
     * Title: Song Title
     * Artists: Artist A, Artist B
     * Album: Album Title
     * Genre: POP
     * Time: 3:20
     * Listeners: 100
     * Release Date: 19 jun. 2024
     * }</pre>
     * </p>
     *
     * @return a detailed string containing the title, artists, album, genre, time,
     * listeners, and release date of the music.
     */
    @Override
    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(this.getTitle()).append("\n");

        if (!this.getArtists().isEmpty())
            output.append("Artist").append(this.getArtists().size() > 1 ? "s" : "").append(": ").append(this.formatArtists());
        else output.append("No artist listed");
        output.append("\n");

        output.append(this.getAlbum() != null ? "Album: " + this.getAlbum().getTitle() : "No album").append("\n");
        output.append("Genre: ").append(this.getGenre() != null ? this.getGenre() : "No genre").append("\n");
        output.append("Time: ").append(this.formatTime()).append("\n");
        output.append("Listeners: ").append(this.getListeners()).append("\n");
        output.append("Release Date: ").append(this.formatReleaseDate()).append("\n");

        return output.toString();
    }

    /**
     * Formats the release date of the music into a string representation.
     * <p>
     * Example of output:
     * <pre>{@code
     * 19 jun. 2024
     * }</pre>
     * If release date is null:
     * <pre>{@code
     * No release date
     * }</pre>
     * </p>
     *
     * @return a formatted string representation of the release date.
     */
    private @NotNull String formatReleaseDate() {
        return this.getReleaseDate() != null ? this.getReleaseDate().format(DateTimeFormatter.ofPattern("dd MMM. yyyy", Locale.ENGLISH)).toLowerCase() : "No release date";
    }

    /**
     * Formats the list of artists associated with the music into a string representation.
     * <p>
     * Example of output:
     * <pre>{@code
     * Artist A, Artist B
     * }</pre>
     * </p>
     *
     * @return a formatted string representation of the artists.
     */
    private String formatArtists() {
        StringJoiner output = new StringJoiner(", ");
        for (Artist artist : this.getArtists()) output.add(artist.toString());
        return output.toString();
    }

    /**
     * Formats the time duration of the music into a string representation.
     * <p>
     * Example of output:
     * <pre>{@code
     * 3:20
     * }</pre>
     * </p>
     *
     * @return a formatted string representation of the time duration.
     * @see Music#formatTime(int)
     */
    private String formatTime() {
        return Music.formatTime(this.getTime());
    }

    // utils methods

    /**
     * Increments the number of listeners for this music track.
     */
    private void addListener() {
        this.listeners++;
    }

    /**
     * Simulates listening to the music by the specified {@link Account} and increments the listener count.
     *
     * @param executor the account listening to the music
     * @param random   not used in this implementation
     */
    @Override
    public void listen(Account executor, boolean random) {
        this.addListener();
        System.out.print(executor + " listening : " + this + " (press 'Enter' to stop)");

        Thread dotsThread = Music.getDotsThread();

        dotsThread.start();
        long start = System.currentTimeMillis();
        boolean userOut = false;

        try {
            long endTime = start + this.getTime() * 1000L;
            while (System.currentTimeMillis() < endTime)
                if (System.in.available() > 0) {
                    Scanner scanner = new Scanner(System.in);
                    scanner.nextLine();
                    userOut = true;
                    break;
                }
        } catch (IOException e) {
            System.err.println("Error reading input: " + e.getMessage());
        } finally {
            dotsThread.interrupt();
            if (!userOut) System.out.println();
            int listeningTime = (int) ((System.currentTimeMillis() - start) / 1000);
            System.out.println(executor + " to listen to " + this + " during " + Music.formatTime(listeningTime) + "/" + this.formatTime());
        }
    }

    /**
     * Allows an {@link Admin} account to modify various attributes of the music track.
     * <p>
     * The admin can modify the title, artists, album, genre, time, and release date.
     * </p>
     *
     * @param executor the account attempting to modify the music track
     */
    public void modify(@NotNull Account executor) {
        try {
            executor.hasAdminRight();
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return;
        }

        Action action = new Action(List.of("Title", "Artists", "Album", "Genre", "Time", "Release Date", "Finish"));
        while (true) {
            action.setMessage(this.toStringFull() + "\nWhat do you want to change ?");

            int index = action.select();
            switch (index) {
                case 0 -> this.setTitle(Music.newTitle(this.getTitle()));
                case 1 -> this.modifyArtistList(executor);
                case 2 -> this.modifyAlbum();
                case 3 -> {
                    System.out.println("Current genre : " + this.getGenre() + '\n');
                    this.setGenre(Music.selectGenre());
                }
                case 4 -> {
                    int newTime;
                    do {
                        Scanner input = new Scanner(System.in);
                        System.out.println("Current time : " + this.formatTime() + " (" + this.getTime() + "s)");
                        System.out.print("Enter new time (in seconds) : ");

                        try {
                            newTime = input.nextInt();
                            if (newTime < 1) throw new InputMismatchException();
                        } catch (InputMismatchException _) {
                            System.out.println("Invalid time");
                            newTime = 0;
                        }
                        System.out.println();
                    } while (newTime == 0);
                    this.setTime(newTime);
                }
                case 5 -> {
                    System.out.println("Current release date : " + this.formatReleaseDate());
                    this.setReleaseDate(Music.createDate());
                    System.out.println();
                }
                case 6 -> {
                    return;
                }
            }
        }
    }

    /**
     * Allows the modification of the {@link Album} associated with this music track.
     * <p>
     * The user can select a new album or set no album for the music track.
     * </p>
     */
    private void modifyAlbum() {
        Action action = new Action("Current album : " + this.getAlbum(),
                List.of("Select a new Album", "No Album"));
        switch (action.select()) {
            case 0 -> this.setAlbum(Album.select());
            case 1 -> this.setAlbum(null);
        }
        System.out.println();
    }

    /**
     * Allows the modification of the artist list associated with this music track.
     * <p>
     * The executor can add a new {@link Artist}, remove an existing artist, or exit the modification menu.
     * </p>
     *
     * @param executor the {@link Account} modifying the artist list
     */
    private void modifyArtistList(Account executor) {
        Action action = new Action(List.of("Add", "Remove", "Exit"));
        while (true) {
            action.setMessage("Current list of artists : " + this.formatArtists() + "\nWhat do you want to do?");
            int index = action.select();
            switch (index) {
                case 0 -> {
                    Artist newArtist = Artist.select(executor);
                    if (newArtist != null)
                        if (!this.getArtists().contains(newArtist)) this.artists.add(newArtist);
                        else System.out.println(newArtist + " is already in " + this + " artists list\n");
                    else System.out.println("No artist selected\n");
                }
                case 1 -> {
                    if (this.getArtists().size() > 1)
                        this.artists.remove(this.selectArtist());
                    else System.out.println(this + " artists list must contains at least one artist\n");
                }
                case 2 -> {
                    return;
                }
            }
        }
    }

    /**
     * Prompts the user to select an {@link Artist} from the list of artists associated with this music track.
     * <p>
     * The user is presented with a list of artists to choose from.
     * </p>
     *
     * @return the selected artist
     */
    private Artist selectArtist() {
        Action action = new Action("Select artist");
        for (Artist artist : this.getArtists()) action.add(artist.toSelect());
        return this.getArtists().get(action.select());
    }

    // static methods

    /**
     * Prompts the user to select a genre from the list of available genres.
     *
     * @return the selected {@link Genre}
     */
    private static Genre selectGenre() {
        Map<String, Genre> genres = new HashMap<>();
        StringJoiner genreJoiner = new StringJoiner(", ");
        for (Genre genre : Genre.values()) {
            genres.put(genre.name(), genre);
            genreJoiner.add(genre.name());
        }

        Genre output;
        do {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Genres: " + genreJoiner);
            System.out.print("Select Genre: ");
            String genre = scanner.nextLine().toUpperCase();

            output = genres.get(genre);
            if (output == null) System.out.println("Genre not found, select another one");
            System.out.println();
        } while (output == null);

        return output;
    }

    /**
     * Creates a new instance of {@link Music}.
     * <p>
     * This method checks if the executor has the right to create music. It prompts the user to enter
     * the details of the new music such as title, artists, album, genre, time in seconds, and release date.
     * </p>
     *
     * @param artists  the list of {@link Artist} objects associated with the music, can be null
     * @param album    the {@link Album} to which the music belongs, can be null
     * @param executor the {@link Account} that is creating the music, must not be null
     * @return a new instance of {@link Music}, or null if the executor does not have the right to create music
     */
    public static @Nullable Music create(List<Artist> artists, Album album, @NotNull Account executor) {
        try {
            executor.hasMusicRight();
        } catch (AccountRightException e) {
            System.out.println(e.getMessage());
            return null;
        }

        if (artists == null) artists = new ArrayList<>();

        Scanner scanner;
        System.out.println("Creating new music");

        String title;
        do {
            System.out.print("Title : ");
            scanner = new Scanner(System.in);
            title = scanner.nextLine();
        } while (title == null || title.isEmpty());

        System.out.print("\nArtists : ");
        StringJoiner artistsJoiner = new StringJoiner(", ");
        if (!artists.isEmpty()) for (Artist artist : artists) artistsJoiner.add(artist.getName());
        else artistsJoiner.add("No artists");
        System.out.println(artistsJoiner);
        List<Artist> newArtists = Artist.createList(artists, executor);
        newArtists.addAll(artists);

        if (album == null) {
            Action action = new Action("Select an option for album : ", List.of("Select an Album", "No Album"));
            if (action.select() == 0) album = Album.select();
        }

        Genre genre = Music.selectGenre();

        int time;
        do {
            System.out.print("Time in seconds : ");
            scanner = new Scanner(System.in);

            try {
                time = scanner.nextInt();
                if (time <= 0) throw new InputMismatchException();
            } catch (InputMismatchException _) {
                System.out.println("Invalid time");
                time = 0;
            }
            System.out.println();
        } while (time == 0);

        LocalDate date = Music.createDate();

        System.out.println("\nNew music created : " + title);
        return new Music(title, newArtists, album, genre, time, date);
    }

    /**
     * Selects a {@link Music} instance from the list of created music.
     * <p>
     * If the list of music is empty, this method will either prompt the executor to create new music
     * (if the executor is not null) or return null.
     * </p>
     *
     * @param executor the {@link Account} used to create new music if no music exists, can be null
     * @return the selected {@link Music} instance, or null if the list is empty and no new music is created
     */
    public static @Nullable Music select(Account executor) {
        if (getList().isEmpty()) {
            System.out.println("No music created");
            if (executor != null) return create(null, null, executor);
            else return null;
        }

        Action action = new Action("Select a music :");
        for (Music music : getList()) action.add(music.toSelect());
        int index = action.select();

        return getList().get(index);
    }

    /**
     * Creates a list of {@link Music} instances by allowing the user to select existing music, or create new music.
     * <p>
     * The method displays options to the user for selecting existing music, creating new music, or finishing the selection. It handles duplicates
     * based on the provided flag and ensures excluded music is not added to the list.
     * </p>
     *
     * @param excludes   the list of {@link Music} instances to exclude from selection, can be null
     * @param duplicates a boolean flag indicating whether duplicates are allowed in the created list
     * @param executor   the {@link Account} used for creating new music
     * @return a list of selected or created {@link Music} instances
     */
    public static List<Music> createList(List<Music> excludes, boolean duplicates, Account executor) {
        if (excludes == null) excludes = new ArrayList<>();

        Action action = new Action("Select an option for new music :",
                List.of("Select an existing music", "Create a new music", "Finish"));

        List<Music> musicList = new ArrayList<>();
        while (true) {
            Music newMusic = null;

            int index = action.select();
            switch (index) {
                case 0 -> newMusic = Music.select(executor);
                case 1 -> newMusic = Music.create(null, null, executor);
                case 2 -> {
                    return musicList;
                }
            }
            if (newMusic != null)
                if (excludes.contains(newMusic) || musicList.contains(newMusic))
                    if (duplicates) {
                        do {
                            Scanner scanner = new Scanner(System.in);
                            System.out.println(newMusic.getTitle() + " is already in this playlist");
                            System.out.print("Would you add it anyway ? [y/N] : ");
                            String input = scanner.nextLine().toLowerCase();
                            if (List.of("yes", "y").contains(input)) {
                                musicList.add(newMusic);
                                break;
                            } else if (List.of("no", "n", "").contains(input)) break;
                            else System.out.println("Invalid input\n");
                        } while (true);
                        System.out.println();
                    } else System.out.println(newMusic + " can't be added at this music list");
                else musicList.add(newMusic);
            else System.out.println();
        }
    }

    /**
     * Creates a {@link LocalDate} object based on user input for year, month, and day.
     * <p>
     * The method prompts the user to input the year, month (as a number), and day to create a valid {@link LocalDate}.
     * It handles input validation to ensure the entered date is valid.
     * </p>
     *
     * @return a {@link LocalDate} object representing the date input by the user
     */
    public static @NotNull LocalDate createDate() {
        Scanner scanner;

        int year;
        do {
            System.out.print("Year : ");
            scanner = new Scanner(System.in);
            try {
                year = scanner.nextInt();
            } catch (InputMismatchException _) {
                System.out.println("Invalid year input\n");
                year = 0;
            }
        } while (year == 0);
        int month;
        do {
            System.out.print("Month (number of months): ");
            scanner = new Scanner(System.in);
            try {
                month = scanner.nextInt();

                if (month < 1 || month > 12) throw new InputMismatchException();
            } catch (InputMismatchException _) {
                System.out.println("Invalid month input\n");
                month = 0;
            }
        } while (month == 0);
        int day;
        do {
            System.out.print("Day : ");
            scanner = new Scanner(System.in);
            try {
                day = scanner.nextInt();

                if (day < 1 || day > Month.of(month).length(Year.isLeap(year))) throw new InputMismatchException();
            } catch (InputMismatchException _) {
                System.out.println("Invalid day input\n");
                day = 0;
            }
        } while (day == 0);
        return LocalDate.of(year, month, day);
    }

    /**
     * Prompts the user to input a new title.
     *
     * @param currentTitle the current title to display as a reference
     * @return a valid non-empty string representing the new title entered by the user
     */
    public static String newTitle(String currentTitle) {
        String newTitle;
        do {
            System.out.println("Current title : " + currentTitle);
            System.out.print("Enter new title : ");

            Scanner input = new Scanner(System.in);
            newTitle = input.nextLine();

            if (newTitle == null || newTitle.isEmpty()) System.out.println("Incorrect title\n");
        } while (newTitle == null || newTitle.isEmpty());
        System.out.println();
        return newTitle;
    }

    /**
     * <p>
     * Example of output:
     * <pre>{@code
     * 3:20
     * }</pre>
     * </p>
     *
     * @param seconds time in seconds that will be formated
     * @return a formatted string representation of the time duration.
     */
    private static String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    /**
     * Returns a thread that prints ellipsis dots ("...") repeatedly until interrupted.
     * <p>
     * The thread runs in a loop printing dots to standard output every 500 milliseconds,
     * totaling to three dots. After printing each set of dots, it erases them by printing
     * backspace characters ("\b") and waits for another 500 milliseconds before printing
     * the next set.
     * <p>
     * The thread can be interrupted externally to stop the continuous printing of dots.
     * Upon interruption, the thread terminates gracefully.
     *
     * @return A new Thread instance that performs the dot printing operation.
     */
    private static @NotNull Thread getDotsThread() {
        return new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    for (int i = 0; i < 3; i++) {
                        System.out.print(".");
                        Thread.sleep(500);
                    }
                    for (int i = 0; i < 3; i++) System.out.print("\b");
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
    }
}
