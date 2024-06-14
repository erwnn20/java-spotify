package main.java;

import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Playlist;
import com.spotify.user.Account;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.user.User;

import java.time.LocalDate;
import java.util.*;


public class Main {
    public static void main(String[] args) {

        User user1 = new User("user", "", "");
        User user2 = new User("user2", "", "");
        Admin admin = new Admin("admin", "", "");

        Artist billie_eilish = new Artist("Billie Eilish", "", "", null, "young artist");
        Artist artist1 = new Artist("Jsp 1", "", "", null, "artiste de teste n°1");
        Artist artist2 = new Artist("Jsp 2", "", "", null, null);

        Album album1 = new Album("HIT ME HARD AND SOFT", billie_eilish, null, null, LocalDate.of(2020, 4, 14));
        Album album2 = new Album("JSP", artist1, List.of(artist2), null, LocalDate.of(2020, 4, 14));
        Album album3 = new Album("First", artist1,null, null, LocalDate.of(2012, 7, 14));

        Music music1 = new Music("Chihiro", List.of(billie_eilish), album1, Music.Genre.POP, 303, LocalDate.of(2024, 5, 17));

        Music music2 = new Music("music1", List.of(artist1), album2, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));
        Music music3 = new Music("Jsp1", List.of(artist1), album2, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));
        Music music4 = new Music("Jsp2", List.of(artist1), album2, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));
        Music music5 = new Music("Jsp3", List.of(artist1), album3, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));
        Music music6 = new Music("Jsp4", List.of(artist1), album3, Music.Genre.ROCK, 235, LocalDate.of(2020, 4, 14));

        Playlist playlist = new Playlist("playTest", user1, null, null);

        playlist.addCollaborator(admin, user2);
        playlist.add(music1, admin);
        playlist.add(music2, admin);
        playlist.add(music3, admin);

        System.out.println("---------");

        billie_eilish.modifyAlbum();
        for (Album album : billie_eilish.getAlbums())
            System.out.println(album.toStringFull());

        System.out.print("end");
    }


}
