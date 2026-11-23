# GO – Fahrzeugreservation

GO ist ein Schulprojekt für eine einfache Fahrzeugreservation. Die Anwendung
zeigt Fahrzeuge an und ermöglicht Reservierungen, Stornierungen, Übernahmen
und Rückgaben. Eine verfügbare Reservierung wird automatisch bestätigt.

## Einfacher Aufbau

```text
React-Oberfläche → Spring-Boot-API → lokale H2-Dateidatenbank
```

- **Frontend:** React, TypeScript und Vite; die vorhandene Power-Apps-Code-App-
  Vorlage bleibt für Local Play erhalten. Daten werden mit `fetch` und
  React-Hooks geladen, ohne React Query.
- **Backend:** Java 21, Spring Boot und Maven.
- **Datenbank:** H2 speichert Daten lokal in `backend/data/`, auch nach einem
  Neustart.
- **API-Dokumentation:** Swagger UI.

Die Anwendung ist eine **lokale Demo ohne Anmeldung**. Im Frontend werden
alle Buchungen einem festen Demo-Benutzer zugeordnet. Ein für Tests möglicher
HTTP-Header ist keine Authentifizierung; die Anwendung darf so nicht öffentlich
oder mit echten personenbezogenen Daten betrieben werden. Das Backend bindet
sich deshalb standardmässig nur an `127.0.0.1`.

Dataverse, Entra ID und Azure sind für diesen vereinfachten Schulprojekt-
Umfang nicht eingebunden. Eine Veröffentlichung als Power App und eine echte
Mehrbenutzer-Authentifizierung sind nicht Teil dieser Version.

## Lokal starten

Voraussetzungen: Java 21, Node.js und npm. Das Backend und Frontend in zwei
getrennten PowerShell-Terminals starten:

**Terminal 1 – Backend**

```powershell
cd C:\Users\BenjaminGolder\Documents\Development\go-2\backend
.\mvnw.cmd spring-boot:run
```

Beim ersten Start werden drei Beispielfahrzeuge angelegt. Die API-
Dokumentation ist danach unter <http://localhost:8080/swagger-ui.html>
erreichbar.

**Terminal 2 – Frontend**

```powershell
cd C:\Users\BenjaminGolder\Documents\Development\go-2\frontend
npm ci
npm run dev
```

Öffne <http://localhost:3000>. Vite leitet die API-Aufrufe lokal an das
Backend auf Port 8080 weiter. Zum Beenden beide Prozesse mit `Strg+C` stoppen.
Falls `npm ci` unter Windows eine gesperrte Datei meldet, zuerst einen
laufenden Frontend-Entwicklungsserver beenden und den Befehl erneut ausführen.

**Optional: Power Apps Local Play.** Statt `npm run dev` im Frontend-Ordner
`pa app run` starten. Dafür werden eine Power-Apps-Anmeldung und Zugang zur
konfigurierten Umgebung benötigt. Öffne die angezeigte Local-Play-Adresse im
angemeldeten Browserprofil. Dieser Weg wurde für die vereinfachte Version
nicht mit einer echten Power-Apps-Umgebung geprüft.

## Geschäftsregeln

- Start muss vor Ende liegen. Zwei Reservierungen dürfen direkt
  aneinandergrenzen.
- Konfliktfreie Reservierungen werden automatisch bestätigt. Stornierte
  Reservierungen blockieren den Zeitraum nicht.
- Vor der Übernahme kann eine Reservierung storniert werden. Übernahme setzt
  eine bestätigte Reservierung voraus; Rückgabe eine aktive.
- Die Datenbank sperrt bei der Buchung den Fahrzeugdatensatz, damit zeitgleiche
  Buchungen desselben Fahrzeugs nicht beide bestätigt werden.

## Logging

Spring Boot gibt Meldungen im Backend-Terminal aus. Bestätigungen,
Stornierungen, Übernahmen und Rückgaben erscheinen als `INFO`; abgelehnte
Anfragen als `WARN`. Die Meldungen enthalten keine Mitarbeiter- oder
Reservierungsdaten. Es werden standardmässig keine Logdateien angelegt.

## Tests

```powershell
cd C:\Users\BenjaminGolder\Documents\Development\go-2\backend
.\mvnw.cmd test

cd C:\Users\BenjaminGolder\Documents\Development\go-2\frontend
npm ci
npm run build
npm run lint
```

Das Backend enthält Unit- und API-Tests. Der bestehende ESLint-Lauf meldet
drei Fast-Refresh-Regeln in mitgelieferten UI-/Theme-Dateien.

## Code-Überblick

- `backend/src/main/java/ch/golders/backend/domain`: Fahrzeug, Reservierung und
  Repository-Schnittstellen.
- `backend/src/main/java/ch/golders/backend/application`: Geschäftslogik.
- `backend/src/main/java/ch/golders/backend/api`: REST-Endpunkte.
- `backend/src/main/java/ch/golders/backend/infrastructure`: Speicherung und
  Beispieldaten.
- `backend/src/main/resources/schema.sql`: Tabellen für die lokale Datenbank.
- `frontend/src/pages/home.tsx`: Oberfläche.
- `frontend/src/lib/api.ts`: Aufrufe an die API.
