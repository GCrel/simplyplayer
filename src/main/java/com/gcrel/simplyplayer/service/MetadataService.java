package com.gcrel.simplyplayer.service;

import com.gcrel.simplyplayer.models.SongMetadata;
import com.gcrel.simplyplayer.utils.TimeFormatter;
import javafx.scene.image.Image;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.AudioHeader;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.images.Artwork;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MetadataService {

    private static final Logger logger = Logger.getLogger(MetadataService.class.getName());

    public Optional<SongMetadata> extractMetadata(File file) {
        try {
            AudioFile audioFile = AudioFileIO.read(file);
            Tag tag = audioFile.getTag();

            if (tag == null) {
                logger.log(Level.FINE, "No se encontraron metadatos para: {0}", file.getName());
                return Optional.empty();
            }

            String artist = tag.getFirst(FieldKey.ARTIST);
            Artwork artwork = tag.getFirstArtwork();
            Image albumArt = extractAlbumArt(artwork);

            AudioHeader audioHeader = audioFile.getAudioHeader();
            String duration = TimeFormatter.formatDuration(audioHeader.getTrackLength());


            return Optional.of(new SongMetadata(artist, albumArt, duration));

        } catch (Exception e) {
            logger.log(Level.WARNING, "Error leyendo metadatos de: {0}", file.getName());
            return Optional.empty();
        }
    }

    private Image extractAlbumArt(Artwork artwork) {
        if (artwork == null) {
            return null;
        }

        try {
            byte[] imageData = artwork.getBinaryData();
            return new Image(new ByteArrayInputStream(imageData));
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error extrayendo arte del álbum");
            return null;
        }
    }
}
