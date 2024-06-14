package com.spotify.user;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Podcast;

import java.util.List;

/**
 * Class abstract User
 */
public abstract class User {
    protected String userName;
    protected String email;
    protected String password;

    protected List<String> musicLikeId;
    protected List<String> albumLikeId;
    protected List<String> podcastLikeId;

    protected List<Music> musicLike;
    protected List<Album> albumLike;
    protected List<Podcast> podcastLike;

    // Default constructor
    public User(){}

    /**
     * String userName the userName of the User
     * String email the email of the User
     * String password the password of the User
     * List<String> musicLikeId the musicLikeId of the User
     * List<String> albumLikeId the albumLikeId of the User
     * List<String> podcastLikeId the podcastLikeId of the User
     */
    public User(String userName, String email, String password, List<String> musicLikeId, List<String> albumLikeId, List<String> podcastLikeId){
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.musicLikeId = musicLikeId;
        this.albumLikeId = albumLikeId;
        this.podcastLikeId = podcastLikeId;
    }



    public void addMusicLike(Music musicLike) {
        this.musicLike.add(musicLike);
    }
    public void addAlbumLike(Album albumLike) {
        this.albumLike.add(albumLike);
    }
    public void addPodcastLike(Podcast podcastLike) {
        this.podcastLike.add(podcastLike);
    }

    public void removeMusicLike(Music musicLike) {
        this.musicLike.remove(musicLike);
    }
    public void removeAlbumLike(Album albumLike) {
        this.albumLike.remove(albumLike);
    }
    public void removePodcastLike(Podcast podcastLike) {
        this.podcastLike.remove(podcastLike);
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public List<String> getMusicLikeId() {
        return musicLikeId;
    }

    public void setMusicLikeId(List<String> musicLikeId) {
        this.musicLikeId = musicLikeId;
    }

    public List<String> getAlbumLikeId() {
        return albumLikeId;
    }

    public void setAlbumLikeId(List<String> albumLikeId) {
        this.albumLikeId = albumLikeId;
    }

    public List<String> getPodcastLikeId() {
        return podcastLikeId;
    }

    public void setPodcastLikeId(List<String> podcastLikeId) {
        this.podcastLikeId = podcastLikeId;
    }

    public List<Music> getMusicLike() {
        return musicLike;
    }

    public void setMusicLike(List<Music> musicLike) {
        this.musicLike = musicLike;
    }

    public List<Album> getAlbumLike() {
        return albumLike;
    }

    public void setAlbumLike(List<Album> albumLike) {
        this.albumLike = albumLike;
    }

    public List<Podcast> getPodcastLike() {
        return podcastLike;
    }

    public void setPodcastLike(List<Podcast> podcastLike) {
        this.podcastLike = podcastLike;
    }


}
