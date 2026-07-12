package org.sushi.server.controller;

import org.sushi.server.service.AuthService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.LoginDTO;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.shared.model.Spieler;
import org.sushi.util.Json;

/**
 * Controller fuer Authentifizierungs- und Registrierungsprozesse des Sushi-Servers.
 * <p>
 * Diese Klasse verarbeitet eingehende JSON-Anfragen vom Client,
 * validiert die Eingaben und delegiert die Geschaeftslogik an den {@link AuthService}.
 * Die Antworten werden stets als JSON-String zurueckgegeben.
 * </p>
 * <p>
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Login von Benutzern</li>
 *     <li>Registrierung neuer Benutzer</li>
 *     <li>Aktivierung von Benutzerkonten</li>
 *     <li>Fehlerbehandlung und Rueckgabe standardisierter JSON-Responses</li>
 * </ul>
 * </p>
 *
 * @author Michle Ange Nji-Le
 * @version 1.0
 * @see AuthService
 * @see LoginDTO
 * @see RegisterDTO
 */
public class AuthController {

    /**
     * Service, der die eigentliche Authentifizierungslogik implementiert.
     */
    private final AuthService authService;

    /**
     * Erstellt einen neuen AuthController.
     *
     * @param authService Service fuer Login-, Registrierungs- und Aktivierungslogik
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Verarbeitet eine Login-Anfrage.
     * <p>
     * Erwartet einen JSON-String, der in ein {@link LoginDTO} konvertiert wird.
     * Bei ungueltigen Eingaben oder Fehlern wird eine {@link ErrorResponse} zurueckgegeben.
     * </p>
     *
     * @param requestBody JSON-String mit Benutzername und Passwort
     * @return JSON-Antwort: entweder Spieler-DTO oder Fehlernachricht
     */
    public String login(String requestBody) {
        try {
            LoginDTO loginRequest = Json.fromJson(requestBody, LoginDTO.class);

            if (loginRequest == null ||
                    loginRequest.benutzerName() == null ||
                    loginRequest.passwort() == null ||
                    loginRequest.benutzerName().isEmpty() ||
                    loginRequest.passwort().isEmpty()) {

                return Json.toJson(new ErrorResponse("Ungueltige Eingaben"));
            }

            Spieler spieler = authService.login(
                    loginRequest.benutzerName(),
                    loginRequest.passwort()
            );

            return Json.toJson(spieler.toDto());

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return Json.toJson(new ErrorResponse("Fehler beim Login"));
        }
    }

    /**
     * Verarbeitet eine Registrierungsanfrage.
     * <p>
     * Erwartet einen JSON-String, der in ein {@link RegisterDTO} konvertiert wird.
     * Validiert die Eingaben und erstellt anschliessend einen neuen Spieler.
     * </p>
     *
     * @param requestBody JSON-String mit Benutzername und Passwort
     * @return JSON-Antwort: Spieler-DTO oder Fehlernachricht
     */
    public String register(String requestBody) {
        try {
            RegisterDTO registerDTO = Json.fromJson(requestBody, RegisterDTO.class);

            if (registerDTO == null ||
                    registerDTO.benutzerName() == null || registerDTO.benutzerName().isEmpty() ||
                    registerDTO.passwort() == null || registerDTO.passwort().isEmpty()) {

                return Json.toJson(new ErrorResponse("Ungueltige Eingaben"));
            }

            Spieler spieler = authService.register(registerDTO);

            return Json.toJson(spieler.toDto());

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return Json.toJson(new ErrorResponse("Fehler bei der Verarbeitung der Daten (Register)"));
        }
    }

    /**
     * Aktiviert einen Benutzeraccount anhand eines Tokens.
     * <p>
     * Der Token wird als String uebergeben und muss das Format
     * <code>"token:WERT"</code> besitzen. Der extrahierte Wert wird an den
     * {@link AuthService} weitergegeben.
     * </p>
     *
     * @param token Aktivierungstoken im Format "token:XYZ"
     * @return JSON-Antwort: Erfolgsmeldung oder Fehlernachricht
     */
    public String activateAccount(String token) {
        try {
            if (token == null || !token.contains(":")) {
                return Json.toJson(new ErrorResponse("Ungueltiger Token"));
            }

            String extractedToken = token.split(":")[1].trim();

            authService.activateAccount(extractedToken);

            return Json.toJson(new SuccessResponse("Benutzerkonto aktiviert"));

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return Json.toJson(new ErrorResponse("Fehler bei der Kontoaktivierung"));
        }
    }
}