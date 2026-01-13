package com.gcrel.simplyplayer.service;

import com.gcrel.simplyplayer.models.Song;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MusicLibraryService {

    private static final Logger logger = Logger.getLogger(MusicLibraryService.class.getName());
    private static final String[] SUPPORTED_FORMATS = {".mp3", ".wav", ".flac", ".m4a", ".ogg", ".wma"};

    public ObservableList<Song> createObservableList() {
        return FXCollections.observableArrayList();
    }

    public ObservableList<Song> loadSongsFromFolder(String folderPath) {
        ObservableList<Song> songs = FXCollections.observableArrayList();
        File folder = new File(folderPath);

        if (!folder.exists() || !folder.isDirectory()) {
            logger.log(Level.SEVERE, "La carpeta no existe o no es un directorio: {0}", folderPath);
            return songs;
        }

        File[] files = folder.listFiles(this::isSupportedAudioFile);

        if (files != null && files.length > 0) {
            Arrays.stream(files)
                    .map(Song::new)
                    .forEach(songs::add);
            logger.log(Level.INFO, "Se cargaron {0} canciones desde: {1}",
                    new Object[]{files.length, folderPath});
        } else {
            logger.log(Level.WARNING, "No se encontraron archivos de audio en: {0}", folderPath);
        }

        return songs;
    }

    private boolean isSupportedAudioFile(File dir, String name) {
        String lowerName = name.toLowerCase();
        return Arrays.stream(SUPPORTED_FORMATS)
                .anyMatch(lowerName::endsWith);
    }
}
