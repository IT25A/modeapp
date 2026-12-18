# Kleiderschrank App
## Project Structure
- frontend/: React application
- backend/: Spring Boot application
- infrastructure/: Docker config
- docs/: optional für Dokumentation (mal sehen ob wir das benutzen wollen)
## Getting Started
### Start DB

docker compose -f infrastructure/docker/docker-compose.yml up -d

### Start Backend 
#### Linux
cd backend
./mvnw spring-boot:run

#### Windows

cd backend
.\mvnw.cmd spring-boot:run

### Start Frontend

#### Linux
cd frontend
npm install
npm run dev

#### Windows

cd frontend
npm ci
npm run dev

### Farben
#641c34 nach Weiß
    #641c34
    #7f4152
    #996571
    #b38a93
    #cdb0b5
    #e6d7da
    #ffffff 

## Testbenutzer und Testdaten

Beim Start des Backends wird ein Testbenutzer mit vorbereiteten
Kleidungsstücken automatisch angelegt.

### Zugangsdaten

- E-Mail: testuser@test.de
- Passwort: Test12345


Eine zusätzliche Registrierung ist für den Testzugang nicht erforderlich.

Alternativ können Benutzer ein eigenes Konto registrieren.
Dieses besitzt zunächst einen leeren Kleiderschrank.


