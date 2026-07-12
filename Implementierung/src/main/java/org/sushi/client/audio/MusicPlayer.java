package org.sushi.client.audio;

import javafx.scene.media.AudioClip;

import java.util.HashMap;
import java.util.Map;

/**
 * Die {@code MusicPlayer}-Klasse verwaltet die Hintergrundmusik der Anwendung.
 * <p>
 * Sie ist als Singleton implementiert und bietet Methoden zum Abspielen, Stoppen
 * und Steuern der Lautstärke verschiedener Musikstücke. Die Musik ist standardmäßig
 * deaktiviert (stummgeschaltet).
 * </p>
 *
 * @author Sushi-Go Team
 * @version 1.0
 * @see AudioClip
 */
public class MusicPlayer {

    private static MusicPlayer instance;
    private AudioClip currentClip;
    private String currentMusic = null;
    private double volume = 0.3;
    private boolean isMuted = true; // Désactivé par défaut
    private final Map<String, AudioClip> audioClips = new HashMap<>();

    /**
     * Die {@code MusicType}-Enumeration definiert die verfügbaren Musikstücke
     * der Anwendung.
     * <p>
     * Jeder Enum-Wert ist mit einem Dateipfad verknüpft, der die entsprechende
     * Musikdatei im Ressourcenordner referenziert.
     * </p>
     */
    public enum MusicType {
        /** Musik für den Lobby-Bereich */
        LOBBY("music/lobby_music.wav"),
        /** Musik für den Warteraum */
        WARTERAUM("music/warteraum_music.wav"),
        /** Musik während des aktiven Spiels */
        GAME("music/game_music.wav"),
        /** Musik, die beim Gewinn abgespielt wird */
        WIN("music/win_music.wav"),
        /** Musik, die bei einer Niederlage abgespielt wird */
        LOSE("music/lose_music.wav"),
        /** Keine Musik (Platzhalter) */
        NONE(null);

        private final String path;

        /**
         * Konstruktor für den Enum-Wert.
         *
         * @param path Der Dateipfad zur Musikdatei
         */
        MusicType(String path) {
            this.path = path;
        }

        /**
         * Gibt den Dateipfad der Musikdatei zurück.
         *
         * @return Der Pfad als {@code String} oder {@code null} bei {@code NONE}
         */
        public String getPath() {
            return path;
        }
    }

    /**
     * Privater Konstruktor für das Singleton-Pattern.
     * <p>
     * Initialisiert den MusicPlayer und gibt eine Konsolenmeldung aus,
     * dass die Musik standardmäßig deaktiviert ist.
     * </p>
     */
    private MusicPlayer() {
        System.out.println("MusicPlayer initialisiert (Musik deaktiviert)");
    }

    /**
     * Gibt die Singleton-Instanz des MusicPlayers zurück.
     * <p>
     * Falls noch keine Instanz existiert, wird eine neue erstellt.
     * </p>
     *
     * @return Die einzige Instanz von {@code MusicPlayer}
     */
    public static MusicPlayer getInstance() {
        if (instance == null) {
            instance = new MusicPlayer();
        }
        return instance;
    }

    /**
     * Spielt einen bestimmten Musiktyp ab.
     * <p>
     * <b>Hinweis:</b> Die Musik ist derzeit deaktiviert, daher hat diese Methode
     * keine Auswirkung.
     * </p>
     *
     * @param type Der gewünschte Musiktyp ({@code MusicType})
     */
    public void play(MusicType type) {
        // Musique désactivée
    }

    /**
     * Stoppt die aktuell abgespielte Musik.
     * <p>
     * <b>Hinweis:</b> Die Musik ist derzeit deaktiviert, daher hat diese Methode
     * keine Auswirkung.
     * </p>
     */
    public void stop() {
        // Rien à arrêter
    }

    /**
     * Setzt die Lautstärke des MusicPlayers.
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
     * Schaltet die Musik stumm oder hebt die Stummschaltung auf.
     * <p>
     * Der aktuelle Status wird in der Konsole ausgegeben.
     * </p>
     */
    public void toggleMute() {
        isMuted = !isMuted;
        System.out.println("Musik " + (isMuted ? "aus" : "an"));
    }

    /**
     * Überprüft, ob die Musik derzeit stummgeschaltet ist.
     *
     * @return {@code true}, wenn die Musik stummgeschaltet ist, sonst {@code false}
     */
    public boolean isMuted() {
        return isMuted;
    }

    /**
     * Gibt den Namen der aktuell abgespielten Musik zurück.
     *
     * @return Der Name der aktuellen Musik als {@code String} oder {@code null},
     *         wenn keine Musik abgespielt wird
     */
    public String getCurrentMusic() {
        return currentMusic;
    }
}