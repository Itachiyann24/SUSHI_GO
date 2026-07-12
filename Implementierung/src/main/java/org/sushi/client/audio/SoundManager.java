package org.sushi.client.audio;

import javafx.scene.media.AudioClip;

import java.util.HashMap;
import java.util.Map;

/**
 * SoundManager - Verwaltet alle Soundeffekte im Spiel.
 * <p>
 * Diese Klasse ist als Singleton implementiert und zentralisiert die Verwaltung
 * aller Soundeffekte in der Anwendung. Sie bietet Methoden zum Abspielen,
 * Stummschalten und Anpassen der Lautstärke verschiedener Soundeffekte.
 * Die Sounds sind standardmäßig deaktiviert (stummgeschaltet).
 * </p>
 *
 * @author SEP Gruppe 06
 * @version 2.0
 * @see AudioClip
 */
public class SoundManager {

    private static SoundManager instance;
    private double volume = 0.7;
    private boolean isMuted = true; // Désactivé par défaut
    private final Map<String, AudioClip> soundClips = new HashMap<>();

    /**
     * Die {@code SoundType}-Enumeration definiert alle verfügbaren Soundeffekte
     * der Anwendung.
     * <p>
     * Jeder Enum-Wert ist mit einem Dateipfad und einer beschreibenden
     * Textbezeichnung verknüpft.
     * </p>
     */
    public enum SoundType {
        /** Sound für die Auswahl einer Karte */
        CARD_SELECT("sounds/card_select.wav", "Kartenauswahl"),
        /** Sound für das Aufdecken einer Karte */
        CARD_REVEAL("sounds/card_reveal.wav", "Kartenaufdeckung"),
        /** Sound für das Weitergeben einer Karte */
        CARD_PASS("sounds/card_pass.wav", "Kartenweitergabe"),
        /** Sound, der am Ende eines Spiels abgespielt wird */
        GAME_END("sounds/game_end.wav", "Spielende"),
        /** Sound für einen Klick auf einen Button */
        BUTTON_CLICK("sounds/button_click.wav", "Button-Klick"),
        /** Sound für einen Fehlerfall */
        ERROR("sounds/error.wav", "Fehler"),
        /** Sound für einen Sieg (Fanfare) */
        WIN("sounds/win_fanfare.wav", "Sieg"),
        /** Platzhalter für keinen Sound */
        NONE(null, "Kein Sound");

        private final String path;
        private final String description;

        /**
         * Konstruktor für den Enum-Wert.
         *
         * @param path        Der Dateipfad zur Sounddatei
         * @param description Die beschreibende Bezeichnung des Sounds
         */
        SoundType(String path, String description) {
            this.path = path;
            this.description = description;
        }

        /**
         * Gibt den Dateipfad der Sounddatei zurück.
         *
         * @return Der Pfad als {@code String} oder {@code null} bei {@code NONE}
         */
        public String getPath() {
            return path;
        }

        /**
         * Gibt die beschreibende Bezeichnung des Sounds zurück.
         *
         * @return Die Bezeichnung als {@code String}
         */
        public String getDescription() {
            return description;
        }
    }

    /**
     * Privater Konstruktor für das Singleton-Pattern.
     * <p>
     * Initialisiert den SoundManager und gibt eine Konsolenmeldung aus,
     * dass die Sounds standardmäßig deaktiviert sind.
     * </p>
     */
    private SoundManager() {
        System.out.println("SoundManager initialisiert (Sounds deaktiviert)");
    }

    /**
     * Gibt die Singleton-Instanz des SoundManagers zurück.
     * <p>
     * Falls noch keine Instanz existiert, wird eine neue erstellt.
     * </p>
     *
     * @return Die einzige Instanz von {@code SoundManager}
     */
    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /**
     * Spielt einen bestimmten Soundtyp ab.
     * <p>
     * <b>Hinweis:</b> Die Sounds sind derzeit deaktiviert, daher hat diese Methode
     * keine Auswirkung.
     * </p>
     *
     * @param type Der gewünschte Soundtyp ({@code SoundType})
     */
    public void play(SoundType type) {
        // Sounds désactivés
    }

    /**
     * Setzt die Lautstärke des SoundManagers.
     * <p>
     * Der Wert wird automatisch auf den Bereich [0.0, 1.0] begrenzt.
     * </p>
     *
     * @param volume Der gewünschte Lautstärkewert zwischen 0.0 und 1.0
     */
    public void setVolume(double volume) {
        this.volume = Math.max(0, Math.min(1, volume));
    }

    /**
     * Schaltet die Sounds stumm oder hebt die Stummschaltung auf.
     * <p>
     * Der aktuelle Status wird in der Konsole ausgegeben.
     * </p>
     */
    public void toggleMute() {
        isMuted = !isMuted;
        System.out.println("Sound " + (isMuted ? "aus" : "an"));
    }

    /**
     * Überprüft, ob die Sounds derzeit stummgeschaltet sind.
     *
     * @return {@code true}, wenn die Sounds stummgeschaltet sind, sonst {@code false}
     */
    public boolean isMuted() {
        return isMuted;
    }

    /**
     * Gibt die aktuelle Lautstärke des SoundManagers zurück.
     *
     * @return Die Lautstärke als {@code double} im Bereich [0.0, 1.0]
     */
    public double getVolume() {
        return volume;
    }
}