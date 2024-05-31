package com.spotify.user;

import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Podcast;

import java.util.ArrayList;

public class SingleUser extends User {
    public SingleUser(String name, String email, String password, ArrayList<String> musicLikeId, ArrayList<String> albumLikeId, ArrayList<String> podcastLikeId) {
        super(name, email, password, musicLikeId, albumLikeId, podcastLikeId);
    }
    public void test(){
        System.out.println(userName);
        System.out.println(email);
        System.out.println(password);
        for (int i = 0; i < musicLikeId.size(); i++) {
            System.out.println(musicLikeId.get(i));
        }
        for (int i = 0; i < albumLikeId.size(); i++) {
            System.out.println(albumLikeId.get(i));
        }
        for (int i = 0; i < podcastLikeId.size(); i++) {
            System.out.println(podcastLikeId.get(i));
        }
    }

}
