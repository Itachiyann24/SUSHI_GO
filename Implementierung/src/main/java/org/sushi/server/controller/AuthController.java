package org.sushi.server.controller;

import org.sushi.server.service.AuthService;
import org.sushi.shared.dto.ErrorResponse;
import org.sushi.shared.dto.LoginDTO;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.dto.SuccessResponse;
import org.sushi.shared.model.Spieler;
import org.sushi.util.Json;

public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    public String login(String requestBody){
        try {
            LoginDTO loginRequest = Json.fromJson(requestBody, LoginDTO.class);

            if (loginRequest == null ||
                    loginRequest.benutzerName() == null ||
                    loginRequest.passwortHash() == null ||
                    loginRequest.benutzerName().isEmpty() ||
                    loginRequest.passwortHash().isEmpty()) {

                return Json.toJson(new ErrorResponse("ungueltige Eingaben"));
            }

            Spieler spieler = authService.login(
                    loginRequest.benutzerName(),
                    loginRequest.passwortHash()
            );

            return Json.toJson(spieler.toDto());

        } catch (Exception e) {
            return Json.toJson(new ErrorResponse("Fehler bei der Verarbeitung der Daten"));
        }
    }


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
            return Json.toJson(new ErrorResponse("Fehler bei der Verarbeitung der Daten"));
        }
    }

    public String activateAccount(String token) {
        try {
            if (token == null || !token.contains(":")) {
                return Json.toJson(new ErrorResponse("Ungueltiger Token"));
            }

            String extractedToken = token.split(":")[1].trim();

            authService.activateAccount(extractedToken);

            return Json.toJson(new SuccessResponse("Useraccount activated"));

        } catch (Exception e) {
            return Json.toJson(new ErrorResponse("Fehler bei der ActivateAccount"));
        }
    }

}
