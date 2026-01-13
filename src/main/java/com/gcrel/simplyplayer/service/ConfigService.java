package com.gcrel.simplyplayer.service;

import com.gcrel.simplyplayer.models.Song;
import javafx.util.Duration;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConfigService {
    private static final Logger logger = Logger.getLogger(ConfigService.class.getName());

    private static final String CONFIG_FILE = "config.properties";
    private static final String DEFAULT_IMAGE = "/com/gcrel/simplyplayer/icons/default_album.png";

    private String musicPath;
    private Song lastSong;
    private Double lastVolume;
    private Duration lastTime;
    private String imagePath;

    private Properties properties;

    public ConfigService() {
        this.properties = new Properties();
    }

    public void loadConfig() {
        File configFile = new File(CONFIG_FILE);

        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                properties.load(fis);

                musicPath = properties.getProperty("musicPath", "");
                imagePath = properties.getProperty("imagePath", DEFAULT_IMAGE);

                String lastSongPath = properties.getProperty("lastSongPath");
                if (lastSongPath != null && !lastSongPath.isEmpty()) {
                    File songFile = new File(lastSongPath);
                    if (songFile.exists()) {
                        lastSong = new Song(songFile);
                    }
                }

                String volumeStr = properties.getProperty("lastVolume");
                if (volumeStr != null && !volumeStr.isEmpty()) {
                    lastVolume = Double.parseDouble(volumeStr);
                }

                String timeStr = properties.getProperty("lastTime");
                if (timeStr != null && !timeStr.isEmpty()) {
                    lastTime = Duration.millis(Double.parseDouble(timeStr));
                }

            } catch (IOException | NumberFormatException e) {
                logger.log(Level.SEVERE, "Error al cargar configuración: " + e);
                setDefaultValues();
            }
        } else {
            setDefaultValues();
            saveConfig();
        }
    }

    public void saveConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            if (musicPath != null) {
                properties.setProperty("musicPath", musicPath);
            }

            if (imagePath != null) {
                properties.setProperty("imagePath", imagePath);
            }

            if (lastSong != null) {
                properties.setProperty("lastSongPath", lastSong.getFile().getAbsolutePath());
            }

            if (lastVolume != null) {
                properties.setProperty("lastVolume", String.valueOf(lastVolume));
            }

            if (lastTime != null) {
                properties.setProperty("lastTime", String.valueOf(lastTime.toMillis()));
            }

            properties.store(fos, "Simply Player Configuration");

        } catch (IOException e) {
            logger.warning("Error al guardar configuración: " + e.getMessage());
        }
    }

    private void setDefaultValues() {
        musicPath = "";
        imagePath = DEFAULT_IMAGE;
        lastSong = null;
        lastVolume = 0.5;
        lastTime = Duration.ZERO;
    }

    public String getMusicPath() {
        return musicPath;
    }

    public void setMusicPath(String musicPath) {
        this.musicPath = musicPath;
        saveConfig();
    }

    public Song getLastSong() {
        return lastSong;
    }

    public void setLastSong(Song lastSong) {
        this.lastSong = lastSong;
        saveConfig();
    }

    public Double getLastVolume() {
        return lastVolume;
    }

    public void setLastVolume(Double lastVolume) {
        this.lastVolume = lastVolume;
        saveConfig();
    }

    public Duration getLastTime() {
        return lastTime;
    }

    public void setLastTime(Duration lastTime) {
        this.lastTime = lastTime;
        saveConfig();
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
        saveConfig();
    }

    public void resetConfig() {
        setDefaultValues();
        saveConfig();
    }
}
