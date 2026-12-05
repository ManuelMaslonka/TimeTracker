# Jira Worklog Tracker pre IntelliJ IDEA

Plugin zobrazuje vlastné worklogy z Jira Cloud. Voliteľná karta **Progres**
zobrazuje fázu a kroky úloh z lokálneho priečinka.

## Inštalácia

1. S JDK 25 spusti `./gradlew clean test buildPlugin verifyPlugin`.
   Gradle stiahne IntelliJ IDEA 2026.3.1 potrebnú na zostavenie a overenie.
2. V IDEA 2026.3 vyber **Settings → Plugins → ⚙ → Install Plugin from Disk**
   a vyber `build/distributions/jira-worklog-tracker.zip`.
3. Panel nájdeš cez **View → Tool Windows → Jira Worklog Tracker**.
   Ak máš nainštalovaný starší plugin **RIS Tasks**, môžeš ho vypnúť alebo
   odinštalovať. IDEA ich eviduje pod odlišnými ID.

## GitHub a vydávanie

Zdrojový repozitár obsahuje Gradle Wrapper aj workflow
[`.github/workflows/marketplace.yml`](.github/workflows/marketplace.yml).
Commitni zdrojové zmeny a pošli ich na GitHub. `build/`, cache Gradle a
lokálne súbory IDEA ostávajú mimo verziovania. Názov pluginu v Marketplace
je **Jira Worklog Tracker**. Určuje ho `plugin.xml`.

V **Actions → Build and publish Jira Worklog Tracker → Run workflow**
si môžeš overiť build a stiahnuť inštalačný ZIP z **Artifacts**.
Ručné spustenie a pull requesty zostavujú a testujú plugin na Linuxe
a Windowse. Linuxový build spúšťa aj Plugin Verifier a priloží inštalačný ZIP.

### Prvé vydanie

Prvú verziu JetBrains vyžaduje nahrať ručne cez [Upload plugin](https://plugins.jetbrains.com/plugin/add).
Použi `build/distributions/jira-worklog-tracker.zip` alebo ZIP z GitHub Actions.
Vyber bezplatnú distribúciu, uveď licenciu a odkaz na zdrojový repozitár. Po schválení založ v
[JetBrains Marketplace → My Tokens](https://plugins.jetbrains.com/author/me/tokens)
publikačný token. V GitHub repozitári ho pridaj cez **Settings → Secrets
and variables → Actions → New repository secret** s názvom
`JETBRAINS_MARKETPLACE_TOKEN`.

### Ďalšie vydania

Zvýš `<version>` v `resources/META-INF/plugin.xml`, commitni zmenu a pošli
tag s rovnakou verziou. Pre prvú ručne nahratú verziu tag na automatické
vydanie neposielaj, pretože táto verzia už bude v Marketplace.

```bash
git add resources/META-INF/plugin.xml
git commit -m "Release 1.8.5"
git push
git tag -a v1.8.5 -m "Release 1.8.5"
git push master v1.8.5
```

Pri pushi tagu workflow skontroluje jeho zhodu s verziou v deskriptore,
zostaví ZIP, otestuje ho a odošle na stabilný kanál JetBrains Marketplace.
Zverejnenie aktualizácie podlieha kontrole Marketplace. Repo obsahuje
zdrojové súbory a workflow. Vygenerovaný `build/` sa do Gitu nepridáva.

## Lokálny progres

V paneli **Výkaz práce** otvor **Nastavenia → Progres…**. Vyber priečinok obsahujúci
`<KEY>/state.json` a zaškrtni **Zobraziť kartu Progres**. Cestu môžeš zadať
aj ručne. Ak ju ešte nemáš nastavenú, predvyplní sa `RIS_TASKS_DIR`, ak
ju IDEA zdedila. Kartu môžeš z rovnakého dialógu opäť skryť.

Na karte **Progres** použi **+ Zapísať čas**. Formulár preberie kľúč
vybraného ticketu a predvyplní dnešný dátum. Kľúč môžeš zadať aj ručne.

## Výkaz práce

Na karte **Progres** použi **+ Zapísať čas**. Formulár preberie kľúč
vybraného ticketu a predvyplní dnešný dátum. Ak žiadny ticket nevyberieš,
kľúč môžeš zadať ručne.

Pri prvom otvorení **Výkazu práce** použi tlačidlo **Pripojiť Jiru…**
uprostred panela. Ak už máš uložené pripojenie, výkaz sa načíta automaticky.
Pripojenie zmeníš cez **Nastavenia → Pripojenie k Jire…**. Zadaj URL svojej Jira Cloud
inštancie (`https://<firma>.atlassian.net`), e-mail a bežný Atlassian API
token pre Basic Auth. Odkaz **Vytvoriť API token** v dialógu otvorí správu
tokenov v Atlassian účte. IDEA uloží poverenia do Password Safe a pri ďalšom spustení ich
použije automaticky. Pri rovnakom účte a URL môžeš v nastaveniach ponechať
pole tokenu prázdne. Stav **Token načítaný z Password Safe** potvrdzuje,
že IDEA ho našla. Ak má Password Safe nastavené ukladanie iba do pamäte,
zmeň režim v nastaveniach hesiel IDEA. Vyplň pole pri výmene tokenu alebo
zmene pripojenia. Karta načíta
vlastné dostupné worklogy po kliknutí na **Obnoviť** alebo po prepnutí týždňa.

Výkaz používa časové pásmo Europe/Bratislava. Týždenný pohľad predvolene
začína v pondelok, mesačný prvého dňa mesiaca. Cez **Začiatok…** môžeš
vybrať iný dátum v kalendári. **Tento týždeň** vyberie pondelok aktuálneho
týždňa a **Tento mesiac** prvý deň aktuálneho mesiaca podľa dátumu počítača. Šípky posúvajú rozsah po týždňoch alebo mesiacoch.
Tabuľka zobrazuje desatinné hodiny zaokrúhlené na dve miesta. Denné súčty
a súčet obdobia sú v hlavičke, takže ich vidíš aj pri posúvaní tabuľky.
Súčty sa počítajú zo sekúnd a presné trvanie zobrazí náhľad bunky.
Prepínač **Tabuľka / Časová os** mení zobrazenie rovnakého obdobia.
Časová os ukazuje denný súčet a bloky worklogov podľa začiatku v Jire.
Súbežné bloky sú vedľa seba. Klik na blok otvorí detail záznamov dňa.
Ťahaním po prázdnej ploche dňa označíš čas. Potiahnutím existujúceho bloku
zmeníš jeho deň alebo začiatok a zachováš trvanie. Spodným okrajom bloku,
ktorý končí v tom istom dni, zmeníš koniec. Ťahané časy sa prichytávajú na
najbližšiu štvrťhodinu. Po pustení myši sa otvorí formulár s predvyplnenými
časmi a zmena sa odošle až po potvrdení. Tlačidlo **Vybrať…** najprv zobrazí tvoje priradené tickety. **Hľadať**
zobrazí výsledky podľa kľúča alebo názvu aj z ostatných dostupných ticketov.
Prázdne hľadanie obnoví zoznam priradených ticketov.

Klik na vyplnenú dennú bunku alebo **Enter** otvorí záznamy dňa vpravo.
Pri každom zázname môžeš zvoliť **Upraviť** alebo **Vymazať**. Opakovaný
klik na tú istú bunku panel zatvorí. Po podržaní kurzora nad
prázdnou bunkou sa zobrazí **+**. Klik alebo **Enter** v bunke otvorí nový
záznam s predvyplneným ticketom a dátumom. Môžeš použiť aj **+ Nový záznam**
v detaile alebo **+ Zapísať čas** na lište. Trvanie zadaj napríklad ako
`1h 30m`, `1H30M` alebo `45m` a potvrď odoslanie do Jiry.

Pri úprave plugin aktualizuje konkrétny worklog podľa ID a po úspechu obnoví
výkaz. Jira ponechá odhad času.
Aj z tabuľky môžeš zadať čas **Od / Do** alebo začiatok a trvanie. Pri
novom zázname z tabuľky je predvyplnený začiatok 12:00, ktorý môžeš zmeniť.
Ak je koniec skorší než začiatok, patrí do nasledujúceho dňa. Polnoc môžeš
zadať ako `24:00`. Zmazanie sa odošle až po potvrdení. Výkaz obsahuje záznamy dostupné cez Jira REST API a Jira index.


## Štruktúra zdrojov

- `domain` obsahuje obdobie, worklog, trvanie, súčty výkazu a stav lokálnej úlohy.
  Doména používa iba Java štandardnú knižnicu.
- `application` definuje rozhranie pre čítanie a zmeny výkazu.
- `infrastructure` implementuje Jira Cloud REST API a číta lokálne `state.json`.
- `ui` obsahuje IDEA tool window, tabuľku `WorklogTable`, detail dňa
  `DayEntriesPanel`, formuláre `WorklogDialogs` a voliteľný `ProgressPanel`.

Build spúšťa testy domény, test načítania lokálneho stavu, testy Jira adaptéra
so simulovanými odpoveďami a test zostavenia Swing panela. IDEA sa sťahuje
automaticky; Jira účet na testy netreba.

## Údaje a pripojenie

Plugin komunikuje s nakonfigurovanou Jira Cloud inštanciou cez HTTPS.
Používa e-mail a API token z IntelliJ Password Safe. Zmeny worklogov odosiela
po potvrdení používateľa. Priečinok pre voliteľný progres sa číta lokálne.
Plugin nemá vlastný backend ani analytickú telemetriu.
