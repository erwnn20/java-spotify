package com.spotify.user;

import com.spotify.music.Album;
import com.spotify.music.Listenable;
import com.spotify.music.Music;
import com.spotify.music.Playlist;

import javax.sound.midi.Track;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Artist extends Account implements Listenable {
    private List<Album> albums;
    private Playlist singles;
    private String description;

    private static List<Artist> artists = new ArrayList<>();

    public Artist() {
        super();
        artists.add(this);
    }

    public Artist(String name, String email, String password, List<Album> albums, String description) {
        super(name, email, password);
        this.albums = albums != null ? albums : new ArrayList<>();
        this.description = description != null ? description : "";
        singles = new Playlist("Singles", this, null, null);

        artists.add(this);
    }

    public List<Album> getAlbums() {
        return albums;
    }

    public void setAlbums(List<Album> albums) {
        this.albums = albums;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public static List<Artist> getArtists() {
        return artists;
    }

    public static void setArtists(List<Artist> artists) {
        Artist.artists = artists;
    }

    public Playlist getSingles() {
        return singles;
    }

    public void setSingles(Playlist singles) {
        this.singles = singles;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Artist artist = (Artist) o;
        return Objects.equals(getAlbums(), artist.getAlbums()) && Objects.equals(getSingles(), artist.getSingles()) && Objects.equals(getDescription(), artist.getDescription());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getAlbums(), getSingles(), getDescription());
    }

    //

    @Override
    public String toSelect() {
        StringBuilder output = new StringBuilder();

        output.append(this.getName());
        if (!this.albums.isEmpty()) {
            output.append(" :\n");
            for (int i = 0; i < this.albums.size(); i++) {
                Album album = this.albums.get(i);
                output.append('\t').append(i + 1).append(" : ")
                        .append(formatAlbum(album)).append('\n');
            }
        } else {
            output.append(" - No albums\n");
        }

        return output.toString();
    }

    @Override
    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Artist : ").append(getName()).append('\n');

        if (!albums.isEmpty()) {
            output.append("Album").append(albums.size() > 1 ? "s" : "")
                    .append(" (").append(albums.size()).append(") :\n");
            for (Album album : albums) {
                output.append("\t- ").append(formatAlbum(album)).append('\n');
            }
        } else {
            output.append("No albums\n");
        }

        if (!description.isEmpty()) {
            output.append("Description : ").append(description);
        }
        output.append('\n');

        return output.toString();
    }

    @Override
    public void listen(Account executor, boolean random) {
        boolean stop = false;
        int albumIndex = -1;
        int musicIndex;
        do {

            if (random) {
                albumIndex = (int) (Math.random() * this.albums.size());
            } else {
                while (albumIndex == -1) {
                    System.out.print(this.toSelect());
                    System.out.print("Select an album : ");
                    Scanner input = new Scanner(System.in);
                    try {
                        albumIndex = input.nextInt() - 1;

                        if (albumIndex < 0 || albumIndex >= this.albums.size()) {
                            System.out.println("please enter a valid index, between 1 and " + this.albums.size());
                            albumIndex = -1;
                        }
                    } catch (InputMismatchException _) {
                        System.out.println("please enter a valid index, between 1 and " + this.albums.size());
                    } finally {
                        if (0 <= albumIndex && albumIndex < this.albums.size()) {
                            System.out.print("\n" + executor + " listening " + this.albums.get(albumIndex));
                        }
                    }
                    System.out.println();
                }
            }

            musicIndex = (int) (Math.random() * this.albums.get(albumIndex).getSize());

            this.albums.get(albumIndex).getPlaylist().get(musicIndex).listen(executor, false);

            System.out.print("Stop ? [y/N] : ");
            Scanner input = new Scanner(System.in);
            String inputStr = input.nextLine().toLowerCase();

            if (List.of("yes", "y").contains(inputStr)) {
                stop = true;
            } else {
                if (!List.of("no", "n", "").contains(inputStr)) {
                    System.out.print("Invalid input, ");
                }
                System.out.println("continue to listening " + this.getName() + "...");
            }
            System.out.println();

        } while (!stop);
    }

    public static Artist create() {
        System.out.println("Creating new artist");

        Map<String, String> accountInfo = Account.accountInfo();

        Scanner scanner = new Scanner(System.in);
        StringBuilder description = new StringBuilder();
        String line;

        System.out.println("Description of the artist (press Enter on an empty line to finish):");
        while (!(line = scanner.nextLine()).isEmpty()) {
            description.append(line).append("\n");
        }

        System.out.println("New artist created : " + accountInfo.get("username") + "\n");
        return new Artist(accountInfo.get("username"), accountInfo.get("email"), accountInfo.get("password"), null, description.toString());
    }

    public static Artist select() {
        if (artists.isEmpty()) {
            System.out.println("Nothing to select, there is no artist");
            return create();
        }
        Artist output = null;

        do {
            Scanner scanner = new Scanner(System.in);
            System.out.println("Select an artist :");
            for (int i = 0; i < artists.size(); i++) {
                System.out.println("\t" + (i + 1) + " : " + artists.get(i));
            }
            System.out.print("-> ");

            int index = -1;
            try {
                index = scanner.nextInt() - 1;

                if (index < 0 || index >= artists.size())
                    System.out.println("Please enter a valid index, between 1 and " + artists.size());

            } catch (InputMismatchException _) {
                System.out.println("please enter a valid index, between 1 and " + artists.size());
            } finally {
                System.out.println();
                if (0 <= index && index < artists.size()) output = artists.get(index);

            }
        } while (output == null);

        return output;
    }

    public void newAlbum(Album album, Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error : " + executor.getName() + " not allowed to add an album to " + this.getName() + "\n");
            return;
        }
        if (albums.contains(album)) {
            System.out.println("Error : Album (" + album.getTitle() + ") already exists\n");
            return;
        }
        if (!album.getOwner().equals(this)) {
            System.out.println("Error : Album (" + album.getTitle() + " by " + album.getOwner() + ") is not by this artist (" + this.getName() + ")\n");
            return;
        }
        this.albums.add(album);
        System.out.println("Album " + album.getTitle() + " added to " + this.getName() + "\n");
    }

    public void newAlbum(String name, List<Artist> collaborators, List<Music> musicList, LocalDate releaseDate, Account executor) {
        Album newAlbum = new Album(name, this, collaborators, musicList, releaseDate);
        this.newAlbum(newAlbum, executor);
    }

    public void newSingle(Music music, Account executor) {
        if (!executor.getRight(this)) {
            System.out.println("Error : " + executor.getName() + " not allowed to add a single to " + this.getName() + "\n");
            return;
        }
        if (singles.getPlaylist().contains(music)) {
            System.out.println("Error : Album (" + music.getTitle() + ") already exists\n");
            return;
        }
        if (!singles.getOwner().equals(this)) {
            System.out.println("Error : Music (" + music.getTitle() + ") is not by this artist (" + this.getName() + ")\n");
            return;
        }
        this.singles.add(music, this);
        System.out.println("Music " + music.getTitle() + " added to " + this.getName() + " singles\n");
    }

    private String formatAlbum(Album album) {
        return album.getTitle() +
                " - " + album.formatReleaseDate() +
                " (" + album.getSize() + " title" + (album.getSize() > 1 ? "s" : "") +
                ", " + album.formatTime() + ")";
    }

    public void createAlbum() {
        System.out.println("Creating album " + this.getName());
        this.newAlbum(Album.create(this), this);
    }

    public void createMusic() {
        System.out.println("Creating Single " + this.getName());
        this.newSingle(Music.create(List.of(this), null), this);
    }

    public static List<Artist> createList(List<Artist> excludes) {
        if (excludes == null) excludes = new ArrayList<>();

        List<Artist> artists = new ArrayList<>();
        boolean end = false;
        while (!end) {
            Artist newArtist = null;
            List<Integer> options = new ArrayList<>(List.of(1, 2, 3));
            int index = -1;
            do {
                Scanner input = new Scanner(System.in);
                System.out.print("Select an option for new collaborator :\n" +
                        "\t1 : select an existing artist\n" +
                        "\t2 : create a new artist\n" +
                        "\t3 : finish\n" +
                        "-> ");

                try {
                    index = input.nextInt();

                    if (!options.contains(index)) {
                        System.out.println("Invalid option, please select index between 1 and 3");
                        index = -1;
                    }
                } catch (InputMismatchException _) {
                    System.out.println("Invalid option, please select index between 1 and 3");
                }
                System.out.println();
            } while (index == -1);

            switch (index) {
                case 1:
                    newArtist = Artist.select();
                    break;
                case 2:
                    newArtist = Artist.create();
                    break;
                case 3:
                    end = true;
                    break;
                default:
                    System.out.println("Index out of bounds, please try again");
            }

            if (!end) {
                if (excludes.contains(newArtist) || artists.contains(newArtist)) {
                    System.out.println(newArtist + " can't be added as collaborator");
                } else {
                    artists.add(newArtist);
                }
            }
        }

        return artists;
    }
}
