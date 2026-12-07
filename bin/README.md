# Employment Manager – Musterlösung Lektionen 1–8

Dieser Quellcodestand basiert auf `employment-manager(9).zip` (Lektion 5) und integriert die Lösungen der folgenden Lektionen. Er ist der Ausgangspunkt für Lektion 9. Die Dockerfiles und Compose-Konfiguration werden erst in Lektion 9 erstellt. Es handelt sich nicht um acht separate Zwischenstände.

## 1. Struktur

```text
employment-manager/
├── pom.xml                 # Employment Manager (Core)
├── src/main/               # Applicants, Applications, REST-Client, JMS-Publisher
├── src/test/               # JUnit, Mockito, MockMvc, HTTP, Testcontainers
├── job-offer-service/      # Eigenständiges Maven-Projekt, REST + JPA
├── notification-service/   # Eigenständiges Maven-Projekt, JMS-Consumer
├── employment-frontend/    # Angular, Bootstrap, Vitest, Development Proxy
├── frontend-prototype/     # HTML/CSS/JavaScript aus Lektion 4
└── setup/                 # SQL und Artemis-Konfigurationsbeispiel
```

| Komponente | Lokaler Port | Verantwortung |
| --- | --- | --- |
| Employment Manager | 8080 | Arbeitsuchende und Bewerbungen |
| Job Offer Service | 8081 | Stellenangebote |
| Notification Service | keiner | Verarbeitung von ApplicationCreated |
| Angular | 4200 | Oberfläche und Development Proxy |
| PostgreSQL | 5432 | Zwei Datenbanken: employment_core und employment_offers |
| Artemis | 61616 / 8161 | JMS / Management Console |

## 2. Voraussetzungen

- Java 21, Maven 3.9 oder kompatible Version, PostgreSQL, ActiveMQ Artemis.
- Spring Boot 3.5.16 und Angular 22.3.0 aus dem ursprünglichen Projekt beibehalten.
- Angular-Lockfile verlangt Node ^22.22.3, ^24.15.0 oder >=26.0.0 (Angular dokumentiert für 22.x die 26er-Reihe). Empfohlen: Node 22.22.3 oder neuer innerhalb der 22er-Reihe bzw. Node 24.15.0 oder neuer innerhalb der 24er-Reihe. Node 22.16.0 genügt nicht. In Lektion 9 entsprechend ein kompatibles Node-Image verwenden.
- Docker ist für den regulären lokalen Betrieb noch nicht erforderlich; lediglich der separate Testcontainers-Test benötigt Docker.

Entpacke in ein neues Verzeichnis. Nicht einfach über den alten Monolith kopieren: dort würden die ausgelagerten Java-Klassen zurückbleiben. In Eclipse: File → Import → Maven → Existing Maven Projects, Projektwurzel auswählen und die drei POMs importieren. Generierte IDE-Metadaten wurden bewusst nicht übernommen.

## 3. Lokale Datenbank vorbereiten

`setup/local-postgres.sql` als Administrator in psql ausführen. Die Datei enthält ausschließlich Befehle für neue lokale Entwicklungsrollen und Datenbanken. Existiert eine Rolle bereits, deren CREATE ROLE auslassen und das tatsächliche Passwort verwenden. Existieren die Datenbanken bereits, sicherstellen, dass sie zum neuen Modell passen; keine bestehende produktive oder alte Monolith-Datenbank verwenden. Hibernate `ddl-auto=update` dient nur der Übung. Alte Daten werden nicht migriert.

Die Defaults der Backends sind `employment_dev` (Core) und `offers_dev` (Job Offer). Abweichende Passwörter über `DB_PASSWORD` bzw. `OFFERS_DB_PASSWORD` setzen. Die Rollen und Passwörter sind nur Beispiele für lokale Entwicklung.

## 4. Artemis lokal starten (Lektion 8)

Binary Distribution von https://artemis.apache.org/components/artemis/download/ entpacken. In PowerShell im Distributionsordner:

```powershell
# Neue lokale Brokerinstanz erzeugen; Benutzer employment und eigenes Passwort wählen.
.\bin\artemis.cmd create C:\artemis-broker --host localhost --require-login --queues application.created
# Broker starten.
C:\artemis-broker\bin\artemis.cmd run
```

Console: http://localhost:8161/console. Für den DLQ-Test `setup/artemis-address-setting.xml` in das vorhandene `address-settings`-Element der Broker-Konfiguration übernehmen; eine vorhandene DLQ-Adresse samt Queue vorausgesetzt. Broker bei Bedarf neu starten. Die Datei ist nur ein Fragment, keine komplette Broker-Konfiguration.

## 5. Lokal starten

Die folgenden Befehle jeweils in getrennten PowerShell-Terminals ausführen. PostgreSQL und Artemis vorher starten. Platzhalter für das Passwort durch das tatsächlich gewählte Passwort ersetzen. Bei Eclipse dieselben Umgebungsvariablen in den Run Configurations hinterlegen.

```powershell
# Terminal 1: Core (Projektwurzel)
$env:ARTEMIS_PASSWORD = "DEIN_BROKER_PASSWORT"
mvn spring-boot:run
```

```powershell
# Terminal 2: Job Offer Service (von der Projektwurzel)
cd job-offer-service
mvn spring-boot:run
```

```powershell
# Terminal 3: Notification Service (von der Projektwurzel)
cd notification-service
$env:ARTEMIS_PASSWORD = "DEIN_BROKER_PASSWORT"
mvn spring-boot:run
```

```powershell
# Terminal 4: Angular (von der Projektwurzel)
cd employment-frontend
npm ci
npm start
```

Der Angular-Proxy ist bereits dauerhaft in angular.json hinterlegt. Browser: http://localhost:4200. Die drei API-Bereiche bleiben unter ihren bisherigen Pfaden erreichbar.

## 6. Tests

```powershell
# Reguläre Backend-Tests ohne DB und Broker.
mvn test
mvn -f job-offer-service/pom.xml test
mvn -f notification-service/pom.xml test

# Angular-Tests nach npm ci.
cd employment-frontend
npm test -- --watch=false
```

Integrationstest separat aus der Projektwurzel bei laufendem Docker:

```powershell
# Legt eine temporäre PostgreSQL-17-Testdatenbank an.
mvn -Dtest=ApplicationRepositoryIT test
```

Der IT-Test wird mit dem Standard-Surefire-Namensmuster bei `mvn test` nicht gestartet. Er benötigt keine Entwicklungsdatenbank.

## 7. Manueller Funktionstest

1. Arbeitsuchenden und zwei aktive Stellen über Angular erstellen.
2. Bewerbung erstellen; erwartetes Ergebnis 201. Notification-Service-Log auf die entsprechende Event-ID prüfen.
3. Dieselbe Bewerbung erneut senden: 409. Eine Bewerbung auf unbekannte Stelle: 404. Eine Bewerbung auf deaktivierte Stelle: 409.
4. Status ändern: PATCH liefert 204, Angular lädt das aktualisierte DTO nach.
5. Notification Service stoppen, weitere gültige Bewerbung erstellen, Queue in Artemis überprüfen, Consumer wieder starten.
6. Job Offer Service stoppen. Arbeitsuchende und bestehende Bewerbungen sind über den Core weiter erreichbar. Im Angular-Bewerbungsbereich bleiben vorhandene Bewerbungen sichtbar, Stellenauswahl ist gesperrt. Neue ansonsten gültige Bewerbung direkt an Core ergibt 503. Service wieder starten und Circuit Breaker nach 15 Sekunden erneut prüfen.
7. Optionalen Redelivery-Test mit einer ungültigen JSON-Nachricht in der Queue durchführen; nach fünf erfolglosen Zustellungen sollte die Nachricht gemäß Broker-Konfiguration in der DLQ liegen.

## 8. Abdeckung der Lektionen

| Lektion | Umsetzung |
| --- | --- |
| 1–2 | Java, Maven, REST, DTOs, Bean Validation, DI, Fehlerbehandlung |
| 3 | PostgreSQL, JPA, Repositories, Transaktionen, Constraints |
| 4 | HTML/CSS/JS/Bootstrap-Prototyp |
| 5 | Angular, Routing, Reactive Forms, HttpClient, Signals, RxJS, Interceptor |
| 6 | Java- und Angular-Tests, MockMvc, Testcontainers |
| 7 | Servicegrenzen, separate DBs, RestClient, Timeouts, Circuit Breaker |
| 8 | Artemis, JSON-Event, AFTER_COMMIT-Publisher, Listener, DLQ-Konfiguration |

## 9. Weiter mit Lektion 9

Erstelle die Dockerfiles in den drei Maven-Projekten und im Angular-Projekt. Die Build-Kontexte, Ports, Datenbanknamen und Umgebungsvariablen entsprechen Lektion 9. Nutze das in Abschnitt 2 beschriebene kompatible Node-Image. Für den Artemis-Container dieselben Queue-Namen und Zugangsdaten setzen. Die lokalen Datenbanken werden dabei nicht automatisch in die Docker-Volumes übernommen.

## 10. Bekannte Grenzen und Prüfstatus

- Lernprojekt, keine produktionsreife Plattform. Keine Authentifizierung, TLS, Datenmigration, verteilte Transaktion oder vollständige Outbox. AFTER_COMMIT verhindert Publikation vor Commit, aber ein Broker-Ausfall danach kann zu Eventverlust führen. Der Consumer protokolliert nur; keine persistente Duplikaterkennung. Die Aktivitätsprüfung und lokale Speicherung sind nicht atomar über Servicegrenzen.
- Die Abhängigkeiten wurden nicht aktualisiert, damit die Musterlösung zum Kurs passt. Maven, Docker und Netzwerkzugriff auf Paketregistries fehlen in der Erstellungsumgebung; Node 22.16.0 ist für das vorhandene Angular-Lockfile zu alt. Deshalb wurde kein vollständiger Build, automatisierter Testlauf oder End-to-End-Test durchgeführt. Die mitgelieferten Tests sind ausführbare Testquellen, keine behaupteten Testergebnisse.
- Keine `node_modules`, `target`, `.angular`, `.git` oder generierten Artefakte. Abhängigkeiten werden lokal durch Maven/npm bezogen.

Statische Prüfung bei Erstellung: 45 Java-Dateien mit dem Java-21-Parser, 21 TypeScript-Dateien mit dem TypeScript-Parser sowie XML/JSON-Konfiguration und JavaScript-Syntax geprüft; lokale Imports auf vorhandene Dateien geprüft. Das ist keine Typprüfung oder Laufzeitvalidierung.
