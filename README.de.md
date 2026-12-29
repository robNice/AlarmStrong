<img src="docs/icon.png" alt="Icon von Alarmstrong" width="96">

# Alarmstrong

[English](README.md) | **Deutsch**

Android- und Wear-OS-App für die Alarmanlage [Alarmo](https://github.com/nielsfaber/alarmo) in [Home Assistant](https://www.home-assistant.io). Du kannst die Anlage damit scharf schalten und entschärfen und wirst bei einem Alarm am Handy und auf der Uhr gewarnt.

Alarmstrong (ausgesprochen "Al Armstrong") verbindet sich direkt mit deinem eigenen Home Assistant. Du brauchst dafür kein Konto und es ist kein weiterer Server beteiligt. Die App enthält weder Werbung noch Analyse-Tools.

## Inhaltsverzeichnis

- [Funktionen](#funktionen)
- [Screenshots](#screenshots)
- [Voraussetzungen](#voraussetzungen)
- [Installation](#installation)
- [Einrichtung](#einrichtung)
- [Genauer Verlauf der Sensoren](#genauer-verlauf-der-sensoren)
- [Warnungen am Handy](#warnungen-am-handy)
- [Uhr-App](#uhr-app)
- [Konfiguration teilen](#konfiguration-teilen)
- [Sprachen](#sprachen)
- [Datenschutz](#datenschutz)
- [Selbst bauen](#selbst-bauen)
- [Testwerkzeug: Sensor-Web](#testwerkzeug-sensor-web)
- [Testwerkzeug: Mockup-Server](#testwerkzeug-mockup-server)
- [Projekt foerdern](#projekt-foerdern)
- [Lizenz](#lizenz)

## Funktionen

- Übersicht über alle Alarmo-Panels, für die du Namen, Icons und Reihenfolge selbst festlegen kannst
- Alle in Alarmo eingerichteten Modi lassen sich mit einem Tipp schalten, bei Bedarf mit Code
- Hinweis auf offene Sensoren mit der Möglichkeit, trotzdem scharf zu schalten
- Sensoren und Ereignisse der letzten 7 Tage zu jedem Panel. Der genaue Verlauf einzelner Sensoren lässt sich mit einem Label in Home Assistant einschalten, siehe [unten](#genauer-verlauf-der-sensoren)
- Eigene Töne für Eingangsverzögerung und Alarm, die auf Wunsch auch im Lautlos-Modus zu hören sind
- Anzeige von Warnung und Alarm über dem Sperrbildschirm
- Widget für den Startbildschirm und, wo das Gerät es anbietet, den Sperrbildschirm (nicht auf Samsung-Handys)
- Uhr-App für Wear OS mit Vibration am Handgelenk
- Verschlüsselte Konfigurationsdatei, um weitere Geräte einzurichten
- Helles und dunkles Design
- Hilfe mit Screenshots in der App

## Screenshots

| Übersicht | Panel | Code |
|:---:|:---:|:---:|
| <img src="app/src/main/assets/help/de/main.webp" alt="Übersicht mit zwei Panels" width="240"> | <img src="app/src/main/assets/help/de/detail.webp" alt="Panel mit seinen Sensoren" width="240"> | <img src="app/src/main/assets/help/de/code.webp" alt="Tastenfeld für den Code" width="240"> |

| Alarm | Panel-Auswahl | Töne und Verhalten |
|:---:|:---:|:---:|
| <img src="app/src/main/assets/help/de/alarm.webp" alt="Alarm im Vollbild" width="240"> | <img src="app/src/main/assets/help/de/settings_display.webp" alt="Auswahl der Panels in den Einstellungen" width="240"> | <img src="app/src/main/assets/help/de/settings_behavior.webp" alt="Einstellungen für Warnungen" width="240"> |

<p align="center"><img src="app/src/main/assets/help/de/watch.webp" alt="Alarmstrong auf der Uhr" width="400"></p>

## Voraussetzungen

- Home Assistant mit eingerichteter Integration [Alarmo](https://github.com/nielsfaber/alarmo)
- Handy mit Android 10 oder neuer
- Optional: Uhr mit Wear OS 3 oder neuer, mit dem Handy gekoppelt

## Installation

Lade die APK unter [Releases](https://github.com/robNice/AlarmStrong/releases) herunter und öffne sie auf dem Handy. Android fragt einmalig, ob Apps aus dieser Quelle installiert werden dürfen.

Die Uhr-App ist eine eigene APK (`alarmstrong-wear-…`) und wird mit `adb` installiert. Nimm für Handy und Uhr Dateien aus derselben Quelle: Sie finden sich nur, wenn sie mit demselben Schlüssel signiert sind.

## Einrichtung

1. Öffne in Home Assistant dein Profil und dort den Reiter **Sicherheit**. Erstelle unter **Langlebige Zugriffstoken** einen Token und kopiere ihn sofort, denn er wird nur einmal angezeigt. Der Benutzer braucht dafür keine Administratorrechte.
2. Öffne in Alarmstrong die Einstellungen und trage die Adresse deines Home Assistant und den Token ein.
3. Tippe auf **Verbindung prüfen** und wähle danach unter **Anzeige** deine Panels.
4. Tippe auf **Speichern**.

Wenn du die App unterwegs nutzen möchtest, muss dein Home Assistant von außen erreichbar sein, zum Beispiel über ein VPN oder Home Assistant Cloud. Mit einer `http://`-Adresse ist die Verbindung nicht verschlüsselt. Nutze sie deshalb nur im eigenen Netz.

Ob für Scharfschalten, Entschärfen oder Moduswechsel ein Code nötig ist, legst du in Alarmo fest.

## Genauer Verlauf der Sensoren

Auf der Seite eines Panels zeigt **Letzte Ereignisse**, wann es scharf oder unscharf geschaltet wurde und wann es einen Alarm gab. Dabei steht auch der Sensor, der den Alarm ausgelöst hat. Zusätzlich kannst du den genauen Verlauf einzelner Sensoren einschalten, um zum Beispiel zu sehen, wann eine Tür geöffnet und geschlossen wurde. Standardmäßig ist das ausgeschaltet. Gesteuert wird es in Home Assistant:

1. Öffne in Home Assistant **Einstellungen > Bereiche, Labels & Zonen** und lege ein Label an, das genau `Alarmstrong History` heißt.
2. Öffne den Sensor und füge das Label in seinen Einstellungen hinzu. Es muss an der Entität selbst hängen, weil ein Label am Gerät nicht zählt.

Die App übernimmt die Änderung sofort, und sie gilt für alle Handys, die diesen Home Assistant nutzen. Sensoren, die du in YAML angelegt hast, brauchen eine `unique_id`, weil Home Assistant ihnen sonst kein Label geben kann.

## Warnungen am Handy

Alarmstrong hält die Verbindung zu Home Assistant im Hintergrund offen, damit Warnungen auch bei geschlossener App ankommen. Android zeigt dafür eine stille, dauerhafte Benachrichtigung. Damit das zuverlässig klappt:

- Erlaube Benachrichtigungen.
- Schalte die Akku-Optimierung für Alarmstrong aus (die App bietet das unter **Verhalten** an).
- Achte darauf, dass das Handy Home Assistant erreicht.

> **Wichtig:** Verlasse dich bitte nicht allein auf das Handy. Wenn es kein Netz hat, der Akku leer ist oder das Gerät ausgeschaltet ist, kommt keine Warnung an. Alarmstrong ersetzt weder eine Sirene noch eine zertifizierte Alarmanlage.

## Uhr-App

Auf der Uhr musst du nichts einrichten, weil sie die Verbindung und die Panels vom Handy übernimmt. Normalerweise steuert sie Home Assistant direkt. Wenn sie es nicht erreicht, nutzt sie die Verbindung des Handys. Die Warnungen bei einer Eingangsverzögerung oder einem Alarm kommen immer vom Handy.

## Konfiguration teilen

**Teilen** exportiert Adresse, Token und Panels in eine Datei, die mit einem Passwort deiner Wahl verschlüsselt ist. Importiere sie auf einem anderen Gerät, um es genauso einzurichten. Deine Alarm-Codes sind nicht in der Datei enthalten.

## Sprachen

Arabisch, brasilianisches Portugiesisch, Dänisch, Deutsch, Englisch, Finnisch, Französisch, Griechisch, Isländisch, Italienisch, Japanisch, Koreanisch, Niederländisch, Norwegisch, Polnisch, Portugiesisch, Russisch, Schwedisch, Spanisch, Türkisch und Ukrainisch. Die App verwendet die Sprache des Handys. Ab Android 13 kannst du die Sprache auch in den Systemeinstellungen der App wählen.

Korrekturen von Muttersprachlern sind als [Issue](https://github.com/robNice/AlarmStrong/issues) willkommen.

## Datenschutz

Die App kommuniziert nur mit dem Home-Assistant-Server, den du einträgst, und gegebenenfalls mit deiner gekoppelten Uhr. Dein Token wird verschlüsselt gespeichert. Alarm-Codes speichert die App nicht. Die vollständige [Datenschutzerklärung](docs/privacy/de.md) steht auch in der App.

## Selbst bauen

Du brauchst JDK 17 und das Android SDK.

```
./gradlew :app:assembleGithubDebug
./gradlew :wear:assembleDebug
```

Zum Entwickeln ohne Alarmanlage ahmt `store/tools/mock_alarmo.py` einen Home Assistant mit Alarmo nach.

## Testwerkzeug: Sensor-Web

Sensor-Web ist eine kleine Webseite, mit der du Testsensoren in Home Assistant schaltest. Sie ist für Entwickler und Tester gedacht, die sehen möchten, wie Alarmo und Alarmstrong zum Beispiel auf eine offene Tür oder einen Rauchmelder reagieren, ohne dafür echte Sensoren auslösen zu müssen. Die Seite holt sich die Sensoren aus Alarmo und zeigt sie nach Panels getrennt an. Für die Nutzung der App brauchst du dieses Tool nicht und du solltest es nur mit einem Testsystem verwenden.

<p align="center"><img src="tools/sensor-web/screenshot.webp" alt="Sensor-Web mit den Testsensoren von drei Panels" width="320"></p>

Einrichtung, Konfiguration, Starten und Stoppen: [tools/sensor-web/README.de.md](tools/sensor-web/README.de.md).

## Testwerkzeug: Mockup-Server

Der Mockup-Server ahmt einen Home Assistant mit Alarmo nach, damit du die App auch ohne Alarmanlage ausprobieren kannst. Er ist für Entwickler und für Testergruppen gedacht, weil jeder Tester eine eigene Alarmanlage bekommt. Die Sensoren schaltest du auf einer Webseite, die der Server mitbringt, oder mit Sensor-Web. Für die Nutzung der App brauchst du dieses Tool nicht.

Einrichtung, Konfiguration, Starten und Stoppen: [tools/mockup-server/README.de.md](tools/mockup-server/README.de.md).

## Projekt foerdern

Alarmstrong ist ein Herzensprojekt. Wenn es dir gefällt, kannst du es mit einem Kaffee auf [Ko-fi](https://ko-fi.com/robnice) unterstützen.

## Lizenz

[MIT](LICENSE)

Alarmstrong ist ein unabhängiges Projekt und steht in keiner Verbindung zu Home Assistant oder Alarmo.
