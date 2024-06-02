package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;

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

    private static List<Music> musics = new ArrayList<>();

    public enum Genre {
        CLASSIC, POP, ROCK, HIP_HOP, RAP,
        HOUSE, TECHNO, FOLK, BLUES, COUNTRY,
        JAZZ
    }

    public Music() {
        musics.add(this);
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

        musics.add(this);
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

    public static List<Music> getMusics() {
        return musics;
    }

    public static void setMusics(List<Music> musics) {
        Music.musics = musics;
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
        for (Genre genre : Genre.values()) {
            genres.put(genre.name(), genre);
        }

        Genre output = null;

        do {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Genres: " + genres.keySet());
            System.out.print("Select Genre: ");
            String genre = scanner.nextLine().toUpperCase();

            output = genres.get(genre);
            if (output == null) System.out.println("Genre not found, select another one\n");
        } while (output == null);

        return output;
    }

    public static Music create(List<Artist> artists, Album album) {
        if (artists == null) artists = new ArrayList<>();

        Scanner scanner;
        System.out.println("Creating new music");

        String title;
        do {
            System.out.print("Title : ");
            scanner = new Scanner(System.in);
            title = scanner.nextLine();
        } while (title == null || title.isEmpty());

        System.out.print("Artists :");
        List<Artist> newArtists = Artist.createList(artists);
        newArtists.addAll(artists);

        System.out.println(newArtists);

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

    public static Music select() {
        if (musics.isEmpty()) {
            System.out.println("Nothing to select, there is no artist");
            return create(null, null);
        }
        Music output = null;

        do {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Select a music :");
            for (int i = 0; i < musics.size(); i++) {
                System.out.println("\t" + (i + 1) + " : " + musics.get(i));
            }
            System.out.print("-> ");

            int index = -1;
            try {
                index = scanner.nextInt() - 1;

                if (index < 0 || index >= musics.size())
                    System.out.println("Please enter a valid index, between 1 and " + musics.size());

            } catch (InputMismatchException _) {
                System.out.println("please enter a valid index, between 1 and " + musics.size());
            } finally {
                System.out.println();
                if (0 <= index && index < musics.size()) output = musics.get(index);

            }
        } while (output == null);

        return output;
    }

    public static List<Music> createList(List<Music> excludes) {
        if (excludes == null) excludes = new ArrayList<>();

        List<Music> musicList = new ArrayList<>();
        boolean end = false;
        while (!end) {
            Music newMusic = null;
            List<Integer> options = new ArrayList<>(List.of(1, 2, 3));
            int index = -1;
            do {
                Scanner input = new Scanner(System.in);
                System.out.print("""
                        Select an option for new music :
                        \t1 : select an existing music
                        \t2 : create a new music
                        \t3 : finish
                        ->\s""");

                try {
                    index = input.nextInt();

                    if (!options.contains(index)) {
                        System.out.println("Invalid option, please select index between 1 and 3");
                        index = -1;
                    }
                } catch (InputMismatchException _) {
                    System.out.println("Invalid option, please select index between 1 and 3");
                }
                System.out.println();
            } while (index == -1);

            switch (index) {
                case 1:
                    newMusic = Music.select();
                    break;
                case 2:
                    newMusic = Music.create(null, null);
                    break;
                case 3:
                    end = true;
                    break;
                default:
                    System.out.println("Index out of bounds, please try again");
            }

            if (!end) {
                if (excludes.contains(newMusic) || musicList.contains(newMusic)) {
                    System.out.println(newMusic + " can't be added at this music list");
                } else {
                    musicList.add(newMusic);
                }
            }
        }

        return musicList;
    }
}
