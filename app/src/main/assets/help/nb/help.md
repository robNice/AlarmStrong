# Hjelp

Alarmstrong (uttales «Al Armstrong») styrer Alarmo-alarmsystemet ditt i Home Assistant. Appen viser deg tilstanden til systemet og lar deg koble det til eller fra. Telefonen varsler deg når en inngangsforsinkelse starter eller alarmen går. Til dette kobler appen seg direkte til Home Assistant og bruker ingen andre servere.

[toc] Innhold

## Oppsett

Du trenger Home Assistant med Alarmo-integrasjonen satt opp. Alt annet gjør du i innstillingene, som du åpner med tannhjulet øverst til høyre. Endringer gjelder først når du trykker på «Lagre».

### Forbindelse til Home Assistant

![Fanen Forbindelse](settings_connection.webp)

- Home Assistant-URL: adressen du også åpner i nettleseren, med http:// eller https:// og eventuelt porten.
- Langvarig tilgangstoken: Opprett det i Home Assistant i profilen din under «Sikkerhet». Kopier det med en gang, for Home Assistant viser det bare én gang. Brukeren trenger ikke administratorrettigheter til dette.
- «Test forbindelsen» sjekker begge deler og forteller deg hvor mange Alarmo-paneler som ble funnet. Hvis du har endret en av delene, sjekker appen også forbindelsen når du trykker på «Lagre», og lagrer først når den virker.
- Du finner en nærmere forklaring av feltene bak (i) ved siden av dem.

### Paneler og tema

![Fanen Visning](settings_display.webp)

- I fanen «Visning» velger du lyst eller mørkt tema, eller følger systemet.
- Nedenfor står Alarmo-panelene. Et panel er enten et enkelt område eller masteren, som samler alle områder. Kryss av for hvert panel du vil styre.
- Dra et panel i håndtaket for å endre rekkefølgen.
- Med blyanten kan du gi et panel sitt eget navn og ikon. Navnet i Home Assistant endres ikke. Når paneler legges til, får nytt navn eller fjernes i Home Assistant, får Alarmstrong med seg endringen av seg selv. Et panel du ikke har krysset av, forblir slik.

## Bruk av appen

### Oversikten

![Oversikt](main.webp)

- Hvert panel har et kort der fargen viser tilstanden. Grønt betyr frakoblet og blått tilkoblet, mens oransje står for en forsinkelse og rødt for en alarm.
- Bruk knappene til å velge en av modusene som er satt opp for panelet i Alarmo.
- Når systemet er tilkoblet, kan du bytte direkte til en annen modus. Under en nedtelling eller en alarm finnes bare «Koble fra».
- Trykk på kortet for å åpne detaljsiden. Du kan også sveipe sidelengs eller trykke på prikkene nederst, som også viser tilstanden til hvert panel med en farge.
- Hvis du bare har valgt ett panel, ser du detaljsiden med en gang.

### Detaljsiden

![Detaljside](detail.webp)

- Under tilstanden finner du sensorene til panelet. Du kan se om de er åpne eller lukket, og i hvilke moduser Alarmo overvåker dem.
- «Siste hendelser» folder ut historikken for de siste 7 dagene. Hvis Alarmo vet hvem som har betjent systemet, vises også navnet.

### Sensorer i historikken

«Siste hendelser» viser når et panel ble koblet til eller fra, og når det gikk en alarm. Ved en alarm vises også sensoren som utløste den. Du kan også slå på den detaljerte historikken for enkelte sensorer. Da ser du for eksempel også når en dør ble åpnet og lukket, eller når det ble registrert bevegelse. Som standard er dette slått av. Du slår det på for hver sensor du ønsker, med en etikett (Label) i Home Assistant:

- Åpne «Innstillinger» i Home Assistant og deretter siden for områder, etiketter (Labels) og soner. Opprett en etikett som heter nøyaktig «Alarmstrong History».
- Åpne sensoren og legg til etiketten i innstillingene dens. Den må ligge på selve entiteten, fordi en etikett på enheten ikke teller.
- Appen tar i bruk endringen med en gang og viser sensoren på alle telefoner som bruker denne Home Assistant. Hvis du fjerner etiketten, forsvinner sensoren fra historikken igjen.
- Hvis en sensor er satt opp i YAML uten «unique_id», kan ikke Home Assistant gi den en etikett. Legg i så fall først til en «unique_id».
- Home Assistant selv registrerer fortsatt alle sensorer, uansett hva appen viser. Hvis du ikke ønsker det, kan du utelate dem fra registreringen i Home Assistant.

### Skrive inn kode

![Tastatur](code.webp)

I Alarmo bestemmer du om det trengs en kode for å koble til, koble fra eller bytte modus. Alarmstrong spør bare etter den når Alarmo krever det. Koden lagres ikke.

### Åpne sensorer

![Melding om åpne sensorer](open_sensors.webp)

Hvis et åpent vindu eller en åpen dør hindrer tilkobling, viser appen deg hvilke sensorer det gjelder. Du kan lukke dem og prøve igjen, eller trykke på «Koble til likevel». I så fall overvåkes ikke de åpne sensorene. Fordi Alarmo sjekker sensorene på nytt når utgangsforsinkelsen er over, kan det hende at meldingen først kommer da. Den vises bare på enheten du koblet til fra.

### Master og områder

Når et område utløser en alarm, utløses alltid Alarmo-masteren også. Hvis du deretter bare kobler fra området, forblir masteren utløst så lenge et annet område fortsatt er tilkoblet. Da spør Alarmstrong om du vil koble fra masteren også. Med en innstilling i fanen «Oppførsel» kan du få dette gjort automatisk. Når du kobler fra masteren, kobles alle områder fra samtidig.

## Inngangsforsinkelse og alarm

![Alarm i fullskjerm](alarm.webp)

- Hvis noen går inn i huset mens systemet er tilkoblet, starter inngangsforsinkelsen. Telefonen spiller da av en varsellyd, vibrerer og viser en nedtelling.
- Når alarmen går, ringer telefonen med en egen lyd. Hvis du vil, vises alarmen også over låseskjermen. Du kan slå på dette for inngangsforsinkelsen og nedtellingen også.
- Du kan slå av lyden på telefonen. Alarmen hjemme fortsetter likevel til du kobler fra systemet.

### Lyder og oppførsel

![Fanen Oppførsel](settings_behavior.webp)

- Du kan velge og teste hver sin lyd for varselet og alarmen.
- «Også i lydløs modus» spiller av lyden med alarmvolumet. I «Ikke forstyrr» må alarmer være tillatt for at dette skal virke.
- «Vis over låseskjermen» slår på skjermen under inngangsforsinkelsen eller når alarmen går. Du kan stille inn dette separat for hvert av de to tilfellene.

### Overvåking i bakgrunnen

For at varsler og alarmer skal komme frem mens appen er lukket, holder Alarmstrong forbindelsen til Home Assistant åpen. Android viser et stille, permanent varsel for dette. For at ingen varsler skal komme for sent, bør du tillate varsler og slå av batterioptimalisering for Alarmstrong. Telefonen må også kunne nå Home Assistant når du ikke er hjemme.

Ikke stol på telefonen alene. Hvis den ikke har nettverk, batteriet er tomt eller den er slått av, får du ikke noe varsel. Appen kan derfor ikke erstatte en sirene.

## Deling av konfigurasjonen

![Fanen Del](settings_share.webp)

- «Eksporter» lagrer adressen, tokenet og panelene i en fil som er kryptert med et passord du velger selv.
- «Importer» leser inn filen på en annen enhet. Trykk på «Lagre» etterpå.
- Gi bare filen og passordet til personer som får styre alarmsystemet ditt. Alarmkodene dine er ikke med i filen.

## Widget

- Med en widget kan du styre et panel direkte fra startskjermen. Hvis telefonen din støtter widgeter på låseskjermen, kan du bruke den der også. Dette er ikke mulig på Samsung-telefoner. Du legger til en egen widget for hvert panel og kan velge tema, tekstfarge og fargen og dekkevnen til kortet.
- For å legge til en widget holder du fingeren på et tomt sted på startskjermen, velger «Widgeter» og deretter Alarmstrong.
- Hvis det ikke trengs en kode og telefonen er låst, må du låse den opp før du kan koble fra eller bytte modus med widgeten. Tilkobling virker også mens telefonen er låst.
- Hvis åpne sensorer hindrer tilkobling, viser widgeten en melding. Trykk på den for å se hvilke sensorer det gjelder. Derfra kan du også koble til likevel.
- Så lenge overvåking i bakgrunnen er på, er widgeten alltid oppdatert. Ellers viser den hvor gammel tilstanden er, og du kan trykke på den for å oppdatere.

<!-- Watch app: not on Google Play yet
## Klokke

![Alarmstrong på klokken](watch.webp)

- Alarmstrong finnes også for klokker med Wear OS. Du trenger ikke å sette opp noe på klokken, fordi den overtar forbindelsen og panelene fra telefonen.
- Klokken viser tilstanden til systemet og lar deg koble det til eller fra. Hvis det trengs en kode, skriver du den inn på klokken. Sveip sidelengs for å bytte panel.
- Hvis klokken ikke selv kan nå Home Assistant, bruker den forbindelsen til telefonen og viser «Via telefonen».
- Klokken vibrerer under en inngangsforsinkelse og når alarmen går. Fordi disse varslene kommer fra telefonen, må overvåking i bakgrunnen være slått på der. Hvis du slår av lyden på en av de to enhetene, blir den andre også stille.
-->

## Hvis noe ikke virker

- Ingen forbindelse: Sjekk adressen og tokenet med «Test forbindelsen». Hvis det bare virker hjemme, kan adressen ikke nås utenfra.
- Fant ingen paneler: Alarmo må være installert i Home Assistant med minst én modus satt opp.
- Varsler kommer sent eller ikke i det hele tatt: Sjekk overvåking i bakgrunnen, varsler og batterioptimalisering i fanen «Oppførsel». Noen produsenter har ekstra strømsparingsfunksjoner i Android-innstillingene.
- «Alarmo tillater ikke denne handlingen»: Koden gjelder ikke for denne handlingen, eller modusen er ikke satt opp for panelet.

## Personvern

Alarmstrong samler ikke inn data og inneholder ingen reklame. Tokenet ditt lagres kryptert på enheten din. Appen lagrer ikke alarmkoder. Du finner hele erklæringen under «Personvernerklæring» nederst i innstillingene.
