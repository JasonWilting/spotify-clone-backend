# De volledige applicatie starten

De Compose-configuratie staat in de backendrepository. Frontend, backend en SQL Server draaien samen. Een korte initialisatietaak maakt de database aan voordat de backend start.

## Eenmalig instellen

1. Installeer en start Docker Desktop met Linux-containers.
2. Clone de backend en frontend. Standaard verwacht Compose de frontend in de map `../spotify-clone-frontend` naast de backend. Stel `FRONTEND_PATH` in `.env` in wanneer de frontend ergens anders staat.
3. Kopieer `.env.example` naar `.env` en vul een sterk `DB_PASSWORD`, `SPOTIFY_CLIENT_ID` en `SPOTIFY_CLIENT_SECRET` in. In de huidige werkmap zijn deze lokale waarden al ingevuld. Houd bij een bestaand SQL Server-volume hetzelfde databasewachtwoord aan.

## Starten en stoppen

Voer vanuit de backendmap uit:

```powershell
docker compose up -d --build --wait
```

Open [de applicatie](http://localhost:3000). Registreren, inloggen, zoeken en likes lopen via de frontend. Next.js stuurt `/api/...` intern door naar de backend. Spring Boot gebruikt de interne SQL Server-verbinding. Spotify vereist een internetverbinding en geldige API-gegevens.

Stoppen kan met `docker compose stop`. Opnieuw starten kan met `docker compose up -d --wait`. Na codewijzigingen gebruik je opnieuw `--build`. Bekijk de status met `docker compose ps` en logs met `docker compose logs --tail 100 backend frontend`.

De database staat in het volume `spotify-clone_mssql-data`. Ook `docker compose down` bewaart het volume. `docker compose down -v` verwijdert de databasegegevens.

## SSMS en lokale ontwikkeling

SSMS kan verbinden met `tcp:127.0.0.1,1433`, gebruiker `sa`, het wachtwoord uit `.env` en database `spotify_clone`. Vertrouw het servercertificaat voor deze lokale container.

Voor ontwikkeling in IntelliJ kun je de Docker-apps stoppen met `docker compose stop frontend backend`. Gebruik `Start-Database.ps1` om alleen SQL Server te starten. Start daarna de backend in IntelliJ en de frontend met `npm.cmd run dev`.

De frontendproxy gebruikt lokaal `http://localhost:8080` als backend. Met `BACKEND_URL` in de frontendomgeving kun je dat serveradres wijzigen. Gebruik `NEXT_PUBLIC_BACKEND_URL` alleen wanneer de browser rechtstreeks een backend moet aanroepen.

## Andere poort of domein

Stel voor een andere lokale frontendpoort zowel `FRONTEND_PORT` als `FRONTEND_ORIGIN` in. Voor poort 3001 is de origin `http://localhost:3001`. Bouw en start daarna opnieuw.

Voor HTTPS-hosting stel je `FRONTEND_ORIGIN` in op je publieke origin en `SESSION_COOKIE_SECURE=true`. De Compose-poorten zijn in deze lokale configuratie aan `127.0.0.1` gekoppeld. Bij Dokploy moet de domeinrouter de frontend op containerpoort 3000 bereiken. Beide bronrepositories moeten beschikbaar zijn op de buildserver of als vooraf gebouwde images worden aangeboden.
