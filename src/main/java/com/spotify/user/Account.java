package com.spotify.user;


import com.spotify.music.Playlist;

import java.util.Objects;

public abstract class Account {
    private String name;
    private String email;
    private String password;

    public Account() {
    }

    protected Account(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return Objects.equals(getName(), account.getName()) && Objects.equals(getEmail(), account.getEmail()) && Objects.equals(getPassword(), account.getPassword());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getEmail(), getPassword());
    }

    @Override
    public String toString() {
        return getName();
    }

    //

    public boolean getRight(Playlist playlist) {
        return (this.equals(playlist.getOwner()) || playlist.getCollaborators().contains(this) || this instanceof Admin);
    }

    public boolean getRight(Account account) {
        return (this.equals(account) || this instanceof Admin);
    }

//    public abstract String toSelect();

    public abstract String toStringFull();
}
