package com.spotify.user;

import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Podcast;

import java.util.ArrayList;

public class Artist extends User {
    public Artist(String name, String email, String password, ArrayList<String> musicLikeId, ArrayList<String> albumLikeId, ArrayList<String> podcastLikeId){
        super(name, email, password, musicLikeId, albumLikeId, podcastLikeId);
    }

}
