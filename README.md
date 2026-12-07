# Spotify Clone Backend

Spring Boot-backend voor de Spotify-clone. Het project gebruikt Java 21 en de Maven Wrapper.

## Volledige applicatie met Docker

Start vanuit deze map met `docker compose up -d --build --wait`. Frontend, backend en SQL Server draaien samen. Zie [DOCKER.md](DOCKER.md) voor instellingen en SSMS.

## Starten in IntelliJ IDEA

1. Kies **File → Open** en open de map met `pom.xml` als Maven-project.
2. Kies JDK 21 bij **File → Project Structure → Project SDK**.
3. Open `SpotifyCloneBackendApplication.java` en start de klasse via de groene knop naast `main`.
4. Open [de healthcheck](http://localhost:8080/actuator/health). Bij een geslaagde start krijg je `{"status":"UP"}`.

In PowerShell kun je de backend starten met `.\mvnw.cmd spring-boot:run` en testen met `.\mvnw.cmd test`.

## Nummers zoeken

Voeg bij **Run → Edit Configurations → Environment variables** de variabelen `SPOTIFY_CLIENT_ID` en `SPOTIFY_CLIENT_SECRET` toe met de waarden uit het [Spotify Developer Dashboard](https://developer.spotify.com/dashboard). Herstart daarna de backend.

Probeer [zoeken op Daft Punk](http://localhost:8080/api/tracks/search?q=Daft%20Punk). Dit endpoint geeft maximaal tien resultaten voor de Nederlandse markt terug. De backend vraagt zelf een Spotify-token aan en geeft de catalogusgegevens als JSON door.

De frontend mag standaard aanvragen sturen vanaf `http://localhost:3000`. Stel `FRONTEND_ORIGIN` in de runconfiguratie in als je Next.js-app op een ander adres draait.

## Database en projectstructuur

De applicatie gebruikt Microsoft SQL Server 2022 via Docker en Hibernate ORM. De bestaande H2-integratietests draaien in het geheugen.

1. Start Docker Desktop met Linux-containers.
2. Kopieer bij een nieuwe clone `.env.example` naar `.env` en kies een sterk wachtwoord voor `DB_PASSWORD`. In de oorspronkelijke werkmap is al een lokaal wachtwoord aangemaakt.
3. Voer vanuit de backendmap `powershell -ExecutionPolicy Bypass -File .\Start-Database.ps1` uit. Dit start SQL Server en maakt `spotify_clone` aan. Een Docker-volume bewaart de database bij containerherstarts.
4. Zet in de IntelliJ-runconfiguratie `DB_PASSWORD` op de waarde uit `.env`. De overige standaardwaarden zijn server `localhost:1433`, database `spotify_clone` en gebruikersnaam `sa`. Spring Boot leest het bestand `.env` niet automatisch.
5. Herlaad Maven en start de backend. Hibernate maakt de tabellen aan.

In SSMS kies je **Database Engine**, server **localhost,1433**, **SQL Server Authentication**, gebruiker **sa** en het wachtwoord uit `.env`. Schakel voor deze lokale container **Trust server certificate** in. Open daarna **Databases → spotify_clone → Tables**.

`DB_URL` en `DB_USERNAME` kunnen de standaardverbinding overschrijven. De lokale JDBC-URL gebruikt TLS met `trustServerCertificate=true` voor het zelfondertekende containercertificaat. Gebruik voor een externe server een eigen `DB_URL` met certificaatvalidatie.

De bestaande accounts en persoonlijke likes zijn in deze werkmap overgezet naar SQL Server. Het eerdere H2-bestand staat in `data/spotify-clone.mv.db`.
De Java-packages staan onder `nl.spotifyclone.backend`.

| Package | Verantwoordelijkheid |
| --- | --- |
| `controller` | HTTP-endpoints en validatie van requestparameters |
| `service` | Logica van de applicatie, zoals het normaliseren van zoektermen |
| `client` | HTTP-verkeer met Spotify, inclusief tokenbeheer |
| `client.dto` | Gegevens die de Spotify-client ontvangt, zoals het tokenantwoord |
| `model` | JPA-entiteiten voor playlists en gelikete nummers |
| `repository` | Spring Data-interfaces voor databasebewerkingen |

`PlaylistRepository` kan playlists opslaan en ophalen.

## Playlists maken

Open na het inloggen **Playlists** en vul een naam van 1 tot 255 tekens in. De nieuwe lege playlist verschijnt bovenaan je persoonlijke overzicht en blijft na herladen beschikbaar.

- `POST /api/playlists` met JSON `{ "name": "Onderweg" }` maakt een playlist voor het ingelogde account en geeft `201` met ID en naam terug.
- `GET /api/playlists` geeft alleen de eigen playlists terug, nieuwste eerst.
- Beide endpoints vereisen een geldige sessiecookie. De backend bepaalt de eigenaar; ongeldige namen geven `400`.

De implementatie gebruikt `CreatePlaylistUseCase` en `ListPlaylistsUseCase`. Zie [de use cases](docs/playlist-use-cases.md) voor de scenario’s en opslag van bestaande playlists zonder eigenaar.

## Gelikete nummers

Klik in de zoekresultaten op **Like**. Onder **Gelikete nummers** staan de opgeslagen nummers, met de nieuwste bovenaan. Via **Unlike** in het overzicht of de zoekresultaten verwijder je een nummer uit je lijst. De browser bewaart een willekeurige bibliotheeksleutel lokaal en stuurt die mee als `X-Library-Id`. Gebruik hetzelfde browserprofiel en frontendadres om na een herstart dezelfde bibliotheek terug te zien.

- `PUT /api/liked-tracks/{spotifyId}` slaat een Spotify-ID op. Herhaalde verzoeken leveren één like op.
- `DELETE /api/liked-tracks/{spotifyId}` verwijdert de like uit de betreffende bibliotheek. Ook als de like al weg is geeft het endpoint `204 No Content` terug.
- `GET /api/liked-tracks` geeft de opgeslagen Spotify-ID's terug.
- `GET /api/tracks/{spotifyId}` haalt de titel, artiest en cover op uit Spotify. De database bewaart de bibliotheeksleutel en track-ID.

## CI/CD voor lokaal gebruik

GitHub Actions controleert wijzigingen en publiceert na een geslaagde merge naar main een backendimage. Je kiest zelf wanneer je die versie lokaal start. Zie [CI/CD instellen en lokaal gebruiken](docs/CICD.md).
