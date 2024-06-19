package com.spotify.music;

import java.util.ArrayList;
import java.util.Date;

public class Album extends Listenable {
    private ArrayList<Music> album;

    public Album(){}

    public Album(String title, String artist, ArrayList<Music> album, String genre, int length, int nbrListeners, Date releaseDate, int id) {
        super(title, artist, genre, length, nbrListeners, releaseDate, id);

        this.album = album;
    }

    public ArrayList<Music> getAlbum() {
        return album;
    }
    public void setAlbum(ArrayList<Music> newAlbum) {
        this.album = newAlbum;
    }
    public int getNbrTrack() {
        return album.size();
    }
    public void addMusic(Music music) {
        album.add(music);
    }
    public void removeMusic(Music music) {
        album.remove(music);
    }

    //

    @Override
    public void play() {
        System.out.println("You are listening: " + getTitle() +
                "\nWrote by: " + getArtist() +
                "\nReleased the " + getReleaseDate() +
                "\nThere is every music " + getAlbum() +
                "\nThis album Genre: " + getGenre());
    }


}
