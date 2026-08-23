package com.atifstudios.amplifymax.media;

import javafx.util.StringConverter;

public class DurationStringConverter extends StringConverter<Double> {
    @Override
    public String toString(Double aDouble) {
        if (aDouble == null) {
            return "00:00";
        }
        int totalSeconds = aDouble.intValue();
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    public Double fromString(String s) {
        return 0.0;
    }
} // class ends
