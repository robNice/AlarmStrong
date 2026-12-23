# Privacybeleid

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | **Nederlands** | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Algemeen

Alarmstrong bedient een Alarmo-alarmsysteem in Home Assistant. De ontwikkelaar verzamelt, bewaart of verwerkt geen persoonsgegevens van de gebruikers.

## 2. Netwerkcommunicatie

De app communiceert alleen met de Home Assistant-server die de gebruiker heeft ingesteld. Verstuurd wordt wat nodig is om het alarmsysteem te bedienen en te bewaken: het toegangstoken, opdrachten, een ingevoerde alarmcode en de statussen en geschiedenis van de panelen en hun sensoren.

Bij een adres met https:// is dit versleuteld. Bij een adres met http:// niet; de app waarschuwt voordat zo'n adres wordt gebruikt.

Als bewaking op de achtergrond aanstaat, houdt de app deze verbinding ook open terwijl de app gesloten is.

## 3. Gegevens op het apparaat

- adres van de Home Assistant-server
- toegangstoken, versleuteld met een sleutel uit de Android Keystore
- gekozen panelen met hun namen en pictogrammen, de laatst bekende status van de panelen (voor de widgets) en de instellingen van de app

Alarmcodes worden nooit opgeslagen. De geschiedenis wordt alleen geladen om te tonen en niet opgeslagen.

Een geëxporteerde configuratie bevat het adres, het token en de panelen, versleuteld met het wachtwoord dat de gebruiker heeft gekozen. De gebruiker bepaalt waar het bestand wordt bewaard en wie het krijgt.

Als er een horloge met Alarmstrong is gekoppeld, stuurt de telefoon het adres, het token, de gekozen panelen en lopende waarschuwingen via Google Play-services (Wear OS) naar dit horloge. Zolang het horloge Home Assistant niet zelf kan bereiken, gaan ook statussen, opdrachten en een ingevoerde alarmcode langs deze weg via de telefoon. Het horloge slaat het token versleuteld op en slaat alarmcodes nooit op.

## 4. Rechten

- Netwerk: verbinding met Home Assistant
- Meldingen, weergave op volledig scherm en trillen: waarschuwing bij inloopvertraging en alarm
- Voorgrondservice, starten na het aanzetten, uitzondering op batterijoptimalisatie: bewaking op de achtergrond

## 5. Derden

De app bevat geen analysetools en geen reclame. De link naar Ko-fi in de instellingen opent de webbrowser pas na bevestiging; daar geldt het privacybeleid van Ko-fi.

## 6. Wijzigingen

Dit privacybeleid kan worden bijgewerkt als de app of de wettelijke eisen veranderen.

## 7. Contact

Vragen over privacy: alarmstrong@robnice.de
