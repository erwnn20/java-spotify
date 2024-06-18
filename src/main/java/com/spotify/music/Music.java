package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.util.Action;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Music implements Listenable {
    private String title;
    private List<Artist> artists;
    private Album album;
    private Genre genre;
    private int time;
    private int listeners;
    private LocalDate releaseDate;

    private static final List<Music> list = new ArrayList<>();

    public enum Genre {
        CLASSIC, POP, ROCK, HIP_HOP, RAP,
        HOUSE, TECHNO, FOLK, BLUES, COUNTRY,
        JAZZ
    }

    public Music() {
        list.add(this);
    }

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

    public String getTitle() {
        return title;
    }

    public void setTitle(@NotNull String title) {
        this.title = title;
    }

    public List<Artist> getArtists() {
        return artists;
    }

    public void setArtists(List<Artist> artists) {
        this.artists = artists != null ? artists : new ArrayList<>();
    }

    public Album getAlbum() {
        return album;
    }

    public void setAlbum(Album album) {
        if (this.getAlbum() != null) this.album.remove(this, new Admin(false));
        this.album = album;
        if (this.getAlbum() != null) this.album.add(this, false, new Admin(false));
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(@NotNull Genre genre) {
        this.genre = genre;
    }

    public int getTime() {
        return time;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public int getListeners() {
        return listeners;
    }

    public void setListeners(int listeners) {
        this.listeners = listeners;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(@NotNull LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public static List<Music> getList() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Music music = (Music) o;
        return getTime() == music.getTime() && getListeners() == music.getListeners() && Objects.equals(getTitle(), music.getTitle()) && Objects.equals(getArtists(), music.getArtists()) && Objects.equals(getAlbum(), music.getAlbum()) && getGenre() == music.getGenre() && Objects.equals(getReleaseDate(), music.getReleaseDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTitle(), getArtists(), getAlbum(), getGenre(), getTime(), getListeners(), getReleaseDate());
    }

    // format methods

    @Override
    public String toString() {
        return this.getTitle() + " by " + this.formatArtists();
    }

    @Override
    public String toSelect() {
        return this.getTitle() + " by " + this.formatArtists() + " - " + this.formatReleaseDate() + " (" + (this.getAlbum() != null ? "Album: " + this.getAlbum().getTitle() : "No album") + ")";
    }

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

    private @NotNull String formatReleaseDate() {
        return this.getReleaseDate() != null ? this.getReleaseDate().format(DateTimeFormatter.ofPattern("dd MMM. yyyy", Locale.ENGLISH)).toLowerCase() : "No release date";
    }

    private String formatArtists() {
        StringJoiner output = new StringJoiner(", ");
        for (Artist artist : this.getArtists()) output.add(artist.toString());
        return output.toString();
    }

    private String formatTime() {
        return String.format("%d:%02d", this.getTime() / 60, this.getTime() % 60);
    }

    // utils methods

    private void addListener() {
        this.listeners++;
    }

    @Override
    public void listen(Account executor, boolean random) {
        System.out.println(executor + " listening : " + this);
        this.addListener();
    }

    public void modify(Account executor) {
        if (!executor.hasAdminRight()) {
            System.out.println(executor + " has no admin right");
            return;
        }

        Action action = new Action(List.of("Title", "Artists", "Album", "Genre", "Time", "Release Date", "Finish"));
        while (true) {
            action.setMessage(this.toStringFull() + "\nWhat do you want to change ?");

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
                case 1 -> this.modifyArtistList(executor);
                case 2 -> this.modifyAlbum();
                case 3 -> {
                    System.out.println("Current genre : " + this.getGenre());
                    this.setGenre(Music.selectGenre());
                }
                case 4 -> {
                    int newTime = -1;
                    do {
                        Scanner input = new Scanner(System.in);
                        System.out.println("Current time : " + this.formatTime() + " (" + this.getTime() + "s)");
                        System.out.print("Enter new time (in seconds) : ");

                        try {
                            newTime = input.nextInt();
                            if (newTime < 1) throw new InputMismatchException();
                        } catch (InputMismatchException _) {
                            System.out.println("Invalid time");
                            newTime = -1;
                        }
                    } while (newTime == -1);
                    this.setTime(newTime);
                }
                case 5 -> {
                    System.out.println("Current release date : " + this.formatReleaseDate());
                    this.setReleaseDate(Music.createDate());
                }
                case 6 -> {
                    return;
                }
            }
        }
    }

    private void modifyAlbum() {
        Action action = new Action("Current album : " + this.getAlbum(), List.of("Select a new Album", "No Album"));
        switch (action.select()) {
            case 0 -> this.setAlbum(Album.select());
            case 1 -> this.setAlbum(null);
        }
    }

    private void modifyArtistList(Account executor) {
        Action action = new Action(List.of("Add", "Remove", "Exit"));
        while (true) {
            action.setMessage("Current list of artists : " + this.formatArtists() + "\nWhat do you want to do?");
            int index = action.select();
            switch (index) {
                case 0 -> {
                    Artist newArtist = Artist.select(executor);
                    if (newArtist != null) this.artists.add(newArtist);
                    else System.out.println("No artist selected");
                }
                case 1 -> this.artists.remove(this.selectArtist());
                case 2 -> {
                    return;
                }
            }
        }
    }

    private Artist selectArtist() {
        Action action = new Action("Select artist");
        for (Artist artist : this.getArtists()) action.add(artist.toSelect());
        return this.getArtists().get(action.select());
    }

    // static methods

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
        } while (output == null);

        return output;
    }

    public static @Nullable Music create(List<Artist> artists, Album album, @NotNull Account executor) {
        if (!executor.hasMusicRight()) {
            System.out.println(executor + " can't create music");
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

        System.out.print("Artists : ");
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

        Genre genre = selectGenre();

        int time;
        do {
            System.out.print("Time in seconds : ");
            scanner = new Scanner(System.in);

            try {
                time = scanner.nextInt();
            } catch (InputMismatchException _) {
                System.out.println("Invalid time");
                time = 0;
            }
        } while (time <= 0);

        LocalDate date = Music.createDate();

        System.out.println("New music created : " + title);
        return new Music(title, newArtists, album, genre, time, date);
    }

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
                    if (duplicates)
                        do {
                            Scanner scanner = new Scanner(System.in);
                            System.out.println(newMusic.getTitle() + " is already in this playlist");
                            System.out.print("Would you add it anyway ? [y/N] : ");
                            String input = scanner.nextLine().toLowerCase();
                            if (List.of("yes", "y").contains(input)) {
                                musicList.add(newMusic);
                                break;
                            } else if (!List.of("no", "n", "").contains(input)) break;
                            else System.out.println("Invalid input");
                        } while (true);
                    else System.out.println(newMusic + " can't be added at this music list");
                else musicList.add(newMusic);
        }
    }

    public static @NotNull LocalDate createDate() {
        Scanner scanner;

        int year;
        do {
            System.out.print("Year : ");
            scanner = new Scanner(System.in);
            try {
                year = scanner.nextInt();
            } catch (InputMismatchException _) {
                System.out.println("Invalid year input");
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
                System.out.println("Invalid month input");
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
                System.out.println("Invalid day input");
                day = 0;
            }
        } while (day == 0);
        return LocalDate.of(year, month, day);
    }

}
