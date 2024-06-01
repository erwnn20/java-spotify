package com.spotify.user;

import com.spotify.music.Album;

import java.util.ArrayList;
import java.util.List;

public class User extends Account {

    public User() {
    }

    public User(String name, String email, String password) {
        super(name, email, password);
    }

    @Override
    public String toStringFull() {
        return "";
    }
}
