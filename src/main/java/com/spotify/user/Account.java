package com.spotify.user;


import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Playlist;
import com.spotify.music.Podcast;

import java.util.ArrayList;

public abstract class Account {
    protected String userName;
    protected String email;
    protected String password;

    protected ArrayList<Music> musicLike;
    protected ArrayList<Album> AlbumLike;
    protected ArrayList<Podcast> PodcastLike;

    public Account(String userName, String email, String password, ArrayList<Music> musicLike, ArrayList<Album> albumLike, ArrayList<Podcast> podcastLike) {
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.musicLike = musicLike;
        this.AlbumLike = albumLike;
        this.PodcastLike = podcastLike;
    }

    public String getUserName() {
        return userName;
    }
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setUserName(String userName) {
        this.userName = userName;
    }
    public ArrayList<Music> getMusicLike() {
        return musicLike;
    }
    public ArrayList<Album> getAlbumLike() {
        return AlbumLike;
    }
    public ArrayList<Podcast> getPodcastLike() {
        return PodcastLike;
    }

    //

    public void addMusicLike(Music musicLike) {
        this.musicLike.add(musicLike);
    }
    public void addAlbumLike(Album albumLike) {
        this.AlbumLike.add(albumLike);
    }
    public void addPodcastLike(Podcast podcastLike) {
        this.PodcastLike.add(podcastLike);
    }

    public void removeMusicLike(Music musicLike) {
        this.musicLike.remove(musicLike);
    }
    public void removeAlbumLike(Album albumLike) {
        this.AlbumLike.remove(albumLike);
    }
    public void removePodcastLike(Podcast podcastLike) {
        this.PodcastLike.remove(podcastLike);
    }


    //*//

    public boolean getRight(Playlist playlist) {
        return (this.equals(playlist.getOwner()) || playlist.getCollaborators().contains(this) || this instanceof Admin);
    }

}
