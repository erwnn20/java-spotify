package com.spotify.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spotify.user.Admin;
import com.spotify.Main;

import java.io.*;
import java.util.Arrays;
import java.util.List;

/**
 * Class abstract Data
 * Every method to link json file
 */
public class Data {
    static final ObjectMapper mapper = new ObjectMapper();
    public static List<Admin> read(String filepath) throws IOException {
        try (InputStream inJson = Main.class.getResourceAsStream(filepath)){
            return mapper.readValue(inJson, new TypeReference<>() {});
        }
    }



    /**
     * Class
     */
    private static final ObjectMapper MAPPER = new ObjectMapper();
    public static void save(Object object, String path) {
        File file = new File(path);
        if (!file.exists()) {
            try {
                file.createNewFile();
                MAPPER.writerWithDefaultPrettyPrinter()
                        .writeValue(file, Arrays.asList(object));
            } catch (IOException e) {
                System.err.println("Error creating file: " + e.getMessage());
            }
        } else {
            try {
                List<Object> users = MAPPER.readValue(file, new TypeReference<List<Object>>() {});
                users.add(object);
                MAPPER.writerWithDefaultPrettyPrinter()
                        .writeValue(file, users);
            } catch (IOException e) {
                System.err.println("Error saving user: " + e.getMessage());
            }
        }
    }


}
