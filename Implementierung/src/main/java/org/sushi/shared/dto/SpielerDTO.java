package org.sushi.shared.dto;

import org.sushi.shared.enums.SpielerStatus;

public record SpielerDTO (
        String id,
        String benutzername,
        String vorName,
        String nachNachme,
        SpielerStatus status

){
}
