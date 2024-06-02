package com.spotify.user;

import com.spotify.music.Playlist;

import java.util.*;

public class User extends Account {
    private List<Playlist> playlists;

    public User() {
        super();

        playlists = new ArrayList<>();
        Playlist musicLike = new Playlist("Likes", this, null, null);
        playlists.add(musicLike);
    }

    public User(String name, String email, String password) {
        super(name, email, password);

        playlists = new ArrayList<>();
        Playlist musicLike = new Playlist("Likes", this, null, null);
        playlists.add(musicLike);
    }

    public List<Playlist> getPlaylists() {
        return playlists;
    }

    public void setPlaylists(List<Playlist> playlists) {
        this.playlists = playlists;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        User user = (User) o;
        return Objects.equals(getPlaylists(), user.getPlaylists());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getPlaylists());
    }

    //

    public static User create() {
        System.out.println("Creating new user");

        Map<String, String> accountInfo = Account.accountInfo();

        System.out.println("New user created : " + accountInfo.get("username") + "\n");
        return new User(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"));
    }


}
