package com.gcrel.simplyplayer.models;

import javafx.scene.image.Image;

public record SongMetadata(String artist, Image albumArt, String duration) {
    public SongMetadata {
        artist = artist != null ? artist : "Artista Desconocido";
        duration = duration.isBlank() ? "" : duration;
    }

    public static SongMetadata empty() {
        return new SongMetadata("Artista Desconocido", null, "");
    }
}
