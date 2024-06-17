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

        artist.newAlbum(this, false, artist);
        for (Music music : this.getPlaylist()) music.setAlbum(this);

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
        this.add(newMusic, false, this.getOwner());
    }

    public void modify(@NotNull Account executor) {
        if (!executor.hasAlbumRight(this)) {
            System.out.println("Error: " + executor + " is not allowed to modify this album");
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

    public static @Nullable Album create(Artist artist, @NotNull Account executor) {
        if (!executor.hasMusicRight()) {
            System.out.println("Error: " + executor + " is not allowed to create an album");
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

        System.out.print("Are there any collaborators ? [y/N] : ");
        input = new Scanner(System.in);
        String choice = input.nextLine().toLowerCase();
        List<Artist> collaborators = List.of("y", "yes").contains(choice) ? Artist.createList(List.of(artist), executor) : null;

        System.out.print("Do you already want to add music ? [y/N] : ");
        input = new Scanner(System.in);
        choice = input.nextLine().toLowerCase();
        List<Music> musicList = List.of("y", "yes").contains(choice) ? Music.createList(null, false, executor) : null;
        Set<Music> musicSet = musicList != null ? new HashSet<>(musicList) : null;

        LocalDate date = Music.createDate();

        return new Album(title, artist, collaborators, musicSet, date);
    }

}
