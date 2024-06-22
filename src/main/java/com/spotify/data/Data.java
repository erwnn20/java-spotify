package com.spotify.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spotify.user.Admin;
import com.spotify.Main;

import java.io.*;
import java.nio.file.Paths;
import java.util.List;

/**
 * Class abstract Data
 * Every method to link json file
 */
public class Data {
    private final static String resourcePath = Paths.get("src/main/resources").toAbsolutePath().toString();

    public static List<Admin> read(String filepath) throws IOException {
        final ObjectMapper MAPPER = new ObjectMapper();

        try (InputStream inJson = Main.class.getResourceAsStream(filepath)) {
            return MAPPER.readValue(inJson, new TypeReference<>() {
            });
        }
    }


    /**
     * Class
     */
    public static void save(List<Object> objects, String path) {
        final ObjectMapper MAPPER = new ObjectMapper();

        File file = new File(Paths.get(resourcePath, path).toString());
        try {
            if (!file.exists()) {
                boolean fileCreated = file.createNewFile();
                if (!fileCreated) {
                    System.err.println("Error creating file: " + file);
                    return;
                }
            }
            MAPPER.writerWithDefaultPrettyPrinter().writeValue(file, objects);
        } catch (IOException e) {
            System.err.println("Error saving objects: " + e.getMessage());
        }
    }

}
