CREATE TABLE IF NOT EXISTS Spieler (
                                       id VARCHAR(255) PRIMARY KEY,
    benutzername VARCHAR(255) NOT NULL UNIQUE,
    vorName VARCHAR(255),
    nachName VARCHAR(255),
    passwortHash VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    anzahlGewonneneSpiele INT NOT NULL,
    anzahlGespielteSpiele INT NOT NULL,
    token VARCHAR(255),
    activationTokenExpiresAt TIMESTAMP
    );
