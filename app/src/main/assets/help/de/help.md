# Hilfe

Alarmstrong (ausgesprochen „Al Armstrong“) steuert deine Alarmo-Alarmanlage in Home Assistant: Zustand sehen, scharf schalten, entschärfen und bei Eingangsverzögerung oder Alarm gewarnt werden. Die App spricht direkt mit deinem Home Assistant, ohne Umweg über andere Server.

[toc] Inhalt

## Einrichtung

Du brauchst einen Home Assistant mit eingerichteter Alarmo-Integration. Alles Weitere stellst du in den Einstellungen ein; du öffnest sie mit dem Zahnrad oben rechts. Änderungen gelten erst, wenn du auf „Speichern“ tippst.

### Verbindung zu Home Assistant

![Reiter Verbindung](settings_connection.webp)

- Home-Assistant-URL: die Adresse, die du auch im Browser öffnest, mit http:// oder https:// und bei Bedarf dem Port.
- Langlebiger Zugriffstoken: Du erstellst ihn in Home Assistant in deinem Profil unter „Sicherheit“. Home Assistant zeigt ihn nur einmal an, kopiere ihn also sofort.
- „Verbindung prüfen“ testet beides und sagt dir, wie viele Alarmo-Panels gefunden wurden.
- Das (i) neben den Feldern erklärt sie ausführlich.

### Panels und Design

![Reiter Anzeige](settings_display.webp)

- Im Reiter „Anzeige“ wählst du zwischen hellem und dunklem Design oder folgst dem System.
- Darunter stehen die Alarmo-Panels. Ein Panel ist entweder ein einzelner Bereich oder der Master, der alle Bereiche zusammenfasst. Setze einen Haken bei jedem Panel, das du steuern möchtest.
- Ziehe ein Panel am Griff, um die Reihenfolge zu ändern.
- Der Stift gibt einem Panel einen eigenen Namen und ein Icon. Der Name in Home Assistant ändert sich dadurch nicht. Kommen in Home Assistant Panels hinzu, werden umbenannt oder entfernt, übernimmt Alarmstrong das von selbst. Ein Panel ohne Haken bleibt abgewählt.

## Bedienung

### Die Übersicht

![Übersicht](main.webp)

- Jedes Panel hat eine Karte mit seinem Zustand: Grün heißt unscharf, Blau scharf, Orange Verzögerung und Rot Alarm.
- Mit den Schaltflächen wählst du den Modus. Angeboten werden die Modi, die in Alarmo für das Panel eingerichtet sind.
- Ist die Anlage scharf, kannst du direkt in einen anderen Modus wechseln. Während eines Countdowns oder Alarms gibt es nur „Entschärfen“.
- Ein Tipp auf die Karte öffnet die Detailseite. Du kannst auch zur Seite wischen oder auf die Punkte unten tippen; sie zeigen den Zustand jedes Panels in seiner Farbe.
- Hast du nur ein Panel gewählt, siehst du sofort seine Detailseite.

### Die Detailseite

![Detailseite](detail.webp)

- Unter dem Zustand stehen die Sensoren des Panels: ob sie offen oder geschlossen sind und in welchen Modi Alarmo sie überwacht.
- „Letzte Ereignisse“ klappt den Verlauf der letzten 7 Tage auf, mit dem Namen der Person, soweit Alarmo ihn kennt.

### Code eingeben

![Tastenfeld](code.webp)

Ob ein Code nötig ist, legst du in Alarmo fest, getrennt für Scharfschalten, Entschärfen und Moduswechsel. Alarmstrong fragt nur danach, wenn Alarmo ihn verlangt, und speichert ihn nie.

### Offene Sensoren

![Hinweis auf offene Sensoren](open_sensors.webp)

Verhindert ein offenes Fenster oder eine offene Tür das Scharfschalten, nennt dir die App die Sensoren. Schließe sie und versuche es noch einmal, oder tippe auf „Trotzdem scharf schalten“. Offene Sensoren werden dann nicht überwacht. Alarmo prüft die Sensoren am Ende der Ausgangsverzögerung noch einmal, die Meldung kann also auch erst dann kommen. Sie erscheint nur auf dem Gerät, auf dem du scharf geschaltet hast.

### Master und Bereiche

Löst ein Bereich aus, löst auch der Alarmo-Master aus. Entschärfst du nur den Bereich, bleibt der Master ausgelöst, solange noch ein anderer Bereich scharf ist. Alarmstrong fragt dich dann, ob der Master mit entschärft werden soll. Im Reiter „Verhalten“ kannst du das automatisch erledigen lassen. Den Master zu entschärfen, entschärft immer alle Bereiche.

## Eingangsverzögerung und Alarm

![Alarm im Vollbild](alarm.webp)

- Betritt jemand das Haus, ohne zu entschärfen, startet die Eingangsverzögerung. Das Handy warnt mit Ton, Vibration und Countdown.
- Löst der Alarm aus, klingelt das Handy mit einem eigenen Ton und zeigt den Alarm auf Wunsch über dem Sperrbildschirm. Das geht auch schon bei der Eingangsverzögerung, mit Countdown.
- Den Ton kannst du am Handy ausschalten. Die Alarmanlage zu Hause läuft weiter, bis du entschärfst.

### Töne und Verhalten

![Reiter Verhalten](settings_behavior.webp)

- Warnung und Alarm haben je einen eigenen Ton, den du auswählen und testen kannst.
- „Auch im Lautlos-Modus“ spielt den Ton über die Wecker-Lautstärke. Im Modus „Nicht stören“ müssen dafür Wecker erlaubt sein.
- „Über dem Sperrbildschirm anzeigen“ schaltet bei Eingangsverzögerung oder Alarm den Bildschirm ein, für beides getrennt einstellbar.

### Im Hintergrund überwachen

Damit Warnung und Alarm auch bei geschlossener App ankommen, hält Alarmstrong die Verbindung zu Home Assistant offen. Android zeigt dafür eine stille, dauerhafte Benachrichtigung. Erlaube Benachrichtigungen und schalte die Akku-Optimierung für Alarmstrong aus, sonst kann eine Warnung zu spät kommen. Dein Handy muss Home Assistant dabei erreichen können, auch unterwegs.

Verlasse dich nicht allein auf das Handy: Ohne Netz, mit leerem Akku oder ausgeschaltetem Gerät kommt keine Warnung an. Eine Sirene ersetzt die App nicht.

## Konfiguration teilen

![Reiter Teilen](settings_share.webp)

- „Exportieren“ speichert Adresse, Token und Panels in einer Datei, verschlüsselt mit einem Passwort deiner Wahl.
- „Importieren“ liest die Datei auf einem anderen Gerät ein. Tippe danach auf „Speichern“.
- Gib Datei und Passwort nur Personen, die deine Alarmanlage steuern dürfen. Alarm-Codes sind nie enthalten.

## Widget

- Als Widget lässt sich ein Panel auch vom Startbildschirm aus schalten und, wenn dein Handy dort Widgets anbietet, vom Sperrbildschirm. Füge für jedes gewünschte Panel ein Widget hinzu. Dabei wählst du auch sein Design, Farbe und Deckkraft der Karte und die Schriftfarbe. Samsung-Handys bieten es auf dem Sperrbildschirm nicht an.
- Zum Hinzufügen hältst du eine freie Stelle des Startbildschirms gedrückt, wählst „Widgets“ und dann Alarmstrong.
- Ist kein Code nötig und das Handy gesperrt, musst du es beim Widget erst entsperren, bevor es entschärft oder den Modus wechselt. Scharf schalten geht sofort.
- Verhindern offene Sensoren das Scharfschalten, meldet das Widget das. Tippe auf die Meldung, um sie zu sehen und auf Wunsch trotzdem scharf zu schalten.
- Mit der Überwachung im Hintergrund ist das Widget immer aktuell. Ohne sie zeigt es, von wann der Zustand ist, und lässt sich mit einem Tipp aktualisieren.

<!-- Watch app: not on Google Play yet
## Uhr

![Alarmstrong auf der Uhr](watch.webp)

- Alarmstrong gibt es auch für Uhren mit Wear OS. Auf der Uhr musst du nichts einrichten: Verbindung und Panels kommen vom Handy.
- Du siehst den Zustand, schaltest scharf und entschärfst, bei Bedarf mit Code. Wische zur Seite, um das Panel zu wechseln.
- Erreicht die Uhr Home Assistant nicht selbst, läuft alles über das Handy. Sie zeigt dann „Über das Handy“.
- Eingangsverzögerung und Alarm vibrieren am Handgelenk. Diese Warnungen kommen vom Handy, dafür muss dort die Überwachung im Hintergrund eingeschaltet sein. Stummschalten an Uhr oder Handy beendet beides.
-->

## Wenn etwas nicht klappt

- Keine Verbindung: Prüfe Adresse und Token mit „Verbindung prüfen“. Klappt es nur zu Hause, ist die Adresse von außen nicht erreichbar.
- Kein Panel gefunden: Alarmo muss in Home Assistant installiert sein und mindestens einen eingerichteten Modus haben.
- Warnungen kommen spät oder gar nicht: Prüfe im Reiter „Verhalten“ die Überwachung im Hintergrund, die Benachrichtigungen und die Akku-Optimierung. Manche Hersteller haben zusätzliche Energiesparfunktionen in den Android-Einstellungen.
- „Alarmo erlaubt diese Aktion nicht“: Der Code passt nicht zu dieser Aktion, oder der Modus ist für das Panel nicht eingerichtet.

## Datenschutz

Alarmstrong sammelt keine Daten und enthält keine Werbung. Der Token liegt verschlüsselt auf deinem Gerät, Alarm-Codes werden nie gespeichert. Die vollständige Erklärung öffnest du unten in den Einstellungen mit „Datenschutz“.
