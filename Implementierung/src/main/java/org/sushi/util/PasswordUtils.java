package org.sushi.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Dienstprogrammklasse zum Hashen und Vergleichen von Passwörtern.
 * <p>
 * Die {@code PasswordUtils}-Klasse stellt statische Methoden bereit, um
 * Passwörter mittels SHA-256 zu hashen und Rohpasswörter mit bestehenden
 * Hashwerten zu vergleichen. Die Implementierung dient als einfache
 * Hashing-Lösung für Entwicklungs- und Testumgebungen.
 * </p>
 *
 * <strong>Hinweis:</strong> Für produktive Systeme sollten sichere
 * Passwort-Hashing-Algorithmen wie bcrypt, scrypt oder Argon2 verwendet werden.
 * @author Michel Ange Nji-Le
 */
public class PasswordUtils {

    /**
     * Erzeugt einen SHA-256-Hash aus dem übergebenen Eingabestring.
     *
     * @param input der zu hashende Klartext
     * @return der hexadezimale SHA-256-Hash des Eingabetextes
     * @throws RuntimeException wenn der SHA-256-Algorithmus nicht verfügbar ist
     */
    public static String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest(input.getBytes());

            StringBuilder sb = new StringBuilder();
            for (byte b : encoded) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erreur SHA-256", e);
        }
    }

    /**
     * Vergleicht ein Rohpasswort mit einem bestehenden SHA-256-Hash.
     * <p>
     * Das Rohpasswort wird erneut gehasht und mit dem übergebenen Hashwert
     * verglichen.
     * </p>
     *
     * @param raw    das zu prüfende Klartextpasswort
     * @param hashed der gespeicherte SHA-256-Hash
     * @return {@code true}, wenn beide Hashwerte übereinstimmen, sonst {@code false}
     */
    public static boolean matches(String raw, String hashed) {
        return hash(raw).equals(hashed);
    }
}
