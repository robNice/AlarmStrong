# Hjælp

Alarmstrong (udtales “Al Armstrong”) styrer dit Alarmo-alarmsystem i Home Assistant: Se tilstanden, tilkobl, frakobl, og bliv advaret ved indgangsforsinkelse eller alarm. Appen taler direkte med din Home Assistant uden andre servere imellem.

[toc] Indhold

## Opsætning

Du skal bruge en Home Assistant, hvor Alarmo-integrationen er sat op. Alt andet klarer du i indstillingerne, som du åbner med tandhjulet øverst til højre. Ændringer gælder først, når du trykker på ”Gem”.

### Forbindelse til Home Assistant

![Fanen Forbindelse](settings_connection.webp)

- Home Assistant-URL: den adresse, du også åbner i webbrowseren, med http:// eller https:// og eventuelt porten.
- Langlivet adgangstoken: Opret det i Home Assistant i din profil under ”Sikkerhed”. Home Assistant viser det kun én gang, så kopiér det med det samme.
- ”Test forbindelsen” tjekker begge dele og fortæller, hvor mange Alarmo-paneler der blev fundet.
- (i) ved siden af felterne forklarer dem nærmere.

### Paneler og tema

![Fanen Visning](settings_display.webp)

- På fanen ”Visning” vælger du et lyst eller mørkt tema eller følger systemet.
- Nedenunder står Alarmo-panelerne. Et panel er enten et enkelt område eller masteren, som samler alle områder. Sæt flueben ved hvert panel, du vil styre.
- Træk et panel i håndtaget for at ændre rækkefølgen.
- Med blyanten giver du et panel dets eget navn og ikon. Navnet i Home Assistant ændres ikke. Når paneler tilføjes, omdøbes eller fjernes i Home Assistant, følger Alarmstrong selv med. Et panel uden flueben forbliver fravalgt.

## Brug af appen

### Oversigten

![Oversigt](main.webp)

- Hvert panel har et kort med sin tilstand: Grøn betyder frakoblet, blå tilkoblet, orange en forsinkelse og rød en alarm.
- Med knapperne vælger du tilstand. Du kan vælge de tilstande, der er sat op for panelet i Alarmo.
- Når systemet er tilkoblet, kan du skifte direkte til en anden tilstand. Under en nedtælling eller en alarm er der kun ”Frakobl”.
- Tryk på kortet for at åbne detaljesiden. Du kan også stryge til siden eller trykke på prikkerne nederst; farven viser hvert panels tilstand.
- Hvis du kun har valgt ét panel, ser du detaljesiden med det samme.

### Detaljesiden

![Detaljeside](detail.webp)

- Under tilstanden står panelets sensorer: om de er åbne eller lukkede, og i hvilke tilstande Alarmo overvåger dem.
- ”Seneste hændelser” folder historikken for de seneste 7 dage ud, med personens navn, hvis Alarmo kender det.

### Indtastning af kode

![Tastatur](code.webp)

Om der skal bruges en kode, bestemmer du i Alarmo, separat for tilkobling, frakobling og skift af tilstand. Alarmstrong spørger kun efter den, når Alarmo kræver det, og gemmer den aldrig.

### Åbne sensorer

![Besked om åbne sensorer](open_sensors.webp)

Hvis et åbent vindue eller en åben dør forhindrer tilkobling, viser appen, hvilke sensorer det drejer sig om. Luk dem, og prøv igen, eller tryk på ”Tilkobl alligevel”. Åbne sensorer overvåges så ikke. Alarmo kontrollerer sensorerne igen, når udgangsforsinkelsen slutter, så beskeden kan også først komme dér. Den vises kun på den enhed, du tilkoblede fra.

### Master og områder

Når et område udløser alarmen, udløses Alarmo-masteren også. Hvis du kun frakobler området, forbliver masteren udløst, så længe et andet område stadig er tilkoblet. Alarmstrong spørger så, om masteren også skal frakobles. På fanen ”Adfærd” kan du få det gjort automatisk. Når du frakobler masteren, frakobles altid alle områder.

## Indgangsforsinkelse og alarm

![Alarm i fuld skærm](alarm.webp)

- Hvis nogen går ind uden at frakoble, starter indgangsforsinkelsen. Telefonen advarer med lyd, vibration og nedtælling.
- Når alarmen går, ringer telefonen med sin egen lyd og viser alarmen over låseskærmen, hvis du ønsker det.
- Du kan slå lyden fra på telefonen. Alarmsystemet derhjemme fortsætter, indtil du frakobler det.

### Lyde og adfærd

![Fanen Adfærd](settings_behavior.webp)

- Advarsel og alarm har hver sin lyd, som du kan vælge og teste.
- ”Også på lydløs” afspiller lyden med lydstyrken for alarmer. I ”Forstyr ikke” skal alarmer være tilladt, for at det virker.
- ”Vis over låseskærmen” tænder skærmen, når alarmen går.

### Overvågning i baggrunden

For at advarsler og alarmer når frem, mens appen er lukket, holder Alarmstrong forbindelsen til Home Assistant åben. Android viser en lydløs, permanent notifikation for det. Tillad notifikationer, og slå batterioptimering fra for Alarmstrong, ellers kan en advarsel komme for sent. Din telefon skal kunne nå Home Assistant, også når du ikke er hjemme.

Stol ikke kun på telefonen: Uden netværk, med tomt batteri eller når den er slukket, kommer der ingen advarsel. Appen erstatter ikke en sirene.

## Deling af konfigurationen

![Fanen Del](settings_share.webp)

- ”Eksportér” gemmer adressen, tokenet og panelerne i en fil, krypteret med en adgangskode, du selv vælger.
- ”Importér” indlæser filen på en anden enhed. Tryk bagefter på ”Gem”.
- Giv kun filen og adgangskoden til personer, der må styre dit alarmsystem. Alarmkoder er aldrig med.

## Widget

- Som widget kan et panel også styres fra startskærmen og, på telefoner der tilbyder widgets dér, fra låseskærmen. Tilføj en widget for hvert panel, du ønsker. Når du tilføjer den, vælger du også dens tema, kortets farve og dækkevne samt tekstfarven. Samsung-telefoner tilbyder den ikke på låseskærmen.
- For at tilføje en widget holder du fingeren på et tomt sted på startskærmen, vælger “Widgets” og derefter Alarmstrong.
- Hvis der ikke skal bruges en kode, og telefonen er låst, skal du låse den op, før widgetten frakobler eller skifter tilstand. Tilkobling virker med det samme.
- Hvis åbne sensorer forhindrer tilkobling, viser widgetten det. Tryk på beskeden for at se dem og eventuelt tilkoble alligevel.
- Når overvågning i baggrunden er slået til, er widgetten altid opdateret. Uden den viser den, hvornår tilstanden sidst var kendt, og kan opdateres med et tryk.

<!-- Watch app: not on Google Play yet
## Ur

![Alarmstrong på uret](watch.webp)

- Alarmstrong findes også til ure med Wear OS. Der er ikke noget at sætte op på uret: Forbindelsen og panelerne kommer fra telefonen.
- Du ser tilstanden og kan tilkoble og frakoble, med kode, hvis det kræves. Stryg til siden for at skifte panel.
- Hvis uret ikke selv kan nå Home Assistant, går alt gennem telefonen. Så viser det ”Via telefonen”.
- Indgangsforsinkelse og alarm vibrerer på dit håndled. Disse advarsler kommer fra telefonen, så overvågning i baggrunden skal være slået til dér. Når du slår lyden fra på uret eller telefonen, stopper begge.
-->

## Hvis noget ikke virker

- Ingen forbindelse: Tjek adressen og tokenet med ”Test forbindelsen”. Hvis det kun virker derhjemme, kan adressen ikke nås udefra.
- Intet panel fundet: Alarmo skal være installeret i Home Assistant med mindst én tilstand sat op.
- Advarsler kommer sent eller slet ikke: På fanen ”Adfærd” skal du tjekke overvågning i baggrunden, notifikationer og batterioptimering. Nogle producenter har ekstra strømsparefunktioner i Android-indstillingerne.
- ”Alarmo tillader ikke denne handling”: Koden gælder ikke for denne handling, eller tilstanden er ikke sat op for panelet.

## Privatliv

Alarmstrong indsamler ingen data og indeholder ingen reklamer. Tokenet gemmes krypteret på din enhed, og alarmkoder gemmes aldrig. Åbn den fulde politik med ”Privatlivspolitik” nederst i indstillingerne.
