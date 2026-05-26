package org.sushi.server.controller;

import org.sushi.server.network.HttpRequest;
import org.sushi.server.network.HttpResponse;
import org.sushi.server.service.AuthService;
import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.model.Spieler;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public HttpResponse login (HttpRequest req) {
        Map<String,String> headers = req.getHeaders();
        String username = headers.get("benutzerName");
        String password = headers.get("passwort");

        try{
            Spieler spieler = authService.login(username, password);
            return HttpResponse.builder()
                    .status(HttpResponse.Status.OK)
                    .jsonBody(Map.of(
                            "status","Ok",
                            "benutzerName",spieler.getBenutzername()
                    )).build();
        }catch(Exception e){
            return HttpResponse.builder()
                    .status(HttpResponse.Status.UNAUTHORIZED)
                    .jsonBody(Map.of("error",e.getMessage())).build();
        }
    }

    public HttpResponse register (HttpRequest req) {
        Map<String,String> headers = req.getHeaders();
        try{
            Spieler spieler = authService.register(authService.toDto(headers));
            return HttpResponse.builder()
                    .status(HttpResponse.Status.OK)
                    .jsonBody(Map.of(
                            "status","Ok",
                            "benutzerName", spieler.getBenutzername()
                    ))
                    .build();
        }catch(Exception e){
            return HttpResponse.builder()
                    .status(HttpResponse.Status.BAD_REQUEST)
                    .jsonBody(Map.of("error",e.getMessage())).build();
        }
    }

    public HttpResponse activateAccount (HttpRequest req) {
        Map<String,String> headers = req.getHeaders();
        String token = headers.get("token");
        try{
            authService.activateAccount(token);
            return HttpResponse.builder()
                    .status(HttpResponse.Status.OK)
                    .textBody("Useraccount activated")
                    .build();
        }catch(Exception e){
            return HttpResponse.builder()
                    .status(HttpResponse.Status.BAD_REQUEST)
                    .jsonBody(Map.of("error",e.getMessage())).build();
        }
    }
}
