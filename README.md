# Freak Play it – Android-Prototyp 0.1

Android-Projekt für Smartphone und Android TV. Es enthält M3U-Import per URL oder Datei, Xtream-Codes-Import für Live-TV, Wiedergabe (Media3 einschließlich HLS und DASH), Suche, lokale Favoriten, Anzeige der aktuell laufenden Sendung aus XMLTV und eine einfache Aufnahmefunktion für direkte HTTP-Streams.

## Wichtiger Status

**Nicht kompiliert oder auf Geräten getestet.** Die Umgebung, in der dieser Entwurf erstellt wurde, hatte kein Android-SDK, JDK oder Gradle. Es handelt sich um einen Prototyp, nicht um eine fertige APK oder eine produktionsreife App. Android-TV-Fernbedienung, Wiedergabe, EPG und Aufnahme müssen auf den Zielgeräten getestet und gegebenenfalls nachgebessert werden. Es werden keine Kanäle oder IPTV-Zugänge mitgeliefert.

## Projekt öffnen und APK bauen

1. Eine aktuelle Version von Android Studio mit JDK 17 und Android SDK Platform 35 installieren.
2. Dieses Verzeichnis als Projekt öffnen. Das Projekt enthält aus Lizenz-/Umgebungsgründen keinen Gradle Wrapper. Falls Android Studio einen Wrapper verlangt, mit einer lokalen Gradle-Installation (z. B. Gradle 8.9) im Projektverzeichnis `gradle wrapper --gradle-version 8.9` ausführen und das Projekt erneut synchronisieren.
3. Für Gradle-Plugin und Media3-Abhängigkeiten ist eine Internetverbindung erforderlich. Gradle synchronisieren lassen und eventuelle Hinweise von Android Studio befolgen.
4. Über **Build > Build APK(s)** eine Debug-APK erstellen. Eine Veröffentlichung erfordert gesonderte Signierung sowie Aktualisierung und Prüfung der Android-/Play-Store-Anforderungen.

## Bedienung und Grenzen

- **M3U-URL** oder **M3U-Datei** ersetzt die aktuell geladene Senderliste. Unterstützt werden HTTP(S)-Streamadressen; Sondererweiterungen von Playlists werden nicht vollständig ausgewertet.
- **Xtream** lädt ausschließlich Live-TV-Sender, keine Filme oder Serien. Je nach Anbieter können URL-Format und Authentifizierung abweichen. Gruppennamen werden gegebenenfalls nur als Kategorie-ID angezeigt. Xtream-Zugangsdaten werden in den erzeugten Sender-URLs gespeichert.
- **EPG-URL** lädt XMLTV oder XMLTV-GZIP manuell. Nur zur Ladezeit aktuell laufende Sendungen werden angezeigt; keine automatische Aktualisierung, kein Programmkalender. Zuordnung erfolgt über `tvg-id` bzw. `epg_channel_id`. Ein EPG ist nicht enthalten.
- **Favoriten** filtert, **★ merken** schaltet den aktuell gewählten Sender als Favorit um.
- **Aufnahme** kopiert nach Wahl einer Zieldatei einen direkten HTTP-Stream, solange die App geöffnet ist; erneutes Tippen beendet die Aufnahme. HLS/DASH, DRM, geplante und Hintergrundaufnahmen werden nicht unterstützt. Manche HTTP-Adressen liefern statt eines direkten Streams eine Playlist; dann entsteht keine brauchbare Videoaufnahme. Dateiendung und Streamformat können abweichen. Vorher auf einem Testgerät prüfen.
- Senderlisten und Favoriten werden lokal in Android SharedPreferences unverschlüsselt gespeichert; darin können Zugangsdaten bzw. Token in URLs enthalten sein. Keine vertraulichen Zugänge auf gemeinsam genutzten Geräten verwenden. HTTP ohne TLS ist für ältere IPTV-Anbieter aktiviert und überträgt Daten unverschlüsselt. HTTPS bevorzugen. Android-Backup der App ist deaktiviert.
- Nur Inhalte verwenden oder aufnehmen, für die entsprechende Rechte vorliegen. Anbieterregeln und lokale Vorgaben beachten.

## GitHub Actions

Das Projekt enthält `.github/workflows/android.yml`. Nach dem Hochladen aller Projektdateien (einschließlich des versteckten Verzeichnisses `.github`) startet bei einem Push ein Build. In GitHub unter **Actions** den erfolgreichen Lauf öffnen und das Artefakt **Freak-Play-it-debug** herunterladen. GitHub liefert das Artefakt als ZIP; darin liegt die Debug-APK. Der Workflow kann auch über **Run workflow** gestartet werden. Dieser Workflow wurde in der Erstellungsumgebung nicht ausgeführt; bei Fehlern das Build-Protokoll prüfen.
