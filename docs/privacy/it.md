# Informativa sulla privacy

[العربية](ar.md) | [Dansk](da.md) | [Deutsch](de.md) | [Ελληνικά](el.md) | [English](../../PRIVACY.md) | [Español](es.md) | [Suomi](fi.md) | [Français](fr.md) | [Íslenska](is.md) | **Italiano** | [日本語](ja.md) | [한국어](ko.md) | [Norsk bokmål](nb.md) | [Nederlands](nl.md) | [Polski](pl.md) | [Português](pt.md) | [Português (Brasil)](pt-BR.md) | [Русский](ru.md) | [Svenska](sv.md) | [Türkçe](tr.md) | [Українська](uk.md)

## 1. Informazioni generali

Alarmstrong controlla un sistema di allarme Alarmo in Home Assistant. Lo sviluppatore non raccoglie, conserva né tratta dati personali degli utenti.

## 2. Comunicazione di rete

L'app comunica solo con il server di Home Assistant impostato dall'utente. Trasmette ciò che serve per controllare e sorvegliare il sistema di allarme: il token di accesso, i comandi, un codice di allarme digitato e gli stati e la cronologia dei pannelli e dei loro sensori.

Con un indirizzo https:// la comunicazione è cifrata. Con un indirizzo http:// non lo è; l'app avvisa prima che venga usato un indirizzo di questo tipo.

Se la sorveglianza in background è attiva, l'app mantiene aperta questa connessione mentre è chiusa.

## 3. Dati sul dispositivo

- indirizzo del server di Home Assistant
- token di accesso, cifrato con una chiave dell'Android Keystore
- pannelli scelti, con i loro nomi e icone, ultimo stato noto dei pannelli (per i widget) e impostazioni dell'app

I codici di allarme non vengono mai salvati. La cronologia viene caricata solo per essere mostrata e non viene salvata.

Una configurazione esportata contiene l'indirizzo, il token e i pannelli, cifrati con la password scelta dall'utente. L'utente decide dove viene salvato il file e chi lo riceve.

Se è associato un orologio con Alarmstrong, il telefono invia a questo orologio l'indirizzo, il token, i pannelli scelti e gli avvisi in corso tramite Google Play Services (Wear OS). Finché l'orologio non riesce a raggiungere Home Assistant da solo, anche gli stati, i comandi e un codice di allarme digitato passano per questa via attraverso il telefono. L'orologio salva il token cifrato e non salva mai i codici di allarme.

## 4. Autorizzazioni

- Rete: connessione a Home Assistant
- Notifiche, visualizzazione a schermo intero e vibrazione: avviso del ritardo d'ingresso e di un allarme
- Servizio in primo piano, avvio dopo l'accensione, eccezione all'ottimizzazione della batteria: sorveglianza in background

## 5. Terze parti

L'app non contiene strumenti di analisi né pubblicità. Il link a Ko-fi nelle impostazioni apre il browser web solo dopo una conferma; lì vale l'informativa sulla privacy di Ko-fi.

## 6. Modifiche

Questa informativa sulla privacy può essere aggiornata quando cambiano l'app o i requisiti di legge.

## 7. Contatto

Domande sulla privacy: alarmstrong@robnice.de
