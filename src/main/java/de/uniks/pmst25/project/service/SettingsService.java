package de.uniks.pmst25.project.service;

public final class SettingsService {

    private static boolean multiplayer;

    private SettingsService() {
    }

    public static boolean isMultiplayer() {
        return multiplayer;
    }

    public static void setMultiplayer(boolean value) {
        multiplayer = value;
    }
}