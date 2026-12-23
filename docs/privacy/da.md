# Privatlivspolitik

[العربية](ar.md) | **Dansk** | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Generelt

Alarmstrong styrer et Alarmo-alarmsystem i Home Assistant. Udvikleren indsamler, gemmer eller behandler ingen personoplysninger om brugerne.

## 2. Netværkskommunikation

Appen kommunikerer kun med den Home Assistant-server, som brugeren har angivet. Den overfører det, der er nødvendigt for at styre og overvåge alarmsystemet: adgangstokenet, kommandoer, en indtastet alarmkode samt panelernes og deres sensorers tilstande og historik.

Med en https://-adresse er dette krypteret. Med en http://-adresse er det ikke; appen advarer, før en sådan adresse bruges.

Hvis overvågning i baggrunden er slået til, holder appen denne forbindelse åben, også når den er lukket.

## 3. Data på enheden

- Home Assistant-serverens adresse
- adgangstoken, krypteret med en nøgle fra Android Keystore
- valgte paneler med navne og ikoner, panelernes senest kendte tilstand (til widgets) samt appens indstillinger

Alarmkoder gemmes aldrig. Historikken hentes kun til visning og gemmes ikke.

En eksporteret konfiguration indeholder adressen, tokenet og panelerne, krypteret med den adgangskode, brugeren har valgt. Brugeren bestemmer, hvor filen gemmes, og hvem der får den.

Hvis et ur med Alarmstrong er parret, sender telefonen adressen, tokenet, de valgte paneler og aktuelle advarsler til dette ur via Google Play-tjenester (Wear OS). Når uret ikke selv kan nå Home Assistant, går tilstande, kommandoer og en indtastet alarmkode også denne vej via telefonen. Uret gemmer tokenet krypteret og gemmer aldrig alarmkoder.

## 4. Tilladelser

- Netværk: forbindelse til Home Assistant
- Notifikationer, visning i fuld skærm og vibration: advarsel ved indgangsforsinkelse og alarm
- Forgrundstjeneste, start efter at enheden tændes, undtagelse fra batterioptimering: overvågning i baggrunden

## 5. Tredjeparter

Appen indeholder ingen analyseværktøjer og ingen reklamer. Linket til Ko-fi i indstillingerne åbner først webbrowseren efter bekræftelse; dér gælder Ko-fis privatlivspolitik.

## 6. Ændringer

Denne privatlivspolitik kan blive opdateret, når appen eller lovkravene ændrer sig.

## 7. Kontakt

Spørgsmål om privatliv: alarmstrong@robnice.de
