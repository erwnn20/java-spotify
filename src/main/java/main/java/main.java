package main.java;

import com.spotify.music.Music;

import java.util.Date;


public class main {
    public static void main(String[] args) {
        Music music = new Music("Chihiro", "Billie Eilish", "HIT ME HARD AND SOFT", "POP", 303, 608_710, new Date(2024, 5, 17));
        music.play();



        //Music music2 = new Music("Chihiro", "Billie Eilish", "HIT ME HARD AND SOFT", "POP", 303, 608_710, new Date(2024, 5, 17));

        //Album testAlbum = new Album("HIT ME HARD AND SOFT", "Billie Eilish", music+music2, "POP", 2630, 1_000_000, );
    }
}
