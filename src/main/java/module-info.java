module com.gcrel.simplyplayer {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires jaudiotagger;
    requires java.logging;
    requires jave.core;
    requires java.desktop;

    exports com.gcrel.simplyplayer;
    exports com.gcrel.simplyplayer.controller;
    exports com.gcrel.simplyplayer.models;

    opens com.gcrel.simplyplayer.controller to javafx.fxml;
    opens com.gcrel.simplyplayer to javafx.fxml;
}