package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Artist;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Album extends Playlist {
    private LocalDate releaseDate;

    public Album() {
    }

    public Album(String name, Artist artist, List<Artist> collaborators, List<Music> musicList, LocalDate releaseDate) {
        super(name, artist, collaborators != null ? new ArrayList<>(collaborators) : null, musicList);
        this.releaseDate = releaseDate;

        artist.newAlbum(this, artist);
        if (musicList != null) {
            for (Music music : musicList) {
                music.setAlbum(this);
            }
        }
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Album album = (Album) o;
        return Objects.equals(getReleaseDate(), album.getReleaseDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getReleaseDate());
    }

    //

    private void displayMusic(StringBuilder output, Music music) {
        output.append(music.getTitle()).append(" (").append(String.format("%d:%02d", music.getTime() / 60, music.getTime() % 60)).append(")");
        if (music.getArtists().size() > 1) {
            StringJoiner joiner = new StringJoiner(", ");
            for (Artist collaborator : music.getArtists()) {
                if (!collaborator.equals(getOwner())) joiner.add(collaborator.getName());
            }
            output.append(" - with ").append(joiner);
        }
        output.append("\n");
    }

    @Override
    public String toSelect() {
        StringBuilder output = new StringBuilder();

        if (getPlaylist().isEmpty()) {
            output.append(getTitle()).append(" is empty\n");
            return output.toString();
        }

        output.append(getTitle()).append(" by ").append(getOwner()).append(" :\n");
        for (int i = 0; i < getPlaylist().size(); i++) {
            final Music music = getPlaylist().get(i);
            output.append('\t').append(i + 1).append(" : ");
            displayMusic(output, music);
        }

        return output.toString();
    }

    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(getTitle()).append("\n");
        output.append("Playlist (").append(getSize()).append(") ").append(formatTime()).append(" : \n");
        if (getPlaylist() != null && !getPlaylist().isEmpty()) {
            for (Music music : getPlaylist()) {
                output.append("\t- ");
                displayMusic(output, music);
            }
        } else {
            output.append("  No music in the playlist\n");
        }
        output.append("Owner: ").append(getOwner() != null ? getOwner().getName() : "No owner").append("\n");
        if (getCollaborators() != null && !getCollaborators().isEmpty()) {
            output.append("Collaborators: ");
            StringJoiner joiner = new StringJoiner(", ");
            for (Account collaborator : getCollaborators()) {
                joiner.add(collaborator.getName());
            }
            output.append(joiner);
        } else {
            output.append("No collaborators");
        }
        output.append("\nRelease Date: ").append(formatReleaseDate());

        output.append("\n");

        return output.toString();
    }

    public String formatReleaseDate() {
        return releaseDate != null ? releaseDate.format(DateTimeFormatter.ofPattern("dd MMM. yyyy", new Locale("en"))).toLowerCase() : "No release date";
    }

    public static Album create(Artist artist) {
        Scanner input;

        String title;
        do {
            System.out.print("Album title : ");
            input = new Scanner(System.in);
            title = input.nextLine();
        } while (title == null || title.isEmpty());

        while (artist == null) {
            List<Integer> options = new ArrayList<>(List.of(1, 2));
            int index = -1;
            do {
                input = new Scanner(System.in);
                System.out.print("""
                        Select an option :
                        \t1 : select an existing artist
                        \t2 : create a new artist
                        ->\s""");

                try {
                    index = input.nextInt();

                    if (!options.contains(index)) {
                        System.out.println("Invalid option, please select index between 1 and 2");
                        index = -1;
                    }
                } catch (InputMismatchException _) {
                    System.out.println("Invalid option, please select index between 1 and 2");
                }
                System.out.println();
            } while (index == -1);

            switch (index) {
                case 1:
                    artist = Artist.select();
                    break;
                case 2:
                    artist = Artist.create();
                    break;
                default:
                    System.out.println("Index out of bounds, please try again");
            }
        }

        System.out.print("Are there any collaborators ? [y/N] : ");
        input = new Scanner(System.in);
        String choice = input.nextLine().toLowerCase();
        List<Artist> collaborators = List.of("y", "yes").contains(choice) ? Artist.createList(List.of(artist)) : null;

        System.out.print("Do you already want to add music ? [y/N] : ");
        input = new Scanner(System.in);
        choice = input.nextLine().toLowerCase();
        List<Music> musicList = List.of("y", "yes").contains(choice) ? Music.createList(null) : null;


        int year = 0;
        do {
            System.out.print("Year : ");
            input = new Scanner(System.in);
            try {
                year = input.nextInt();
            } catch (InputMismatchException _) {
                System.out.println("Invalid year input");
            }
        } while (year == 0);

        int month = 0;
        do {
            System.out.print("Month (number of months): ");
            input = new Scanner(System.in);
            try {
                month = input.nextInt();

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
            input = new Scanner(System.in);
            try {
                day = input.nextInt();

                if (day < 1 || day > Month.of(month).length(Year.isLeap(year))) {
                    System.out.println("Invalid day");
                    day = 0;
                }
            } catch (InputMismatchException _) {
                System.out.println("Invalid day input");
                day = 0;
            }
        } while (day == 0);

        return new Album(title, artist, collaborators, musicList, LocalDate.of(year, month, day));
    }
}
