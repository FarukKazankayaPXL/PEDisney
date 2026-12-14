# PE Disney API

## Inhoud

1. [Database: PostgreSQL in Docker](#database-postgresql-in-docker)
2. [Applicatie starten](#applicatie-starten)
3. [Endpoints](#endpoints)
4. [Testen en testdekking](#testen-en-testdekking)
5. [API testen met requests.http](#api-testen-met-requestshttp)
6. [Linter (Checkstyle)](#linter-checkstyle)
7. [Deployment in de cloud (Render)](#deployment-in-de-cloud-render)


## Database: PostgreSQL in Docker

De data staat in een **PostgreSQL**-database die in een **Docker-container** draait. De opzet volgt het voorbeeld uit de cursus (hoofdstuk 9, een database in Docker met `docker-compose.yml`).

**Vereiste:** Docker (Docker Desktop) is geïnstalleerd en draait.

### 1. De container starten

```
../pedisney-api/src/main/docker> docker compose up -d --wait
```

* `up` maakt en start de container `disney-db` uit `src/main/docker/docker-compose.yml` (image `postgres:16`, poort 5432).
* `-d` laat hem op de achtergrond draaien, `--wait` wacht tot PostgreSQL klaar is.

Controleren:

```
../pedisney-api/src/main/docker> docker compose ps                 (status moet "healthy" zijn)
../pedisney-api/src/main/docker> docker compose logs disney-db
```

### 2. Verbinding maken (application.properties)

In `src/main/resources/application.properties`:

```
spring.datasource.url=jdbc:postgresql://localhost:5432/disneydb
spring.datasource.username=user
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
```

Deze waarden komen overeen met de `environment` in `docker-compose.yml`:

| application.properties | docker-compose.yml |
|---|---|
| database `disneydb` in de URL | `POSTGRES_DB: 'disneydb'` |
| `spring.datasource.username=user` | `POSTGRES_USER: 'user'` |
| `spring.datasource.password=password` | `POSTGRES_PASSWORD: 'password'` |

`ddl-auto=update`: Hibernate maakt de tabellen `users` en `appearances` zelf aan bij het opstarten.
De driver is `org.postgresql:postgresql` in de `pom.xml`. H2 blijft enkel over voor de testen.

### 3. De database bekijken

IntelliJ of VS Code (Database Client): type *PostgreSQL*, host `localhost`, port `5432`, user `user`, password `password`, database `disneydb`. Of in de container zelf:

```
../pedisney-api/src/main/docker> docker compose exec disney-db psql -U user -d disneydb -c "select * from users;"
../pedisney-api/src/main/docker> docker compose exec disney-db psql -U user -d disneydb -c "select * from appearances;"
```

### 4. Stoppen en opnieuw beginnen

```
../pedisney-api/src/main/docker> docker compose stop          (stoppen, data blijft)
../pedisney-api/src/main/docker> docker compose start         (opnieuw starten)
../pedisney-api/src/main/docker> docker compose down -v       (container en data verwijderen)
```

Een **lege database** krijg je met `docker compose down -v` en daarna opnieuw `docker compose up -d --wait`.

## Applicatie starten

De database-container moet draaien (zie hierboven). Ga daarna terug naar de map `pedisney-api`:

```
../pedisney-api> mvn spring-boot:run          (of: de klasse PedisneyApiApplication runnen in IntelliJ)
```

Het volledige verloop: container starten, status controleren en de applicatie starten.

![Container starten en applicatie starten in de terminal](Images/Docker1.png)

| Wat | URL |
|---|---|
| API | http://localhost:8080/api |
| Swagger UI (inloggen via de pop-up van de browser) | http://localhost:8080/api/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/api/api-docs |

## Endpoints

Alle paden beginnen met het context-path `/api`. Inloggen gebeurt met **Basic Auth** (e-mailadres en wachtwoord).

| Methode | Pad | Uitleg | Inloggen |
|---|---|---|---|
| `POST` | `/users` | Nieuwe gebruiker registreren | Nee |
| `PUT` | `/users/{userId}` | E-mailadres en/of wachtwoord van je eigen account wijzigen (anders 403) | Ja |
| `GET` | `/users/stats` | Statistieken van de ingelogde gebruiker: aantal spottings, aantal verschillende figuren, gemiddelde tijd tussen spottings en meest gevonden figuur | Ja |
| `POST` | `/disney/appearance` | Een gespotte Disney-figuur registreren (aangevuld met data uit de Disney API) | Ja |
| `GET` | `/disney/appearance` | Alle appearances van alle gebruikers, gegroepeerd per figuur | Ja |
| `DELETE` | `/disney/appearance/{appearanceId}` | Een eigen appearance verwijderen (anders 403, een onbekend id geeft 404) | Ja |

## Testen en test coverage

### 1. Testen draaien

De testen staan los van de applicatie: je hoeft de applicatie niet te starten en Docker hoeft niet te draaien.

```
../pedisney-api> mvn test                (alle unit- en API-testen)
```

### 2. Test coverage meten met JaCoCo (enkel via de CLI)

JaCoCo meet welk deel van de code door de testen wordt uitgevoerd (code coverage). De plugin staat niet in de `pom.xml`: Maven haalt hem op bij het uitvoeren van dit commando, dus er hoeft niets geïnstalleerd of aangepast te worden.

```
../pedisney-api> mvn org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.12:report
```

Wat het commando doet:

1. `prepare-agent`: koppelt de JaCoCo-agent aan de testen, zodat bijgehouden wordt welke regels uitgevoerd worden.
2. `test`: draait alle testen (zoals `mvn test`).
3. `report`: zet de meetresultaten om in een HTML-rapport.

Het rapport staat daarna in `pedisney-api/target/site/jacoco/index.html`.

Resultaat:

![JaCoCo-rapport](Images/jacocoCoverage.png)

## API testen met requests.http

In de hoofdmap staat het bestand `requests.http` met 36 voorbeeldrequests voor alle endpoints (2 gebruikers, 3 appearances), inclusief foutgevallen. Onder elke request staat een regel `# Verwacht:` met de verwachte statuscode en het resultaat.

* **VS Code:** installeer de extensie *REST Client*, open `requests.http` en klik op *Send Request* boven een request.
* **IntelliJ:** open het bestand en klik op het groene pijltje naast een request.
* Start eerst de applicatie en begin met een lege database, zodat de ids kloppen (alice = userId 1, bob = userId 2).
* Voer de requests van boven naar onder uit. Pas bovenaan `@host` aan om de gedeployde versie op Render te testen.

## Linter (Checkstyle)

Voor "linter of code analysis tool" is Checkstyle toegevoegd (`maven-checkstyle-plugin` in de `pom.xml`, regels in `checkstyle.xml`: naamgeving, ongebruikte imports, accolades, regel- en methodelengte).

```
../pedisney-api> mvn checkstyle:check
```

### Een stijlfout simuleren

Om te tonen dat de linter werkt, kan je tijdelijk een van de regels overtreden (bv. in `PedisneyApiApplication.java`) en daarna `mvn checkstyle:check` uitvoeren. Elke overtreding laat de build falen.

1. **Ongebruikte import** (`UnusedImports`)
   ```java
   import java.util.List;   // wordt nergens gebruikt
   ```

2. **Geen accolades bij een `if`** (`NeedBraces`)
   ```java
   if (args.length > 0) System.out.println("args");
   ```

3. **Foute naam voor een lokale variabele** (`LocalVariableName`)
   ```java
   int My_Variable = 5;
   ```

4. **Kleine letter `l` na een long** (`UpperEll`)
   ```java
   long x = 10l;   // moet 10L zijn
   ```

5. **Star import** (`AvoidStarImport`)
   ```java
   import java.util.*;
   ```

Verwachte uitvoer (voorbeeld):

```
[WARNING] src\main\java\...\PedisneyApiApplication.java:[3,8] (imports) UnusedImports: Unused import - java.util.List.
[ERROR] BUILD FAILURE ... You have 1 Checkstyle violations.
```

## Deployment in de cloud (Render)

De applicatie draait op **Render** (gratis plan). Link naar de live versie: **https://pedisney.onrender.com/api/swagger-ui.html**

Het gratis plan slaapt na 15 minuten zonder verkeer, de eerste aanvraag daarna duurt ongeveer 1 minuut.

### Hoe het gedeployed is

1. De code staat op GitHub (https://github.com/FarukKazankayaPXL/PEDisney). In de hoofdmap staat een `Dockerfile` die de applicatie bouwt (Maven) en start (Java 21).
2. Op Render is een **PostgreSQL**-database aangemaakt (plan *Free*, regio Frankfurt).

   ![PostgreSQL-database aanmaken op Render](Images/databaseCreation.png)

3. Op Render is een **Web Service** aangemaakt (taal *Docker*, plan *Free*, dezelfde regio) gekoppeld aan de GitHub-repository.

   ![Web Service aanmaken op Render](Images/webService1.png)

4. Bij de web service zijn drie omgevingsvariabelen ingesteld. Die overschrijven de waarden uit `application.properties`:

   | Variabele | Waarde |
   |---|---|
   | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://<interne hostnaam>:5432/<databasenaam>` |
   | `SPRING_DATASOURCE_USERNAME` | de gebruiker van de Render-database |
   | `SPRING_DATASOURCE_PASSWORD` | het wachtwoord van de Render-database |

   ![Omgevingsvariabelen van de Web Service](Images/webService2.png)

5. Render bouwt de Docker-image bij elke push naar GitHub en start de applicatie opnieuw.

   ![Geslaagde deployment op Render](Images/deployment.png)

### Live gebruiken


* Swagger UI: https://pedisney.onrender.com/api/swagger-ui.html
* Registreren: `POST https://pedisney.onrender.com/api/users`
* De andere endpoints (zie [Endpoints](#endpoints)) vragen Basic Auth (e-mailadres en wachtwoord), net als lokaal.
