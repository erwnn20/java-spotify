package com.spotify.user;

import com.spotify.music.Album;
import com.spotify.music.Listenable;
import com.spotify.music.Music;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Artist extends Account implements Listenable {
    private List<Album> albums;
    private String description;

    public Artist() {
    }

    public Artist(String name, String email, String password, List<Album> albums, String description) {
        super(name, email, password);
        this.albums = albums != null ? albums : new ArrayList<>();
        this.description = description != null ? description : "";
    }

    public List<Album> getAlbums() {
        return albums;
    }

    public void setAlbums(List<Album> albums) {
        this.albums = albums;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Artist artist = (Artist) o;
        return Objects.equals(getAlbums(), artist.getAlbums()) && Objects.equals(getDescription(), artist.getDescription());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getAlbums(), getDescription());
    }

    //

    @Override
    public String toSelect() {
        StringBuilder output = new StringBuilder();

        output.append(this.getName());
        if (!this.albums.isEmpty()) {
            output.append(" :\n");
            for (int i = 0; i < this.albums.size(); i++) {
                Album album = this.albums.get(i);
                output.append('\t').append(i + 1).append(" : ")
                        .append(formatAlbum(album)).append('\n');
            }
        } else {
            output.append(" - No albums\n");
        }

        return output.toString();
    }

    @Override
    public void listen(Account executor, boolean random) {

    }

    @Override
    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append(getName()).append('\n');

        if (!albums.isEmpty()) {
            output.append("Album").append(albums.size() > 1 ? "s" : "")
                    .append(" (").append(albums.size()).append(") :\n");
            for (Album album : albums) {
                output.append("\t- ").append(formatAlbum(album));
            }
        } else {
            output.append("No albums");
        }

        if (!description.isEmpty()) {
            output.append("\nDescription : ").append(description);
        }
        output.append('\n');

        return output.toString();
    }

    public void newAlbum(Album album, Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error : " + executor.getName() + " not allowed to add an album to " + this.getName() + "\n");
            return;
        }
        if (albums.contains(album)) {
            System.out.println("Error : Album (" + album.getTitle() + ") already exists\n");
            return;
        }
        if (!album.getOwner().equals(this)) {
            System.out.println("Error : Album (" + album.getTitle() + " by " + album.getOwner() + ") is not by this artist (" + this.getName() + ")\n");
            return;
        }
        this.albums.add(album);
        System.out.println("Album " + album.getTitle() + " added to " + this.getName() + "\n");
    }

    public void newAlbum(String name, List<Artist> collaborators, List<Music> musicList, LocalDate releaseDate, Account executor) {
        Album newAlbum = new Album(name, this, collaborators, musicList, releaseDate);
        this.newAlbum(newAlbum, executor);
    }

    private String formatAlbum(Album album) {
        return album.getTitle() +
                " - " + album.formatReleaseDate() +
                " (" + album.getSize() + " title" + (album.getSize() > 1 ? "s" : "") +
                ", " + album.formatTime() + ")";
    }


}
