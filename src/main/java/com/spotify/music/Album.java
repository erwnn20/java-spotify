package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Artist;
import com.spotify.util.Action;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Album extends Playlist {
    private LocalDate releaseDate;

    private static final List<Album> list = new ArrayList<>();

    public Album() {
        super();
        list.add(this);
    }

    public Album(@NotNull String title, @NotNull Artist artist, List<Artist> collaborators, Set<Music> musicList, @NotNull LocalDate releaseDate) {
        super(title, artist, collaborators != null ? new ArrayList<>(collaborators) : null, musicList != null ? new ArrayList<>(musicList) : null);
        this.setReleaseDate(releaseDate);

        artist.newAlbum(this, artist);
        if (musicList != null) for (Music music : musicList) music.setAlbum(this);

        list.add(this);
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(@NotNull LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public static List<Album> getAlbumList() {
        return list;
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

    // format methods

    @Override
    public String toSelect() {
        return this.getTitle() +
                " - " + this.formatReleaseDate() +
                " (" + this.getSize() + " title" + (this.getSize() > 1 ? "s" : "") +
                ", " + this.formatTime() + ")";
    }

    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(this.getTitle()).append("\n");
        output.append("Playlist (").append(this.getSize()).append(") ").append(this.formatTime()).append(" : \n");
        if (this.getPlaylist() != null && !this.getPlaylist().isEmpty()) {
            for (Music music : this.getPlaylist()) {
                output.append("\t- ");

                output.append(music.getTitle()).append(" (").append(String.format("%d:%02d", music.getTime() / 60, music.getTime() % 60)).append(")");
                if (music.getArtists().size() > 1) {
                    StringJoiner joiner = new StringJoiner(", ");
                    for (Artist collaborator : music.getArtists())
                        if (!collaborator.equals(this.getOwner())) joiner.add(collaborator.getName());
                    output.append(" - with ").append(joiner);
                }

                output.append("\n");
            }
        } else output.append("\tNo music in the playlist\n");

        output.append("Owner: ").append(this.getOwner() != null ? this.getOwner().getName() : "No owner").append("\n");
        if (this.getCollaborators() != null && !this.getCollaborators().isEmpty()) {
            output.append("Collaborators: ");
            StringJoiner joiner = new StringJoiner(", ");
            for (Account collaborator : getCollaborators()) joiner.add(collaborator.getName());
            output.append(joiner);
        } else output.append("No collaborators");
        output.append("\nRelease Date: ").append(this.formatReleaseDate());

        output.append("\n");

        return output.toString();
    }

    private @NotNull String formatReleaseDate() {
        return this.getReleaseDate() != null ? this.getReleaseDate().format(DateTimeFormatter.ofPattern("dd MMM. yyyy", Locale.ENGLISH)).toLowerCase() : "No release date";
    }

    // utils methods

    private void add() {
        Music newMusic = Music.select(null);
        if (newMusic == null) return;

        if (!newMusic.getArtists().contains(((Artist) this.getOwner()))) {
            System.out.println(newMusic.getTitle() + " is not by " + this.getOwner());
            return;
        }
        if (this.getPlaylist().contains(newMusic)) {
            System.out.println(newMusic.getTitle() + " is already in this album");
            return;
        }
        this.add(newMusic, this.getOwner());
    }

    public void modify(@NotNull Account executor) {
        if (!executor.hasAlbumRight(this)) {
            System.out.println("Error: " + executor + " is not allowed to modify this album");
            return;
        }

        Action action = new Action("What do you want to change ?",
                List.of("Add music", "Remove music", "Add a collaborator", "Remove a collaborator", "Exit"));

        while (true) {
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

    //

    /*public static Album create(Artist artist) {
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
//        List<Music> musicList = List.of("y", "yes").contains(choice) ? Music.createList(null) : null;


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
    }*/

}
