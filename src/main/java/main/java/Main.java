package main.java;


import com.spotify.user.DataBase;
import com.spotify.user.User;

import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        //Music music = new Music("Chihiro", "Billie Eilish", "HIT ME HARD AND SOFT", "POP", 303, 608_710, new Date(2024, 5, 17));
        //music.play();

        final List<User> usersAutomatic = DataBase.readUsers();
        System.out.println(usersAutomatic);
        


        //Album testAlbum = new Album("HIT ME HARD AND SOFT", "Billie Eilish", music+music2, "POP", 2630, 1_000_000, );
    }
}
