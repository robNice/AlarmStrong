# Hjelp

Alarmstrong (uttales «Al Armstrong») styrer Alarmo-alarmsystemet ditt i Home Assistant: Se tilstanden, koble til, koble fra og bli varslet ved inngangsforsinkelse eller alarm. Appen snakker direkte med Home Assistant, uten andre servere imellom.

[toc] Innhold

## Oppsett

Du trenger Home Assistant med Alarmo-integrasjonen satt opp. Alt annet gjør du i innstillingene, som du åpner med tannhjulet øverst til høyre. Endringer gjelder først når du trykker på «Lagre».

### Forbindelse til Home Assistant

![Fanen Forbindelse](settings_connection.webp)

- Home Assistant-URL: adressen du også åpner i nettleseren, med http:// eller https:// og eventuelt porten.
- Langvarig tilgangstoken: Opprett det i Home Assistant i profilen din under «Sikkerhet». Home Assistant viser det bare én gang, så kopier det med en gang.
- «Test forbindelsen» sjekker begge deler og forteller deg hvor mange Alarmo-paneler som ble funnet.
- (i) ved siden av feltene forklarer dem nærmere.

### Paneler og tema

![Fanen Visning](settings_display.webp)

- I fanen «Visning» velger du lyst eller mørkt tema, eller følger systemet.
- Nedenfor står Alarmo-panelene. Et panel er enten et enkelt område eller masteren, som samler alle områder. Kryss av for hvert panel du vil styre.
- Dra et panel i håndtaket for å endre rekkefølgen.
- Med blyanten gir du et panel sitt eget navn og ikon. Navnet i Home Assistant endres ikke. Når paneler legges til, gis nytt navn eller fjernes i Home Assistant, følger Alarmstrong med av seg selv. Et panel du ikke har krysset av, forblir slik.

## Bruk av appen

### Oversikten

![Oversikt](main.webp)

- Hvert panel har et kort med tilstanden sin: Grønt betyr frakoblet, blått tilkoblet, oransje en forsinkelse og rødt en alarm.
- Med knappene velger du modus. Du får velge mellom de modusene som er satt opp for panelet i Alarmo.
- Når systemet er tilkoblet, kan du bytte direkte til en annen modus. Under en nedtelling eller en alarm finnes bare «Koble fra».
- Trykk på kortet for å åpne detaljsiden. Du kan også sveipe sidelengs eller trykke på prikkene nederst; fargen viser tilstanden til hvert panel.
- Hvis du bare har valgt ett panel, ser du detaljsiden med en gang.

### Detaljsiden

![Detaljside](detail.webp)

- Under tilstanden står sensorene til panelet: om de er åpne eller lukket, og i hvilke moduser Alarmo overvåker dem.
- «Siste hendelser» folder ut historikken for de siste 7 dagene, med navnet på personen hvis Alarmo kjenner det.

### Skrive inn kode

![Tastatur](code.webp)

Om det trengs en kode, bestemmer du i Alarmo, hver for seg for tilkobling, frakobling og bytte av modus. Alarmstrong spør bare etter den når Alarmo krever det, og lagrer den aldri.

### Åpne sensorer

![Melding om åpne sensorer](open_sensors.webp)

Hvis et åpent vindu eller en åpen dør hindrer tilkobling, viser appen hvilke sensorer det gjelder. Lukk dem og prøv igjen, eller trykk på «Koble til likevel». Åpne sensorer overvåkes da ikke. Alarmo sjekker sensorene på nytt når utgangsforsinkelsen er over, så meldingen kan også komme først da. Den vises bare på enheten du koblet til fra.

### Master og områder

Når et område utløser alarm, utløses også Alarmo-masteren. Hvis du bare kobler fra området, forblir masteren utløst så lenge et annet område fortsatt er tilkoblet. Alarmstrong spør da om masteren også skal kobles fra. I fanen «Oppførsel» kan du få dette gjort automatisk. Når du kobler fra masteren, kobles alltid alle områder fra.

## Inngangsforsinkelse og alarm

![Alarm i fullskjerm](alarm.webp)

- Hvis noen går inn uten å koble fra, starter inngangsforsinkelsen. Telefonen varsler med lyd, vibrasjon og nedtelling.
- Når alarmen går, ringer telefonen med sin egen lyd og viser alarmen over låseskjermen hvis du vil.
- Du kan slå av lyden på telefonen. Alarmsystemet hjemme fortsetter til du kobler det fra.

### Lyder og oppførsel

![Fanen Oppførsel](settings_behavior.webp)

- Varsel og alarm har hver sin lyd, som du kan velge og teste.
- «Også i lydløs modus» spiller av lyden med alarmvolumet. I «Ikke forstyrr» må alarmer være tillatt for at dette skal virke.
- «Vis over låseskjermen» slår på skjermen når alarmen går.

### Overvåking i bakgrunnen

For at varsler og alarmer skal komme frem mens appen er lukket, holder Alarmstrong forbindelsen til Home Assistant åpen. Android viser et stille, permanent varsel for dette. Tillat varsler og slå av batterioptimalisering for Alarmstrong, ellers kan et varsel komme for sent. Telefonen må kunne nå Home Assistant, også når du ikke er hjemme.

Ikke stol på telefonen alene: Uten nettverk, med tomt batteri eller når den er slått av, kommer det ikke noe varsel. Appen erstatter ikke en sirene.

## Deling av konfigurasjonen

![Fanen Del](settings_share.webp)

- «Eksporter» lagrer adressen, tokenet og panelene i en fil, kryptert med et passord du velger selv.
- «Importer» leser inn filen på en annen enhet. Trykk på «Lagre» etterpå.
- Gi bare filen og passordet til personer som får styre alarmsystemet ditt. Alarmkoder er aldri med.

## Widget

- Som widget kan et panel også styres fra startskjermen og, på telefoner som tilbyr widgeter der, fra låseskjermen. Legg til en widget for hvert panel du vil ha. Når du legger den til, velger du også tema, fargen og dekkevnen til kortet og tekstfargen. Samsung-telefoner tilbyr den ikke på låseskjermen.
- For å legge til en widget holder du fingeren på et tomt sted på startskjermen, velger «Widgeter» og deretter Alarmstrong.
- Hvis det ikke trengs en kode og telefonen er låst, må du låse den opp før widgeten kobler fra eller bytter modus. Tilkobling virker med en gang.
- Hvis åpne sensorer hindrer tilkobling, viser widgeten det. Trykk på meldingen for å se dem og eventuelt koble til likevel.
- Når overvåking i bakgrunnen er på, er widgeten alltid oppdatert. Uten den viser den når tilstanden sist var kjent, og kan oppdateres med et trykk.

<!-- Watch app: not on Google Play yet
## Klokke

![Alarmstrong på klokken](watch.webp)

- Alarmstrong finnes også for klokker med Wear OS. Det er ingenting å sette opp på klokken: Forbindelsen og panelene kommer fra telefonen.
- Du ser tilstanden og kan koble til og fra, med kode om nødvendig. Sveip sidelengs for å bytte panel.
- Hvis klokken ikke selv kan nå Home Assistant, går alt gjennom telefonen. Da viser den «Via telefonen».
- Inngangsforsinkelse og alarm vibrerer på håndleddet. Disse varslene kommer fra telefonen, så overvåking i bakgrunnen må være slått på der. Når du slår av lyden på klokken eller telefonen, stopper begge.
-->

## Hvis noe ikke virker

- Ingen forbindelse: Sjekk adressen og tokenet med «Test forbindelsen». Hvis det bare virker hjemme, kan adressen ikke nås utenfra.
- Fant ingen paneler: Alarmo må være installert i Home Assistant med minst én modus satt opp.
- Varsler kommer sent eller ikke i det hele tatt: Sjekk overvåking i bakgrunnen, varsler og batterioptimalisering i fanen «Oppførsel». Noen produsenter har ekstra strømsparingsfunksjoner i Android-innstillingene.
- «Alarmo tillater ikke denne handlingen»: Koden gjelder ikke for denne handlingen, eller modusen er ikke satt opp for panelet.

## Personvern

Alarmstrong samler ikke inn data og inneholder ingen reklame. Tokenet lagres kryptert på enheten din, og alarmkoder lagres aldri. Åpne hele erklæringen med «Personvernerklæring» nederst i innstillingene.
