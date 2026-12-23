# Hulp

Met Alarmstrong (uitgesproken als ‘Al Armstrong’) bedien je je Alarmo-alarmsysteem in Home Assistant: de status zien, inschakelen, uitschakelen en gewaarschuwd worden bij een inloopvertraging of een alarm. De app praat rechtstreeks met je Home Assistant, zonder andere server ertussen.

[toc] Inhoud

## Instellen

Je hebt een Home Assistant nodig waarin de Alarmo-integratie is ingesteld. Al het andere regel je in de instellingen, die je opent met het tandwiel rechtsboven. Wijzigingen gelden pas als je op “Opslaan” tikt.

### Verbinding met Home Assistant

![Tabblad Verbinding](settings_connection.webp)

- Home Assistant-URL: het adres dat je ook in de webbrowser opent, met http:// of https:// en zo nodig de poort.
- Toegangstoken met lange levensduur: maak het in Home Assistant aan in je profiel onder “Beveiliging”. Home Assistant toont het maar één keer, dus kopieer het meteen.
- “Verbinding testen” controleert beide en vertelt je hoeveel Alarmo-panelen er zijn gevonden.
- De (i) naast de velden legt ze uitgebreid uit.

### Panelen en thema

![Tabblad Weergave](settings_display.webp)

- Op het tabblad “Weergave” kies je een licht of donker thema, of volg je het systeem.
- Daaronder staan de Alarmo-panelen. Een paneel is een afzonderlijk gebied of de master, die alle gebieden samenvoegt. Vink elk paneel aan dat je wilt bedienen.
- Versleep een paneel aan de greep om de volgorde te wijzigen.
- Met het potlood geef je een paneel een eigen naam en pictogram. De naam in Home Assistant verandert daardoor niet. Worden er in Home Assistant panelen toegevoegd, hernoemd of verwijderd, dan neemt Alarmstrong dat vanzelf over. Een paneel dat je niet hebt aangevinkt, blijft zo.

## De app gebruiken

### Het overzicht

![Overzicht](main.webp)

- Elk paneel heeft een kaart met de status: groen betekent uitgeschakeld, blauw ingeschakeld, oranje een vertraging en rood een alarm.
- Met de knoppen kies je de modus. Je ziet de modi die in Alarmo voor het paneel zijn ingesteld.
- Is het systeem ingeschakeld, dan kun je direct naar een andere modus overschakelen. Tijdens een aftelling of een alarm is er alleen “Uitschakelen”.
- Tik op de kaart om de detailpagina te openen. Je kunt ook opzij vegen of op de stippen onderaan tikken; die tonen de status van elk paneel in de bijbehorende kleur.
- Heb je maar één paneel gekozen, dan zie je meteen de detailpagina ervan.

### De detailpagina

![Detailpagina](detail.webp)

- Onder de status staan de sensoren van het paneel: of ze open of gesloten zijn en in welke modi Alarmo ze bewaakt.
- “Recente gebeurtenissen” klapt de geschiedenis van de afgelopen 7 dagen uit, met de naam van de persoon als Alarmo die kent.

### Een code invoeren

![Toetsenblok](code.webp)

Of er een code nodig is, stel je in Alarmo in, apart voor inschakelen, uitschakelen en wisselen van modus. Alarmstrong vraagt er alleen om als Alarmo dat vereist, en slaat de code nooit op.

### Open sensoren

![Melding over open sensoren](open_sensors.webp)

Verhindert een open raam of deur het inschakelen, dan noemt de app de sensoren. Sluit ze en probeer het opnieuw, of tik op “Toch inschakelen”. Open sensoren worden dan niet bewaakt. Alarmo controleert de sensoren aan het einde van de uitloopvertraging opnieuw, dus de melding kan ook pas dan komen. Ze verschijnt alleen op het apparaat waarmee je hebt ingeschakeld.

### Master en gebieden

Als het alarm van een gebied afgaat, gaat ook dat van de Alarmo-master af. Schakel je alleen het gebied uit, dan blijft het alarm van de master actief zolang een ander gebied nog is ingeschakeld. Alarmstrong vraagt dan of de master ook moet worden uitgeschakeld. Op het tabblad “Gedrag” kun je dit automatisch laten doen. Als je de master uitschakelt, worden altijd alle gebieden uitgeschakeld.

## Inloopvertraging en alarm

![Alarm op volledig scherm](alarm.webp)

- Komt iemand binnen zonder uit te schakelen, dan start de inloopvertraging. De telefoon waarschuwt met geluid, trillen en een aftelling.
- Gaat het alarm af, dan gaat de telefoon over met een eigen geluid en toont hij het alarm desgewenst op het vergrendelscherm.
- Het geluid kun je op de telefoon uitzetten. Het alarmsysteem thuis gaat door totdat je het uitschakelt.

### Geluiden en gedrag

![Tabblad Gedrag](settings_behavior.webp)

- Waarschuwing en alarm hebben elk een eigen geluid, dat je kunt kiezen en testen.
- “Ook in de stille modus” speelt het geluid af op het wekkervolume. Bij “Niet storen” moeten wekkers hiervoor zijn toegestaan.
- “Op het vergrendelscherm tonen” zet het scherm aan als het alarm afgaat.

### Op de achtergrond bewaken

Om waarschuwingen en alarmen ook te laten binnenkomen als de app gesloten is, houdt Alarmstrong de verbinding met Home Assistant open. Android toont daarvoor een stille, permanente melding. Sta meldingen toe en zet batterijoptimalisatie voor Alarmstrong uit, anders kan een waarschuwing te laat komen. Je telefoon moet Home Assistant kunnen bereiken, ook als je onderweg bent.

Vertrouw niet alleen op de telefoon: zonder netwerk, met een lege batterij of als hij uitstaat, komt er geen waarschuwing binnen. De app vervangt geen sirene.

## De configuratie delen

![Tabblad Delen](settings_share.webp)

- “Exporteren” slaat het adres, het token en de panelen op in een bestand, versleuteld met een wachtwoord naar keuze.
- “Importeren” leest het bestand in op een ander apparaat. Tik daarna op “Opslaan”.
- Geef het bestand en het wachtwoord alleen aan mensen die je alarmsysteem mogen bedienen. Alarmcodes zitten er nooit in.

## Widget

- Als widget kun je een paneel ook bedienen vanaf het startscherm en, op telefoons die daar widgets aanbieden, vanaf het vergrendelscherm. Voeg voor elk gewenst paneel een widget toe. Bij het toevoegen kies je ook het thema, de kleur en dekking van de kaart en de tekstkleur. Samsung-telefoons bieden hem niet aan op het vergrendelscherm.
- Om er een toe te voegen houd je een lege plek op het startscherm ingedrukt, kies je ‘Widgets’ en daarna Alarmstrong.
- Is er geen code nodig en is de telefoon vergrendeld, dan moet je hem ontgrendelen voordat de widget uitschakelt of van modus wisselt. Inschakelen werkt meteen.
- Als open sensoren het inschakelen verhinderen, meldt de widget dat. Tik op de melding om ze te zien en desgewenst toch in te schakelen.
- Met bewaking op de achtergrond is de widget altijd actueel. Zonder toont hij wanneer de status voor het laatst bekend was en ververs je hem met een tik.

<!-- Watch app: not on Google Play yet
## Horloge

![Alarmstrong op het horloge](watch.webp)

- Alarmstrong is er ook voor horloges met Wear OS. Op het horloge hoef je niets in te stellen: de verbinding en de panelen komen van de telefoon.
- Je ziet de status en kunt in- en uitschakelen, zo nodig met een code. Veeg opzij om van paneel te wisselen.
- Kan het horloge Home Assistant niet zelf bereiken, dan loopt alles via de telefoon. Het toont dan “Via de telefoon”.
- Bij een inloopvertraging en een alarm trilt je horloge om je pols. Deze waarschuwingen komen van de telefoon; daar moet dus de bewaking op de achtergrond aanstaan. Dempen op het horloge of op de telefoon stopt beide.
-->

## Als iets niet werkt

- Geen verbinding: controleer het adres en het token met “Verbinding testen”. Werkt het alleen thuis, dan is het adres niet van buitenaf bereikbaar.
- Geen paneel gevonden: Alarmo moet in Home Assistant zijn geïnstalleerd, met minstens één ingestelde modus.
- Waarschuwingen komen laat of helemaal niet: controleer op het tabblad “Gedrag” de bewaking op de achtergrond, de meldingen en de batterijoptimalisatie. Sommige fabrikanten hebben extra energiebesparende functies in de Android-instellingen.
- “Alarmo staat deze actie niet toe”: de code geldt niet voor deze actie, of de modus is niet ingesteld voor het paneel.

## Privacy

Alarmstrong verzamelt geen gegevens en bevat geen reclame. Het token wordt versleuteld op je apparaat opgeslagen en alarmcodes worden nooit opgeslagen. De volledige tekst open je met “Privacybeleid” onderaan de instellingen.
