# Mockup-Server

**English** | [Deutsch](README.de.md)

A small server that imitates a Home Assistant with the alarm system [Alarmo](https://github.com/nielsfaber/alarmo). With it, you can try out the Alarmstrong app without having an alarm system or Home Assistant. It is meant for developers and for everyone who wants to let a group of testers use the app.

Every tester gets an **alarm system of their own**, so nobody gets in the way of the others.

## Table of Contents

- [What it does](#what-it-does)
- [Requirements](#requirements)
- [Download](#download)
- [Configuration](#configuration)
- [Starting and stopping](#starting-and-stopping)
  - [Directly with Python](#directly-with-python)
  - [With Docker](#with-docker)
  - [As a service on Linux (systemd)](#as-a-service-on-linux-systemd)
- [Connecting the app](#connecting-the-app)
- [Triggering sensors](#triggering-sensors)
  - [With Sensor-Web](#with-sensor-web)
- [Instructions for your testers](#instructions-for-your-testers)
- [Security](#security)

## What it does

- Every alarm system has the panels House and Garage, a Master panel for both, and six sensors. It is created as soon as someone uses a new token.
- The panels behave much like those of Alarmo. Arming away takes 15 seconds. If the front door is opened afterwards, there are 20 seconds to disarm before the alarm starts. An open window prevents arming, and the smoke detector triggers the alarm at any time. An alarm ends after 10 minutes at the latest.
- Sensors are switched on a web page that the server brings along. There, testers can also reset their alarm system.
- A second switch on the page gives a sensor the label “Alarmstrong History” or takes it away. The app shows only sensors with this label in the history of a panel. At the start, only the front door has it.
- Everything is only kept in memory. After a restart of the server, all alarm systems start afresh, but the tokens remain valid. Alarm systems that have not been used for 14 days are removed.

The server only knows the part of Home Assistant that the app needs. It therefore does not replace a test with a real Home Assistant.

## Requirements

Python 3.9 or later, no further packages, **or** Docker

## Download

You do not need the whole repository for this tool.

With Git (2.25 or later). Besides this folder, only the files in the top folder of the repository are checked out. Update with `git pull`:

```
git clone --depth 1 --filter=blob:none --sparse https://github.com/robNice/AlarmStrong.git alarmstrong-mockup-server
cd alarmstrong-mockup-server
git sparse-checkout set tools/mockup-server
cd tools/mockup-server
```

Without Git, on Linux. This creates the folder `mockup-server` in the current directory. To update, run the command there again; your `config.env` is kept:

```
curl -L https://github.com/robNice/AlarmStrong/archive/refs/heads/main.tar.gz | tar xz --strip-components=2 --wildcards '*/tools/mockup-server'
cd mockup-server
```

## Configuration

Copy the template and fill in the values:

```
cp config.env.example config.env
```

| Setting | Meaning |
|---|---|
| `ACCESS_KEY` | Shared key for all testers, which you make up yourself. Each tester adds a hyphen and a name of their own to get their token. The key `summer24`, for example, leads to the tokens `summer24-anna` and `summer24-ben`, and each of them has its own alarm system. Nobody can use the server without the key |
| `ALARM_CODE` | Code to disarm the alarm systems, only digits |
| `PORT` | Port of the server, `8124` by default. **Not used with Docker**, where you change the port in `docker-compose.yml`, see [With Docker](#with-docker) |
| `HOST` | Optional: address to listen on. By default, these are all addresses. With `127.0.0.1`, the server can only be reached on this computer |

Put values with special characters such as `$` or `#` in single quotes. `config.env` is ignored by Git. Restart the server after every change.

## Starting and stopping

Run the commands in the folder of the tool (`mockup-server`). If you access the server from another device, you may have to allow the port in the firewall.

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

The container starts again by itself after a reboot until you stop it. With Docker, you set the port in `docker-compose.yml` instead of `config.env`. Change the first number under `ports` there, for example to `"9000:8124"` for port 9000, and run the start command again.

### As a service on Linux (systemd)

Install and start once:

```
sudo cp -r . /opt/mockup-server
sudo chmod 600 /opt/mockup-server/config.env
sudo cp /opt/mockup-server/mockup-server.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now mockup-server
```

| | |
|---|---|
| Start | `sudo systemctl start mockup-server` |
| Stop | `sudo systemctl stop mockup-server` |
| No longer start at boot | `sudo systemctl disable mockup-server` |
| Log | `journalctl -u mockup-server -f` |

The service uses the configuration in `/opt/mockup-server/config.env`.

## Connecting the app

In the app, enter the following under Settings > Connection:

- **Address:** `http://<server>:8124`
- **Token:** the `ACCESS_KEY`, a hyphen and a name of your choice, for example `<ACCESS_KEY>-anna42`

The name needs 3 to 40 characters. Letters without accents, digits, `-` and `_` are allowed, and upper and lower case make no difference. You do not have to register it anywhere. Whoever uses the same token shares the same alarm system, for example with a second phone.

## Triggering sensors

Open `http://<server>:8124/` in a browser and sign in with the same token as in the app. There you can open doors and windows, trigger the motion and smoke detectors and reset the alarm system.

With the small switch “In history” you decide whether a sensor appears under “Recent events” in the app. It sets the label “Alarmstrong History”, which you would assign to the entity in a real Home Assistant. A connected app takes over the change right away.

### With Sensor-Web

[Sensor-Web](../sensor-web/README.md) can also be connected to the Mockup-Server instead of a Home Assistant. Enter the address of the Mockup-Server as `HA_URL` and a token as described above as `HA_TOKEN`. Sensor-Web then switches the sensors of the alarm system that belongs to this token. For a group of testers, the web page of the Mockup-Server is the better choice, because everyone can reach their own alarm system there.

## Instructions for your testers

You can copy this text and replace the values in angle brackets:

> Alarmstrong controls the alarm system Alarmo in Home Assistant. You do not need either of them for the test, because we provide a simulated alarm system just for you.
>
> 1. In the app, open Settings > Connection and enter the address `http://<server>:8124`. The app warns you about the unencrypted connection. Tap "Use http://".
> 2. As the token, enter `<ACCESS_KEY>-` followed by a name that nobody else is likely to use, for example `<ACCESS_KEY>-anna42`.
> 3. Choose your panels under Display and save.
> 4. Arm a panel. You need the code `<ALARM_CODE>` to disarm it.
> 5. Open `http://<server>:8124/` in a browser and sign in with the same token. Open the front door there while the alarm system is armed, or trigger the smoke detector, and watch how the app reacts.

## Security

- The server does not use HTTPS, so the tokens are sent unencrypted. Choose an `ACCESS_KEY` that you do not use anywhere else, and do not use real names in the tokens.
- The server cannot control anything real. It has no user management and no commands to change its setup, and it does not write any files. The number of connections and alarm systems is limited.
- Anyone who knows the token of another tester can also use their alarm system.
