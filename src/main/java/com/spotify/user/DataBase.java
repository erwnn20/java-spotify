package com.spotify.user;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import main.java.Main;

import java.io.*;
import java.util.Arrays;
import java.util.List;

/**
 * Class DataBase
 * Every method to link json file
 */
public class DataBase {

    private DataBase() {
        throw new IllegalStateException("Utility class");
    }

    static final ObjectMapper mapper = new ObjectMapper();
    public static List<Admin> readUsers(String filepath) throws IOException {
        try (InputStream inJson = Main.class.getResourceAsStream(filepath)){
            return mapper.readValue(inJson, new TypeReference<>() {});
        }
    }

    /**
     * Class
     */
    private static final ObjectMapper MAPPER = new ObjectMapper();
    public static void saveUsers(Object user, String path) {
        File file = new File(path);
        if (!file.exists()) {
            try {
                file.createNewFile();
                MAPPER.writerWithDefaultPrettyPrinter()
                        .writeValue(file, Arrays.asList(user));
            } catch (IOException e) {
                System.err.println("Error creating file: " + e.getMessage());
            }
        } else {
            try {
                List<Object> users = MAPPER.readValue(file, new TypeReference<List<Object>>() {});
                users.add(user);
                MAPPER.writerWithDefaultPrettyPrinter()
                        .writeValue(file, users);
            } catch (IOException e) {
                System.err.println("Error saving user: " + e.getMessage());
            }
        }
    }


}
