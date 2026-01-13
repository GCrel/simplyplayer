package com.gcrel.simplyplayer.service;

import ws.schild.jave.Encoder;
import ws.schild.jave.EncoderException;
import ws.schild.jave.MultimediaObject;
import ws.schild.jave.encode.AudioAttributes;
import ws.schild.jave.encode.EncodingAttributes;
import ws.schild.jave.info.MultimediaInfo;

import java.io.File;
import java.util.Arrays;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConverterService {
    private static final Logger logger = Logger.getLogger(ConverterService.class.getName());

    public static final String[] SUPPORTED_FORMATS = {"mp3", "wav", "aac", "m4a"};
    public static final String[] FORMATS_CONVERSION = {"flac", "ogg", "ape", "wma"};

    public boolean needsConversion(File file) {
        try {
            MultimediaObject multimediaObject = new MultimediaObject(file);
            MultimediaInfo info = multimediaObject.getInfo();

            String realFormat = info.getFormat().split(",")[0].trim();

            if (Arrays.asList(FORMATS_CONVERSION).contains(realFormat)) {
                return true;
            }

            boolean isSupported = Arrays.asList(SUPPORTED_FORMATS).contains(realFormat);
            return !isSupported;

        } catch (Exception e) {
            logger.log(Level.WARNING, "No se pudo detectar el formato del archivo: {0}. Se omitirá.", file.getName());
            return false;
        }
    }

    public File convertToWav(File sourceFile) throws Exception {
        File targetFile = File.createTempFile("converted_" + UUID.randomUUID(), ".wav");
        targetFile.deleteOnExit();

        AudioAttributes audio = new AudioAttributes();
        audio.setCodec("pcm_s16le");

        EncodingAttributes attrs = new EncodingAttributes();
        attrs.setOutputFormat("wav");
        attrs.setAudioAttributes(audio);

        try {
            Encoder encoder = new Encoder();
            MultimediaObject multimediaObject = new MultimediaObject(sourceFile);
            encoder.encode(multimediaObject, targetFile, attrs);

            logger.info("Conversión exitosa: " + targetFile.getAbsolutePath());
            return targetFile;
        } catch (EncoderException e) {
            throw new Exception("Error al convertir el archivo: " + e.getMessage());
        }
    }
}
