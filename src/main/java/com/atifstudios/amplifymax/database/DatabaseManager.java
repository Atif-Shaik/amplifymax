package com.atifstudios.amplifymax.database;

import com.atifstudios.amplifymax.playlist.PlaylistRepository;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static String dbUrl;

    public static void initializeDatabase() {
        String userHome = System.getProperty("user.home");

        File appDataDir = new File(userHome, "AppData/Local/AtifStudios/AmplifyMax");
        if (!appDataDir.exists()) appDataDir.mkdirs();

        File musicDir = new File(userHome, "AppData/Local/AtifStudios/AmplifyMax/Music");
        if (!musicDir.exists()) musicDir.mkdirs();

        File playingDir = new File(userHome, "AppData/Local/AtifStudios/AmplifyMax/Playing");
        if (!playingDir.exists()) {
            playingDir.mkdirs();
        } else {
            try {
                FileUtils.cleanDirectory(playingDir);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } // ends

        File lyricsDir = new File(userHome, "AppData/Local/AtifStudios/AmplifyMax/Lyrics");
        if (!lyricsDir.exists()) lyricsDir.mkdirs();

        File databaseDir = new File(userHome, "AppData/Local/AtifStudios/AmplifyMax/Database");
        if (!databaseDir.exists()) databaseDir.mkdirs();

        File dbFile = new File(databaseDir, "amplify.db");
        boolean isNewDatabase = !dbFile.exists();
        dbUrl = "jdbc:sqlite:" + dbFile.getAbsolutePath();

        if (isNewDatabase) {
            runInitialScript();
        }

    } // method ends

    private static void runInitialScript() {
        try (InputStream is = DatabaseManager.class.getResourceAsStream("/db/migration/V1__initial_tables.sql");
            Connection conn = getConnection()
        ){
            if (is == null) {
                throw new IllegalStateException("Could not find V1__initial_tables.sql inside your resources!");
            }

            // Read raw SQL file text into memory
            String rawSql = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            // Split queries by semicolon so SQLite can execute them one by one cleanly
            String[] queries = rawSql.split(";");

            for (String query: queries) {
                if (!query.trim().isEmpty()) {
                    Statement stmt = conn.createStatement();
                    stmt.execute(query.trim());
                    stmt.close();
                }
            } // end
            PlaylistRepository.addPlaylist("Liked Songs", null);
        } catch (IOException | SQLException e) {
            throw new RuntimeException(e);
        }
    } // method ends

    public static Connection getConnection() throws SQLException {
        if (dbUrl == null) {
            throw new IllegalStateException("DatabaseManager must be initialized before fetching a connection!");
        }
        Connection conn = DriverManager.getConnection(dbUrl);
        try (Statement stmt = conn.createStatement()){
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    } // method ends

} // class ends
