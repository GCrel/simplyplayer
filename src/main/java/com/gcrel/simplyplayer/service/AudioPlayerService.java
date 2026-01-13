package com.gcrel.simplyplayer.service;

import javafx.beans.property.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AudioPlayerService {
    private static final Logger logger = Logger.getLogger(AudioPlayerService.class.getName());

    private MediaPlayer mediaPlayer;

    private final DoubleProperty currentVolume = new SimpleDoubleProperty(0.5);
    private final ObjectProperty<Duration> currentTime = new SimpleObjectProperty<>(Duration.ZERO);
    private final ObjectProperty<Duration> totalDuration = new SimpleObjectProperty<>(Duration.ZERO);
    private final BooleanProperty isPlaying = new SimpleBooleanProperty(false);

    private Runnable onEndOfMediaAction;

    private final ConverterService converterService;

    public AudioPlayerService(ConverterService converterService) {
        this.converterService = converterService;
    }

    public void playSong(File file) {

        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        try {
            File fileReproduced = converterService.needsConversion(file) ?
                    converterService.convertToWav(file) : file;

            Media media = new Media(fileReproduced.toURI().toString());
            mediaPlayer = new MediaPlayer(media);

            mediaPlayer.setVolume(currentVolume.get());

            mediaPlayer.currentTimeProperty().addListener((obs, oldVal, newVal) ->
                    currentTime.set(newVal)
            );

            mediaPlayer.setOnReady(() -> {
                totalDuration.set(mediaPlayer.getTotalDuration());
            });

            mediaPlayer.setOnEndOfMedia(() -> {
                isPlaying.set(false);
                if (onEndOfMediaAction != null) {
                    onEndOfMediaAction.run();
                }
            });

            mediaPlayer.play();
            isPlaying.set(true);

        } catch (Exception e) {
            logger.log(Level.SEVERE, "No se pudo convertir el archivo", e);
        }
    }

    public void pause() {
        if (mediaPlayer != null) {
            mediaPlayer.pause();
            isPlaying.set(false);
        }
    }

    public void resume() {
        if (mediaPlayer != null) {
            mediaPlayer.play();
            isPlaying.set(true);
        }
    }

    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            isPlaying.set(false);
        }
    }

    public void seekTo(double seconds) {
        if (mediaPlayer != null) {
            if (mediaPlayer.getStatus() == MediaPlayer.Status.READY ||
                    mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING ||
                    mediaPlayer.getStatus() == MediaPlayer.Status.PAUSED) {
                mediaPlayer.seek(Duration.seconds(seconds));
            } else {
                mediaPlayer.setOnReady(() -> {
                    mediaPlayer.seek(Duration.seconds(seconds));
                });
            }
        }
    }

    public void setVolume(double volume) {
        double normalizedVolume = volume / 100.0;
        currentVolume.set(normalizedVolume);
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(normalizedVolume);
        }
    }

    public void loadSongAt(File file, double startSeconds) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        try {
            File fileReproduced = converterService.needsConversion(file) ?
                    converterService.convertToWav(file) : file;

            Media media = new Media(fileReproduced.toURI().toString());
            mediaPlayer = new MediaPlayer(media);

            mediaPlayer.setVolume(currentVolume.get());

            mediaPlayer.currentTimeProperty().addListener((obs, oldVal, newVal) ->
                    currentTime.set(newVal)
            );

            mediaPlayer.setOnReady(() -> {
                totalDuration.set(mediaPlayer.getTotalDuration());

                double safeSeek = Math.min(startSeconds, mediaPlayer.getTotalDuration().toSeconds());
                mediaPlayer.seek(Duration.seconds(safeSeek));

                mediaPlayer.pause();
                isPlaying.set(false);
            });

            mediaPlayer.setOnEndOfMedia(() -> {
                isPlaying.set(false);
                if (onEndOfMediaAction != null) {
                    onEndOfMediaAction.run();
                }
            });
        } catch (Exception e) {
            logger.log(Level.SEVERE, "No se pudo restaurar el archivo", e);
        }
    }

    public ObjectProperty<Duration> currentTimeProperty() { return currentTime; }
    public ObjectProperty<Duration> totalDurationProperty() { return totalDuration; }
    public BooleanProperty isPlayingProperty() { return isPlaying; }
    public void setOnEndOfMedia(Runnable action) {
        this.onEndOfMediaAction = action;
    }

    public void shutdown() {
        if (mediaPlayer != null) {
            mediaPlayer.dispose();
        }
    }
}
