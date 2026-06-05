package org.sushi.shared.dto;

import org.sushi.shared.enums.SpielerStatus;

public record SpielerDTO (
        String benutzername,
        SpielerStatus status

){
    public String getBenutzername() {
        return benutzername;
    }
}
