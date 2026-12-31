# AuraWecker

Nachttisch-Uhr und Wecker-Bedienung für das **NSPanel Pro**, im Stil von AuraClock.
Die App steuert die bestehenden Wecker in Home Assistant (Helfer `wecker_*`, Skripte
`wecker_starten/stoppen/schlummern`). Die Musik spielt weiterhin Home Assistant ab.

## Funktionen
- Grosse Uhr mit Datum, sanft wandernder Farbschein je nach Tageszeit
- Leiste unten: Aussentemperatur + Wetter, nächster Wecker (mit "in X Std")
- **Wecker**: beide Wecker ein/aus, Zeit mit +/−, Tage, Raum, Musik, Lautstärke, Schlummerzeit, Test
- **Musik**: Lautsprecher wählen, Cover, Titel, Play/Pause, vor/zurück, Lautstärke
- **Licht**: Schlafzimmerlichter ein/aus, Helligkeit, Farbtemperatur, Szenen Gemütlich/Lesen/Nachtlicht, Alle aus
- **Klingeln**: Vollbild mit "Schlummern" und "Aus", sobald `input_boolean.wecker_klingelt` an ist
- **Nachtmodus**: schwarz mit Amber-Schrift, stark gedimmt, Pixel-Verschiebung gegen Einbrennen;
  Tippen zeigt die normale Ansicht 15 Sekunden gedimmt
- **Sonnenaufgang**: 10 Minuten vor dem nächsten Wecker wird der Bildschirm langsam warm und hell;
  auf Wunsch blenden auch die Schlafzimmerlichter von 1 % auf 80 % / 3000 K auf (nur wenn sie aus sind)
- Startet nach dem Neustart des Panels automatisch, kann als Startbildschirm gewählt werden

## APK bauen (GitHub Actions)
1. Auf GitHub ein neues, leeres Repository anlegen (z. B. `AuraWecker`).
2. Den Inhalt dieses Ordners hochladen (inkl. des versteckten Ordners `.github`).
3. Unter **Actions** läuft "APK bauen" automatisch. Danach im Lauf unter
   **Artifacts** `AuraWecker-apk` herunterladen und entpacken.

## Installieren auf dem NSPanel Pro
- Per ADB: `adb connect <IP-des-Panels>:5555` und `adb install -r app-release.apk`
- Oder die APK per USB-Stick/Download auf dem Panel öffnen (unbekannte Quellen erlauben).

## Einrichten
Beim ersten Start öffnen sich die Einstellungen (später: **5× schnell oben links tippen**).
- Home-Assistant-Adresse, z. B. `http://192.168.1.54:8123`
- Langlebiges Zugriffstoken: in Home Assistant unter Profil → Sicherheit erstellen und einfügen.
  Das Token bleibt nur auf dem Panel gespeichert.
- Nachtmodus-Zeiten, Helligkeit Tag/Nacht, Sonnenaufgang ein/aus

## Anpassen
Die App läuft mit jedem Home Assistant, in dem die Wecker-Helfer und -Skripte gleich heissen
(`input_boolean.wecker_1_aktiv`, `script.wecker_starten` usw.). Den Rest erkennt sie selbst:
- **Wetter**: die eingetragene Wetter-Entität, sonst die erste `weather.*`
- **Lautsprecher (Musik)**: die eingetragenen, sonst alle Music-Assistant-Player
- **Lichter**: Helfer `input_text.wecker_lichter` mit Licht-IDs (mit Komma getrennt),
  z. B. `light.ecklampe, light.nachttisch`; ohne Helfer die Standardlichter

Die Standardwerte stehen oben in `app/src/main/assets/index.html` im Objekt `E`.

## Lizenz

Der Code steht unter der [MIT-Lizenz](LICENSE).
