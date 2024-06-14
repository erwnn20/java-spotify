package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.util.Action;

import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Music implements Listenable {
    private String title;
    private List<Artist> artists;
    private Album album;
    private Genre genre;
    private int time;
    private int listeners;
    private LocalDate releaseDate;

    private static List<Music> list = new ArrayList<>();

    public enum Genre {
        CLASSIC, POP, ROCK, HIP_HOP, RAP,
        HOUSE, TECHNO, FOLK, BLUES, COUNTRY,
        JAZZ
    }

    public Music() {
        list.add(this);
    }

    public Music(String title, List<Artist> artists, Album album, Genre genre, int time, LocalDate releaseDate) {
        this.title = title;
        this.artists = artists;
        this.album = album;
        this.genre = genre;
        this.time = time;
        this.releaseDate = releaseDate;
        this.listeners = 0;

        if (album != null) album.add(this, new Admin(false));

        list.add(this);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Artist> getArtists() {
        return artists;
    }

    public void setArtists(List<Artist> artists) {
        this.artists = artists;
    }

    public Album getAlbum() {
        return album;
    }

    public void setAlbum(Album album) {
        this.album = album;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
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

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public static List<Music> getList() {
        return list;
    }

    public static void setList(List<Music> list) {
        Music.list = list;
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

    @Override
    public String toString() {
        return title + " by " + getArtistsString();
    }

    //

    @Override
    public String toSelect() {
        return title + " (" + (album != null ? album.getTitle() : "No album") + ") by " + getArtistsString();
    }

    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(title).append("\n");
        if (!artists.isEmpty()) {
            output.append("Artist").append(artists.size() > 1 ? "s" : "").append(": ");
            for (Artist artist : artists) {
                output.append(artist.getName()).append(", ");
            }
            output.setLength(output.length() - 2);
        } else {
            output.append("No artist listed");
        }
        output.append("\n");
        output.append(album != null ? "Album: " + album.getTitle() : "No album").append("\n");
        output.append("Genre: ").append(genre != null ? genre : "No genre").append("\n");
        output.append("Time: ").append(String.format("%d:%02d", time / 60, time % 60)).append("\n");
        output.append("Listeners: ").append(listeners).append("\n");
        output.append("Release Date: ").append(this.formatReleaseDate()).append("\n");

        return output.toString();
    }

    @Override
    public void listen(Account executor, boolean random) {
        StringJoiner joiner = new StringJoiner(", ");
        for (Account artist : artists) {
            joiner.add(artist.getName());
        }
        System.out.println(executor.getName() + " listening : " + title + " by " + joiner);
        listeners++;
    }

    public String formatReleaseDate() {
        return releaseDate != null ? releaseDate.format(DateTimeFormatter.ofPattern("dd MMM. yyyy", new Locale("en"))).toLowerCase() : "No release date";
    }

    private String getArtistsString() {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < artists.size(); i++) {
            output.append(artists.get(i));
            if (i < artists.size() - 1) output.append(", ");
        }

        return output.toString();
    }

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
            if (output == null) System.out.println("Genre not found, select another one\n");
        } while (output == null);

        return output;
    }

    public static Music create(List<Artist> artists, Album album, Account executor) {
        if (!executor.getRight(Music.class)) {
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
        if (!artists.isEmpty()) {
            for (Artist artist : artists) {
                artistsJoiner.add(artist.getName());
            }
        } else artistsJoiner.add("No artists");
        System.out.println(artistsJoiner);
        List<Artist> newArtists = Artist.createList(artists);
        newArtists.addAll(artists);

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

        int year = 0;
        do {
            System.out.print("Year : ");
            scanner = new Scanner(System.in);
            try {
                year = scanner.nextInt();
            } catch (InputMismatchException _) {
                System.out.println("Invalid year input");
            }
        } while (year == 0);

        int month = 0;
        do {
            System.out.print("Month (number of months): ");
            scanner = new Scanner(System.in);
            try {
                month = scanner.nextInt();

                if (month < 1 || month > 12) {
                    System.out.println("Invalid month");
                    month = 0;
                }
            } catch (InputMismatchException _) {
                System.out.println("Invalid month input");
                month = 0;
            }
        } while (month == 0);

        int day = 0;
        do {
            System.out.print("Day : ");
            scanner = new Scanner(System.in);
            try {
                day = scanner.nextInt();

                if (day < 1 || day > Month.of(month).length(Year.isLeap(year))) {
                    System.out.println("Invalid day");
                    day = 0;
                }
            } catch (InputMismatchException _) {
                System.out.println("Invalid day input");
                day = 0;
            }
        } while (day == 0);

        System.out.println("New music created : " + title + "\n");
        return new Music(title, newArtists, album, genre, time, LocalDate.of(year, month, day));
    }

    public static Music select(Account executor) {
        if (list.isEmpty()) {
            System.out.println("Nothing to select, there is no music created");
            if (executor != null) return create(null, null, executor);
            else return null;
        }

        Action action = new Action("Select a music :");
        for (Music music : list) {
            action.add(music.toSelect());
        }

        int index = action.select();
        return list.get(index);
    }

    public static List<Music> createList(List<Music> excludes, Account executor) {
        if (excludes == null) excludes = new ArrayList<>();

        List<Music> musicList = new ArrayList<>();
        boolean end = false;
        while (!end) {
            Music newMusic = null;

            Action action = new Action("Select an option for new music :",
                    List.of("Select an existing music", "Create a new music", "Finish"));
            int index = action.select();

            switch (index) {
                case 0:
                    newMusic = Music.select(executor);
                    break;
                case 1:
                    newMusic = Music.create(null, null, executor);
                    break;
                case 2:
                    end = true;
                    break;
                default:
                    System.out.println("Index out of bounds, please try again");
            }

            if (!end) {
                if (excludes.contains(newMusic) || musicList.contains(newMusic) || newMusic == null) {
                    System.out.println(newMusic + " can't be added at this music list");
                } else {
                    musicList.add(newMusic);
                }
            }
        }

        return musicList;
    }
}
