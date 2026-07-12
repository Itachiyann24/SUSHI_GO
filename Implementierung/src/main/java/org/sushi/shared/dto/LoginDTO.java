package org.sushi.shared.dto;

/**
 * Data Transfer Object fuer die Login-Anfrage.
 * <p>
 * Dieses Datenuebertragungsobjekt wird verwendet, um die Login-Daten
 * vom Client an den Server zu uebertragen.
 * </p>
 * <p>
 * HINWEIS ZU /NF160: Das Passwort wird im Klartext uebertragen.
 * </p>
 * <p>
 * Begruendung:
 * <ul>
 *   <li>Das System ist laut /LB20 nur fuer den privaten Bereich ausgelegt</li>
 *   <li>Die Kommunikation findet im vertrauenswuerdigen Heimnetzwerk statt</li>
 *   <li>/NF160 bezieht sich auf die Speicherung in der Datenbank (kein Klartext dort)</li>
 *   <li>Fuer die Uebertragung wird bei Bedarf HTTPS eingesetzt</li>
 * </ul>
 * </p>
 * <p>
 * Das Passwort wird serverseitig sofort gehasht und nie im Klartext gespeichert.
 * </p>
 *
 * @param benutzerName Der Benutzername des Spielers
 * @param passwort Das Passwort des Spielers (wird im Klartext uebertragen)
 *
 * @author Michel Ange Nji-Le
 * @version 1.0
 * @see org.sushi.server.service.AuthService#login(String, String)
 * @see org.sushi.server.network.authentification.LoginHandler
 */
public record LoginDTO(String benutzerName, String passwort) {
}