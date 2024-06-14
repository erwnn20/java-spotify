package main.java;


import com.spotify.user.Admin;
import com.spotify.user.DataBase;
import com.spotify.user.User;

import java.io.IOException;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class Main {
    public static void main(String[] args) throws IOException {
        //Music music = new Music("Chihiro", "Billie Eilish", "HIT ME HARD AND SOFT", "POP", 303, 608_710, new Date(2024, 5, 17));
        //music.play();

        String filepathRead = "/user.json";
        final List<Admin> usersAutomatic = DataBase.readUsers(filepathRead);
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
            String filepath = "src/main/resources/user.json";
            DataBase.saveUsers(user, filepath);

            System.out.println("User saved successfully.");
        } catch (Exception e) {
            System.out.println(e);
            e.printStackTrace();
        }


        //Album testAlbum = new Album("HIT ME HARD AND SOFT", "Billie Eilish", music+music2, "POP", 2630, 1_000_000, );
    }
}