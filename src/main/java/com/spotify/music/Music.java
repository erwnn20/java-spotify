package com.spotify.music;

import java.util.Date;

public class Music extends Listenable {
    private String album;

    public Music(){


    }

    public Music(String title, String artist, String album, String genre, int length, int nbrListeners, Date date, int id) {
        super(title, artist, genre, length, nbrListeners, date, id);

        this.album = album;
    }

    public String getAlbum() {
        return album;
    }
    public void setAlbum(String newAlbum) {
        this.album = newAlbum;
    }

    //

    @Override
    public void play() {
        System.out.println("You are listening: " + getTitle() +
                "\nWrote by: " + getArtist() +
                "\nThis music is in this album: " + getAlbum() +
                "\nGenre: " + getGenre() +
                "\nThe music duration is: " + getTime() +
                "\nNbr listeners: " + getNbrListeners() +
                "\n");

        setNbrListeners(getNbrListeners() + 1);
    }
}
