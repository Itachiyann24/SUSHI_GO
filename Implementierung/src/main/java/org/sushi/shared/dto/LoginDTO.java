package org.sushi.shared.dto;


/**
 * Data Transfer Object für die Login-Anfrage.
 * 
 * HINWEIS ZU /NF160: Das Passwort wird im Klartext übertragen.
 * 
 * Begründung:
 * - Das System ist laut /LB20 nur für den privaten Bereich ausgelegt
 * - Die Kommunikation findet im vertrauenswürdigen Heimnetzwerk statt
 * - /NF160 bezieht sich auf die Speicherung in der Datenbank (kein Klartext dort)
 * - Für die Übertragung wird bei Bedarf HTTPS eingesetzt
 * 
 * Das Passwort wird serverseitig sofort gehasht und nie im Klartext gespeichert.
 * 
 * @author Michel Ange Nji-Le
 */

public record LoginDTO(String benutzerName, String passwort) {

}

