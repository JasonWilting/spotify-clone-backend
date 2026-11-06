# Spotify Clone Backend

Spring Boot-backend voor de Spotify-clone. Het project gebruikt Java 21 en de Maven Wrapper.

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
