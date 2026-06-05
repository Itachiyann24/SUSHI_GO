package org.sushi.shared.dto;

import java.util.ArrayList;

public record SpielRaumDTO(
        String name,
        int maxSpieler,
        SpielerDTO host,
        ArrayList<SpielerDTO> spielerList,
        boolean isPrivat,
        String passwort
) {

}
