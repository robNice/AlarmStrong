# Hjälp

Alarmstrong (uttalas ”Al Armstrong”) styr ditt Alarmo-larmsystem i Home Assistant: Se status, koppla till, koppla från och bli varnad vid inpasseringsfördröjning eller larm. Appen pratar direkt med din Home Assistant, utan någon annan server emellan.

[toc] Innehåll

## Konfigurera appen

Du behöver en Home Assistant där Alarmo-integrationen är konfigurerad. Allt annat gör du i inställningarna, som du öppnar med kugghjulet uppe till höger. Ändringar gäller först när du trycker på ”Spara”.

### Anslutning till Home Assistant

![Fliken Anslutning](settings_connection.webp)

- Home Assistant-URL: adressen som du även öppnar i webbläsaren, med http:// eller https:// och porten om det behövs.
- Långlivad åtkomsttoken: Skapa den i Home Assistant i din profil under ”Säkerhet”. Home Assistant visar den bara en gång, så kopiera den direkt.
- ”Testa anslutningen” kontrollerar båda och talar om hur många Alarmo-paneler som hittades.
- (i) bredvid fälten förklarar dem närmare.

### Paneler och tema

![Fliken Visning](settings_display.webp)

- På fliken ”Visning” väljer du ljust eller mörkt tema eller följer systemet.
- Nedanför finns Alarmo-panelerna. En panel är antingen ett enskilt område eller mastern, som samlar alla områden. Markera varje panel du vill styra.
- Dra en panel i handtaget för att ändra ordningen.
- Med pennan ger du en panel ett eget namn och en ikon. Namnet i Home Assistant ändras inte. När paneler läggs till, byter namn eller tas bort i Home Assistant följer Alarmstrong med av sig själv. En panel du inte har markerat förblir omarkerad.

## Använda appen

### Översikten

![Översikt](main.webp)

- Varje panel har ett kort med sin status: Grönt betyder frånkopplat, blått tillkopplat, orange en fördröjning och rött ett larm.
- Med knapparna väljer du läge. Du kan välja de lägen som är konfigurerade för panelen i Alarmo.
- När systemet är tillkopplat kan du byta direkt till ett annat läge. Under en nedräkning eller ett larm finns bara ”Koppla från”.
- Tryck på kortet för att öppna detaljsidan. Du kan också svepa åt sidan eller trycka på prickarna längst ned; färgen visar varje panels status.
- Om du bara har valt en panel ser du dess detaljsida direkt.

### Detaljsidan

![Detaljsida](detail.webp)

- Under statusen visas panelens sensorer: om de är öppna eller stängda och i vilka lägen Alarmo övervakar dem.
- ”Senaste händelser” fäller ut historiken för de senaste 7 dagarna, med personens namn om Alarmo känner till det.

### Ange kod

![Knappsats](code.webp)

Om en kod behövs bestämmer du i Alarmo, separat för tillkoppling, frånkoppling och byte av läge. Alarmstrong frågar bara efter den när Alarmo kräver det och lagrar den aldrig.

### Öppna sensorer

![Meddelande om öppna sensorer](open_sensors.webp)

Om ett öppet fönster eller en öppen dörr hindrar tillkopplingen visar appen vilka sensorer det gäller. Stäng dem och försök igen, eller tryck på ”Koppla till ändå”. Öppna sensorer övervakas då inte. Alarmo kontrollerar sensorerna igen när utpasseringsfördröjningen är slut, så meddelandet kan också komma först då. Det visas bara på den enhet du kopplade till från.

### Master och områden

När ett område utlöser larm utlöses även Alarmo-mastern. Om du bara kopplar från området förblir mastern utlöst så länge ett annat område fortfarande är tillkopplat. Alarmstrong frågar då om mastern också ska kopplas från. På fliken ”Beteende” kan du låta det ske automatiskt. När du kopplar från mastern kopplas alltid alla områden från.

## Inpasseringsfördröjning och larm

![Larm i helskärm](alarm.webp)

- Om någon går in utan att koppla från startar inpasseringsfördröjningen. Telefonen varnar med ljud, vibration och nedräkning.
- När larmet går ringer telefonen med ett eget ljud och visar larmet över låsskärmen om du vill.
- Du kan stänga av ljudet på telefonen. Larmsystemet hemma fortsätter tills du kopplar från det.

### Ljud och beteende

![Fliken Beteende](settings_behavior.webp)

- Varning och larm har varsitt ljud, som du kan välja och testa.
- ”Även i ljudlöst läge” spelar upp ljudet med alarmvolymen. I ”Stör ej” måste alarm vara tillåtna för att det ska fungera.
- ”Visa över låsskärmen” tänder skärmen när larmet går.

### Övervakning i bakgrunden

För att varningar och larm ska komma fram medan appen är stängd håller Alarmstrong anslutningen till Home Assistant öppen. Android visar en tyst, permanent avisering för detta. Tillåt aviseringar och stäng av batterioptimeringen för Alarmstrong, annars kan en varning komma för sent. Telefonen måste kunna nå Home Assistant, även när du inte är hemma.

Lita inte enbart på telefonen: Utan nätverk, med tomt batteri eller när den är avstängd kommer ingen varning fram. Appen ersätter inte en siren.

## Dela konfigurationen

![Fliken Dela](settings_share.webp)

- ”Exportera” sparar adressen, token och panelerna i en fil, krypterad med ett lösenord som du väljer.
- ”Importera” läser in filen på en annan enhet. Tryck sedan på ”Spara”.
- Ge bara filen och lösenordet till personer som får styra ditt larmsystem. Larmkoder ingår aldrig.

## Widget

- Som widget kan en panel även styras från startskärmen och, på telefoner som erbjuder widgetar där, från låsskärmen. Lägg till en widget för varje panel du vill ha. När du lägger till den väljer du också dess tema, kortets färg och opacitet samt textfärgen. Samsung-telefoner erbjuder den inte på låsskärmen.
- För att lägga till en widget håller du fingret på en tom plats på startskärmen, väljer ”Widgetar” och sedan Alarmstrong.
- Om ingen kod behövs och telefonen är låst måste du låsa upp den innan widgeten kopplar från eller byter läge. Tillkoppling fungerar direkt.
- Om öppna sensorer hindrar tillkoppling visar widgeten det. Tryck på meddelandet för att se dem och, om du vill, koppla till ändå.
- När övervakning i bakgrunden är på är widgeten alltid uppdaterad. Utan den visar den när läget senast var känt och kan uppdateras med ett tryck.

<!-- Watch app: not on Google Play yet
## Klocka

![Alarmstrong på klockan](watch.webp)

- Alarmstrong finns även för klockor med Wear OS. Du behöver inte konfigurera något på klockan: Anslutningen och panelerna kommer från telefonen.
- Du ser statusen och kan koppla till och från, med kod om det behövs. Svep åt sidan för att byta panel.
- Om klockan inte själv kan nå Home Assistant går allt genom telefonen. Då visar den ”Via telefonen”.
- Inpasseringsfördröjning och larm vibrerar på handleden. Varningarna kommer från telefonen, så övervakning i bakgrunden måste vara aktiverad där. När du stänger av ljudet på klockan eller telefonen tystnar båda.
-->

## Om något inte fungerar

- Ingen anslutning: Kontrollera adressen och token med ”Testa anslutningen”. Om det bara fungerar hemma går adressen inte att nå utifrån.
- Ingen panel hittades: Alarmo måste vara installerat i Home Assistant med minst ett läge konfigurerat.
- Varningar kommer sent eller inte alls: Kontrollera övervakning i bakgrunden, aviseringar och batterioptimering på fliken ”Beteende”. Vissa tillverkare har extra energisparfunktioner i Android-inställningarna.
- ”Alarmo tillåter inte den här åtgärden”: Koden gäller inte för åtgärden, eller så är läget inte konfigurerat för panelen.

## Integritet

Alarmstrong samlar inte in några data och innehåller ingen reklam. Din token lagras krypterad på enheten, och larmkoder lagras aldrig. Öppna hela policyn med ”Integritetspolicy” längst ned i inställningarna.
