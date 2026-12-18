package com.atifstudios.amplifymax.playlist;

public record Song(int id, String filePath, String lyricsPath) {

    public boolean hasLyrics() {
        return lyricsPath != null && !lyricsPath.isBlank();
    } // end

    public boolean isFilePathNull() {
        return filePath == null || filePath.isBlank();
    } // end

} // record ends
