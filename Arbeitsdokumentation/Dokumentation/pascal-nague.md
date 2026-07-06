# Pascal Cabrel Nague  - Leistungstracker

Daten werden mit dem Format TT/MM/JJJJ verkürzt.

## Zu dem Blatt 0 habe ich schon folendes getan:

* Durchgang der Dokumentation:
     - Lesen und Verstehen der Spielregeln
     - Git & GitLab sowie SCI dokumentation
     - Lesen der Projektsspezifikationen
* Anlegen dieses Dokument (Also in Gruppe schon Diskutiert, da es nicht klar wurde, wie sie erstellt sollte. Erst, wenn Blatt 1 freigegeben wurde, ist uns dann klar gefallen, dass wir eine neue Branche zur Bearbeitung unseres Blatts erstellen Sollten)

## Zu dem Blatt 1 habe ich bisher (28/04/2026) folgendes erledigt

* Einlesen/Einarbeitung in das Lastenheft und Pflichtenheft

* Studium des Aufgabenblatts und Einrichten des Git-Branches : " Abgabe-Blatt1 "

* Anlegen eines neuen Verzevhnis (Dokumentation) zur Leistungstracking von jedem Mitglied unter >Anforderungsdokumente>Dokumentation

* Sushi Go! Regeln gelernt / gespielt 

* Erste Notizen zu fachlichen Begriffen und Use-Case-Ideen gemacht 

* Ich habe auch folgendes (Aufgabeaufteilung) zur Gruppe vorgestellt, Aber nicht angenommen!:

| Person   | Hauptaufgaben                                                                                         | 
|----------|-------------------------------------------------------------------------------------------------------|
| Person A | Lastenheft komplett vervollständigen + Glossar erweitern + Konsistenz mit Pflichtenheft (Kap. 1,2,4) | 
| Person B | Pflichtenheft Kap. 3 – Use Cases (alle ~15 Stück) + Use-Case-Diagramm                                | 
| Person C | Pflichtenheft Kap. 3.4 – Produktdaten + Kap. 4 – NF-Anforderungen (Sicherheit, Wartung, Versionierung)| 
| Person D | Pflichtenheft Kap. 4.10 – GUI-Mockups (alle Fenster) + Übergangsdiagramm                             | 
| Person E | Pflichtenheft Kap. 5 – Systemtestfälle (alle ~16) + finale Qualitätskontrolle + Merge Request        |

GRUND: Verteilung unter 5 Personen, aber wir sind nun nur  zu vier.

## Zu dem Blatt 1 lief bisher wie folgt:

+ 26/04/2026 - Erster Meeting zur Absprache der Blätte 0 und  1 sowie des Vorgehens der Bearbeitung des erten Blatts.

+ 28/04/2026 - Feedback unserer Recherchen in unserer WhatsApp Gruppe

+ 29/04/2026 - Erster Meeting mit dem Betreuer, um unsere Fragen zu beantworten und noch Hinweisen zu bekommen


+ 29-02 / 04/2026 - Bearbeitung meines vergebenen Teils 

+ 03-04 /04/2026 - Finalisierung und Abgabe

## Zu dem Blatt 2 

+ 07/05/2026 - Abnahme zu dem Blatt 1 und Feedback und Besprechung des zweiten Blatts.

+ 07/05/2026 - Durchlesen und Verstehen dieses Blatt1

+ Beartung des Blatts 2 in Gruppe und Besprechung der vorgestellte Diagrammen.

+ Abgabe des zweiten Blatts


## Zu dem Blatt 3 lief ein bischen schwer

+ Da man Das Framework Springboot nicht nutzen darf, gehen die Dingen noch schwirieger,

+ letztendlich wurde die Aufgaben unter den Gruppenmitglieder verteilt.

+ Abheben mit der Arbeit (Blattbearbeitung) ...

+ 21/05/2026	Start der Bearbeitung von Blatt 3

+ 21/05/2026	Durchlesen und Verstehen des Aufgabenblatts 3

+ 22/05/2026	Schwierigkeit: Springboot darf nicht verwendet werden → Erschwert die Implementierung erheblich

+ 22/05/2026	Diskussion der Alternativen (Pure Java mit JavaFX, eigenes HTTP-Server-Modul)

+ 23/05/2026	Aufgabenverteilung innerhalb der Gruppe (siehe unten)

+ 24/05/2026	Beginn der Implementierung meiner Komponente: Login/Registrierung (Client-seitig)

#### Meine Aufgabe

|Komponente                      |	Beschreibung                                                         |
|--------------------------------|----------------------------------------------------------------------|
|VorraumView.java                |	GUI für Login/Registrierungs-Bildschirm (JavaFX, Design System)      |
|VorraumController.java          |	Steuerungslogik für Login/Registrierung (HTTP-Requests an Server)    |
|PasswortVergessenView.java      |	GUI für Passwort-Zurücksetzung (E-Mail-Eingabe)                      |
|PasswortVergessenController.java|	Steuerungslogik für Passwort-Zurücksetzung                           |
|ClientMain.java                 |	Startklasse für den JavaFX-Client                                    |


#### Design System (Login-Screen)

|Element                   |	Farbe/Style                                  |
|--------------------------|-----------------------------------------------|
|Hauptfarbe                |	#FFF8E7 (Creme/Reis)                         |
|Akzentfarbe               |	#FF6B6B (Korallenrot)                        |
|Button "Anmelden"         |	Rot (#FF6B6B), abgerundet, mit Schatten      |
|Button "Registrieren"     |	Transparent, Text in Turquoise (#4ECDC4)     |
|Link "Passwort vergessen?"|	Grau (#9B9B9B), Hover Rot (#FF6B6B)          |
|Eingabefelder             |	Hintergrund #FFF8E7, Rand #FFE4B5, abgerundet|
|Icons                     |	Emojis: 👤 (User), 🔒 (Passwort), 📧 (E-Mail)|

#### Technische Umsetzung

|Technologie                              |	Verwendung                 |
|-----------------------------------------|-----------------------------|
|Java 21                                  |	Programmiersprache         |
|JavaFX                                   |	GUI-Framework (laut Lastenheft /LB40)|
|Maven                                    |	Build-Management|
|Gson                                     |	JSON-Serialisierung (HTTP-Kommunikation)|
|HTTP Client                              |	Eigenimplementierung für Server-Kommunikation (laut /NF150)|


## Zu dem Blatt 4

Dieses Blatt ist nur eine Verfeinerung  von was schon vorher auf Blatt 3 codiert wurde.
Dann lief in Gruppe.