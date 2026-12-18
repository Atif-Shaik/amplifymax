package com.atifstudios.amplifymax.media;

import javafx.scene.image.Image;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.exceptions.CannotReadException;
import org.jaudiotagger.audio.exceptions.CannotWriteException;
import org.jaudiotagger.audio.exceptions.InvalidAudioFrameException;
import org.jaudiotagger.audio.exceptions.ReadOnlyFileException;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.TagException;
import org.jaudiotagger.tag.images.Artwork;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

public class MediaLoader {
    public MediaPlayer mediaPlayer;
    protected Media media;
    private String title, artist, album;
    private Image albumArt;
    private double duration;
    private String songPath;

    public String getTitle() {
        return title;
    }
    public String getArtist() {
        return artist;
    }
    public String getAlbum() {
        return album;
    }
    public Image getAlbumArt() {
        return albumArt;
    }
    public double getDuration() {
        return duration;
    }

    public void setTitle(String title) {
        this.title = title;
    } // end

    public void setArtist(String artist) {
        this.artist = artist;
    } // end

    public void setAlbum(String album) {
        this.album = album;
    } // end

    public void setAlbumArt(Image albumArt) {
        this.albumArt = albumArt;
    } // end

    public void loadMusic(String songPath) {
        this.songPath = songPath;
        File originalFile = new File(songPath);
        String userHome = System.getProperty("user.home");
        File tempDir = new File(userHome, "AppData/Local/AtifStudios/AmplifyMax/Playing");
        File tempFile = new File(tempDir, originalFile.getName());

        if (!tempFile.exists()) {
            Path sourcePath = originalFile.toPath();
            Path targetPath = tempFile.toPath();

            try {
                Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } // end
        String uriSongPath = tempFile.toURI().toString(); // its important
        media = new Media(uriSongPath);
        mediaPlayer = new MediaPlayer(media);
        loadMusicMetadata();
    } // method ends

    private void loadMusicMetadata() {
        File file = new File(songPath);
        try {
            AudioFile audioFile = AudioFileIO.read(file);
            duration = audioFile.getAudioHeader().getPreciseTrackLength();
            Tag tag = audioFile.getTag();

            if (tag == null) {
                tag = audioFile.createDefaultTag();
                audioFile.setTag(tag);
            } // ends

            if (tag.isEmpty()) {
                tag.setField(FieldKey.TITLE, "Untitled");
                tag.setField(FieldKey.ARTIST, "Unknown Artist");
                tag.setField(FieldKey.ALBUM, "Unknown Album");

                title = "Untitled";
                artist = "Unknown Artist";
                album = "Unknown Album";
                albumArt = new Image(Objects.requireNonNull(MediaLoader.class.getResourceAsStream("/assets/logo.png")));
                try {
                    audioFile.commit();
                } catch (CannotWriteException e) {
                    throw new RuntimeException(e);
                }
                return;
            } // end

            Artwork artwork = tag.getFirstArtwork();
            if (artwork != null) {
                ByteArrayInputStream inputStream = new ByteArrayInputStream(artwork.getBinaryData());
                albumArt = new Image(inputStream);
            } else {
                albumArt = new Image(Objects.requireNonNull(MediaLoader.class.getResourceAsStream("/assets/logo.png")));
            }

            title = tag.getFirst(FieldKey.TITLE);
            if (title.isEmpty()) { // this will use file name as song title
                title = file.getName().substring(0, file.getName().lastIndexOf('.'));
            } // if ends

            artist = tag.getFirst(FieldKey.ARTIST);
            if (artist.isEmpty()) artist = "Unknown Artist";

            album = tag.getFirst(FieldKey.ALBUM);
            if (album.isEmpty()) album = "Unknown Album";

        } catch (CannotReadException | IOException | TagException | ReadOnlyFileException | InvalidAudioFrameException e) {
            System.err.println("Error reading audio file's metadata");
        }
    } // method ends

} // class ends
