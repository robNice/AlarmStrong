# Hjälp

Alarmstrong (uttalas ”Al Armstrong”) styr ditt Alarmo-larmsystem i Home Assistant. Appen visar systemets status och låter dig koppla till eller från det. Telefonen varnar dig när en inpasseringsfördröjning startar eller när larmet går. För detta ansluter appen direkt till din Home Assistant och använder inga andra servrar.

[toc] Innehåll

## Konfigurera appen

Du behöver en Home Assistant där Alarmo-integrationen är konfigurerad. Allt annat gör du i inställningarna, som du öppnar med kugghjulet uppe till höger. Ändringar gäller först när du trycker på ”Spara”.

### Anslutning till Home Assistant

![Fliken Anslutning](settings_connection.webp)

- Home Assistant-URL: adressen som du även öppnar i webbläsaren, med http:// eller https:// och porten om det behövs.
- Långlivad åtkomsttoken: Skapa den i Home Assistant i din profil under ”Säkerhet”. Kopiera den direkt, eftersom Home Assistant bara visar den en gång. Användaren behöver inte administratörsrättigheter för detta.
- ”Testa anslutningen” kontrollerar båda och talar om hur många Alarmo-paneler som hittades. Om du har ändrat något av dem kontrollerar appen även anslutningen när du trycker på ”Spara” och sparar först när den fungerar.
- Du hittar en närmare förklaring av fälten bakom (i) bredvid dem.

### Paneler och tema

![Fliken Visning](settings_display.webp)

- På fliken ”Visning” väljer du ljust eller mörkt tema eller följer systemet.
- Nedanför finns Alarmo-panelerna. En panel är antingen ett enskilt område eller mastern, som samlar alla områden. Markera varje panel du vill styra.
- Dra en panel i handtaget för att ändra ordningen.
- Med pennan kan du ge en panel ett eget namn och en ikon. Namnet i Home Assistant ändras inte. När paneler läggs till, byter namn eller tas bort i Home Assistant uppdateras Alarmstrong av sig själv. En panel du inte har markerat förblir omarkerad.

## Använda appen

### Översikten

![Översikt](main.webp)

- Varje panel har ett kort vars färg visar statusen. Grönt betyder frånkopplat och blått tillkopplat, medan orange står för en fördröjning och rött för ett larm.
- Använd knapparna för att välja ett av de lägen som är konfigurerade för panelen i Alarmo.
- När systemet är tillkopplat kan du byta direkt till ett annat läge. Under en nedräkning eller ett larm finns bara ”Koppla från”.
- Tryck på kortet för att öppna detaljsidan. Du kan också svepa åt sidan eller trycka på prickarna längst ned, som även de visar varje panels status med en färg.
- Om du bara har valt en panel ser du dess detaljsida direkt.

### Detaljsidan

![Detaljsida](detail.webp)

- Under statusen hittar du panelens sensorer. Du kan se om de är öppna eller stängda och i vilka lägen Alarmo övervakar dem.
- ”Senaste händelser” fäller ut historiken för de senaste 7 dagarna. Om Alarmo vet vem som har använt systemet visas även namnet.

### Sensorer i historiken

”Senaste händelser” visar när en panel kopplades till eller från och när det gick ett larm. Vid ett larm visas även sensorn som utlöste det. Du kan även slå på den detaljerade historiken för enskilda sensorer. Då ser du till exempel också när en dörr öppnades och stängdes eller när rörelse upptäcktes. Som standard är detta avstängt. Du slår på det för varje önskad sensor med en etikett i Home Assistant:

- Öppna ”Inställningar > Områden, etiketter och zoner” i Home Assistant och skapa en etikett som heter exakt ”Alarmstrong History”.
- Öppna sensorn och lägg till etiketten i dess inställningar. Den måste sitta på själva entiteten, eftersom en etikett på enheten inte räknas.
- Appen tar över ändringen direkt och visar sensorn på alla telefoner som använder denna Home Assistant. Om du tar bort etiketten försvinner sensorn från historiken igen.
- Om en sensor har skapats i YAML utan ”unique_id” kan Home Assistant inte ge den någon etikett. Lägg i så fall först till ett ”unique_id”.
- Home Assistant självt fortsätter att registrera alla sensorer, oavsett vad appen visar. Om du inte vill det kan du undanta dem från registreringen i Home Assistant.

### Ange kod

![Knappsats](code.webp)

I Alarmo bestämmer du om det behövs en kod för att koppla till, koppla från eller byta läge. Alarmstrong frågar bara efter den när Alarmo kräver det. Koden lagras inte.

### Öppna sensorer

![Meddelande om öppna sensorer](open_sensors.webp)

Om ett öppet fönster eller en öppen dörr hindrar tillkopplingen visar appen vilka sensorer det gäller. Du kan stänga dem och försöka igen, eller trycka på ”Koppla till ändå”. I så fall övervakas inte de öppna sensorerna. Eftersom Alarmo kontrollerar sensorerna igen när utpasseringsfördröjningen är slut kan det hända att meddelandet visas först då. Det visas bara på den enhet du kopplade till från.

### Master och områden

När ett område utlöser ett larm utlöses alltid även Alarmo-mastern. Om du sedan bara kopplar från området förblir mastern utlöst så länge ett annat område fortfarande är tillkopplat. Då frågar Alarmstrong om du också vill koppla från mastern. Med en inställning på fliken ”Beteende” kan du låta det ske automatiskt. När du kopplar från mastern kopplas alla områden från samtidigt.

## Inpasseringsfördröjning och larm

![Larm i helskärm](alarm.webp)

- Om någon går in i huset medan systemet är tillkopplat startar inpasseringsfördröjningen. Telefonen spelar då upp ett varningsljud, vibrerar och visar en nedräkning.
- När larmet går ringer telefonen med ett separat ljud. Om du vill visas larmet också över låsskärmen. Du kan aktivera detta även för inpasseringsfördröjningen och dess nedräkning.
- Du kan stänga av ljudet på telefonen. Larmet hemma fortsätter ändå tills du kopplar från systemet.

### Ljud och beteende

![Fliken Beteende](settings_behavior.webp)

- Du kan välja och testa varsitt ljud för varningen och larmet.
- ”Även i ljudlöst läge” spelar upp ljudet med alarmvolymen. I ”Stör ej” måste alarm vara tillåtna för att det ska fungera.
- ”Visa över låsskärmen” tänder skärmen under inpasseringsfördröjningen eller när larmet går. Du kan ställa in detta separat för de två fallen.

### Övervakning i bakgrunden

För att varningar och larm ska komma fram medan appen är stängd håller Alarmstrong anslutningen till Home Assistant öppen. Android visar en tyst, permanent avisering för detta. För att ingen varning ska komma för sent bör du tillåta aviseringar och stänga av batterioptimeringen för Alarmstrong. Telefonen måste också kunna nå Home Assistant när du inte är hemma.

Lita inte enbart på telefonen. Om den saknar nätverk, batteriet är tomt eller den är avstängd får du ingen varning. Appen kan därför inte ersätta en siren.

## Dela konfigurationen

![Fliken Dela](settings_share.webp)

- ”Exportera” sparar adressen, token och panelerna i en fil som är krypterad med ett lösenord som du väljer.
- ”Importera” läser in filen på en annan enhet. Tryck sedan på ”Spara”.
- Ge bara filen och lösenordet till personer som får styra ditt larmsystem. Dina larmkoder ingår inte i filen.

## Widget

- Med en widget kan du styra en panel direkt från startskärmen. Om din telefon har stöd för widgetar på låsskärmen kan du använda den där också. Det är inte möjligt på Samsung-telefoner. Du lägger till en egen widget för varje panel och kan välja tema, textfärg samt kortets färg och opacitet.
- För att lägga till en widget håller du fingret på en tom plats på startskärmen, väljer ”Widgetar” och sedan Alarmstrong.
- Om ingen kod behövs och telefonen är låst måste du låsa upp den innan du kan koppla från eller byta läge med widgeten. Tillkoppling fungerar även när telefonen är låst.
- Om öppna sensorer hindrar tillkoppling visar widgeten ett meddelande. Tryck på det för att se vilka sensorer det gäller. Därifrån kan du också koppla till ändå.
- Så länge övervakning i bakgrunden är på är widgeten alltid uppdaterad. Annars visar den hur gammal statusen är, och du kan trycka på den för att uppdatera.

<!-- Watch app: not on Google Play yet
## Klocka

![Alarmstrong på klockan](watch.webp)

- Alarmstrong finns även för klockor med Wear OS. Du behöver inte konfigurera något på klockan, eftersom den tar över anslutningen och panelerna från telefonen.
- Klockan visar systemets status och låter dig koppla till eller från det. Om det behövs en kod anger du den på klockan. Svep åt sidan för att byta panel.
- Om klockan inte själv kan nå Home Assistant använder den telefonens anslutning och visar ”Via telefonen”.
- Klockan vibrerar under en inpasseringsfördröjning och när larmet går. Eftersom varningarna kommer från telefonen måste övervakning i bakgrunden vara aktiverad där. Om du stänger av ljudet på en av de två enheterna tystnar även den andra.
-->

## Om något inte fungerar

- Ingen anslutning: Kontrollera adressen och token med ”Testa anslutningen”. Om det bara fungerar hemma går adressen inte att nå utifrån.
- Ingen panel hittades: Alarmo måste vara installerat i Home Assistant med minst ett läge konfigurerat.
- Varningar kommer sent eller inte alls: Kontrollera övervakning i bakgrunden, aviseringar och batterioptimering på fliken ”Beteende”. Vissa tillverkare har extra energisparfunktioner i Android-inställningarna.
- ”Alarmo tillåter inte den här åtgärden”: Koden gäller inte för åtgärden, eller så är läget inte konfigurerat för panelen.

## Integritet

Alarmstrong samlar inte in några data och innehåller ingen reklam. Din token lagras krypterad på enheten. Appen lagrar inte larmkoder. Du hittar hela policyn under ”Integritetspolicy” längst ned i inställningarna.
