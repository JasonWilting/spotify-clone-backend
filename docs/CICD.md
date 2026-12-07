# CI/CD voor lokaal gebruik

De applicatie blijft op je eigen computer draaien. CI/CD heeft daarvoor twee onderdelen: GitHub controleert codewijzigingen automatisch en zet een gecontroleerd Docker-image klaar; jij kiest wanneer je die versie lokaal start. Er is geen hosting, Dokploy, SSH-server of automatische uitrol naar jouw computer nodig.

## Wat de pipeline doet

Bij iedere push en pull request start **Backend CI**:

1. **Build, tests and quality** voert met Java 21 een schone Maven-build uit, inclusief Checkstyle, unit tests en bestaande integratietests. Het testprofiel gebruikt H2 in het geheugen. Hibernate slaat daar testgegevens op; je lokale SQL Server en accounts worden niet geraakt. De unit tests controleren de playlistregels zonder database.
2. **Docker and SQL Server integration** bouwt de backendcontainer en start een afzonderlijke SQL Server 2022 met een tijdelijke database. De API-test registreert een account, maakt een playlist en controleert na opnieuw inloggen of deze via Hibernate opgeslagen is. De teststack heeft geen toegang tot je lokale databasevolume. Spotify-gegevens zijn niet nodig.
3. Alleen na een geslaagde push naar `main` wordt dat geteste image gepubliceerd in GitHub Container Registry (GHCR). De tag bevat de commit: `sha-<commit>`. De run-samenvatting geeft daarnaast de vaste digest `sha256:...`, waarmee je precies die versie kunt kiezen.

Wanneer een controle faalt, wordt geen image gepubliceerd. Testverslagen staan bij de run onder **Artifacts → test-reports**. De kwaliteitscontrole begint met ongebruikte imports en Java-bestandsnamen; dit is geen volledige analyse van de codekwaliteit.

De frontend wordt nog lokaal gebouwd met de bestaande Compose-configuratie. Deze pipeline hoort bij de backendrepository.

## Eerste keer instellen

1. Commit de wijzigingen op branch `CICD` en push die naar GitHub. Kijk onder **Actions → Backend CI** of beide jobs slagen.
2. Open een pull request naar `main`. Stel bij repository **Settings → Rules → Rulesets** of **Branches** in dat `main` een pull request en geslaagde statuschecks vereist: **Build, tests and quality** en **Docker and SQL Server integration**. Laat de workflow eerst eenmaal lopen om de checks te kunnen selecteren. Reviewvereisten moeten passen bij je werkwijze; verplichte goedkeuring door iemand anders is bij een soloproject niet altijd praktisch.
3. Merge na controle. De run op `main` maakt het registry-image. GitHub levert hiervoor automatisch `GITHUB_TOKEN`; je hoeft geen registry-secret toe te voegen. Wanneer de package al bestaat, geef deze repository schrijftoegang op die package.
4. Is de GHCR-package privé, log dan op je eigen computer in op `ghcr.io` met een account/token dat `read:packages` heeft. Gebruik `docker login ghcr.io -u <gebruikersnaam> --password-stdin` en voer het token via stdin in. Zet tokens niet in Git of scripts. Bij een publieke package is inloggen voor ophalen niet nodig.

## Een gecontroleerde versie lokaal gebruiken

Start eerst de volledige app zoals beschreven in [DOCKER.md](../DOCKER.md). Gebruik je bestaande `.env`, frontend en SQL Server-volume. Houd bij een bestaande database hetzelfde `DB_PASSWORD`.

Open de geslaagde **Backend CI**-run op `main`. Kopieer de digest uit de samenvatting en voer in de backendmap uit:

```powershell
.\Update-Backend.ps1 -Digest 'sha256:<de 64 tekens uit de run>'
```

Dit is jouw handmatige releasebeslissing. Het script haalt het image op en start de backend met `compose.yaml` plus `compose.release.yaml`, zonder de backend opnieuw te bouwen. De healthcheck moet slagen. De frontend wordt niet vervangen en het bestaande databasevolume wordt hergebruikt. Een draaiende backendcontainer wordt hiervoor vervangen, waardoor actieve sessies kunnen vervallen.

Het lokale script controleert het formaat van de digest, niet of die uit een geslaagde CI-run komt. Kies daarom een digest uit die run. Dit is Continuous Delivery met een handmatige lokale uitrol. De pipeline past je computer niet automatisch aan.

## Terugzetten en verder ontwikkelen

Voor een oudere backendversie voer je hetzelfde script uit met de eerder gepubliceerde digest. Er is geen automatische rollback. Hibernate gebruikt momenteel `ddl-auto=update`; een oud image herstelt geen databasewijzigingen. Maak voor wijzigingen aan entiteiten een databaseback-up en controleer of de oude versie nog bij het schema past.

Om weer je lokale broncode te gebruiken:

```powershell
docker compose up -d --build --wait backend
```

Dit gebruikt alleen de oorspronkelijke `compose.yaml`. Voor de volledige app blijft `docker compose up -d --build --wait` beschikbaar. Verwijder het databasevolume niet om een backendupdate uit te voeren.

## Lokaal de controles uitvoeren

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress clean verify
```

Dit gebruikt het testprofiel met H2 en vereist geen draaiende SQL Server. De GitHub-pipeline controleert daarnaast de container met echte SQL Server. H2-tests alleen garanderen niet dat SQL Server-specifieke queries en locking hetzelfde werken.

De tijdelijke containercontrole kun je apart draaien met Docker Desktop in Linux-modus. Gebruik een eigen projectnaam en tijdelijk wachtwoord; gebruik hiervoor niet je lokale `DB_PASSWORD`:

```powershell
$env:CI_DB_PASSWORD = 'Ci-Only-Sql2026!Temp'
docker compose -p spotify-backend-ci -f compose.ci.yaml up -d --build --wait --wait-timeout 240
# API: http://localhost:18080; scripts/smoke-test.sh vereist Bash, curl en jq.
docker compose -p spotify-backend-ci -f compose.ci.yaml down --volumes
Remove-Item Env:CI_DB_PASSWORD
```

De `down --volumes` hierboven hoort alleen bij deze aparte teststack. Pas dit commando niet toe op je normale stack met gebruikersgegevens.

Bronnen: [GitHub-images publiceren](https://docs.github.com/en/actions/tutorials/publish-packages/publish-docker-images), [Docker Compose pull](https://docs.docker.com/reference/cli/docker/compose/pull/) en [Docker Compose up](https://docs.docker.com/reference/cli/docker/compose/up/).
