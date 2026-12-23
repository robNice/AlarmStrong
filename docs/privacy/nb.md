# Personvernerklæring

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | **Norsk bokmål** | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Generelt

Alarmstrong styrer et Alarmo-alarmsystem i Home Assistant. Utvikleren samler ikke inn, lagrer eller behandler personopplysninger om brukerne.

## 2. Nettverkskommunikasjon

Appen kommuniserer bare med Home Assistant-serveren som brukeren har angitt. Den overfører det som trengs for å styre og overvåke alarmsystemet: tilgangstokenet, kommandoer, en alarmkode som skrives inn, og tilstandene og historikken til panelene og sensorene deres.

Med en https://-adresse er dette kryptert. Med en http://-adresse er det ikke det; appen advarer før en slik adresse brukes.

Hvis overvåking i bakgrunnen er slått på, holder appen denne forbindelsen åpen også når den er lukket.

## 3. Data på enheten

- adressen til Home Assistant-serveren
- tilgangstoken, kryptert med en nøkkel fra Android Keystore
- valgte paneler med navn og ikoner, sist kjente tilstand for panelene (for widgetene) og innstillingene i appen

Alarmkoder lagres aldri. Historikken lastes bare inn for visning og lagres ikke.

En eksportert konfigurasjon inneholder adressen, tokenet og panelene, kryptert med passordet brukeren har valgt. Brukeren bestemmer hvor filen lagres og hvem som får den.

Hvis en klokke med Alarmstrong er paret, sender telefonen adressen, tokenet, de valgte panelene og pågående varsler til denne klokken via Google Play-tjenester (Wear OS). Når klokken ikke selv kan nå Home Assistant, går også tilstander, kommandoer og en alarmkode som skrives inn, denne veien via telefonen. Klokken lagrer tokenet kryptert og lagrer aldri alarmkoder.

## 4. Tillatelser

- Nettverk: forbindelse til Home Assistant
- Varsler, visning i fullskjerm og vibrasjon: varsel om inngangsforsinkelse og alarm
- Forgrunnstjeneste, start etter at enheten slås på, unntak fra batterioptimalisering: overvåking i bakgrunnen

## 5. Tredjeparter

Appen inneholder ingen analyseverktøy og ingen reklame. Lenken til Ko-fi i innstillingene åpner nettleseren først etter bekreftelse; der gjelder personvernerklæringen til Ko-fi.

## 6. Endringer

Denne personvernerklæringen kan bli oppdatert når appen eller lovkrav endres.

## 7. Kontakt

Spørsmål om personvern: alarmstrong@robnice.de
