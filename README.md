# HowTo – Plattform für Video-Tutorials

Webplattform, auf der Nutzer Tutorials veröffentlichen, in Kanälen und Gruppen organisieren, bewerten und diskutieren. Teamprojekt im Modul *Softwareentwicklung* an der OTH Regensburg, Wintersemester 2024/25 (4 Personen, Note 2,0).

Dies ist mein Fork des Team-Repos [Florian-Lankes/HowTo](https://github.com/Florian-Lankes/HowTo).

## Funktionen

- Tutorials mit Kategorien, Bewertungen, Kommentaren, Verlauf und „Später ansehen“
- Kanäle mit Abonnements, Gruppen und Echtzeit-Chat über WebSockets
- Registrierung per E-Mail oder Login mit Google und GitHub (OAuth2)
- Admin-Bereich mit Meldefunktion und Änderungsprotokoll (JPA Auditing)
- REST-API für Tutorials, Kanäle, Bewertungen und Nutzer, PDF-Berichte mit JasperReports
- Werbeanzeigen und Wallet für Kanalbetreiber

## Technik

Java 17 · Spring Boot 3.3 · Spring Security und OAuth2 · Spring Data JPA · Thymeleaf · WebSocket/STOMP · H2 · Cloudinary · Docker · Maven

## Mein Anteil

Rund 80 Commits: Tutorial- und Kategorieseiten, Bewertungen, Verlauf und „Später ansehen“, Admin- und Audit-Seiten, Navigation sowie die Seed-Daten.

## Starten

```bash
mvn spring-boot:run
```

Danach läuft die App unter http://localhost:8080 mit einer In-Memory-Datenbank und Beispieldaten. Alternativ als Docker-Image: `mvn package` und `docker build -t howto .`.

## Team

Vier Personen, unter anderem David Trieu, Florian Lankes und Tobias Pöhnl.
