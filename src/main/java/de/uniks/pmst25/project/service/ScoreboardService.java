package de.uniks.pmst25.project.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import de.uniks.pmst25.project.model.Scoreboard;
import de.uniks.pmst25.project.model.ScoreboardPlayer;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

import static de.uniks.pmst25.project.Constants.SCOREBOARD_FILE;

public class ScoreboardService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String dataFolderName = "data";
    private final Path dataFolder = Paths.get(dataFolderName);

    public ScoreboardService() {
        try {
            Files.createDirectories(dataFolder);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public void recordResult(String playerName, boolean won) {
        if (playerName == null
                || playerName.isBlank()
                || isBotName(playerName)) {
            return;
        }

        String cleanName = playerName.trim();
        String safeFileName = cleanName.replaceAll(
                "[\\\\/:*?\"<>|]",
                "_"
        );

        Path file = dataFolder.resolve(
                safeFileName + ".json"
        );

        try {
            ScoreboardPlayer player;

            if (Files.exists(file)) {
                player = objectMapper.readValue(
                        file.toFile(),
                        ScoreboardPlayer.class
                );
            } else {
                player = new ScoreboardPlayer()
                        .setName(cleanName)
                        .setWins(0)
                        .setLosses(0);
            }

            player.setName(cleanName);

            if (won) {
                player.setWins(
                        player.getWins() + 1
                );
            } else {
                player.setLosses(
                        player.getLosses() + 1
                );
            }

            objectMapper.writeValue(
                    file.toFile(),
                    player
            );
        } catch (IOException e) {
            throw new RuntimeException(
                    "Leaderboard konnte nicht gespeichert werden",
                    e
            );
        }
    }

    public ArrayList<ScoreboardPlayer> loadPlayers() {
        ArrayList<ScoreboardPlayer> players =
                new ArrayList<>();

        try (var paths = Files.list(dataFolder)) {
            for (Path path : paths
                    .filter(Files::isRegularFile)
                    .filter(file ->
                            file.toString().endsWith(".json")
                    )
                    .toList()) {

                try {
                    ScoreboardPlayer player =
                            objectMapper.readValue(
                                    path.toFile(),
                                    ScoreboardPlayer.class
                            );

                    if (player.getName() == null
                            || player.getName().isBlank()
                            || isBotName(player.getName())) {
                        continue;
                    }

                    players.add(player);
                } catch (IOException exception) {
                    System.err.println(
                            "Ungültige Scoreboard-Datei: "
                                    + path
                    );
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(
                    "Leaderboard konnte nicht geladen werden",
                    e
            );
        }

        return players;
    }

    public void deleteBotFiles() {
        try (var paths = Files.list(dataFolder)) {
            for (Path path : paths
                    .filter(Files::isRegularFile)
                    .filter(file ->
                            file.toString().endsWith(".json")
                    )
                    .toList()) {

                try {
                    ScoreboardPlayer player =
                            objectMapper.readValue(
                                    path.toFile(),
                                    ScoreboardPlayer.class
                            );

                    if (player.getName() != null
                            && isBotName(player.getName())) {
                        Files.deleteIfExists(path);
                    }
                } catch (IOException exception) {
                    System.err.println(
                            "Datei konnte nicht geprüft werden: "
                                    + path
                    );
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(
                    "Bot-Dateien konnten nicht gelöscht werden",
                    e
            );
        }
    }

    public Scoreboard loadScoreboard() {
        File file = new File(SCOREBOARD_FILE);

        if (!file.exists()) {
            return new Scoreboard();
        }

        try {
            return objectMapper.readValue(
                    file,
                    Scoreboard.class
            );
        } catch (IOException e) {
            return new Scoreboard();
        }
    }

    private boolean isBotName(String playerName) {
        return playerName
                .trim()
                .matches("(?i)Bot\\s*\\d*");
    }
}