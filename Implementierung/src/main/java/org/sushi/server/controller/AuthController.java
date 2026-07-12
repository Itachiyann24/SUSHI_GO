package org.sushi.server.controller;

import org.sushi.server.service.AuthService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.LoginDTO;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.shared.model.Spieler;
import org.sushi.util.Json;
/**
 * Controller für Authentifizierungs- und Registrierungsprozesse des Sushi-Servers.
 * <p>
 * Diese Klasse verarbeitet eingehende JSON-Anfragen vom Client,
 * validiert die Eingaben und delegiert die Geschäftslogik an den {@link AuthService}.
 * Die Antworten werden stets als JSON-String zurückgegeben.
 * </p>
 *
 * Verantwortlichkeiten:
 * <ul>
 *     <li>Login von Benutzern</li>
 *     <li>Registrierung neuer Benutzer</li>
 *     <li>Aktivierung von Benutzerkonten</li>
 *     <li>Fehlerbehandlung und Rückgabe standardisierter JSON-Responses</li>
 * </ul>
 * @author Michle Ange Nji-Le
 */
public class AuthController {
    /**
     * Service, der die eigentliche Authentifizierungslogik implementiert.
     */
    private final AuthService authService;

    /**
     * Erstellt einen neuen AuthController.
     *
     * @param authService Service für Login-, Registrierungs- und Aktivierungslogik
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Verarbeitet eine Login-Anfrage.
     * <p>
     * Erwartet einen JSON-String, der in ein {@link LoginDTO} konvertiert wird.
     * Bei ungültigen Eingaben oder Fehlern wird eine {@link ErrorResponse} zurückgegeben.
     * </p>
     *
     * @param requestBody JSON-String mit Benutzername und Passwort
     * @return JSON-Antwort: entweder Spieler-DTO oder Fehlernachricht
     */
    public String login(String requestBody){
        try {
            LoginDTO loginRequest = Json.fromJson(requestBody, LoginDTO.class);

            if (loginRequest == null ||
                    loginRequest.benutzerName() == null ||
                    loginRequest.passwort() == null ||
                    loginRequest.benutzerName().isEmpty() ||
                    loginRequest.passwort().isEmpty()) {

                return Json.toJson(new ErrorResponse("ungueltige Eingaben"));
            }

            Spieler spieler = authService.login(
                    loginRequest.benutzerName(),
                    loginRequest.passwort()
            );

            return Json.toJson(spieler.toDto());

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return Json.toJson(new ErrorResponse("Error: Wrong password"));
        }
    }

    /**
     * Verarbeitet eine Logout-Anfrage.
     *
     * @param requestBody JSON-String mit dem Benutzernamen
     * @return JSON-Antwort: Erfolgsmeldung oder Fehlernachricht
     */
    public String logout(String requestBody) {
        try {
            LoginDTO logoutRequest = Json.fromJson(requestBody, LoginDTO.class);
            if (logoutRequest != null && logoutRequest.benutzerName() != null) {
                authService.logout(logoutRequest.benutzerName());
                return Json.toJson(new SuccessResponse("Logout erfolgreich"));
            } else {
                // Fallback für LogoutDTO falls LoginDTO nicht passt,
                // oder direkte Extraktion wenn LoginDTO scheitert.
                // Versuchen wir es mit einer einfachen Map
                java.util.Map<String, String> map = Json.fromJson(requestBody, java.util.Map.class);
                String name = map.get("benutzername");
                if (name == null) name = map.get("benutzerName");

                if (name != null) {
                    authService.logout(name);
                    return Json.toJson(new SuccessResponse("Logout erfolgreich"));
                }
            }
            return Json.toJson(new ErrorResponse("Ungueltige Logout-Anfrage"));
        } catch (Exception e) {
            System.out.println("Logout Fehler: " + e.getMessage());
            return Json.toJson(new ErrorResponse("Fehler beim Logout"));
        }
    }

    /**
     * Verarbeitet eine Registrierungsanfrage.
     * <p>
     * Erwartet einen JSON-String, der in ein {@link RegisterDTO} konvertiert wird.
     * Validiert die Eingaben und erstellt anschließend einen neuen Spieler.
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
     * Der Token wird als String übergeben und muss das Format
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

            return Json.toJson(new SuccessResponse("Useraccount activated"));

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return Json.toJson(new ErrorResponse("Fehler bei der ActivateAccount"));
        }
    }

}
