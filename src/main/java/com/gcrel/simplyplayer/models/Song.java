package com.gcrel.simplyplayer.models;

import java.io.File;
import java.util.Objects;

public class Song {
    private final String title;
    private final String artist;
    private final File file;
    private final String format;

    public Song(File file) {
        this.file = file;
        this.title = file.getName().replaceFirst("[.][^.]+$", "");
        this.artist = "Desconocido";

        String name = file.getName();
        int lastIndexOf = name.lastIndexOf(".");
        if (lastIndexOf == -1) {
            this.format = ""; // sin extensión
        } else {
            this.format = name.substring(lastIndexOf + 1);
        }
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public File getFile() {
        return file;
    }

    public String getFormat() {
        return format;
    }

    @Override
    public String toString() {
        return title + " (" + format + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Song song = (Song) o;
        return Objects.equals(title, song.title) && Objects.equals(artist, song.artist) && Objects.equals(file, song.file) && Objects.equals(format, song.format);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, artist, file, format);
    }
}
