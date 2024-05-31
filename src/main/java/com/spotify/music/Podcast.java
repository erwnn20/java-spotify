package com.spotify.music;

import java.util.Date;

public class Podcast extends Listenable {

    public Podcast(){

    }

    public Podcast(String title, String artist, String genre, int length, int nbrListeners, Date releaseDate) {
        super(title, artist, genre, length, nbrListeners, releaseDate);
    }

    //

    @Override
    public void play() {
        System.out.println("You are playing a Podcast: " + getTitle() +
                "\nTby " + getArtist() +
                "\nGenre : " + getGenre() +
                "\n");
    }
}
