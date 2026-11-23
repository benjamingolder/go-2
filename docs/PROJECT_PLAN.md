# Projektplan GO

## Ziel

Ein einfach verständliches Schulprojekt zur Fahrzeugreservation: React für die
Oberfläche, Spring Boot für die Geschäftslogik und eine lokale H2-Datenbank für
die dauerhafte Speicherung. Die Anwendung ist eine lokale Demo ohne echte
Anmeldung und nicht für den produktiven Einsatz bestimmt.

## Umgesetzter Umfang

- Fahrzeugliste und Reservierungsformular
- Automatische Bestätigung konfliktfreier Reservierungen
- Anzeige der Demo-Reservierungen, Stornierung, Übernahme und Rückgabe
- Prüfung von Zeiträumen, Überschneidungen und Statuswechseln
- REST-API mit Swagger-Dokumentation und lokaler persistenter Datenbank
- Unit- und API-Tests sowie Anleitung zum lokalen Start

## Für die Abgabe noch prüfen

- Fachliche Regeln und den tatsächlichen Pflichtumfang mit der Schule klären.
- Lokalen Ablauf im Browser und gegebenenfalls Power Apps Local Play
  vorführen; die Power-Apps-Umgebung wurde nicht verifiziert.
- Code und Architektur selbst nachvollziehen und erklären können.
- Dokumentation, Präsentation und persönliche Reflexion vorbereiten.

## Bewusst nicht im vereinfachten Umfang

Dataverse, Entra ID, Azure-Bereitstellung und eine echte
Mehrbenutzer-Authentifizierung. Die ursprüngliche Cloud-Zielarchitektur kann
später wieder aufgenommen werden, falls sie verpflichtend wird. Der Aufwand
müsste dann neu geschätzt werden; die frühere Cloud-Restschätzung ist für den
vereinfachten Umfang nicht aussagekräftig.
