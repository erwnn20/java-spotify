package com.spotify.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spotify.Main;
import com.spotify.music.Album;
import com.spotify.music.Music;
import com.spotify.music.Playlist;
import com.spotify.user.Admin;
import com.spotify.user.Artist;
import com.spotify.user.User;

import java.io.*;
import java.nio.file.Paths;
import java.util.List;

/**
 * Class abstract Data
 * Every method to link json file
 */
public abstract class Data {
    private final static String resourcePath = Paths.get("src/main/resources").toAbsolutePath().toString();

    static final ObjectMapper mapper = new ObjectMapper();

    public static List<User> loadUser(String filepath) {
        try (InputStream inJson = Main.class.getClassLoader().getResourceAsStream(filepath)) {
            if (inJson == null) {
                throw new IllegalArgumentException("File not found: " + filepath);
            }
            return mapper.readValue(inJson, new TypeReference<>() {
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Admin> loadAdmin(String filepath) {
        try (InputStream inJson = Main.class.getClassLoader().getResourceAsStream(filepath)) {
            if (inJson == null) {
                throw new IllegalArgumentException("File not found: " + filepath);
            }
            return mapper.readValue(inJson, new TypeReference<>() {});
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Artist> loadArtist(String filepath) {
        try (InputStream inJson = Main.class.getClassLoader().getResourceAsStream(filepath)) {
            if (inJson == null) {
                throw new IllegalArgumentException("File not found: " + filepath);
            }
            return mapper.readValue(inJson, new TypeReference<>() {});
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Music> loadMusic(String filepath) {
        try (InputStream inJson = Main.class.getClassLoader().getResourceAsStream(filepath)) {
            if (inJson == null) {
                throw new IllegalArgumentException("File not found: " + filepath);
            }
            return mapper.readValue(inJson, new TypeReference<>() {});
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Album> loadAlbum(String filepath) {
        try (InputStream inJson = Main.class.getClassLoader().getResourceAsStream(filepath)) {
            if (inJson == null) {
                throw new IllegalArgumentException("File not found: " + filepath);
            }
            return mapper.readValue(inJson, new TypeReference<>() {});
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Playlist> loadPlaylist(String filepath) {
        try (InputStream inJson = Main.class.getClassLoader().getResourceAsStream(filepath)) {
            if (inJson == null) {
                throw new IllegalArgumentException("File not found: " + filepath);
            }
            return mapper.readValue(inJson, new TypeReference<>() {});
        } catch (IOException e) {
            throw new RuntimeException(e);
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
