package main.java;


import com.spotify.music.Music;
import com.spotify.user.Admin;
import com.spotify.data.Data;
import com.spotify.user.Artist;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;


public class Main {
    public static void main(String[] args) throws IOException {


        String filepathRead = "/user.json";
        final List<Admin> usersAutomatic = Data.read(filepathRead);
        System.out.println(usersAutomatic);
        Admin user = new Admin(
                "Corentin",
                "corentin.reyleroux@ynov.com",
                "test",
                new ArrayList<>(Arrays.asList("1", "2", "3")),
                new ArrayList<>(Arrays.asList("1", "2", "3")),
                new ArrayList<>(Arrays.asList("1", "2", "3"))
        );

        try {
            String filepathUser = "src/main/resources/user.json";
            Data.save(user, filepathUser);

            String filepathMusic = "src/main/resources/music.json";
            Music music = new Music("Chihiro", "Billie Eilish", "HIT ME HARD AND SOFT", "POP", 303, 608_710, new Date(2024, 5, 17), 2);

            Data.save(music, filepathMusic);

            System.out.println("User saved successfully.");
        } catch (Exception e) {
            System.out.println(e);
            e.printStackTrace();
        }




    }
}