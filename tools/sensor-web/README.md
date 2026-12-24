# Sensor-Web

**English** | [Deutsch](README.de.md)

A small web page to switch test sensors in Home Assistant. You can use it, for example, to try out how the alarm system [Alarmo](https://github.com/nielsfaber/alarmo) and the Alarmstrong app react to an open door or a smoke detector without triggering the real sensors.

It is meant for developers and testers with a **test system**. If you trigger an alarm here, Alarmo also turns on connected sirens and sends its notifications.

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

- The page reads the panels and sensors from Alarmo automatically and groups the sensors by panel. If you add something in Alarmo, it appears after half a minute at the latest.
- Some sensors belong to several panels, for example to an area and to the master. They are listed under each of these panels and change everywhere when you switch them in one place.
- You can also see the state of the panels, but you can only arm and disarm them in the app.
- The page is protected by a password. Anyone who enters it incorrectly ten times is blocked for 10 minutes. The Home Assistant token is not sent to the browser.

## Requirements

- Python 3.9 or later, no further packages, **or** Docker
- Home Assistant with Alarmo
- Test sensors, see below

Without a Home Assistant of your own, you can connect Sensor-Web to the [Mockup-Server](../mockup-server/README.md#with-sensor-web), which already has test sensors.

### Test sensors

Home Assistant cannot switch a real door contact. That is why you need test sensors, each with an `input_boolean` of the same name behind it. For `binary_sensor.test_front_door`, this is `input_boolean.test_front_door`. In the `configuration.yaml` of Home Assistant, this looks like this, for example:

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
git clone --depth 1 --filter=blob:none --sparse https://github.com/robNice/AlarmStrong.git alarmstrong-sensor-web
cd alarmstrong-sensor-web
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
| `PORT` | Port of the web page, `8090` by default. **Not used with Docker**, where you change the port in `docker-compose.yml`, see [With Docker](#with-docker) |
| `HOST` | Optional: address to listen on. By default, these are all addresses. With `127.0.0.1`, the page can only be reached on this computer |

Put values with special characters such as `$` or `#` in single quotes. `config.env` contains secrets and is ignored by Git. Restart the server after every change.

## Starting and stopping

Run the commands in the folder of the tool (`sensor-web`). You can then reach the page at `http://<server>:8090/`. If you access the page from another device, you may have to allow the port in the firewall.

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

The container starts again by itself after a reboot until you stop it. With Docker, you set the port in `docker-compose.yml` instead of `config.env`. Change the first number under `ports` there, for example to `"9000:8090"` for port 9000, and run the start command again. Do not use `localhost` for `HA_URL`, because that would be the container itself. Enter the address of Home Assistant in your network instead.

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

The page does not use HTTPS, so the password is sent unencrypted. Use it only in your own network and choose a password that you do not use anywhere else.
