package com.spotify.music;

import java.util.Date;

abstract class Listenable {
    protected String title;
    protected String artist;
    protected String genre;
    protected int time;
    protected int nbrListeners;
    protected Date releaseDate;
    protected int id;

    public Listenable(){}

    public Listenable(String title, String artist, String genre, int time, int nbrListeners, Date releaseDate, int id) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.time = time;
        this.nbrListeners = nbrListeners;
        this.releaseDate = releaseDate;
        this.id = id;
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
    public void setTime(int newTime) {
        this.time = newTime;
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
    public int getId() {
        return id;
    }
    public void setId(int newId) {
        this.id = newId;
    }

    //

    abstract void play();
}
