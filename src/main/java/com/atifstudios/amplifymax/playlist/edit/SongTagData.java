package com.atifstudios.amplifymax.playlist.edit;

import javafx.scene.image.Image;

import java.io.File;

public record SongTagData(Image albumArt, String title, String artist, String album, String songPath, File imageFile) {
}
