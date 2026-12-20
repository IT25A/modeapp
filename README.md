# Kleiderschrank App
## Projektstruktur

- `frontend/` – React, TypeScript und Vite
- `backend/` – Spring Boot
- `infrastructure/` – Docker-Konfiguration und PostgreSQL


## Getting Started
### 1. Start DB
Docker Desktop bzw. Docker Engine starten.

```
docker compose -f infrastructure/docker/docker-compose.yml up -d
```

### 2. Start Backend 
#### Linux
```
cd backend
./mvnw spring-boot:run
```


#### Windows
```
cd backend
.\mvnw.cmd spring-boot:run
```


### 3. Start Frontend

#### Linux
```
cd frontend
npm install
npm run dev
```


#### Windows
```
cd frontend
npm ci
npm run dev
```


### 4. Anwendung öffnen

http://localhost:5173

## Testbenutzer und Testdaten

Beim Start des Backends wird ein Testbenutzer mit vorbereiteten
Kleidungsstücken automatisch angelegt.

### Zugangsdaten
#### Testnutzer für die Kombinationen
| Zugangsdaten | Wert
| --- | --- |
|E-Mail |testuser@test.de|
| Passwort|Test12345|


Eine zusätzliche Registrierung ist für den Testzugang nicht erforderlich.

Alternativ können Benutzer ein eigenes Konto registrieren.
Dieses besitzt zunächst einen leeren Kleiderschrank.

#### Testnutzer mit Bildern
Um die Freundschaften und das Ausleihen zu testen, können folgende Nutzer verwendet werden. Die Bilder sind lizenzfrei von https://www.kaggle.com/datasets/jainaru/womens-fashion-image-dataset .


| Benutzer	| E-Mail	|Passwort |
| --- | --- | --- |
| Clara Hoffmann	| clara.hoffmann@test.de | 	ModeApp2026! |
| Emilia Wagner	| emilia.wagner@test.de	| ModeApp2026!| 
| Zoe Schneider	| zoe.schneider@test.de	| ModeApp2026!|
| Sophia Becker	| sophia.becker@test.de	| ModeApp2026!| 


## Backend-Tests

Die Backend-Tests wurden mit JUnit und Mockito umgesetzt.

### Alle Tests ausführen

**Windows:**

```
cd backend
.\mvnw.cmd clean test
```

**Linux:**

```
cd backend
mvn clean test
```

Für den vollständigen Testlauf muss die Datenbank verfügbar sein.

### Einzelne Testklassen ausführen

**Outfitkombinationen:**

```
.\mvnw.cmd test "-Dtest=CombinationServiceTest"
```

**Kleidungsstücke:**

```
.\mvnw.cmd test "-Dtest=ItemServiceTest"
```

**Benutzer und Authentifizierung:**

```
.\mvnw.cmd test "-Dtest=AuthServiceTest,UserServiceTest,CustomUserDetailsServiceTest"
```

### Code Coverage

Die Testabdeckung wird mithilfe von JaCoCo ermittelt.

Der HTML-Bericht befindet sich nach erfolgreicher Testausführung unter:

`backend/target/site/jacoco/index.html`

## Dokumentation

Die Architektur, technische Umsetzung und weitere Informationen
zum Projekt sind im GitHub Wiki dokumentiert.

[Zur Projektdokumentation](https://github.com/IT25A/modeapp/wiki)

### Code Coverage

Die Testabdeckung wird mithilfe von JaCoCo ermittelt.
Der HTML-Bericht befindet sich nach erfolgreicher Testausführung unter:

`backend/target/site/jacoco/index.html`
