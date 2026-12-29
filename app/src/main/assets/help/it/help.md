# Aiuto

Alarmstrong (si pronuncia “Al Armstrong”) controlla il tuo sistema di allarme Alarmo in Home Assistant. L'app ti mostra lo stato del sistema e ti permette di inserirlo o disinserirlo. Il telefono ti avvisa quando parte un ritardo d'ingresso o scatta un allarme. Per farlo, l'app si collega direttamente al tuo Home Assistant e non utilizza altri server.

[toc] Indice

## Configurazione

Ti serve un Home Assistant con l'integrazione Alarmo configurata. Tutto il resto si fa nelle impostazioni, che apri con l'ingranaggio in alto a destra. Le modifiche valgono solo dopo che hai toccato «Salva».

### Connessione a Home Assistant

![Scheda Connessione](settings_connection.webp)

- URL di Home Assistant: l'indirizzo che apri anche nel browser web, con http:// o https:// e la porta, se serve.
- Token di accesso a lungo termine: crealo in Home Assistant, nel tuo profilo, in «Sicurezza». Copialo subito, perché Home Assistant lo mostra una sola volta. L'utente non ha bisogno dei diritti di amministratore.
- «Prova connessione» controlla entrambi e ti dice quanti pannelli di Alarmo sono stati trovati. Se hai modificato uno dei due, l'app controlla la connessione anche quando tocchi «Salva» e salva solo se funziona.
- Trovi una spiegazione dettagliata dei campi toccando la (i) accanto a ciascuno.

### Pannelli e tema

![Scheda Aspetto](settings_display.webp)

- Nella scheda «Aspetto» scegli un tema chiaro o scuro, oppure segui quello del sistema.
- Sotto ci sono i pannelli di Alarmo. Un pannello è una singola area oppure il pannello master, che riunisce tutte le aree. Seleziona tutti i pannelli che vuoi controllare.
- Trascina un pannello dalla maniglia per cambiare l'ordine.
- Con la matita puoi dare a un pannello un nome e un'icona propri. Il suo nome in Home Assistant non cambia. Quando in Home Assistant si aggiungono, rinominano o rimuovono pannelli, Alarmstrong recepisce la modifica da solo. Un pannello che non hai selezionato resta tale.

## Usare l'app

### La panoramica

![Panoramica](main.webp)

- Ogni pannello ha una scheda il cui colore indica lo stato. Il verde significa disinserito e il blu inserito, mentre l'arancione indica un ritardo e il rosso un allarme.
- Con i pulsanti scegli una delle modalità configurate per il pannello in Alarmo.
- Quando il sistema è inserito, puoi passare direttamente a un'altra modalità. Durante un conto alla rovescia o un allarme c'è solo «Disinserisci».
- Tocca la scheda per aprire la pagina dei dettagli. Puoi anche scorrere di lato o toccare i punti in basso, che con il loro colore mostrano anch'essi lo stato di ogni pannello.
- Se hai scelto un solo pannello, vedi subito la sua pagina dei dettagli.

### La pagina dei dettagli

![Pagina dei dettagli](detail.webp)

- Sotto lo stato trovi i sensori del pannello. Puoi vedere se sono aperti o chiusi e in quali modalità Alarmo li sorveglia.
- «Eventi recenti» apre la cronologia degli ultimi 7 giorni. Se Alarmo sa chi ha usato il sistema, viene mostrato anche il nome.

### Sensori nella cronologia

«Eventi recenti» mostra quando un pannello è stato inserito o disinserito e quando è scattato un allarme. In caso di allarme compare anche il sensore che lo ha fatto scattare. Puoi inoltre attivare la cronologia dettagliata di singoli sensori. In questo modo vedi, per esempio, anche quando una porta è stata aperta e chiusa o quando è stato rilevato un movimento. Per impostazione predefinita questa funzione è disattivata. La attivi per ogni sensore che desideri con un'etichetta in Home Assistant:

- In Home Assistant apri «Impostazioni > Aree, etichette e zone» e crea un'etichetta che si chiami esattamente «Alarmstrong History».
- Apri il sensore e aggiungi l'etichetta nelle sue impostazioni. Deve essere assegnata all'entità stessa, perché un'etichetta sul dispositivo non conta.
- L'app applica subito la modifica e mostra il sensore su tutti i telefoni che usano questo Home Assistant. Se togli l'etichetta, il sensore scompare di nuovo dalla cronologia.
- Se un sensore è stato configurato in YAML senza «unique_id», Home Assistant non può assegnargli un'etichetta. In questo caso aggiungi prima un «unique_id».
- Home Assistant continua comunque a registrare tutti i sensori, qualunque cosa mostri l'app. Se non lo desideri, escludili dalla registrazione in Home Assistant.

### Digitare un codice

![Tastierino](code.webp)

In Alarmo decidi se serve un codice per inserire, per disinserire o per cambiare modalità. Alarmstrong lo chiede solo quando Alarmo lo richiede. Il codice non viene salvato.

### Sensori aperti

![Avviso sui sensori aperti](open_sensors.webp)

Se una finestra o una porta aperta impedisce l'inserimento, l'app ti mostra quali sensori sono interessati. Puoi chiuderli e riprovare, oppure toccare «Inserisci comunque». In questo caso i sensori aperti non vengono sorvegliati. Poiché Alarmo controlla di nuovo i sensori alla fine del ritardo d'uscita, è possibile che il messaggio compaia solo in quel momento. Compare soltanto sul dispositivo da cui hai inserito l'allarme.

### Pannello master e aree

Quando un'area fa scattare un allarme, scatta sempre anche quello del pannello master di Alarmo. Se poi disinserisci solo l'area, il pannello master resta in allarme finché un'altra area è ancora inserita. In questo caso Alarmstrong ti chiede se vuoi disinserire anche il pannello master. Con un'impostazione nella scheda «Comportamento» puoi fare in modo che avvenga in automatico. Quando disinserisci il pannello master, vengono disinserite anche tutte le aree.

## Ritardo d'ingresso e allarme

![Allarme a schermo intero](alarm.webp)

- Se qualcuno entra in casa mentre il sistema è inserito, parte il ritardo d'ingresso. Il telefono riproduce allora un suono di avviso, vibra e mostra un conto alla rovescia.
- Quando scatta l'allarme, il telefono suona con un suono diverso. Se vuoi, l'allarme viene mostrato anche sopra la schermata di blocco. Puoi attivare questa funzione anche per il ritardo d'ingresso e il relativo conto alla rovescia.
- Puoi disattivare il suono dal telefono. L'allarme in casa continua comunque finché non disinserisci il sistema.

### Suoni e comportamento

![Scheda Comportamento](settings_behavior.webp)

- Puoi scegliere e provare un suono diverso per l'avviso e per l'allarme.
- «Anche in modalità silenziosa» riproduce il suono al volume della sveglia. In «Non disturbare», per questo devono essere consentite le sveglie.
- «Mostra sopra la schermata di blocco» accende lo schermo durante il ritardo d'ingresso o quando scatta l'allarme. Puoi impostarlo separatamente per ciascun caso.

### Sorvegliare in background

Perché gli avvisi e gli allarmi arrivino con l'app chiusa, Alarmstrong mantiene aperta la connessione a Home Assistant. Android mostra per questo una notifica silenziosa e permanente. Per evitare che un avviso arrivi troppo tardi, consenti le notifiche e disattiva l'ottimizzazione della batteria per Alarmstrong. Inoltre, il telefono deve poter raggiungere Home Assistant anche quando sei fuori casa.

Ti preghiamo di non affidarti solo al telefono. Se non ha rete, ha la batteria scarica o è spento, non riceverai alcun avviso. Per questo l'app non sostituisce una sirena.

## Condividere la configurazione

![Scheda Condividi](settings_share.webp)

- «Esporta» salva l'indirizzo, il token e i pannelli in un file che viene cifrato con una password a tua scelta.
- «Importa» legge il file su un altro dispositivo. Poi tocca «Salva».
- Dai il file e la password solo a chi può controllare il tuo sistema di allarme. I tuoi codici di allarme non sono inclusi nel file.

## Widget

- Con un widget puoi controllare un pannello direttamente dalla schermata Home. Se il tuo telefono supporta i widget nella schermata di blocco, puoi usarlo anche lì. Sui telefoni Samsung questo non è possibile. Si aggiunge un widget separato per ogni pannello e per ciascuno puoi impostare il tema, il colore del testo e il colore e l'opacità della scheda.
- Per aggiungerlo, tieni premuto un punto libero della schermata Home, scegli “Widget” e poi Alarmstrong.
- Se non serve un codice e il telefono è bloccato, devi sbloccarlo prima di poter disinserire o cambiare modalità con il widget. L'inserimento funziona anche con il telefono bloccato.
- Se dei sensori aperti impediscono l'inserimento, il widget mostra un messaggio. Toccalo per vedere quali sensori sono interessati. Da lì puoi anche inserire comunque.
- Finché la sorveglianza in background è attiva, il widget è sempre aggiornato. Altrimenti mostra a quando risale lo stato e puoi toccarlo per aggiornarlo.

<!-- Watch app: not on Google Play yet
## Orologio

![Alarmstrong sull'orologio](watch.webp)

- Alarmstrong è disponibile anche per gli orologi con Wear OS. Non devi configurare nulla sull'orologio, perché riprende la connessione e i pannelli dal telefono.
- L'orologio mostra lo stato del sistema e ti permette di inserirlo o disinserirlo. Se serve un codice, lo digiti sull'orologio. Scorri di lato per cambiare pannello.
- Se l'orologio non riesce a raggiungere Home Assistant da solo, usa la connessione del telefono e mostra «Tramite telefono».
- L'orologio vibra durante un ritardo d'ingresso e quando scatta l'allarme. Poiché questi avvisi arrivano dal telefono, lì deve essere attiva la sorveglianza in background. Se silenzi uno dei due dispositivi, smette di avvisare anche l'altro.
-->

## Se qualcosa non funziona

- Nessuna connessione: controlla l'indirizzo e il token con «Prova connessione». Se funziona solo in casa, l'indirizzo non è raggiungibile dall'esterno.
- Nessun pannello trovato: Alarmo deve essere installato in Home Assistant e avere almeno una modalità configurata.
- Gli avvisi arrivano in ritardo o non arrivano: nella scheda «Comportamento» controlla la sorveglianza in background, le notifiche e l'ottimizzazione della batteria. Alcuni produttori hanno altre funzioni di risparmio energetico nelle impostazioni di Android.
- «Alarmo non consente questa azione»: il codice non è valido per questa azione, oppure la modalità non è configurata per il pannello.

## Privacy

Alarmstrong non raccoglie dati e non contiene pubblicità. Il tuo token è salvato cifrato sul tuo dispositivo. L'app non salva i codici di allarme. Trovi l'informativa completa in «Informativa sulla privacy», in fondo alle impostazioni.
