package com.spotify.user;

import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Podcast;

import java.util.ArrayList;

public class SingleUser extends User{


    public SingleUser(String name, String email, String password, ArrayList<Music> musicLike, ArrayList<Album> albumLike, ArrayList<Podcast> podcastLike) {
        super(name, email, password, musicLike, albumLike, podcastLike);
    }
}
