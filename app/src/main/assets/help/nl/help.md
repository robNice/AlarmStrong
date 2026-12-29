# Hulp

Met Alarmstrong (uitgesproken als ‘Al Armstrong’) bedien je je Alarmo-alarmsysteem in Home Assistant. De app laat zien wat de status van het systeem is en je kunt het ermee in- of uitschakelen. Je telefoon waarschuwt je als er een inloopvertraging begint of een alarm afgaat. De app maakt daarvoor rechtstreeks verbinding met je Home Assistant en gebruikt geen andere servers.

[toc] Inhoud

## Instellen

Je hebt een Home Assistant nodig waarin de Alarmo-integratie is ingesteld. Al het andere regel je in de instellingen, die je opent met het tandwiel rechtsboven. Wijzigingen gelden pas als je op “Opslaan” tikt.

### Verbinding met Home Assistant

![Tabblad Verbinding](settings_connection.webp)

- Home Assistant-URL: het adres dat je ook in de webbrowser opent, met http:// of https:// en zo nodig de poort.
- Toegangstoken met lange levensduur: maak het in Home Assistant aan in je profiel onder “Beveiliging”. Kopieer het meteen, want Home Assistant toont het maar één keer. De gebruiker heeft daarvoor geen beheerdersrechten nodig.
- “Verbinding testen” controleert beide en vertelt je hoeveel Alarmo-panelen er zijn gevonden. Als je een van beide hebt gewijzigd, controleert de app de verbinding ook wanneer je op “Opslaan” tikt en slaat hij pas op als die werkt.
- Een uitgebreide uitleg van de velden vind je achter de (i) ernaast.

### Panelen en thema

![Tabblad Weergave](settings_display.webp)

- Op het tabblad “Weergave” kies je een licht of donker thema, of volg je het systeem.
- Daaronder staan de Alarmo-panelen. Een paneel is een afzonderlijk gebied of de master, die alle gebieden samenvoegt. Vink elk paneel aan dat je wilt bedienen.
- Versleep een paneel aan de greep om de volgorde te wijzigen.
- Met het potlood kun je een paneel een eigen naam en pictogram geven. De naam in Home Assistant verandert daardoor niet. Worden er in Home Assistant panelen toegevoegd, hernoemd of verwijderd, dan neemt Alarmstrong dat vanzelf over. Een paneel dat je niet hebt aangevinkt, blijft zo.

## De app gebruiken

### Het overzicht

![Overzicht](main.webp)

- Elk paneel heeft een kaart waarvan de kleur de status aangeeft. Groen betekent uitgeschakeld en blauw ingeschakeld, terwijl oranje voor een vertraging staat en rood voor een alarm.
- Met de knoppen kies je een van de modi die in Alarmo voor het paneel zijn ingesteld.
- Is het systeem ingeschakeld, dan kun je direct naar een andere modus overschakelen. Tijdens een aftelling of een alarm is er alleen “Uitschakelen”.
- Tik op de kaart om de detailpagina te openen. Je kunt ook opzij vegen of op de stippen onderaan tikken, die met hun kleur eveneens de status van elk paneel laten zien.
- Heb je maar één paneel gekozen, dan zie je meteen de detailpagina ervan.

### De detailpagina

![Detailpagina](detail.webp)

- Onder de status vind je de sensoren van het paneel. Je ziet daar of ze open of gesloten zijn en in welke modi Alarmo ze bewaakt.
- “Recente gebeurtenissen” klapt de geschiedenis van de afgelopen 7 dagen uit. Als Alarmo weet wie het systeem heeft bediend, staat de naam erbij.

### Sensoren in de geschiedenis

“Recente gebeurtenissen” laat zien wanneer een paneel is in- of uitgeschakeld en wanneer er een alarm was. Bij een alarm staat ook de sensor vermeld die het heeft veroorzaakt. Je kunt daarnaast de gedetailleerde geschiedenis van afzonderlijke sensoren inschakelen. Dan zie je bijvoorbeeld ook wanneer een deur is geopend en gesloten of wanneer er beweging is gedetecteerd. Standaard staat dit uit. Je zet het aan voor elke gewenste sensor met een label in Home Assistant:

- Open in Home Assistant “Instellingen > Ruimtes, labels & zones” en maak een label aan dat precies “Alarmstrong History” heet.
- Open de sensor en voeg het label toe in de instellingen ervan. Het moet aan de entiteit zelf hangen, want een label op het apparaat telt niet mee.
- De app neemt de wijziging meteen over en toont de sensor op alle telefoons die deze Home Assistant gebruiken. Als je het label verwijdert, verdwijnt de sensor weer uit de geschiedenis.
- Is een sensor in YAML aangemaakt zonder “unique_id”, dan kan Home Assistant er geen label aan geven. Voeg in dat geval eerst een “unique_id” toe.
- Home Assistant zelf blijft alle sensoren registreren, wat de app ook toont. Als je dat niet wilt, sluit ze dan in Home Assistant uit van de registratie.

### Een code invoeren

![Toetsenblok](code.webp)

In Alarmo bepaal je of er een code nodig is om in te schakelen, uit te schakelen of van modus te wisselen. Alarmstrong vraagt er alleen om als Alarmo dat vereist. De code wordt niet opgeslagen.

### Open sensoren

![Melding over open sensoren](open_sensors.webp)

Als een open raam of deur het inschakelen verhindert, laat de app zien om welke sensoren het gaat. Je kunt ze sluiten en het opnieuw proberen, of op “Toch inschakelen” tikken. In dat geval worden de open sensoren niet bewaakt. Omdat Alarmo de sensoren aan het einde van de uitloopvertraging opnieuw controleert, kan het zijn dat de melding pas dan verschijnt. Ze verschijnt alleen op het apparaat waarmee je hebt ingeschakeld.

### Master en gebieden

Als een gebied een alarm activeert, gaat ook altijd het alarm van de Alarmo-master af. Schakel je daarna alleen het gebied uit, dan blijft het alarm van de master actief zolang een ander gebied nog is ingeschakeld. Alarmstrong vraagt in dat geval of je ook de master wilt uitschakelen. Met een instelling op het tabblad “Gedrag” kun je dit automatisch laten doen. Als je de master uitschakelt, worden alle gebieden mee uitgeschakeld.

## Inloopvertraging en alarm

![Alarm op volledig scherm](alarm.webp)

- Als iemand het huis binnenkomt terwijl het systeem is ingeschakeld, start de inloopvertraging. Je telefoon laat dan een waarschuwingsgeluid horen, trilt en toont een aftelling.
- Gaat het alarm af, dan gaat de telefoon over met een apart geluid. Als je wilt, wordt het alarm ook op het vergrendelscherm getoond. Voor de inloopvertraging met de aftelling kun je dat eveneens aanzetten.
- Het geluid kun je op de telefoon uitzetten. Het alarm thuis gaat gewoon door totdat je het systeem uitschakelt.

### Geluiden en gedrag

![Tabblad Gedrag](settings_behavior.webp)

- Voor de waarschuwing en voor het alarm kun je elk een eigen geluid kiezen en testen.
- “Ook in de stille modus” speelt het geluid af op het wekkervolume. Bij “Niet storen” moeten wekkers hiervoor zijn toegestaan.
- “Op het vergrendelscherm tonen” zet het scherm aan tijdens de inloopvertraging of als het alarm afgaat. Je kunt dit voor beide gevallen apart instellen.

### Op de achtergrond bewaken

Om waarschuwingen en alarmen ook te laten binnenkomen als de app gesloten is, houdt Alarmstrong de verbinding met Home Assistant open. Android toont daarvoor een stille, permanente melding. Sta meldingen toe en zet batterijoptimalisatie voor Alarmstrong uit, zodat er geen waarschuwing te laat komt. Je telefoon moet Home Assistant ook kunnen bereiken als je niet thuis bent.

Vertrouw niet alleen op de telefoon. Als hij geen netwerk heeft, de batterij leeg is of hij uitstaat, ontvang je geen waarschuwing. De app is daarom geen vervanging voor een sirene.

## De configuratie delen

![Tabblad Delen](settings_share.webp)

- “Exporteren” slaat het adres, het token en de panelen op in een bestand dat wordt versleuteld met een wachtwoord naar keuze.
- “Importeren” leest het bestand in op een ander apparaat. Tik daarna op “Opslaan”.
- Geef het bestand en het wachtwoord alleen aan mensen die je alarmsysteem mogen bedienen. Je alarmcodes staan niet in het bestand.

## Widget

- Met een widget kun je een paneel rechtstreeks vanaf het startscherm bedienen. Ondersteunt je telefoon widgets op het vergrendelscherm, dan kun je hem ook daar gebruiken. Op Samsung-telefoons is dat niet mogelijk. Je voegt voor elk paneel een aparte widget toe en kunt daarvan het thema, de tekstkleur en de kleur en dekking van de kaart instellen.
- Om er een toe te voegen houd je een lege plek op het startscherm ingedrukt, kies je ‘Widgets’ en daarna Alarmstrong.
- Is er geen code nodig en is de telefoon vergrendeld, dan moet je hem eerst ontgrendelen voordat je met de widget kunt uitschakelen of van modus kunt wisselen. Inschakelen kan ook als de telefoon vergrendeld is.
- Als open sensoren het inschakelen verhinderen, toont de widget een melding. Tik erop om te zien om welke sensoren het gaat. Van daaruit kun je ook toch inschakelen.
- Zolang de bewaking op de achtergrond aanstaat, is de widget altijd actueel. Anders laat hij zien van wanneer de status is en kun je erop tikken om hem te verversen.

<!-- Watch app: not on Google Play yet
## Horloge

![Alarmstrong op het horloge](watch.webp)

- Alarmstrong is er ook voor horloges met Wear OS. Op het horloge hoef je niets in te stellen, omdat het de verbinding en de panelen van de telefoon overneemt.
- Het horloge toont de status van het systeem en je kunt het ermee in- of uitschakelen. Is er een code nodig, dan voer je die op het horloge in. Veeg opzij om van paneel te wisselen.
- Als het horloge Home Assistant niet zelf kan bereiken, gebruikt het de verbinding van de telefoon en toont het “Via de telefoon”.
- Het horloge trilt tijdens een inloopvertraging en als het alarm afgaat. Omdat deze waarschuwingen van de telefoon komen, moet daar de bewaking op de achtergrond aanstaan. Als je een van de twee apparaten dempt, wordt het andere ook stil.
-->

## Als iets niet werkt

- Geen verbinding: controleer het adres en het token met “Verbinding testen”. Werkt het alleen thuis, dan is het adres niet van buitenaf bereikbaar.
- Geen paneel gevonden: Alarmo moet in Home Assistant zijn geïnstalleerd, met minstens één ingestelde modus.
- Waarschuwingen komen laat of helemaal niet: controleer op het tabblad “Gedrag” de bewaking op de achtergrond, de meldingen en de batterijoptimalisatie. Sommige fabrikanten hebben extra energiebesparende functies in de Android-instellingen.
- “Alarmo staat deze actie niet toe”: de code geldt niet voor deze actie, of de modus is niet ingesteld voor het paneel.

## Privacy

Alarmstrong verzamelt geen gegevens en bevat geen reclame. Je token wordt versleuteld op je apparaat opgeslagen. Alarmcodes slaat de app niet op. De volledige tekst vind je onder “Privacybeleid” onderaan de instellingen.
