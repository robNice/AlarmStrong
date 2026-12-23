# Sensor-Web

[English](README.md) | **Deutsch**

Eine kleine Webseite, mit der du die Testsensoren eines Home Assistant mit [Alarmo](https://github.com/nielsfaber/alarmo) schaltest. Mit einem Klick öffnest du eine Tür oder löst einen Rauchmelder aus und siehst, wie Alarmo und die App Alarmstrong reagieren, ohne durchs Haus zu laufen.

Gedacht ist das Tool für Entwickler und Tester mit einem **Testsystem**. Ein hier ausgelöster Alarm ist für Alarmo ein echter, mit Sirenen und Benachrichtigungen. Die Oberfläche ist Englisch.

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

- Liest Panels und Sensoren selbst aus Alarmo aus und zeigt sie nach Panels getrennt. Neue Sensoren und Panels erscheinen innerhalb einer halben Minute.
- Ein Sensor, der zu mehreren Panels gehört, zum Beispiel zu einem Bereich und zum Master, steht bei jedem davon. Schaltest du ihn an einer Stelle, schaltet er überall mit.
- Zeigt den Zustand der Panels. Scharf und unscharf schaltest du sie in der App.
- Fragt nach einem Passwort. Der Home-Assistant-Token bleibt auf dem Server. Nach 10 falschen Passwörtern ist eine Adresse 10 Minuten gesperrt.

## Voraussetzungen

- Python 3.9 oder neuer, keine weiteren Pakete, **oder** Docker
- Home Assistant mit Alarmo
- Testsensoren, siehe unten

### Testsensoren

Einen echten Türkontakt kann Home Assistant nicht schalten. Schaltbar ist ein Sensor hier, wenn ein `input_boolean` mit gleichem Namen dahintersteht: Zu `binary_sensor.test_front_door` gehört `input_boolean.test_front_door`. Zum Beispiel in der `configuration.yaml` von Home Assistant:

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
git clone --depth 1 --filter=blob:none --sparse https://github.com/robNice/AlarmStrong.git
cd AlarmStrong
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
| `PORT` | Port der Webseite, vorgegeben ist `8090` |
| `HOST` | Optional: Adresse, auf der der Server lauscht. Ohne Angabe alle; `127.0.0.1` erlaubt nur diesen Rechner |

Setze Werte mit Sonderzeichen wie `$` oder `#` in einfache Anführungszeichen. `config.env` enthält Geheimnisse und wird von Git ignoriert. Starte den Server nach jeder Änderung neu.

## Starten und stoppen

Führe die Befehle im Ordner des Tools (`sensor-web`) aus. Öffne danach `http://<server>:8090/`; für den Zugriff von anderen Geräten muss der Port eventuell in der Firewall freigegeben werden.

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

Der Container startet nach einem Neustart des Rechners von selbst wieder, bis du ihn stoppst. Mit Docker stellst du den Port nicht in `config.env` ein, sondern in `docker-compose.yml`: die erste Zahl unter `ports`. `localhost` in `HA_URL` wäre der Container selbst, nimm deshalb die Adresse in deinem Netzwerk.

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

Die Seite läuft ohne HTTPS, das Passwort geht also unverschlüsselt durchs Netz. Nutze sie nur im eigenen Netzwerk und mit einem Passwort, das du nirgends sonst verwendest.
