# TCAS-Simulation (Java)

## Überblick
Dieses Projekt ist im Rahmen meiner Informatik-Facharbeit (Q1) entstanden und untersucht die Leitfrage: *„Inwiefern lässt sich ein TCAS-System im schulischen Rahmen in Java modellieren?“*

Die Anwendung simuliert die Grundfunktionen eines **Traffic Alert and Collision Avoidance Systems (TCAS)** im dreidimensionalen Raum. Sie berechnet kontinuierlich die Annäherungszeit (Tau-Wert) zu anderen simulierten Flugzeugen mit Mode-S-Transponder und gibt entsprechende Kollisionswarnungen sowie einfache Ausweichempfehlungen aus.

## Entwickelt mit
* **Sprache:** Java 21 (`21.0.4`)
* **Entwicklungsumgebung:** BlueJ (`5.4.1`)
* **Architektur:** Objektorientierte Modellierung angelehnt an MVC

## Projektstruktur (Klassen)
* **`Main`:** Zentrale Ablaufsteuerung, Verwaltung der Flugzeugliste (`List<Flugzeug>`), Taktung der Simulation (100 ms) sowie Berechnung der Tau-Werte und Warnstufen.
* **`Flugzeug`:** Datenmodell für Position (`posX`, `posY`, `posZ`), Geschwindigkeitsvektoren (`vx`, `vy`, `vz`) und Mode-S-Attribute (z. B. Kennzeichnungsnummer, Flugidentität, Flughöhe, Datalink-Flag). Aktualisiert die Position linear-gleichförmig über `updatePosition(double dt)`.
* **`FlugzeugGUI`:** Grafische Warnanzeige (*TCAS Warnanzeige*) für TA/RA-Statusmeldungen, Handlungsanweisungen und die Liste relevanter Flugzeuge.
* **`TauMonitorGUI`:** Separates Fenster (*Tau Werte Monitor*) zur Live-Anzeige der aktuellen Tau-Werte; zusätzlich erfolgt eine Konsolenausgabe als Log.

## Kernfunktionen & Logik
* **3D-Vektorberechnung (`berechnungTau`):** Berechnet in einem 100-ms-Intervall den euklidischen Abstand, den relativen Geschwindigkeitsvektor, die Annäherungsrate (über das Skalarprodukt) und daraus den Tau-Wert ($\tau = \frac{\text{Distanz}}{\text{Annäherungsrate}}$).
* **Schutz gegen Sonderfälle:** Eine Sicherheitsabfrage verhindert Division durch Null bei extrem geringen Abständen (`distanz < 1`). Flugzeuge, die sich entfernen oder parallel fliegen (`rangeRate <= 0`), werden nach wiederholter Erkennung (1 Sekunde / 10 Zyklen) aus der Liste entfernt.
* **Warnstufen & Ausweichempfehlung:**
  * `tau < 30 s` → **Resolution Advisory (RA):** Gibt je nach relativer Flughöhe `RA CLIMB!` oder `RA DESCEND!` für den kritischsten Gegner (kleinstes Tau) aus.
  * `tau < 45 s` → **Traffic Advisory (TA):** Gibt die Warnung `Traffic, Traffic` aus.
  * Sonst → `Clear of Conflict`.
* **Validierung:** Die Berechnungen wurden in 1D-, 2D- und 3D-Szenarien getestet und mit einer GeoGebra-CAS-Referenzdatei abgeglichen.

## Eingrenzungen & bekannte Grenzen
Das Programm ist eine schulische Modellierung ohne Anspruch auf reale Einsetzbarkeit in der Luftfahrt:
* Flugzeuge werden als Punktmassen mit linear-gleichförmiger Bewegung ohne Erdkrümmung modelliert (keine Geschwindigkeits- oder Kursänderungen).
* Reale TCAS-II-Prinzipien wie **Koordination** über Datalink, **Komplementarität** und **RA-Reversal** sind nicht implementiert.
* Ein vollständiges Navigation Display (ND) ist nicht enthalten.

## Transparenz: Einsatz von Hilfsmitteln
Die Kernlogik und die objektorientierte Modellierung basieren auf eigener Arbeit. Für die zeitgesteuerte Aktualisierung (100-ms-Timer / Threads) sowie die Erstellung und Verfeinerung der beiden grafischen Oberflächen (`FlugzeugGUI`, `TauMonitorGUI`) wurde punktuell KI-Unterstützung genutzt.
