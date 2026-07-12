package org.sushi.shared.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sushi.shared.enums.SpielerStatus;
import static org.junit.jupiter.api.Assertions.*;

class SpielerTest {
    private Spieler spieler;

    @BeforeEach
    void setUp() {
        spieler = new Spieler("testUser", "Test", "User", "hash123", "test@example.com");
    }

    @Test
    void testConstructor() {
        assertNotNull(spieler);
        assertEquals("testUser", spieler.getBenutzername());
        assertEquals("hash123", spieler.getPasswortHash());
        assertEquals("test@example.com", spieler.getEmail());
    }

    @Test
    void testConstructorThrowsForShortUsername() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Spieler("ab", "Test", "User", "hash123", "test@test.com");
        });
    }

    @Test
    void testConstructorThrowsForShortPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Spieler("testUser", "Test", "User", "123", "test@test.com");
        });
    }

    @Test
    void testGetId() {
        assertNotNull(spieler.getId());
    }

    @Test
    void testAllStatusValues() {
        spieler.setStatus(SpielerStatus.ONLINE);
        assertEquals(SpielerStatus.ONLINE, spieler.getStatus());
        spieler.setStatus(SpielerStatus.OFFLINE);
        assertEquals(SpielerStatus.OFFLINE, spieler.getStatus());
        spieler.setStatus(SpielerStatus.IM_SPIEL);
        assertEquals(SpielerStatus.IM_SPIEL, spieler.getStatus());
        spieler.setStatus(SpielerStatus.ACTIVE);
        assertEquals(SpielerStatus.ACTIVE, spieler.getStatus());
        spieler.setStatus(SpielerStatus.INACTIVE);
        assertEquals(SpielerStatus.INACTIVE, spieler.getStatus());
        spieler.setStatus(SpielerStatus.IM_SPIELRAUM);
        assertEquals(SpielerStatus.IM_SPIELRAUM, spieler.getStatus());
    }

    @Test
    void testSetStatusAsActive() {
        spieler.setStatusAsActive();
        assertEquals(SpielerStatus.ACTIVE, spieler.getStatus());
    }

    @Test
    void testSetTokenAsNull() {
        spieler.setTokenAsNull();
        assertNull(spieler.getToken());
    }

    @Test
    void testGetSetPunkte() {
        assertEquals(0, spieler.getPunkte());
        spieler.setPunkte(10);
        assertEquals(10, spieler.getPunkte());
        spieler.addPunkte(5);
        assertEquals(15, spieler.getPunkte());
        spieler.addPunkte(-3);
        assertEquals(12, spieler.getPunkte());
    }

    @Test
    void testGetSetHand() {
        Hand hand = new Hand();
        spieler.setHand(hand);
        assertNotNull(spieler.getHand());
        assertEquals(hand, spieler.getHand());
    }

    @Test
    void testSetHandWithNull() {
        spieler.setHand(null);
        assertNotNull(spieler.getHand());
    }

    @Test
    void testErhoeheGewonneneSpiele() {
        assertEquals(0, spieler.getAnzahlGewonneneSpiel());
        spieler.erhoeheGewonneneSpiele();
        assertEquals(1, spieler.getAnzahlGewonneneSpiel());
        spieler.erhoeheGewonneneSpiele();
        assertEquals(2, spieler.getAnzahlGewonneneSpiel());
    }

    @Test
    void testErhoeheGespielteSpiele() {
        assertEquals(0, spieler.getAnzahlGespielteSpiele());
        spieler.erhoeheGespielteSpiele();
        assertEquals(1, spieler.getAnzahlGespielteSpiele());
        spieler.erhoeheGespielteSpiele();
        assertEquals(2, spieler.getAnzahlGespielteSpiele());
    }

    @Test
    void testIstBot() {
        assertFalse(spieler.istBot());
        Spieler bot = new Spieler("Bot_1", "Bot", "Bot", "hash123", "bot@test.com");
        assertTrue(bot.istBot());
        Spieler bot2 = new Spieler("Bot_2", "Bot", "Komplex", "hash123", "bot2@test.com");
        assertTrue(bot2.istBot());
    }

    @Test
    void testIstKomplexerBot() {
        assertFalse(spieler.istKomplexerBot());
        Spieler bot = new Spieler("Bot_1", "Bot", "Komplex", "hash123", "bot@test.com");
        assertTrue(bot.istKomplexerBot());
        Spieler bot2 = new Spieler("Bot_2", "Bot", "Einfach", "hash123", "bot2@test.com");
        assertFalse(bot2.istKomplexerBot());
    }

    @Test
    void testToDto() {
        var dto = spieler.toDto();
        assertNotNull(dto);
        assertEquals("testUser", dto.benutzername());
        assertEquals(spieler.getStatus(), dto.status());
    }

    @Test
    void testToBestSpieler() {
        var best = spieler.toBestSpieler();
        assertNotNull(best);
        assertEquals("testUser", best.benutzerName());
        assertEquals(0, best.anzahlGewonneneSpiele());
    }

    @Test
    void testGetSetAvatarPath() {
        assertNull(spieler.getAvatarPath());
        spieler.setAvatarPath("/images/avatar.png");
        assertEquals("/images/avatar.png", spieler.getAvatarPath());
        spieler.setAvatarPath("/images/avatar2.png");
        assertEquals("/images/avatar2.png", spieler.getAvatarPath());
    }

    @Test
    void testGetAuslage() {
        assertNotNull(spieler.getAuslage());
        assertTrue(spieler.getAuslage().isEmpty());
    }

    @Test
    void testGetAuswahlTemporaire() {
        assertNull(spieler.getAuswahlTemporaire());
        Karte karte = new DummyKarte("Test", "maki");
        spieler.setAuswahlTemporaire(karte);
        assertEquals(karte, spieler.getAuswahlTemporaire());
        spieler.setAuswahlTemporaire(null);
        assertNull(spieler.getAuswahlTemporaire());
    }

    @Test
    void testToString() {
        String str = spieler.toString();
        assertNotNull(str);
        assertTrue(str.contains("testUser"));
        assertTrue(str.contains("Spieler"));
    }

    @Test
    void testAllDataBuilder() {
        var builder = Spieler.allDataBuilder();
        assertNotNull(builder);
        var built = builder
            .id("id123")
            .benutzername("testUser")
            .vorName("Test")
            .nachName("User")
            .passwortHash("hash123")
            .email("test@test.com")
            .status(SpielerStatus.ONLINE)
            .anzahlGewonneneSpiel(5)
            .anzahlGespielteSpiele(10)
            .token("token123")
            .activationTokenExpiresAt(java.time.LocalDateTime.now().plusDays(1))
            .avatarPath("/avatar.png")
            .build();
        assertNotNull(built);
        assertEquals("testUser", built.getBenutzername());
        assertEquals(5, built.getAnzahlGewonneneSpiel());
        assertEquals(10, built.getAnzahlGespielteSpiele());
    }

    @Test
    void testBuilder() {
        var builder = Spieler.builder();
        assertNotNull(builder);
        var built = builder
            .benutzername("builderUser")
            .vorName("Builder")
            .nachName("User")
            .passwortHash("hash123")
            .email("builder@test.com")
            .avatarPath("/builder.png")
            .build();
        assertNotNull(built);
        assertEquals("builderUser", built.getBenutzername());
        assertEquals("/builder.png", built.getAvatarPath());
    }

    @Test
    void testFromDto() {
        var dto = new org.sushi.shared.dto.RegisterDTO("Vor", "Nach", "email@test.com", "dtoUser", "pass123", "/avatar.png");
        var spieler = Spieler.fromDto(dto);
        assertNotNull(spieler);
        assertEquals("dtoUser", spieler.getBenutzername());
        assertEquals("Vor", spieler.getVorName());
        assertEquals("Nach", spieler.getNachName());
        assertEquals("/avatar.png", spieler.getAvatarPath());
    }

    @Test
    void testFromDtoWithNullAvatar() {
        var dto = new org.sushi.shared.dto.RegisterDTO("Vor", "Nach", "email@test.com", "dtoUser", "pass123", null);
        var spieler = Spieler.fromDto(dto);
        assertNotNull(spieler);
        assertNull(spieler.getAvatarPath());
    }

    @Test
    void testGetPasswortHash() {
        assertEquals("hash123", spieler.getPasswortHash());
    }

    @Test
    void testGetToken() {
        assertNotNull(spieler.getToken());
    }

    @Test
    void testGetActivationTokenExpiresAt() {
        assertNotNull(spieler.getActivationTokenExpiresAt());
    }
}
