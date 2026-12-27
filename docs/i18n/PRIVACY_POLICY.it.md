# Informativa sulla Privacy — HydroDrop

**Data di entrata in vigore:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo:** 89 Queens Head Road, Birmingham, UK  
**Email di Contatto:** maanindersinghsidhu@gmail.com  
**Informativa online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. Architettura Offline-First
HydroDrop esegue tutti i calcoli WSFU/DFU IPC/UPC, le perdite di carico Hazen-Williams, le esportazioni CSV/PDF e la memorizzazione locale Room direttamente sul dispositivo, senza accessi obbligatori o SDK pubblicitari di terze parti.

## 2. Sincronizzazione Cloud e Funzioni IA Opzionali (Pro)
- **Google Sign-In e Cloud Firestore:** Accedendo opzionalmente tramite Google Credential Manager, HydroDrop memorizza i lavori salvati in un database tenant isolato (`hydrodrop`) associato al tuo ID utente (`/users/{uid}/...`).
- **Estrattore IA per Schizzi e Capitolati:** Quando analizzi uno schizzo con Firebase AI Logic (`gemini-2.5-flash`), solo l'immagine o il testo selezionati vengono trasmessi via TLS per generare il conteggio dei sanitari.
- **Google Play Billing:** Gli abbonamenti e gli acquisti a vita sono gestiti in sicurezza da Google Play. HydroDrop non raccoglie né memorizza numeri di carte di credito.

## 3. Autorizzazioni e Cancellazione dei Dati
HydroDrop non richiede autorizzazioni sensibili in esecuzione (fotocamera, contatti, posizione) e usa il Photo Picker di Android per l'importazione opzionale degli schizzi. Puoi eliminare i lavori locali dall'app in qualsiasi momento o richiedere la cancellazione dell'account cloud scrivendo a `maanindersinghsidhu@gmail.com`.