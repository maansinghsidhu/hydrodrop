# Datenschutzrichtlinie — HydroDrop

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Anschrift:** 89 Queens Head Road, Birmingham, UK  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Online-Richtlinie:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. Offline-First-Architektur
HydroDrop führt alle IPC/UPC WSFU/DFU-Bedarfsumwandlungen, Hazen-Williams Rohrreibungsverlustberechnungen, CSV/PDF-Exporte und die lokale Room-Datenbankorchestrierung direkt auf Ihrem Gerät aus – ohne obligatorische Anmeldung und ohne Werbe-SDKs von Drittanbietern.

## 2. Optionale Cloud-Synchronisierung & KI-Funktionen (Pro)
- **Google Sign-In & Cloud Firestore:** Wenn Sie sich optional über den Google Credential Manager anmelden, speichert HydroDrop Ihre gespeicherten Hydraulikprojekte in einer isolierten Mandantendatenbank (`hydrodrop`), die exklusiv auf Ihre Benutzer-ID (`/users/{uid}/...`) beschränkt ist.
- **KI-Skizzen- & Spezifikations-Extractor:** Wenn Sie sich dafür entscheiden, eine Notizbuchskizze oder Spezifikationsnotiz mit Firebase AI Logic (`gemini-2.5-flash`) zu analysieren, wird nur das Bild/der Text, das Sie für diese Anfrage auswählen, über TLS übertragen, um strukturierte Sanitäreinheitenanzahlen zu generieren.
- **Google Play Billing:** Abonnements und lebenslange Käufe werden sicher über Google Play abgewickelt. HydroDrop sammelt oder speichert keine Zahlungskartennummern.

## 3. Berechtigungen & Datenlöschung
HydroDrop fordert keinerlei sensible Laufzeitberechtigungen an (such als Kamera, Kontakte oder Standort) und verwendet den datenschutzfreundlichen Android Photo Picker für optionale Skizzenimporte. Sie können lokale Projekte jederzeit in der App löschen oder die Löschung des Cloud-Kontos per E-Mail an `maanindersinghsidhu@gmail.com` anfordern.
