package com.spotify.music;

import com.spotify.user.Account;
import com.spotify.user.Artist;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

public class Album extends Playlist {
    private LocalDate releaseDate;

    public Album() {
    }

    public Album(String name, Artist artist, List<Artist> collaborators, List<Music> musicList, LocalDate releaseDate) {
        super(name, artist, collaborators != null ? new ArrayList<>(collaborators) : null, musicList);
        this.releaseDate = releaseDate;

        artist.newAlbum(this, artist);
        if (musicList != null) {
            for (Music music : musicList) {
                music.setAlbum(this);
            }
        }
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Album album = (Album) o;
        return Objects.equals(getReleaseDate(), album.getReleaseDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getReleaseDate());
    }

    //

    private void displayMusic(StringBuilder output, Music music) {
        output.append(music.getTitle()).append(" (").append(String.format("%d:%02d", music.getTime() / 60, music.getTime() % 60)).append(")");
        if (music.getArtists().size() > 1) {
            StringJoiner joiner = new StringJoiner(", ");
            for (Artist collaborator : music.getArtists()) {
                if (!collaborator.equals(getOwner())) joiner.add(collaborator.getName());
            }
            output.append(" - with ").append(joiner);
        }
        output.append("\n");
    }

    @Override
    public String toSelect() {
        StringBuilder output = new StringBuilder();

        if (getPlaylist().isEmpty()) {
            output.append(getTitle()).append(" is empty\n");
            return output.toString();
        }

        output.append(getTitle()).append(" by ").append(getOwner()).append(" :\n");
        for (int i = 0; i < getPlaylist().size(); i++) {
            final Music music = getPlaylist().get(i);
            output.append('\t').append(i + 1).append(" : ");
            displayMusic(output, music);
        }

        return output.toString();
    }

    public String toStringFull() {
        StringBuilder output = new StringBuilder();
        output.append("Title: ").append(getTitle()).append("\n");
        output.append("Playlist (").append(getSize()).append(") ").append(formatTime()).append(" : \n");
        if (getPlaylist() != null && !getPlaylist().isEmpty()) {
            for (Music music : getPlaylist()) {
                output.append("\t- ");
                displayMusic(output, music);
            }
        } else {
            output.append("  No music in the playlist\n");
        }
        output.append("Owner: ").append(getOwner() != null ? getOwner().getName() : "No owner").append("\n");
        if (getCollaborators() != null && !getCollaborators().isEmpty()) {
            output.append("Collaborators: ");
            StringJoiner joiner = new StringJoiner(", ");
            for (Account collaborator : getCollaborators()) {
                joiner.add(collaborator.getName());
            }
            output.append(joiner);
        } else {
            output.append("No collaborators");
        }
        output.append("\nRelease Date: ").append(formatReleaseDate());

        output.append("\n");

        return output.toString();
    }

    public String formatReleaseDate() {
        return releaseDate != null ? releaseDate.format(DateTimeFormatter.ofPattern("dd MMM. yyyy", new java.util.Locale("en"))).toLowerCase() : "No release date";
    }
}
