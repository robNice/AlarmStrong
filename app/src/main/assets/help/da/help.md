# Hjælp

Alarmstrong (udtales “Al Armstrong”) styrer dit Alarmo-alarmsystem i Home Assistant. Appen viser dig systemets tilstand, og du kan tilkoble og frakoble det. Telefonen advarer dig, når en indgangsforsinkelse starter, eller alarmen går. Til det opretter appen forbindelse direkte til din Home Assistant og bruger ingen andre servere.

[toc] Indhold

## Opsætning

Du skal bruge en Home Assistant, hvor Alarmo-integrationen er sat op. Alt andet klarer du i indstillingerne, som du åbner med tandhjulet øverst til højre. Ændringer gælder først, når du trykker på ”Gem”.

### Forbindelse til Home Assistant

![Fanen Forbindelse](settings_connection.webp)

- Home Assistant-URL: den adresse, du også åbner i webbrowseren, med http:// eller https:// og eventuelt porten.
- Langlivet adgangstoken: Opret det i Home Assistant i din profil under ”Sikkerhed”. Kopiér det med det samme, for Home Assistant viser det kun én gang. Brugeren behøver ikke administratorrettigheder til det.
- ”Test forbindelsen” tjekker begge dele og fortæller, hvor mange Alarmo-paneler der blev fundet. Hvis du har ændret en af delene, tjekker appen også forbindelsen, når du trykker på ”Gem”, og gemmer først, når den virker.
- Du finder en nærmere forklaring på felterne bag (i) ved siden af dem.

### Paneler og tema

![Fanen Visning](settings_display.webp)

- På fanen ”Visning” vælger du et lyst eller mørkt tema eller følger systemet.
- Nedenunder står Alarmo-panelerne. Et panel er enten et enkelt område eller masteren, som samler alle områder. Sæt flueben ved hvert panel, du vil styre.
- Træk et panel i håndtaget for at ændre rækkefølgen.
- Med blyanten kan du give et panel dets eget navn og ikon. Navnet i Home Assistant ændres ikke. Når paneler tilføjes, omdøbes eller fjernes i Home Assistant, overtager Alarmstrong selv ændringen. Et panel uden flueben forbliver fravalgt.

## Brug af appen

### Oversigten

![Oversigt](main.webp)

- Hvert panel har et kort, hvor farven viser tilstanden. Grøn betyder frakoblet, og blå betyder tilkoblet, mens orange står for en forsinkelse og rød for en alarm.
- Brug knapperne til at vælge en af de tilstande, der er sat op for panelet i Alarmo.
- Når systemet er tilkoblet, kan du skifte direkte til en anden tilstand. Under en nedtælling eller en alarm er der kun ”Frakobl”.
- Tryk på kortet for at åbne detaljesiden. Du kan også stryge til siden eller trykke på prikkerne nederst, som også viser hvert panels tilstand med en farve.
- Hvis du kun har valgt ét panel, ser du detaljesiden med det samme.

### Detaljesiden

![Detaljeside](detail.webp)

- Under tilstanden finder du panelets sensorer. Du kan se, om de er åbne eller lukkede, og i hvilke tilstande Alarmo overvåger dem.
- ”Seneste hændelser” folder historikken for de seneste 7 dage ud. Hvis Alarmo ved, hvem der har betjent systemet, vises navnet også.

### Sensorer i historikken

”Seneste hændelser” viser, hvornår et panel blev tilkoblet eller frakoblet, og hvornår der var alarm. Ved en alarm vises også den sensor, der udløste den. Du kan også slå den detaljerede historik for enkelte sensorer til. Så kan du for eksempel også se, hvornår en dør blev åbnet og lukket, eller hvornår der blev registreret bevægelse. Som standard er det slået fra. Du slår det til for hver ønsket sensor med en label i Home Assistant:

- Åbn ”Indstillinger > Områder, labels og zoner” i Home Assistant, og opret en label, der hedder præcis ”Alarmstrong History”.
- Åbn sensoren, og tilføj denne label i dens indstillinger. Den skal sidde på selve entiteten, fordi en label på enheden ikke tæller.
- Appen overtager ændringen med det samme og viser sensoren på alle telefoner, der bruger denne Home Assistant. Hvis du fjerner labelen, forsvinder sensoren fra historikken igen.
- Hvis en sensor er oprettet i YAML uden ”unique_id”, kan Home Assistant ikke give den en label. Tilføj i så fald først et ”unique_id”.
- Home Assistant selv registrerer fortsat alle sensorer, uanset hvad appen viser. Hvis du ikke ønsker det, kan du udelukke dem fra registreringen i Home Assistant.

### Indtastning af kode

![Tastatur](code.webp)

I Alarmo bestemmer du, om der skal bruges en kode til at tilkoble, frakoble eller skifte tilstand. Alarmstrong spørger kun efter den, når Alarmo kræver det. Koden gemmes ikke.

### Åbne sensorer

![Besked om åbne sensorer](open_sensors.webp)

Hvis et åbent vindue eller en åben dør forhindrer tilkobling, viser appen dig, hvilke sensorer det drejer sig om. Du kan lukke dem og prøve igen eller trykke på ”Tilkobl alligevel”. I så fald overvåges de åbne sensorer ikke. Alarmo kontrollerer sensorerne igen, når udgangsforsinkelsen slutter, og derfor kommer beskeden måske først på det tidspunkt. Den vises kun på den enhed, du tilkoblede fra.

### Master og områder

Når et område udløser en alarm, udløses Alarmo-masteren altid også. Hvis du derefter kun frakobler området, forbliver masteren udløst, så længe et andet område stadig er tilkoblet. I det tilfælde spørger Alarmstrong, om du også vil frakoble masteren. Med en indstilling på fanen ”Adfærd” kan du få det gjort automatisk. Når du frakobler masteren, frakobles alle områder samtidig.

## Indgangsforsinkelse og alarm

![Alarm i fuld skærm](alarm.webp)

- Hvis nogen går ind i huset, mens systemet er tilkoblet, starter indgangsforsinkelsen. Telefonen afspiller så en advarselslyd, vibrerer og viser en nedtælling.
- Når alarmen går, ringer telefonen med en særskilt lyd. Hvis du ønsker det, vises alarmen også over låseskærmen. Du kan også slå det til for indgangsforsinkelsen og dens nedtælling.
- Du kan slå lyden fra på telefonen. Alarmen derhjemme fortsætter dog, indtil du frakobler systemet.

### Lyde og adfærd

![Fanen Adfærd](settings_behavior.webp)

- Du kan vælge og teste hver sin lyd til advarslen og alarmen.
- ”Også på lydløs” afspiller lyden med lydstyrken for alarmer. I ”Forstyr ikke” skal alarmer være tilladt, for at det virker.
- ”Vis over låseskærmen” tænder skærmen under indgangsforsinkelsen, eller når alarmen går. Du kan indstille det separat for hvert af de to tilfælde.

### Overvågning i baggrunden

For at advarsler og alarmer når frem, mens appen er lukket, holder Alarmstrong forbindelsen til Home Assistant åben. Android viser en lydløs, permanent notifikation for det. For at ingen advarsel kommer for sent, bør du tillade notifikationer og slå batterioptimering fra for Alarmstrong. Din telefon skal også kunne nå Home Assistant, når du ikke er hjemme.

Stol ikke på telefonen alene. Hvis den ikke har netværk, batteriet er tomt, eller den er slukket, får du ingen advarsel. Appen kan derfor ikke erstatte en sirene.

## Deling af konfigurationen

![Fanen Del](settings_share.webp)

- ”Eksportér” gemmer adressen, tokenet og panelerne i en fil, der er krypteret med en adgangskode, du selv vælger.
- ”Importér” indlæser filen på en anden enhed. Tryk bagefter på ”Gem”.
- Giv kun filen og adgangskoden til personer, der må styre dit alarmsystem. Dine alarmkoder er ikke med i filen.

## Widget

- Med en widget kan du styre et panel direkte fra startskærmen. Hvis din telefon understøtter widgets på låseskærmen, kan du også bruge den dér. Det er ikke muligt på Samsung-telefoner. Du tilføjer en separat widget for hvert panel og kan vælge dens tema, tekstfarven samt kortets farve og dækkevne.
- For at tilføje en widget holder du fingeren på et tomt sted på startskærmen, vælger “Widgets” og derefter Alarmstrong.
- Hvis der ikke skal bruges en kode, og telefonen er låst, skal du låse den op, før du kan frakoble eller skifte tilstand med widgetten. Tilkobling virker også, mens telefonen er låst.
- Hvis åbne sensorer forhindrer tilkobling, viser widgetten en besked. Tryk på den for at se, hvilke sensorer det drejer sig om. Derfra kan du også tilkoble alligevel.
- Så længe overvågning i baggrunden er slået til, er widgetten altid opdateret. Ellers viser den, hvor gammel tilstanden er, og du kan trykke på den for at opdatere.

<!-- Watch app: not on Google Play yet
## Ur

![Alarmstrong på uret](watch.webp)

- Alarmstrong findes også til ure med Wear OS. Du behøver ikke at sætte noget op på uret, fordi det overtager forbindelsen og panelerne fra telefonen.
- Uret viser systemets tilstand, og du kan tilkoble og frakoble det derfra. Hvis der skal bruges en kode, indtaster du den på uret. Stryg til siden for at skifte panel.
- Hvis uret ikke selv kan nå Home Assistant, bruger det telefonens forbindelse og viser ”Via telefonen”.
- Uret vibrerer under en indgangsforsinkelse, og når alarmen går. Da disse advarsler kommer fra telefonen, skal overvågning i baggrunden være slået til dér. Hvis du slår lyden fra på den ene af de to enheder, bliver den anden også stille.
-->

## Hvis noget ikke virker

- Ingen forbindelse: Tjek adressen og tokenet med ”Test forbindelsen”. Hvis det kun virker derhjemme, kan adressen ikke nås udefra.
- Intet panel fundet: Alarmo skal være installeret i Home Assistant med mindst én tilstand sat op.
- Advarsler kommer sent eller slet ikke: På fanen ”Adfærd” skal du tjekke overvågning i baggrunden, notifikationer og batterioptimering. Nogle producenter har ekstra strømsparefunktioner i Android-indstillingerne.
- ”Alarmo tillader ikke denne handling”: Koden gælder ikke for denne handling, eller tilstanden er ikke sat op for panelet.

## Privatliv

Alarmstrong indsamler ingen data og indeholder ingen reklamer. Dit token gemmes krypteret på din enhed. Appen gemmer ikke alarmkoder. Du finder den fulde politik under ”Privatlivspolitik” nederst i indstillingerne.
