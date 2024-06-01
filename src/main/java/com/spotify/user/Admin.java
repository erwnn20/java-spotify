package com.spotify.user;

public class Admin extends Account {

    public Admin() {
    }

    public Admin(String name, String email, String password) {
        super(name, email, password);
    }

    @Override
    public String toStringFull() {
        return "";
    }
}
