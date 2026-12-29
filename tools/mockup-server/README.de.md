# Mockup-Server

[English](README.md) | **Deutsch**

Ein kleiner Server, der einen Home Assistant mit der Alarmanlage [Alarmo](https://github.com/nielsfaber/alarmo) nachahmt. Damit kannst du die App Alarmstrong ausprobieren, ohne eine Alarmanlage oder Home Assistant zu besitzen. Gedacht ist er für Entwickler und für alle, die eine Gruppe von Testern mit der App arbeiten lassen möchten.

Jeder Tester bekommt eine **eigene Alarmanlage**, sodass niemand den anderen in die Quere kommt. Die Oberfläche ist Englisch.

## Inhaltsverzeichnis

- [Was er kann](#was-er-kann)
- [Voraussetzungen](#voraussetzungen)
- [Herunterladen](#herunterladen)
- [Konfiguration](#konfiguration)
- [Starten und stoppen](#starten-und-stoppen)
  - [Direkt mit Python](#direkt-mit-python)
  - [Mit Docker](#mit-docker)
  - [Als Dienst unter Linux (systemd)](#als-dienst-unter-linux-systemd)
- [Die App verbinden](#die-app-verbinden)
- [Sensoren auslösen](#sensoren-auslösen)
  - [Mit Sensor-Web](#mit-sensor-web)
- [Anleitung für deine Tester](#anleitung-für-deine-tester)
- [Sicherheit](#sicherheit)

## Was er kann

- Jede Alarmanlage hat die Panels House und Garage, ein Master-Panel für beide und sechs Sensoren. Sie wird angelegt, sobald jemand einen neuen Token benutzt.
- Die Panels verhalten sich weitgehend wie die von Alarmo. Das Scharfschalten im Modus „Abwesend“ dauert 15 Sekunden. Wird danach die Haustür geöffnet, bleiben 20 Sekunden zum Entschärfen, bevor der Alarm losgeht. Ein offenes Fenster verhindert das Scharfschalten, und der Rauchmelder löst jederzeit Alarm aus. Ein Alarm endet spätestens nach 10 Minuten.
- Die Sensoren schaltest du auf einer Webseite, die der Server mitbringt. Dort können Tester ihre Alarmanlage auch zurücksetzen.
- Mit einem zweiten Schalter auf der Webseite bekommt ein Sensor das Label „Alarmstrong History“ oder verliert es wieder. Die App zeigt nur Sensoren mit diesem Label im Verlauf eines Panels an. Am Anfang hat es nur die Haustür.
- Alles wird nur im Arbeitsspeicher gehalten. Nach einem Neustart des Servers beginnen alle Alarmanlagen von vorn, die Token bleiben aber gültig. Alarmanlagen, die 14 Tage lang nicht benutzt wurden, werden entfernt.

Der Server kennt nur den Teil von Home Assistant, den die App braucht. Einen Test mit einem echten Home Assistant ersetzt er deshalb nicht.

## Voraussetzungen

Python 3.9 oder neuer, keine weiteren Pakete, **oder** Docker

## Herunterladen

Du brauchst für dieses Tool nicht das ganze Repository.

Mit Git (ab 2.25). Neben diesem Ordner werden nur die Dateien im obersten Ordner des Repositorys ausgecheckt. Aktualisieren kannst du mit `git pull`:

```
git clone --depth 1 --filter=blob:none --sparse https://github.com/robNice/AlarmStrong.git alarmstrong-mockup-server
cd alarmstrong-mockup-server
git sparse-checkout set tools/mockup-server
cd tools/mockup-server
```

Ohne Git, unter Linux. Dabei entsteht der Ordner `mockup-server` im aktuellen Verzeichnis. Zum Aktualisieren führst du den Befehl dort noch einmal aus, deine `config.env` bleibt dabei erhalten:

```
curl -L https://github.com/robNice/AlarmStrong/archive/refs/heads/main.tar.gz | tar xz --strip-components=2 --wildcards '*/tools/mockup-server'
cd mockup-server
```

## Konfiguration

Kopiere die Vorlage und trage die Werte ein:

```
cp config.env.example config.env
```

| Einstellung | Bedeutung |
|---|---|
| `ACCESS_KEY` | Gemeinsamer Schlüssel für alle Tester, den du dir selbst ausdenkst. Jeder Tester hängt einen Bindestrich und einen eigenen Namen an und erhält so seinen Token. Aus dem Schlüssel `sommer24` werden zum Beispiel die Token `sommer24-anna` und `sommer24-bernd`, und zu jedem gehört eine eigene Alarmanlage. Ohne den Schlüssel kann niemand den Server benutzen |
| `ALARM_CODE` | Code zum Entschärfen der Alarmanlagen, nur Ziffern |
| `PORT` | Port des Servers, normalerweise `8124`. Gilt **nicht mit Docker**, dort änderst du den Port in `docker-compose.yml`, siehe [Mit Docker](#mit-docker) |
| `HOST` | Optional: Adresse, auf der der Server erreichbar ist. Ohne Angabe sind das alle Adressen. Mit `127.0.0.1` ist er nur auf diesem Rechner erreichbar |

Setze Werte mit Sonderzeichen wie `$` oder `#` in einfache Anführungszeichen. `config.env` wird von Git ignoriert. Starte den Server nach jeder Änderung neu.

## Starten und stoppen

Führe die Befehle im Ordner des Tools (`mockup-server`) aus. Greifst du auf den Server über ein anderes Gerät zu, musst du den Port eventuell in der Firewall freigeben.

### Direkt mit Python

| | |
|---|---|
| Starten | `python3 app.py` (Windows: `python app.py`) |
| Stoppen | `Strg+C` im selben Fenster |

### Mit Docker

| | |
|---|---|
| Starten | `docker compose up -d --build` |
| Stoppen | `docker compose down` |
| Protokoll | `docker compose logs -f` |

Der Container startet nach einem Neustart des Rechners von selbst wieder, bis du ihn stoppst. Den Port stellst du mit Docker nicht in `config.env` ein, sondern in `docker-compose.yml`. Ändere dort die erste Zahl unter `ports`, für den Port 9000 zum Beispiel in `"9000:8124"`, und führe den Befehl zum Starten noch einmal aus.

### Als Dienst unter Linux (systemd)

Einmal installieren und starten:

```
sudo cp -r . /opt/mockup-server
sudo chmod 600 /opt/mockup-server/config.env
sudo cp /opt/mockup-server/mockup-server.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now mockup-server
```

| | |
|---|---|
| Starten | `sudo systemctl start mockup-server` |
| Stoppen | `sudo systemctl stop mockup-server` |
| Nicht mehr beim Hochfahren starten | `sudo systemctl disable mockup-server` |
| Protokoll | `journalctl -u mockup-server -f` |

Der Dienst nutzt die Konfiguration in `/opt/mockup-server/config.env`.

## Die App verbinden

Trage in der App unter Einstellungen > Verbindung Folgendes ein:

- **Adresse:** `http://<server>:8124`
- **Token:** den `ACCESS_KEY`, einen Bindestrich und einen Namen deiner Wahl, zum Beispiel `<ACCESS_KEY>-anna42`

Der Name braucht 3 bis 40 Zeichen. Erlaubt sind Buchstaben ohne Umlaute und Akzente, Ziffern, `-` und `_`. Die Groß- und Kleinschreibung spielt dabei keine Rolle. Anmelden musst du den Namen nirgends. Wer denselben Token benutzt, teilt sich dieselbe Alarmanlage, zum Beispiel mit einem zweiten Handy.

## Sensoren auslösen

Öffne `http://<server>:8124/` im Browser und melde dich mit demselben Token an wie in der App. Dort kannst du Türen und Fenster öffnen, Bewegungsmelder und Rauchmelder auslösen und die Alarmanlage zurücksetzen.

Mit dem kleinen Schalter „In history“ legst du fest, ob ein Sensor in der App unter „Letzte Ereignisse“ erscheint. Er setzt das Label „Alarmstrong History“, das du in einem echten Home Assistant der Entität geben würdest. Eine verbundene App übernimmt die Änderung sofort.

### Mit Sensor-Web

Auch [Sensor-Web](../sensor-web/README.de.md) lässt sich statt mit einem Home Assistant mit dem Mockup-Server verbinden. Trage dafür als `HA_URL` die Adresse des Mockup-Servers und als `HA_TOKEN` einen Token ein, wie er oben beschrieben ist. Sensor-Web schaltet dann die Sensoren der Alarmanlage, die zu diesem Token gehört. Für eine Gruppe von Testern ist die Webseite des Mockup-Servers besser geeignet, weil dort jeder seine eigene Alarmanlage erreicht.

## Anleitung für deine Tester

Diesen Text kannst du kopieren und die Werte in spitzen Klammern ersetzen. Eine englische Fassung findest du in der [englischen README](README.md#instructions-for-your-testers).

> Alarmstrong steuert die Alarmanlage Alarmo in Home Assistant. Für den Test brauchst du beides nicht, weil wir dir eine eigene simulierte Alarmanlage bereitstellen.
>
> 1. Öffne in der App Einstellungen > Verbindung und trage die Adresse `http://<server>:8124` ein. Die App warnt dich vor der unverschlüsselten Verbindung. Tippe dann auf „http:// verwenden“.
> 2. Trage als Token `<ACCESS_KEY>-` und dahinter einen Namen ein, den vermutlich niemand sonst benutzt, zum Beispiel `<ACCESS_KEY>-anna42`.
> 3. Wähle unter Anzeige deine Panels aus und speichere.
> 4. Schalte ein Panel scharf. Zum Entschärfen brauchst du den Code `<ALARM_CODE>`.
> 5. Öffne `http://<server>:8124/` im Browser und melde dich mit demselben Token an. Öffne dort die Haustür, während die Alarmanlage scharf ist, oder löse den Rauchmelder aus und beobachte, wie die App reagiert.

## Sicherheit

- Der Server verwendet kein HTTPS, daher werden die Token unverschlüsselt übertragen. Wähle einen `ACCESS_KEY`, den du sonst nirgends verwendest, und benutze in den Token keine echten Namen.
- Der Server kann nichts Echtes steuern. Er hat keine Benutzerverwaltung und keine Befehle, mit denen sich seine Einrichtung ändern ließe, und er schreibt keine Dateien. Die Anzahl der Verbindungen und Alarmanlagen ist begrenzt.
- Wer den Token eines anderen Testers kennt, kann auch dessen Alarmanlage benutzen.
