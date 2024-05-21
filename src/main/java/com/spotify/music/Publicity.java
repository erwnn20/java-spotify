package com.spotify.music;

import java.util.Date;

public class Publicity extends Music
{

    public Publicity(String title, String artist, String album, String genre, int length, int nbrListeners, Date date)
    {
        super(title, artist, album, genre, length, nbrListeners, date);
    }

    @Override
    public void play()
    {
        System.out.println("Playing " + getTitle() + " by " + getArtist() + "\n");
    }
}
