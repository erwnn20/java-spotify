package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

public class Music implements Listenable {
    private String title;
    private List<Artist> artists;
    private Album album;
    private MusicalGenre genre;
    private int time;
    private int listeners;
    private LocalDate releaseDate;

    public Music() {
    }

    public Music(String title, List<Artist> artists, Album album, MusicalGenre genre, int time, LocalDate releaseDate) {
        this.title = title;
        this.artists = artists;
        this.album = album;
        this.genre = genre;
        this.time = time;
        this.releaseDate = releaseDate;
        this.listeners = 0;

        if (album != null) album.add(this, new Admin());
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

    public MusicalGenre getGenre() {
        return genre;
    }

    public void setGenre(MusicalGenre genre) {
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
        return releaseDate != null ? releaseDate.format(DateTimeFormatter.ofPattern("dd MMM. yyyy", new java.util.Locale("en"))).toLowerCase() : "No release date";
    }

    private String getArtistsString() {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < artists.size(); i++) {
            output.append(artists.get(i));
            if (i < artists.size() - 1) output.append(", ");
        }

        return output.toString();
    }
}
