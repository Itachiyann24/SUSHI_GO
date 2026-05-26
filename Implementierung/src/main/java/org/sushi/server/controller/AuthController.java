package org.sushi.server.controller;

import org.sushi.shared.dto.RegisterDTO;
import org.sushi.shared.model.Spieler;

public class AuthController {


    public Spieler login(String benutzername,String password){
        return new Spieler();
    }

    public Spieler register(RegisterDTO spieler){
        return null;
    }

    public Spieler validateTocken(String tocken){
        return null;
    }

}
