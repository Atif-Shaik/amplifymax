package com.atifstudios.amplifymax.playlist;

import com.atifstudios.amplifymax.playlist.edit.SongTagData;
import javafx.scene.image.Image;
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
import org.jaudiotagger.tag.images.ArtworkFactory;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Objects;

public class MetaDataManager {
    private String title, artist, album;
    private Image albumArt;
    private Tag tag;
    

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

    public void loadMetaData(String songPath) {
        File songFile = new File(songPath);
        try {
            AudioFile audioFile = AudioFileIO.read(songFile);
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
                albumArt = new Image(Objects.requireNonNull(MetaDataManager.class.getResourceAsStream("/assets/logo.png")));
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
                albumArt = new Image(Objects.requireNonNull(MetaDataManager.class.getResourceAsStream("/assets/logo.png")));
            }

            title = tag.getFirst(FieldKey.TITLE);
            if (title.isEmpty()) { // this will use file name as song title
                title = songFile.getName().substring(0, songFile.getName().lastIndexOf('.'));
            } // if ends

            artist = tag.getFirst(FieldKey.ARTIST);
            if (artist.isEmpty()) artist = "Unknown Artist";

            album = tag.getFirst(FieldKey.ALBUM);
            if (album.isEmpty()) album = "Unknown Album";

        } catch (CannotReadException | IOException | TagException | ReadOnlyFileException | InvalidAudioFrameException e) {
            System.err.println("Error reading audio file's metadata");
        }
    } // method ends

    public boolean editAudioTags(SongTagData songTagData) {
        try {
            AudioFile audioFile = AudioFileIO.read(new File(songTagData.songPath()));

            tag = audioFile.getTag();

            if (tag == null) {
                return false;
            }

            if (songTagData.imageFile() != null && songTagData.imageFile().exists()) {
                tag.deleteArtworkField(); // Clear old artwork first to prevent chunk corruption
                Artwork artwork = ArtworkFactory.createArtworkFromFile(songTagData.imageFile());
                tag.setField(artwork);
            } // end

            if (!songTagData.title().isBlank()) {
                tag.setField(FieldKey.TITLE, songTagData.title());
            } // end

            if (!songTagData.artist().isBlank()) {
                tag.setField(FieldKey.ARTIST, songTagData.artist());
            } // end

            if (!songTagData.album().isBlank()) {
                tag.setField(FieldKey.ALBUM, songTagData.album());
            } // end

            audioFile.commit();
            return true;
        } catch (CannotReadException | IOException | TagException | ReadOnlyFileException | InvalidAudioFrameException |
                 CannotWriteException e) {
            return false;
        }
    } // method ends

} // class ends
