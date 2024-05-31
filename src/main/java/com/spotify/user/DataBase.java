package com.spotify.user;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import main.java.Main;

import java.io.DataOutput;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;


public class DataBase {

    private DataBase() {
        throw new IllegalStateException("Utility class");
    }

    static final ObjectMapper mapper = new ObjectMapper();

    public static List<User> readUsers() throws IOException {
        try (InputStream inJson = Main.class.getResourceAsStream("/user.json")) {
            return mapper.readValue(inJson, new TypeReference<>() {});
        }
    }

    public static void saveUsers(List<User> users) throws IOException {
        try (InputStream outJson = Main.class.getResourceAsStream("/user.json")) {
            mapper.writeValue((DataOutput) outJson, users);
        }
    }


}
