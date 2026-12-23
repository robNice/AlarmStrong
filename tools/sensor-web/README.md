# Sensor-Web

**English** | [Deutsch](README.de.md)

A small web page to switch the test sensors of a Home Assistant with [Alarmo](https://github.com/nielsfaber/alarmo). Open a door or set off a smoke detector with one click and watch how Alarmo and the Alarmstrong app react, without walking through the house.

It is meant for developers and testers with a **test system**. An alarm triggered here is a real one for Alarmo, including sirens and notifications.

<p align="center"><img src="screenshot.webp" alt="Sensor-Web with the test sensors of three panels" width="320"></p>

## Table of Contents

- [What it does](#what-it-does)
- [Requirements](#requirements)
  - [Test sensors](#test-sensors)
- [Download](#download)
- [Configuration](#configuration)
- [Starting and stopping](#starting-and-stopping)
  - [Directly with Python](#directly-with-python)
  - [With Docker](#with-docker)
  - [As a service on Linux (systemd)](#as-a-service-on-linux-systemd)
- [Security](#security)

## What it does

- Reads the panels and sensors from Alarmo by itself and shows them grouped by panel. New sensors and panels appear within half a minute.
- A sensor that belongs to several panels, for example to an area and to the master, is listed under each of them. Switching it in one place switches it everywhere.
- Shows the state of the panels. Arm and disarm them in the app.
- Asks for a password. The Home Assistant token stays on the server. After 10 wrong passwords an address is blocked for 10 minutes.

## Requirements

- Python 3.9 or later, no further packages, **or** Docker
- Home Assistant with Alarmo
- Test sensors, see below

### Test sensors

Home Assistant cannot switch a real door contact. A sensor can be switched here if there is an `input_boolean` with the same name behind it: `binary_sensor.test_front_door` belongs to `input_boolean.test_front_door`. For example in the `configuration.yaml` of Home Assistant:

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

Restart Home Assistant and add the new `binary_sensor` to an area in Alarmo. Sensors without such an `input_boolean` are shown, but have no switch.

## Download

You do not need the whole repository for this tool.

With Git (2.25 or later). Besides this folder, only the files in the top folder of the repository are checked out. Update with `git pull`:

```
git clone --depth 1 --filter=blob:none --sparse https://github.com/robNice/AlarmStrong.git
cd AlarmStrong
git sparse-checkout set tools/sensor-web
cd tools/sensor-web
```

Without Git, on Linux. This creates the folder `sensor-web` in the current directory. To update, run the command there again; your `config.env` is kept:

```
curl -L https://github.com/robNice/AlarmStrong/archive/refs/heads/main.tar.gz | tar xz --strip-components=2 --wildcards '*/tools/sensor-web'
cd sensor-web
```

## Configuration

Copy the template and fill in the values:

```
cp config.env.example config.env
```

| Setting | Meaning |
|---|---|
| `HA_URL` | Address of Home Assistant, for example `http://192.168.1.10:8123` |
| `HA_TOKEN` | Long-lived access token. In Home Assistant, open your profile, then the **Security** tab |
| `PASSWORD` | Password of the web page, choose one |
| `PORT` | Port of the web page, `8090` by default |
| `HOST` | Optional: address to listen on. By default all; `127.0.0.1` allows only this computer |

Put values with special characters such as `$` or `#` in single quotes. `config.env` contains secrets and is ignored by Git. Restart the server after every change.

## Starting and stopping

Run the commands in the folder of the tool (`sensor-web`). Then open `http://<server>:8090/`; to reach the page from other devices, the port may have to be opened in the firewall.

### Directly with Python

| | |
|---|---|
| Start | `python3 app.py` (Windows: `python app.py`) |
| Stop | `Ctrl+C` in the same window |

### With Docker

| | |
|---|---|
| Start | `docker compose up -d --build` |
| Stop | `docker compose down` |
| Log | `docker compose logs -f` |

The container starts again by itself after a reboot until you stop it. With Docker, the port is not set in `config.env` but in `docker-compose.yml`: the first number under `ports`. `localhost` in `HA_URL` would be the container itself, so use the address in your network.

### As a service on Linux (systemd)

Install and start once:

```
sudo cp -r . /opt/sensor-web
sudo chmod 600 /opt/sensor-web/config.env
sudo cp /opt/sensor-web/sensor-web.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now sensor-web
```

| | |
|---|---|
| Start | `sudo systemctl start sensor-web` |
| Stop | `sudo systemctl stop sensor-web` |
| No longer start at boot | `sudo systemctl disable sensor-web` |
| Log | `journalctl -u sensor-web -f` |

The service uses the configuration in `/opt/sensor-web/config.env`.

## Security

The page runs without HTTPS, so the password is sent unencrypted. Use it only in your own network and choose a password that you use nowhere else.
