package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Artist;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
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

    //

    @Override
    public String toString() {
        StringBuilder output = new StringBuilder();
        output.append(title).append(" by ");
        for (int i = 0; i < artists.size(); i++) {
            output.append(artists.get(i));
            if (i < artists.size() - 1) output.append(", ");
        }
        output.append("\n");

        return output.toString();
    }

    public String toStringMid() {
        StringBuilder output = new StringBuilder();
        output.append(title).append(" (").append(album != null ? album.getTitle() : "No album").append(") by ");
        for (int i = 0; i < artists.size(); i++) {
            output.append(artists.get(i));
            if (i < artists.size() - 1) output.append(", ");
        }
        output.append("\n");

        return output.toString();
    }

    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(title).append("\n");
        output.append("Artists: ");
        if (artists != null && !artists.isEmpty()) {
            for (Artist artist : artists) {
                output.append(artist.getUserName()).append(", ");
            }
            output.setLength(output.length() - 2);
        } else {
            output.append("No artists listed");
        }
        output.append("\n");
        output.append("Album: ").append(album != null ? album.getTitle() : "No album").append("\n");
        output.append("Genre: ").append(genre != null ? genre : "No genre").append("\n");
        output.append("Time: ").append(String.format("%d:%02d", time / 60, time % 60)).append("\n");
        output.append("Listeners: ").append(listeners).append("\n");
        output.append("Release Date: ").append(releaseDate != null ? releaseDate.format(DateTimeFormatter.ofPattern("dd MMM. yyyy", new java.util.Locale("en"))).toLowerCase() : "No release date").append("\n");

        return output.toString();
    }

    @Override
    public void listen(Account executor, boolean random) {
        StringJoiner joiner = new StringJoiner(", ");
        for (Account artist : artists) {
            joiner.add(artist.getUserName());
        }
        System.out.println(executor.getUserName() + " listening : " + title + " by " + joiner);
        listeners++;
    }
}
