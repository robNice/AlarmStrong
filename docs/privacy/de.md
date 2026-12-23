# Datenschutzerklaerung

[العربية](ar.md) | [Dansk](da.md) | **Deutsch** | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | [Italiano](it.md) | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Allgemeines

Alarmstrong steuert eine Alarmo-Alarmanlage in Home Assistant. Der Entwickler erhebt, speichert oder verarbeitet keine personenbezogenen Daten der Nutzer.

## 2. Netzwerkkommunikation

Die App kommuniziert ausschließlich mit dem vom Nutzer eingestellten Home-Assistant-Server. Übertragen wird, was zum Steuern und Überwachen der Alarmanlage nötig ist: der Zugriffstoken, Befehle, ein eingegebener Alarm-Code sowie Zustände und Verlauf der Panels und ihrer Sensoren.

Bei einer Adresse mit https:// ist das verschlüsselt. Bei einer Adresse mit http:// nicht; die App warnt, bevor eine solche Adresse verwendet wird.

Ist die Überwachung im Hintergrund eingeschaltet, hält die App diese Verbindung auch offen, wenn sie geschlossen ist.

## 3. Daten auf dem Geraet

- Adresse des Home-Assistant-Servers
- Zugriffstoken, verschlüsselt mit einem Schlüssel des Android Keystore
- gewählte Panels mit ihren Namen und Icons, der letzte bekannte Zustand der Panels (für die Widgets) sowie die Einstellungen der App

Alarm-Codes werden nie gespeichert. Der Verlauf wird nur zur Anzeige geladen und nicht gespeichert.

Eine exportierte Konfiguration enthält Adresse, Token und Panels, verschlüsselt mit dem vom Nutzer gewählten Passwort. Der Nutzer entscheidet, wo die Datei liegt und wer sie bekommt.

Ist eine Uhr mit Alarmstrong gekoppelt, überträgt das Handy Adresse, Token, gewählte Panels sowie laufende Warnungen über die Google-Play-Dienste (Wear OS) an diese Uhr. Kann die Uhr Home Assistant nicht selbst erreichen, laufen auch Zustände, Befehle und ein eingegebener Alarm-Code auf diesem Weg über das Handy. Die Uhr speichert den Token verschlüsselt, Alarm-Codes speichert sie nie.

## 4. Berechtigungen

- Netzwerk: Verbindung zu Home Assistant
- Benachrichtigungen, Vollbildanzeige und Vibration: Warnung bei Eingangsverzögerung und Alarm
- Vordergrunddienst, Start nach dem Einschalten, Ausnahme von der Akku-Optimierung: Überwachung im Hintergrund

## 5. Drittanbieter

Die App enthält keine Analyse-Tools und keine Werbung. Der Ko-fi-Link in den Einstellungen öffnet den Webbrowser erst nach einer Bestätigung; dort gilt die Datenschutzerklärung von Ko-fi.

## 6. Aenderungen

Diese Datenschutzerklärung kann aktualisiert werden, wenn sich die App oder rechtliche Anforderungen ändern.

## 7. Kontakt

Fragen zum Datenschutz: alarmstrong@robnice.de
