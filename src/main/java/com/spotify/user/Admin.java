package com.spotify.user;

import java.util.ArrayList;

/**
 * Class Admin use the property of Account
 */
public class Admin extends Account {
    public Admin(){}

    public Admin(String name, String email, String password, ArrayList<String> musicLikeId, ArrayList<String> albumLikeId, ArrayList<String> podcastLikeId) {
        super(name, email, password, musicLikeId, albumLikeId, podcastLikeId);
    }

}
