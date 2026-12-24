# Sensor-Web

[English](README.md) | **Deutsch**

Eine kleine Webseite, mit der du Testsensoren in Home Assistant schaltest. So kannst du zum Beispiel ausprobieren, wie die Alarmanlage [Alarmo](https://github.com/nielsfaber/alarmo) und die App Alarmstrong auf eine offene Tür oder einen Rauchmelder reagieren, ohne die echten Sensoren auszulösen.

Gedacht ist das Tool für Entwickler und Tester mit einem **Testsystem**. Wenn du hier einen Alarm auslöst, schaltet Alarmo auch angeschlossene Sirenen ein und verschickt Benachrichtigungen. Die Oberfläche ist Englisch.

<p align="center"><img src="screenshot.webp" alt="Sensor-Web mit den Testsensoren von drei Panels" width="320"></p>

## Inhaltsverzeichnis

- [Was es kann](#was-es-kann)
- [Voraussetzungen](#voraussetzungen)
  - [Testsensoren](#testsensoren)
- [Herunterladen](#herunterladen)
- [Konfiguration](#konfiguration)
- [Starten und stoppen](#starten-und-stoppen)
  - [Direkt mit Python](#direkt-mit-python)
  - [Mit Docker](#mit-docker)
  - [Als Dienst unter Linux (systemd)](#als-dienst-unter-linux-systemd)
- [Sicherheit](#sicherheit)

## Was es kann

- Die Seite liest die Panels und Sensoren automatisch aus Alarmo aus und zeigt sie nach Panels getrennt an. Wenn du in Alarmo etwas hinzufügst, erscheint es nach spätestens einer halben Minute.
- Manche Sensoren gehören zu mehreren Panels, zum Beispiel zu einem Bereich und zum Master. Sie werden bei jedem dieser Panels angezeigt und ändern sich überall, wenn du sie an einer Stelle schaltest.
- Du siehst auch den Zustand der Panels. Scharf schalten und entschärfen kannst du sie aber nur in der App.
- Die Seite ist mit einem Passwort geschützt. Wer es zehnmal falsch eingibt, wird für 10 Minuten gesperrt. Der Home-Assistant-Token wird nicht an den Browser übertragen.

## Voraussetzungen

- Python 3.9 oder neuer, keine weiteren Pakete, **oder** Docker
- Home Assistant mit Alarmo
- Testsensoren, siehe unten

Ohne eigenen Home Assistant kannst du Sensor-Web mit dem [Mockup-Server](../mockup-server/README.de.md#mit-sensor-web) verbinden, der schon Testsensoren mitbringt.

### Testsensoren

Einen echten Türkontakt kann Home Assistant nicht schalten. Deshalb brauchst du Testsensoren, hinter denen jeweils ein `input_boolean` mit dem gleichen Namen steht. Zu `binary_sensor.test_front_door` gehört also `input_boolean.test_front_door`. In der `configuration.yaml` von Home Assistant sieht das zum Beispiel so aus:

```yaml
input_boolean:
  test_front_door:
    name: Test front door

template:
  - binary_sensor:
      - name: Test front door
        unique_id: test_front_door
        device_class: door
        state: "{{ is_state('input_boolean.test_front_door', 'on') }}"
```

Starte Home Assistant neu und füge den neuen `binary_sensor` in Alarmo einem Bereich hinzu. Sensoren ohne ein solches `input_boolean` werden angezeigt, haben aber keinen Schalter.

## Herunterladen

Für dieses Tool brauchst du nicht das ganze Repository.

Mit Git (2.25 oder neuer). Neben diesem Ordner werden nur die Dateien im Hauptordner des Repositorys ausgecheckt. Aktualisieren mit `git pull`:

```
git clone --depth 1 --filter=blob:none --sparse https://github.com/robNice/AlarmStrong.git alarmstrong-sensor-web
cd alarmstrong-sensor-web
git sparse-checkout set tools/sensor-web
cd tools/sensor-web
```

Ohne Git, unter Linux. Das legt im aktuellen Verzeichnis den Ordner `sensor-web` an. Zum Aktualisieren führst du den Befehl an derselben Stelle erneut aus, deine `config.env` bleibt erhalten:

```
curl -L https://github.com/robNice/AlarmStrong/archive/refs/heads/main.tar.gz | tar xz --strip-components=2 --wildcards '*/tools/sensor-web'
cd sensor-web
```

## Konfiguration

Kopiere die Vorlage und trage die Werte ein:

```
cp config.env.example config.env
```

| Einstellung | Bedeutung |
|---|---|
| `HA_URL` | Adresse von Home Assistant, zum Beispiel `http://192.168.1.10:8123` |
| `HA_TOKEN` | Langlebiger Zugangstoken. In Home Assistant das Profil öffnen, dann den Reiter **Sicherheit** |
| `PASSWORD` | Passwort der Webseite, frei wählbar |
| `PORT` | Port der Webseite, vorgegeben ist `8090`. Gilt **nicht mit Docker**, dort änderst du den Port in `docker-compose.yml`, siehe [Mit Docker](#mit-docker) |
| `HOST` | Optional: Adresse, auf der der Server lauscht. Ohne Angabe sind es alle. Mit `127.0.0.1` ist die Seite nur auf diesem Rechner erreichbar |

Setze Werte mit Sonderzeichen wie `$` oder `#` in einfache Anführungszeichen. `config.env` enthält Geheimnisse und wird von Git ignoriert. Starte den Server nach jeder Änderung neu.

## Starten und stoppen

Führe die Befehle im Ordner des Tools (`sensor-web`) aus. Danach erreichst du die Seite unter `http://<server>:8090/`. Greifst du auf die Seite über ein anderes Gerät zu, musst du den Port eventuell in der Firewall freigeben.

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

Der Container startet nach einem Neustart des Rechners von selbst wieder, bis du ihn stoppst. Den Port stellst du mit Docker nicht in `config.env` ein, sondern in `docker-compose.yml`. Ändere dort die erste Zahl unter `ports`, für den Port 9000 zum Beispiel in `"9000:8090"`, und führe den Befehl zum Starten noch einmal aus. Trage als `HA_URL` nicht `localhost` ein, weil damit der Container selbst gemeint wäre, sondern die Adresse von Home Assistant in deinem Netzwerk.

### Als Dienst unter Linux (systemd)

Einmal installieren und starten:

```
sudo cp -r . /opt/sensor-web
sudo chmod 600 /opt/sensor-web/config.env
sudo cp /opt/sensor-web/sensor-web.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now sensor-web
```

| | |
|---|---|
| Starten | `sudo systemctl start sensor-web` |
| Stoppen | `sudo systemctl stop sensor-web` |
| Nicht mehr beim Hochfahren starten | `sudo systemctl disable sensor-web` |
| Protokoll | `journalctl -u sensor-web -f` |

Der Dienst nutzt die Konfiguration in `/opt/sensor-web/config.env`.

## Sicherheit

Die Seite verwendet kein HTTPS, daher wird das Passwort unverschlüsselt übertragen. Nutze sie nur im eigenen Netzwerk und wähle ein Passwort, das du sonst nirgends verwendest.
