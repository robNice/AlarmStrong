# Integritetspolicy

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | **Svenska** | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Allmänt

Alarmstrong styr ett Alarmo-larmsystem i Home Assistant. Utvecklaren samlar inte in, lagrar eller behandlar några personuppgifter om användarna.

## 2. Nätverkskommunikation

Appen kommunicerar bara med den Home Assistant-server som användaren har angett. Den överför det som behövs för att styra och övervaka larmsystemet: åtkomsttoken, kommandon, en angiven larmkod samt panelernas och deras sensorers status och historik.

Med en https://-adress är detta krypterat. Med en http://-adress är det inte det; appen varnar innan en sådan adress används.

Om övervakning i bakgrunden är aktiverad håller appen den här anslutningen öppen även när den är stängd.

## 3. Data på enheten

- Home Assistant-serverns adress
- åtkomsttoken, krypterad med en nyckel från Android Keystore
- valda paneler med namn och ikoner, panelernas senast kända läge (för widgetarna) samt appens inställningar

Larmkoder lagras aldrig. Historiken hämtas bara för visning och lagras inte.

En exporterad konfiguration innehåller adressen, token och panelerna, krypterade med det lösenord som användaren har valt. Användaren bestämmer var filen sparas och vem som får den.

Om en klocka med Alarmstrong är parkopplad skickar telefonen adressen, token, de valda panelerna och pågående varningar till klockan via Google Play-tjänster (Wear OS). När klockan inte själv kan nå Home Assistant går även status, kommandon och en angiven larmkod den här vägen via telefonen. Klockan lagrar token krypterad och lagrar aldrig larmkoder.

## 4. Behörigheter

- Nätverk: anslutning till Home Assistant
- Aviseringar, visning i helskärm och vibration: varning vid inpasseringsfördröjning och larm
- Förgrundstjänst, start efter att enheten slagits på, undantag från batterioptimering: övervakning i bakgrunden

## 5. Tredje part

Appen innehåller inga analysverktyg och ingen reklam. Länken till Ko-fi i inställningarna öppnar webbläsaren först efter bekräftelse; där gäller Ko-fis integritetspolicy.

## 6. Ändringar

Den här integritetspolicyn kan uppdateras när appen eller lagkraven ändras.

## 7. Kontakt

Frågor om integritet: alarmstrong@robnice.de
