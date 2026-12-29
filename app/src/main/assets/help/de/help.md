# Hilfe

Alarmstrong (ausgesprochen „Al Armstrong“) steuert deine Alarmo-Alarmanlage in Home Assistant. Du siehst in der App, in welchem Zustand die Anlage ist, und kannst sie scharf schalten oder entschärfen. Bei einer Eingangsverzögerung oder einem Alarm warnt dich dein Handy. Die App verbindet sich dafür direkt mit deinem Home Assistant und nutzt keine anderen Server.

[toc] Inhalt

## Einrichtung

Du brauchst einen Home Assistant mit eingerichteter Alarmo-Integration. Alles Weitere stellst du in den Einstellungen ein, die du über das Zahnrad oben rechts öffnest. Änderungen gelten erst, wenn du auf „Speichern“ tippst.

### Verbindung zu Home Assistant

![Reiter Verbindung](settings_connection.webp)

- Home-Assistant-URL: die Adresse, die du auch im Browser öffnest, mit http:// oder https:// und bei Bedarf dem Port.
- Langlebiger Zugriffstoken: Du erstellst ihn in Home Assistant in deinem Profil unter „Sicherheit“. Kopiere ihn am besten sofort, denn Home Assistant zeigt ihn nur einmal an. Der Benutzer braucht dafür keine Administratorrechte.
- „Verbindung prüfen“ testet beides und sagt dir, wie viele Alarmo-Panels gefunden wurden. Wenn du etwas davon geändert hast, prüft die App die Verbindung auch beim Speichern und speichert erst, wenn sie funktioniert.
- Eine ausführliche Erklärung zu den Feldern bekommst du über das (i) daneben.

### Panels und Design

![Reiter Anzeige](settings_display.webp)

- Im Reiter „Anzeige“ wählst du zwischen hellem und dunklem Design oder folgst dem System.
- Darunter stehen die Alarmo-Panels. Ein Panel ist entweder ein einzelner Bereich oder der Master, der alle Bereiche zusammenfasst. Setze einen Haken bei jedem Panel, das du steuern möchtest.
- Ziehe ein Panel am Griff, um die Reihenfolge zu ändern.
- Über den Stift kannst du einem Panel einen eigenen Namen und ein Icon geben. Der Name in Home Assistant ändert sich dadurch nicht. Wenn in Home Assistant Panels hinzukommen, umbenannt oder entfernt werden, übernimmt Alarmstrong das von selbst. Ein Panel ohne Haken bleibt abgewählt.

## Bedienung

### Die Übersicht

![Übersicht](main.webp)

- Für jedes Panel gibt es eine Karte, deren Farbe den Zustand zeigt. Grün bedeutet unscharf und Blau scharf, Orange steht für eine Verzögerung und Rot für einen Alarm.
- Mit den Schaltflächen wählst du einen der Modi, die in Alarmo für das Panel eingerichtet sind.
- Ist die Anlage scharf, kannst du direkt in einen anderen Modus wechseln. Während eines Countdowns oder Alarms gibt es nur „Entschärfen“.
- Ein Tipp auf die Karte öffnet die Detailseite. Du kannst auch zur Seite wischen oder auf die Punkte unten tippen, die den Zustand der Panels ebenfalls in Farbe anzeigen.
- Hast du nur ein Panel gewählt, siehst du sofort seine Detailseite.

### Die Detailseite

![Detailseite](detail.webp)

- Unter dem Zustand stehen die Sensoren des Panels. Du siehst dort, ob sie offen oder geschlossen sind und in welchen Modi Alarmo sie überwacht.
- „Letzte Ereignisse“ klappt den Verlauf der letzten 7 Tage auf. Wenn Alarmo weiß, wer die Anlage bedient hat, steht der Name dabei.

### Sensoren im Verlauf

„Letzte Ereignisse“ zeigt, wann ein Panel scharf oder unscharf geschaltet wurde und wann es einen Alarm gab. Bei einem Alarm steht auch der Sensor dabei, der ihn ausgelöst hat. Zusätzlich kannst du den genauen Verlauf einzelner Sensoren einschalten. Dann siehst du dort zum Beispiel auch, wann eine Tür geöffnet und geschlossen oder eine Bewegung erkannt wurde. Standardmäßig ist das ausgeschaltet. Du aktivierst es für jeden gewünschten Sensor mit einem Label in Home Assistant:

- Öffne in Home Assistant „Einstellungen > Bereiche, Labels & Zonen“ und lege ein Label an, das genau „Alarmstrong History“ heißt.
- Öffne den Sensor und füge das Label in seinen Einstellungen hinzu. Es muss an der Entität selbst hängen, weil ein Label am Gerät nicht zählt.
- Die App übernimmt die Änderung sofort und zeigt den Sensor auf allen Handys an, die diesen Home Assistant nutzen. Wenn du das Label entfernst, verschwindet der Sensor wieder aus dem Verlauf.
- Wurde ein Sensor in YAML ohne „unique_id“ angelegt, kann Home Assistant ihm kein Label geben. Ergänze in diesem Fall zuerst eine „unique_id“.
- Home Assistant selbst zeichnet weiterhin alle Sensoren auf, egal was die App anzeigt. Wenn du das nicht möchtest, schließe sie dort von der Aufzeichnung aus.

### Code eingeben

![Tastenfeld](code.webp)

In Alarmo legst du fest, ob zum Scharfschalten, zum Entschärfen oder beim Wechseln des Modus ein Code nötig ist. Alarmstrong fragt nur dann danach, wenn Alarmo ihn verlangt. Der Code wird nicht gespeichert.

### Offene Sensoren

![Hinweis auf offene Sensoren](open_sensors.webp)

Wenn ein offenes Fenster oder eine offene Tür das Scharfschalten verhindert, zeigt dir die App, welche Sensoren das sind. Du kannst sie schließen und es noch einmal versuchen oder auf „Trotzdem scharf schalten“ tippen. Offene Sensoren werden dann allerdings nicht überwacht. Weil Alarmo die Sensoren am Ende der Ausgangsverzögerung noch einmal prüft, kann die Meldung auch erst zu diesem Zeitpunkt kommen. Sie erscheint nur auf dem Gerät, auf dem du scharf geschaltet hast.

### Master und Bereiche

Wenn ein Bereich einen Alarm auslöst, wird immer auch der Alarmo-Master ausgelöst. Entschärfst du danach nur den Bereich, bleibt der Master ausgelöst, solange noch ein anderer Bereich scharf ist. Alarmstrong fragt dich in diesem Fall, ob der Master mit entschärft werden soll. Im Reiter „Verhalten“ kannst du einstellen, dass das automatisch passiert. Wenn du den Master entschärfst, werden dabei immer alle Bereiche entschärft.

## Eingangsverzögerung und Alarm

![Alarm im Vollbild](alarm.webp)

- Wenn jemand das Haus betritt, während die Anlage scharf ist, startet die Eingangsverzögerung. Dein Handy gibt dann einen Warnton ab, vibriert und zeigt einen Countdown an.
- Bei einem Alarm klingelt das Handy mit einem eigenen Ton. Auf Wunsch wird der Alarm auch über dem Sperrbildschirm angezeigt. Für die Eingangsverzögerung mit ihrem Countdown lässt sich das ebenfalls einschalten.
- Du kannst den Ton am Handy ausschalten. Der Alarm zu Hause läuft trotzdem weiter, bis du die Anlage entschärfst.

### Töne und Verhalten

![Reiter Verhalten](settings_behavior.webp)

- Für die Warnung und den Alarm kannst du jeweils einen eigenen Ton auswählen und testen.
- „Auch im Lautlos-Modus“ spielt den Ton über die Wecker-Lautstärke. Im Modus „Nicht stören“ müssen dafür Wecker erlaubt sein.
- „Über dem Sperrbildschirm anzeigen“ schaltet bei einer Eingangsverzögerung oder einem Alarm den Bildschirm ein. Du kannst das für beide Fälle getrennt einstellen.

### Im Hintergrund überwachen

Damit Warnung und Alarm auch bei geschlossener App ankommen, hält Alarmstrong die Verbindung zu Home Assistant offen. Android zeigt dafür eine stille, dauerhafte Benachrichtigung. Damit keine Warnung zu spät kommt, solltest du Benachrichtigungen erlauben und die Akku-Optimierung für Alarmstrong ausschalten. Außerdem muss dein Handy Home Assistant auch unterwegs erreichen können.

Verlasse dich bitte nicht allein auf das Handy. Wenn es kein Netz hat, der Akku leer ist oder das Gerät ausgeschaltet ist, kommt keine Warnung an. Die App ist deshalb kein Ersatz für eine Sirene.

## Konfiguration teilen

![Reiter Teilen](settings_share.webp)

- „Exportieren“ speichert die Adresse, den Token und die Panels in einer Datei, die mit einem Passwort deiner Wahl verschlüsselt wird.
- „Importieren“ liest die Datei auf einem anderen Gerät ein. Tippe danach auf „Speichern“.
- Gib die Datei und das Passwort nur an Personen weiter, die deine Alarmanlage steuern dürfen. Deine Alarm-Codes sind nicht in der Datei enthalten.

## Widget

- Mit einem Widget kannst du ein Panel direkt vom Startbildschirm aus schalten. Wenn dein Handy Widgets auf dem Sperrbildschirm unterstützt, geht das auch dort. Auf Samsung-Handys ist das nicht möglich. Für jedes Panel fügst du ein eigenes Widget hinzu und kannst dabei das Design, die Schriftfarbe sowie die Farbe und Deckkraft der Karte einstellen.
- Zum Hinzufügen hältst du eine freie Stelle des Startbildschirms gedrückt, wählst „Widgets“ und dann Alarmstrong.
- Wenn kein Code nötig ist und das Handy gesperrt ist, musst du es erst entsperren, bevor du über das Widget entschärfen oder den Modus wechseln kannst. Scharf schalten kannst du auch bei gesperrtem Handy.
- Wenn offene Sensoren das Scharfschalten verhindern, zeigt das Widget eine Meldung an. Tippst du darauf, siehst du die betroffenen Sensoren und kannst trotzdem scharf schalten.
- Solange die Überwachung im Hintergrund eingeschaltet ist, bleibt das Widget immer aktuell. Andernfalls zeigt es an, von wann der Zustand ist, und du kannst es durch Antippen aktualisieren.

<!-- Watch app: not on Google Play yet
## Uhr

![Alarmstrong auf der Uhr](watch.webp)

- Alarmstrong gibt es auch für Uhren mit Wear OS. Auf der Uhr musst du nichts einrichten, weil sie die Verbindung und die Panels vom Handy übernimmt.
- Du siehst auf der Uhr den Zustand der Anlage und kannst sie scharf schalten oder entschärfen. Falls nötig, gibst du dabei den Code ein. Um das Panel zu wechseln, wischst du zur Seite.
- Wenn die Uhr Home Assistant nicht selbst erreicht, nutzt sie die Verbindung des Handys und zeigt „Über das Handy“ an.
- Bei einer Eingangsverzögerung oder einem Alarm vibriert die Uhr. Weil diese Warnungen vom Handy kommen, muss dort die Überwachung im Hintergrund eingeschaltet sein. Wenn du eines der beiden Geräte stummschaltest, ist auch das andere still.
-->

## Wenn etwas nicht klappt

- Keine Verbindung: Prüfe Adresse und Token mit „Verbindung prüfen“. Wenn es nur zu Hause klappt, ist die Adresse von außen nicht erreichbar.
- Kein Panel gefunden: Alarmo muss in Home Assistant installiert sein und mindestens einen eingerichteten Modus haben.
- Warnungen kommen spät oder gar nicht: Prüfe im Reiter „Verhalten“ die Überwachung im Hintergrund, die Benachrichtigungen und die Akku-Optimierung. Manche Hersteller haben zusätzliche Energiesparfunktionen in den Android-Einstellungen.
- „Alarmo erlaubt diese Aktion nicht“: Der Code passt nicht zu dieser Aktion oder der Modus ist für das Panel nicht eingerichtet.

## Datenschutz

Alarmstrong sammelt keine Daten und enthält keine Werbung. Dein Token wird verschlüsselt auf deinem Gerät gespeichert. Alarm-Codes speichert die App nicht. Die vollständige Erklärung findest du unten in den Einstellungen unter „Datenschutz“.
