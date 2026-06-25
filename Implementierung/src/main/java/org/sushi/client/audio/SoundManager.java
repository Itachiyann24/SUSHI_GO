package org.sushi.client.audio;

import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * SoundManager - Verwaltet alle Soundeffekte im Spiel.
 * 
 * Diese Klasse ist ein Singleton und kümmert sich um:
 * - Vorladen aller Soundeffekte
 * - Abspielen von Soundeffekten
 * - Lautstärkeregelung
 * - Stummschaltung
 * 
 * @author SEP Gruppe 06
 * @version 1.0
 */
public class SoundManager {

    /** Singleton-Instanz */
    private static SoundManager instance;
    
    /** Lautstärke (0.0 - 1.0) */
    private double volume = 0.7;
    
    /** Ist der Ton stummgeschaltet? */
    private boolean isMuted = false;
    
    /** Cache für vorgeladene Soundeffekte */
    private final Map<String, AudioClip> soundClips = new HashMap<>();

    /**
     * Enum für die verschiedenen Soundeffekte im Spiel.
     */
    public enum SoundType {
        CARD_SELECT("sounds/card_select.wav", "Kartenauswahl"),
        CARD_REVEAL("sounds/card_reveal.wav", "Kartenaufdeckung"),
        CARD_PASS("sounds/card_pass.wav", "Kartenweitergabe"),
        GAME_END("sounds/game_end.wav", "Spielende"),
        BUTTON_CLICK("sounds/button_click.wav", "Button-Klick"),
        ERROR("sounds/error.wav", "Fehler"),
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

    /**
     * Privater Konstruktor (Singleton-Pattern).
     * Lädt alle Soundeffekte vor.
     */
    private SoundManager() {
        for (SoundType type : SoundType.values()) {
            if (type != SoundType.NONE) {
                preloadSound(type);
            }
        }
        System.out.println("SoundManager initialisiert");
    }

    /**
     * Gibt die Singleton-Instanz zurück.
     * 
     * @return Die SoundManager-Instanz
     */
    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /**
     * Lädt einen Soundeffekt vor.
     * 
     * @param type Der Typ des Sounds
     */
    private void preloadSound(SoundType type) {
        try {
            String path = type.getPath();
            if (path == null) {
                return;
            }
            
            URL resource = getClass().getClassLoader().getResource(path);
            if (resource != null) {
                AudioClip clip = new AudioClip(resource.toString());
                clip.setVolume(volume);
                soundClips.put(type.name(), clip);
                System.out.println("Sound vorgeladen: " + type.getDescription());
            } else {
                System.out.println("WARNUNG: Sound nicht gefunden: " + path);
            }
        } catch (Exception e) {
            System.out.println("FEHLER beim Vorladen von " + type.getDescription() + ": " + e.getMessage());
        }
    }

    /**
     * Spielt einen Soundeffekt ab.
     * 
     * @param type Der Typ des Sounds
     */
    public void play(SoundType type) {
        if (type == SoundType.NONE || isMuted) {
            return;
        }

        AudioClip clip = soundClips.get(type.name());
        if (clip != null) {
            clip.setVolume(volume);
            clip.play();
            System.out.println("Sound abgespielt: " + type.getDescription());
        }
    }

    /**
     * Setzt die Lautstärke.
     * 
     * @param volume Lautstärke zwischen 0.0 und 1.0
     */
    public void setVolume(double volume) {
        this.volume = Math.max(0, Math.min(1, volume));
        for (AudioClip clip : soundClips.values()) {
            if (clip != null) {
                clip.setVolume(isMuted ? 0 : this.volume);
            }
        }
    }

    /**
     * Schaltet den Ton stumm / wieder an.
     */
    public void toggleMute() {
        isMuted = !isMuted;
        setVolume(volume);
        System.out.println("Sound " + (isMuted ? "aus" : "an"));
    }

    /**
     * Prüft ob der Ton stummgeschaltet ist.
     * 
     * @return true wenn stumm
     */
    public boolean isMuted() {
        return isMuted;
    }

    /**
     * Gibt die aktuelle Lautstärke zurück.
     * 
     * @return Lautstärke (0.0 - 1.0)
     */
    public double getVolume() {
        return volume;
    }
}
