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
 * Abstract class for loading and saving various data types.
 * Provides static methods to load data from JSON files and save objects to JSON files.
 */
public abstract class Data {
    private final static String resourcePath = Paths.get("src/main/resources").toAbsolutePath().toString();
    static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Loads a list of User objects from a JSON file.
     *
     * @param filepath the path to the JSON file relative to the classpath
     * @return a list of User objects
     */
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

    /**
     * Loads a list of Admin objects from a JSON file.
     *
     * @param filepath the path to the JSON file relative to the classpath
     * @return a list of Admin objects
     */
    public static List<Admin> loadAdmin(String filepath) {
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

    /**
     * Loads a list of Artist objects from a JSON file.
     *
     * @param filepath the path to the JSON file relative to the classpath
     * @return a list of Artist objects
     */
    public static List<Artist> loadArtist(String filepath) {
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

    /**
     * Loads a list of Music objects from a JSON file.
     *
     * @param filepath the path to the JSON file relative to the classpath
     * @return a list of Music objects
     */
    public static List<Music> loadMusic(String filepath) {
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

    /**
     * Loads a list of Album objects from a JSON file.
     *
     * @param filepath the path to the JSON file relative to the classpath
     * @return a list of Album objects
     */
    public static List<Album> loadAlbum(String filepath) {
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

    /**
     * Loads a list of Playlist objects from a JSON file.
     *
     * @param filepath the path to the JSON file relative to the classpath
     * @return a list of Playlist objects
     */
    public static List<Playlist> loadPlaylist(String filepath) {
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

    /**
     * Saves a list of objects to a JSON file.
     *
     * @param objects the list of objects to save
     * @param path    the path to the JSON file relative to the resource path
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
