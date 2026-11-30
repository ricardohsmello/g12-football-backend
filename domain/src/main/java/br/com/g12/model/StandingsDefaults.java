package br.com.g12.model;

public final class StandingsDefaults {

    /** Teams predicted on the top side (G6 = first 6 positions). */
    public static final int G_POSITIONS = 6;

    /** Teams predicted on the bottom side (Z4 = last 4 positions). */
    public static final int Z_POSITIONS = 4;

    /** Points awarded for each team guessed in the exact position. */
    public static final int POINTS_PER_POSITION = 5;

    /** Scoreboard round bucket used for the season total. */
    public static final int TOTAL_ROUND = 0;

    private StandingsDefaults() {
    }
}
