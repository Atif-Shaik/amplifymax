module com.atifstudios.amplifymax {
    requires javafx.fxml;
    requires javafx.media;

    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.javafx;

    // Add the specific icon packs you want to use in your UI:
    requires org.kordamp.ikonli.fontawesome5;
    requires org.kordamp.ikonli.bootstrapicons;
    requires org.kordamp.ikonli.feather;
    requires org.kordamp.ikonli.materialdesign;
    requires org.kordamp.ikonli.coreui;
    requires org.kordamp.ikonli.carbonicons;

    requires com.jfoenix;
    requires jaudiotagger;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires org.controlsfx.controls;
    requires MaterialFX;
    requires org.apache.commons.io;

    opens com.atifstudios.amplifymax to javafx.fxml, com.jfoenix;
    opens com.atifstudios.amplifymax.titlebar to javafx.fxml;
    opens com.atifstudios.amplifymax.media to javafx.fxml;
    opens com.atifstudios.amplifymax.banner to javafx.fxml;
    opens com.atifstudios.amplifymax.playlist to javafx.fxml;
    opens com.atifstudios.amplifymax.playlist.manage to javafx.fxml;
    opens com.atifstudios.amplifymax.playlist.select to javafx.fxml;
    opens com.atifstudios.amplifymax.playlist.create to javafx.fxml;
    opens com.atifstudios.amplifymax.playlist.edit to javafx.fxml;
    opens com.atifstudios.amplifymax.playlist.remove to javafx.fxml;
    opens com.atifstudios.amplifymax.playlist.delete to javafx.fxml;
    opens com.atifstudios.amplifymax.banner.lyrics to javafx.fxml;
    opens com.atifstudios.amplifymax.media.timer to javafx.fxml;
    opens com.atifstudios.amplifymax.playlist.help to javafx.fxml;

    exports com.atifstudios.amplifymax;
    exports com.atifstudios.amplifymax.titlebar;
    exports com.atifstudios.amplifymax.media;
    exports com.atifstudios.amplifymax.banner;
    exports com.atifstudios.amplifymax.playlist;
    exports com.atifstudios.amplifymax.playlist.manage;
    exports com.atifstudios.amplifymax.playlist.select;
    exports com.atifstudios.amplifymax.playlist.create;
    exports com.atifstudios.amplifymax.playlist.edit;
    exports com.atifstudios.amplifymax.playlist.remove;
    exports com.atifstudios.amplifymax.playlist.delete;
    exports com.atifstudios.amplifymax.banner.lyrics;
    exports com.atifstudios.amplifymax.media.timer;
    exports com.atifstudios.amplifymax.playlist.help;
}