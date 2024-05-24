package com.spotify.music;

import java.util.Date;

public class Publicity extends Listenable {

    public Publicity(String title, String artist, String genre, int length, int nbrListeners, Date date) {
        super(title, artist, genre, length, nbrListeners, date);
    }

    //

    @Override
    public void play() {
        System.out.println("Playing " + getTitle() + " by " + getArtist() + "\n");
    }
}
