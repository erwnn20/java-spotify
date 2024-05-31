package com.spotify.music;

import java.util.Date;

abstract class Listenable {
    protected String title;
    protected String artist;
    protected String genre;
    protected int time;
    protected int nbrListeners;
    protected Date releaseDate;

    public Listenable(String title, String artist, String genre, int length, int nbrListeners, Date releaseDate) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.time = length;
        this.nbrListeners = nbrListeners;
        this.releaseDate = releaseDate;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String newTitle) {
        this.title = newTitle;
    }
    public String getArtist() {
        return artist;
    }
    public void setArtist(String newArtist) {
        this.artist = newArtist;
    }
    public String getGenre() {
        return genre;
    }
    public void setGenre(String newGenre) {
        this.genre = newGenre;
    }
    public int getTime() {
        return time;
    }
    public void setTime(int time) {
        this.time = time;
    }
    public int getNbrListeners() {
        return nbrListeners;
    }
    public void setNbrListeners(int newNbrListeners) {
        this.nbrListeners = newNbrListeners;
    }
    public Date getReleaseDate() {
        return releaseDate;
    }
    public void setReleaseDate(Date newReleaseDate) {
        this.releaseDate = newReleaseDate;
    }

    //

    abstract void play();
}
