# NightMT Tutorial – Class uitleg in volgorde

Hieronder staat elke Java-class uitgelegd in een logische volgorde van hoe de plugin werkt tijdens runtime.

## 1) `NightMTTut`
**Rol:** hoofdklasse van de plugin (`JavaPlugin`).

- Startpunt van de plugin via `onEnable()`.
- Laadt/maakt alle YAML-configs (`config.yml`, `messages.yml`, `tutorial.yml`, `tutorialGedaan.yml`).
- Registreert command handler (`commands`) en listeners (`TutorialStartCommand`).
- Bevat helpers om configs te reloaden en op te slaan.
- Houdt een singleton bij via `getInstance()` en initialiseert `rewards`.

Kort: **deze class bootstrapt alles**.

## 2) `commands`
**Rol:** centrale command-router voor `/nightmttut`.

- Verwerkt subcommands zoals `start`, `reload`, `create`, `delete`, `reset`, `setloc`, `setdesc`, `list`, `save`, `remove`, `stop`.
- Controleert permissies per subcommand.
- Stuurt het echte werk door naar `TutorialManager` en `TutorialStartCommand`.

Kort: **ingang voor admin/speler commando’s**.

## 3) `TutorialManager`
**Rol:** beheert tutorial-data en bewerkingen op stappen.

- Leest/schrijft tutorial status (voltooid of niet).
- CRUD-achtige acties voor stappen in `tutorial.yml`:
  - tutorial aanmaken/verwijderen,
  - step-locatie instellen,
  - step-beschrijving instellen,
  - steps verwijderen/listen.
- Geeft stapgegevens terug (`getLocation`, `getDescription`, `getAllSteps`).
- Helpt met stoppen/resetten van een tutorialflow.

Kort: **de data/service-laag van de tutorial**.

## 4) `TutorialStartCommand`
**Rol:** runtime-flow van de tutorial voor spelers.

- Start tutorial met `startTutorial(player)`.
- Controleert regels: al voltooid, al bezig, retry gebruikt, etc.
- Teleporteert speler per stap en toont titles/berichten.
- Bevriest speler tijdens stappen (spectator + locatiecontrole).
- Rondt tutorial af en markeert in `tutorialGedaan.yml`.
- Reageert op quit/join events om vroegtijdig afbreken te loggen en één herkansing te regelen.

Kort: **de engine die de tutorial afspeelt**.

## 5) `rewards`
**Rol:** geeft beloning bij afronden.

- Leest reward-config (crate naam).
- Voert console command uit om key te geven.
- Stuurt bevestigingsbericht naar speler.

Kort: **post-tutorial reward-afhandeling**.

## 6) `NPC`
**Rol:** start-trigger via NPC interactie.

- Luistert naar rechterklik op een specifieke NPC-naam uit config.
- Doet checks (cooldown, voltooid, retry-lock).
- Toont uitleg/waarschuwing en start daarna automatisch `/nightmttut start`.

Kort: **gebruiksvriendelijke start via NPC in plaats van alleen command**.

---

## Snel overzicht van de flow
1. Plugin start via `NightMTTut`.
2. Speler start via `/nightmttut start` (`commands`) of via NPC (`NPC`).
3. `TutorialStartCommand` draait de stappen.
4. `TutorialManager` levert de stapdata.
5. Bij afronden geeft `rewards` de beloning.
