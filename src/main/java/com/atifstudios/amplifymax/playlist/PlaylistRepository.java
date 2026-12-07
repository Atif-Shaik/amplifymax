package com.atifstudios.amplifymax.playlist;

import com.atifstudios.amplifymax.database.DatabaseManager;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import org.controlsfx.control.Notifications;
import org.sqlite.SQLiteErrorCode;
import org.sqlite.SQLiteException;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public interface PlaylistRepository {

    static void addPlaylist(String playlistName, Stage mainStage) {
        String sql = "INSERT INTO playlists (name) VALUES (?)";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setString(1, playlistName);
            int result = pstmt.executeUpdate();

            if (result == 1 && mainStage != null) {
                Notifications.create()
                        .title("Playlist Created")
                        .text("\"" + playlistName + "\" has been added to your library.")
                        .position(Pos.BOTTOM_RIGHT)
                        .owner(mainStage)
                        .showInformation();
            } // ends
        } catch (SQLiteException e) { // This will trigger if the user tries to add the playlist that already exists
            if (e.getResultCode() == SQLiteErrorCode.SQLITE_CONSTRAINT_UNIQUE) {
                if (mainStage != null) {
                    Notifications.create()
                            .title("Duplicate Playlist Name")
                            .text(playlistName + " already exists.")
                            .owner(mainStage)
                            .position(Pos.BOTTOM_RIGHT)
                            .showError();
                } // end
            } // end
        } catch (SQLException e) {
            if (mainStage != null) {
                Notifications.create()
                        .title("Database Error")
                        .text("Something went wrong. Please try again.")
                        .owner(mainStage)
                        .position(Pos.BOTTOM_RIGHT)
                        .showError();
            } // end
        } // try-catch ends

    } // method ends

    static void addSong(String filePath) {
        String sql = "INSERT INTO songs (file_path) VALUES (?)";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setString(1, filePath);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            // This will trigger if the user tries to add the song that already exists
        }
    } // method ends

    static void addLikedSong(int songId) {
        final int LIKED_SONGS_PLAYLIST_ID = 1;
        String sql = "INSERT INTO playlists_songs_junction (playlist_id, song_id) " +
                "VALUES (?, ?)";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setInt(1, LIKED_SONGS_PLAYLIST_ID);
            pstmt.setInt(2, songId);

            pstmt.executeUpdate();
        } catch (SQLException e) {
           // empty
        }
    } // method ends

    static boolean addSongToPlaylist(int playlistId, int songId, Stage stage) {
        String sql = "INSERT INTO playlists_songs_junction (playlist_id, song_id) " +
                "VALUES (?, ?)";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setInt(1, playlistId);
            pstmt.setInt(2, songId);
            pstmt.executeUpdate();

            return true;
        } catch (SQLException e) {
            // SQLite will automatically block it if the duplicate pair already exists
            Notifications.create()
                    .owner(stage)
                    .title("Duplicate song")
                    .text("This song is already in your playlist")
                    .showInformation();
            return false; // this indicates duplicate song
        }
    } // method ends

    static List<Playlist> getAllPlaylists() {
        String sql = "SELECT * FROM playlists ORDER BY id ASC";
        List<Playlist> playlists = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql); ResultSet resultSet = pstmt.executeQuery()){
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                LocalDateTime createdAt = resultSet.getObject("created_at", LocalDateTime.class);

                Playlist playlist = new Playlist(id, name, createdAt);
                playlists.add(playlist);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return playlists;
    } // class ends

    static Song getSong(String songPath) {
        String sql = "SELECT * FROM songs WHERE file_path = ?";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstnt = connection.prepareStatement(sql)){
            pstnt.setString(1, songPath);

            try (ResultSet resultSet = pstnt.executeQuery()) {
                if (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String filePath = resultSet.getString("file_path");
                    String lyricsPath = resultSet.getString("lyrics_path");
                    return new Song(id, filePath, lyricsPath);
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error looking up song by path: " + e.getMessage());
        }
        return null;
    } // method ends

    static List<Song> getSongsFromPlaylist(int playlistId) {
        String sql = "SELECT s.* FROM songs s " +
                "JOIN playlists_songs_junction j ON s.id = j.song_id " +
                "WHERE j.playlist_id = ?";
        List<Song> songs = new ArrayList<>();

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setInt(1, playlistId);
            ResultSet resultSet = pstmt.executeQuery();

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String filePath = resultSet.getString("file_path");
                String lyricsPath = resultSet.getString("lyrics_path");

                Song song = new Song(id, filePath, lyricsPath);
                songs.add(song);
            }
            resultSet.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return songs;
    } // ends

    static void updateLyricsPath(int songId, String lyricsPath) {
        String sql = "UPDATE songs SET lyrics_path = ? WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            if (lyricsPath != null) {
                pstmt.setString(1, lyricsPath);
            } else {
                // Explicitly set SQLite NULL if the string is null
                pstmt.setNull(1, Types.VARCHAR);
            }

            pstmt.setInt(2, songId);

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    static boolean findSongInLikedSongs(int songId) {
        String sql = "SELECT 1 FROM playlists_songs_junction j " +
                "JOIN playlists p ON j.playlist_id = p.id " +
                "WHERE p.name = 'Liked Songs' AND j.song_id = ?";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setInt(1, songId);

            try (ResultSet resultSet = pstmt.executeQuery()){
                return resultSet.next(); // // Returns true if a match exists, false otherwise
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    } // method ends

    static void renamePlaylist(int playlistId, String newName) {
        String sql = "UPDATE playlists SET name = ? WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setString(1, newName);
            pstmt.setInt(2, playlistId);

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    } // methode ends

    static void deletePlaylist(int playlistId) {
        String sql = "DELETE FROM playlists WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setInt(1, playlistId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    static void deleteSongById(int id) {
        String sql = "DELETE FROM songs WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)){
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    } // method ends

    static void removeSongFromPlaylist(int playlistId, int songId) {
        String sql = "DELETE FROM playlists_songs_junction WHERE playlist_id = ? AND " +
                "song_id = ?";

        try (Connection connection = DatabaseManager.getConnection(); PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, playlistId);
            pstmt.setInt(2, songId);

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    } // method ends

} // interface ends
