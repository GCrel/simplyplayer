package com.gcrel.simplyplayer.controller;

import com.gcrel.simplyplayer.models.Song;
import com.gcrel.simplyplayer.models.SongMetadata;
import com.gcrel.simplyplayer.service.*;
import com.gcrel.simplyplayer.utils.TimeFormatter;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MainController {

    private static final Logger logger = Logger.getLogger(MainController.class.getName());

    // FXML Components
    @FXML private ListView<Song> playlistView;
    @FXML private ImageView albumArtImageView;
    @FXML private Label currentSongLabel;
    @FXML private Label currentArtistLabel;
    @FXML private Slider progressSlider;
    @FXML private Slider volumeSlider;
    @FXML private Label currentTimeLabel;
    @FXML private Label totalTimeLabel;
    @FXML private Button playPauseButton;
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private Button addFolder;

    // Services
    private final MusicLibraryService musicService;
    private final MetadataService metadataService;
    private final AudioPlayerService audioService;
    private final ConfigService configService;

    // Data
    private ObservableList<Song> songsList;
    private Image defaultImage;
    private boolean isUserDraggingSlider = false;
    private String imagePath;
    private String musicPath;



    public MainController() {
        this.configService = new ConfigService();
        this.musicService = new MusicLibraryService();
        this.metadataService = new MetadataService();
        this.audioService = new AudioPlayerService(new ConverterService());
    }

    @FXML
    private void initialize() {
        logger.info("Inicializando MainController");

        loadConfiguration();
        loadDefaultAlbumArt();
        setupPlaylist();
        setupControlBindings();
        setupEventHandlers();
        loadMusicLibrary();
        restorePreviousState();
    }

    private void loadConfiguration() {
        logger.fine("Cargando configuración...");
        configService.loadConfig();

        this.imagePath = configService.getImagePath();
        this.musicPath = configService.getMusicPath();
    }

    private void loadDefaultAlbumArt() {
        try {
            defaultImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream(imagePath)));
            logger.fine("Imagen por defecto cargada correctamente");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error cargando imagen por defecto", e);
        }
    }

    private void setupPlaylist() {
        songsList = musicService.createObservableList();
        playlistView.setItems(songsList);
        logger.fine("Playlist configurada");
    }

    private void loadMusicLibrary() {
        songsList.setAll(musicService.loadSongsFromFolder(musicPath));

        if (songsList.isEmpty()) {
            logger.log(Level.WARNING, "No se encontraron canciones en: {0}", musicPath);
        }
    }

    private void setupControlBindings() {
        volumeSlider.setValue(50);
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            audioService.setVolume(newVal.doubleValue());
        });

        audioService.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
            if (!isUserDraggingSlider) {
                progressSlider.setValue(newTime.toSeconds());
            }
            currentTimeLabel.setText(TimeFormatter.formatDuration(newTime));
        });

        audioService.totalDurationProperty().addListener((obs, oldDuration, newDuration) -> {
            progressSlider.setMax(newDuration.toSeconds());
            totalTimeLabel.setText(TimeFormatter.formatDuration(newDuration));
        });

        progressSlider.setOnMousePressed(e -> isUserDraggingSlider = true);
        progressSlider.setOnMouseReleased(e -> {
            isUserDraggingSlider = false;
            audioService.seekTo(progressSlider.getValue());
        });

        audioService.setOnEndOfMedia(this::playNextSong);

        audioService.isPlayingProperty().addListener((obs, wasPlaying, isNowPlaying) -> {
            if (isNowPlaying) {
                playPauseButton.setText("⏸");
            } else {
                playPauseButton.setText("▶");
            }
        });
    }

    private void setupEventHandlers() {
        playlistView.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        handleSongSelection(newSelection);
                    }
                });
        playPauseButton.setOnAction(e -> togglePlayPause());
        nextButton.setOnAction(e -> playNextSong());
        previousButton.setOnAction(e -> playPreviousSong());

        addFolder.setOnAction(
                e -> {
                    DirectoryChooser directoryChooser = new DirectoryChooser();
                    directoryChooser.setTitle("Seleccionar carpeta de música");

                    File homeFolder = new File(System.getProperty("user.home"));
                    if (homeFolder.exists()) {
                        directoryChooser.setInitialDirectory(homeFolder);
                    }

                    Stage stage = (Stage) addFolder.getScene().getWindow();
                    File selectedFolder = directoryChooser.showDialog(stage);

                    if (selectedFolder != null) {
                        String path = selectedFolder.getAbsolutePath();
                        System.out.println("Carpeta seleccionada: " + path);

                        this.musicPath = path;
                        loadMusicLibrary();
                    } else {
                        logger.info("No se seleccionó ninguna carpeta");
                    }

                }
        );

    }

    private void restorePreviousState() {
        logger.fine("Restaurando estado previo...");
        restoreVolume();
        restoreSong();
    }

    private void restoreVolume() {
        Double lastVolume = configService.getLastVolume();
        if (lastVolume != null) {
            volumeSlider.setValue(lastVolume * 100);
            audioService.setVolume(lastVolume * 100);
            logger.log(Level.FINE, "Volumen restaurado: {0}", lastVolume);
        }
    }

    private void restoreSong() {
        Song lastSong = configService.getLastSong();

        if (lastSong != null) {
            Song matchingSong = songsList.stream()
                    .filter(song -> song.getFile().getAbsolutePath()
                            .equals(lastSong.getFile().getAbsolutePath()))
                    .findFirst()
                    .orElse(null);

            if (matchingSong != null) {
                playlistView.getSelectionModel().select(matchingSong);

                Duration lastTime = configService.getLastTime();
                double seconds = (lastTime != null) ? lastTime.toSeconds() : 0;

                audioService.loadSongAt(matchingSong.getFile(), seconds);

                if (seconds > 0) {
                    progressSlider.setValue(seconds);
                    currentTimeLabel.setText(TimeFormatter.formatDuration(lastTime));
                }

                updateSongDetails(matchingSong);

                logger.log(Level.FINE, "Canción restaurada: {0} en el segundo {1}",
                        new Object[]{matchingSong.getTitle(), seconds});
            } else {
                logger.warning("La última canción guardada ya no existe en la biblioteca.");
            }
        }
    }

    public void shutdown() {
        logger.info("Guardando estado antes de cerrar...");
        configService.setMusicPath(musicPath);

        Song currentSong = playlistView.getSelectionModel().getSelectedItem();
        if (currentSong != null) {
            configService.setLastSong(currentSong);
        }

        configService.setLastVolume(volumeSlider.getValue() / 100);

        configService.setLastTime(audioService.currentTimeProperty().get());

        audioService.shutdown();
        logger.info("Estado guardado correctamente");
    }

    private void handleSongSelection(Song song) {
        logger.log(Level.FINE, "Canción seleccionada: {0}", song.getTitle());
        updateSongDetails(song);
        audioService.playSong(song.getFile());
    }

    private void updateSongDetails(Song song) {
        currentSongLabel.setText(song.getTitle());

        SongMetadata metadata = metadataService.extractMetadata(song.getFile())
                .orElse(SongMetadata.empty());

        applyMetadata(metadata);
    }

    private void applyMetadata(SongMetadata metadata) {
        currentArtistLabel.setText(metadata.artist());

        Image artwork = metadata.albumArt() != null
                ? metadata.albumArt()
                : defaultImage;

        albumArtImageView.setImage(artwork);

        totalTimeLabel.setText(metadata.duration());
    }

    private void playNextSong() {
        int index = playlistView.getSelectionModel().getSelectedIndex();
        if (index < songsList.size() - 1) {
            playlistView.getSelectionModel().select(index + 1);
        }
    }

    private void togglePlayPause() {
        if (audioService.isPlayingProperty().get()) {
            audioService.pause();
        } else {
            if (playlistView.getSelectionModel().getSelectedItem() == null && !songsList.isEmpty()) {
                playlistView.getSelectionModel().select(0);
            } else {
                audioService.resume();
            }
        }
    }

    private void playPreviousSong() {
        int index = playlistView.getSelectionModel().getSelectedIndex();
        if (index > 0) {
            playlistView.getSelectionModel().select(index - 1);
        }
    }
}