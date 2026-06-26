package org.sushi.client.audio;

import javafx.scene.media.AudioClip;

import java.util.HashMap;
import java.util.Map;

/**
 * SoundManager - Verwaltet alle Soundeffekte im Spiel.
 *
 * @author SEP Gruppe 06
 * @version 2.0
 */
public class SoundManager {

    private static SoundManager instance;
    private double volume = 0.7;
    private boolean isMuted = true; // Désactivé par défaut
    private final Map<String, AudioClip> soundClips = new HashMap<>();

    public enum SoundType {
        CARD_SELECT("sounds/card_select.wav", "Kartenauswahl"),
        CARD_REVEAL("sounds/card_reveal.wav", "Kartenaufdeckung"),
        CARD_PASS("sounds/card_pass.wav", "Kartenweitergabe"),
        GAME_END("sounds/game_end.wav", "Spielende"),
        BUTTON_CLICK("sounds/button_click.wav", "Button-Klick"),
        ERROR("sounds/error.wav", "Fehler"),
        WIN("sounds/win_fanfare.wav", "Sieg"),
        NONE(null, "Kein Sound");

        private final String path;
        private final String description;

        SoundType(String path, String description) {
            this.path = path;
            this.description = description;
        }

        public String getPath() {
            return path;
        }

        public String getDescription() {
            return description;
        }
    }

    private SoundManager() {
        System.out.println("SoundManager initialisiert (Sounds deaktiviert)");
    }

    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    public void play(SoundType type) {
        // Sounds désactivés
    }

    public void setVolume(double volume) {
        this.volume = Math.max(0, Math.min(1, volume));
    }

    public void toggleMute() {
        isMuted = !isMuted;
        System.out.println("Sound " + (isMuted ? "aus" : "an"));
    }

    public boolean isMuted() {
        return isMuted;
    }

    public double getVolume() {
        return volume;
    }
}