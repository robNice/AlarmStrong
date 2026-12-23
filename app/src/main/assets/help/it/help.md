# Aiuto

Alarmstrong (si pronuncia “Al Armstrong”) controlla il tuo sistema di allarme Alarmo in Home Assistant: vedi lo stato, lo inserisci, lo disinserisci e ricevi un avviso in caso di ritardo d'ingresso o di allarme. L'app comunica direttamente con il tuo Home Assistant, senza altri server in mezzo.

[toc] Indice

## Configurazione

Ti serve un Home Assistant con l'integrazione Alarmo configurata. Tutto il resto si fa nelle impostazioni, che apri con l'ingranaggio in alto a destra. Le modifiche valgono solo dopo che hai toccato «Salva».

### Connessione a Home Assistant

![Scheda Connessione](settings_connection.webp)

- URL di Home Assistant: l'indirizzo che apri anche nel browser web, con http:// o https:// e la porta, se serve.
- Token di accesso a lungo termine: crealo in Home Assistant, nel tuo profilo, in «Sicurezza». Home Assistant lo mostra una sola volta, quindi copialo subito.
- «Prova connessione» controlla entrambi e ti dice quanti pannelli di Alarmo sono stati trovati.
- La (i) accanto ai campi li spiega in dettaglio.

### Pannelli e tema

![Scheda Aspetto](settings_display.webp)

- Nella scheda «Aspetto» scegli un tema chiaro o scuro, oppure segui quello del sistema.
- Sotto ci sono i pannelli di Alarmo. Un pannello è una singola area oppure il pannello master, che riunisce tutte le aree. Seleziona tutti i pannelli che vuoi controllare.
- Trascina un pannello dalla maniglia per cambiare l'ordine.
- La matita dà a un pannello un nome e un'icona propri. Il suo nome in Home Assistant non cambia. Quando in Home Assistant si aggiungono, rinominano o rimuovono pannelli, Alarmstrong si adegua da solo. Un pannello che non hai selezionato resta tale.

## Usare l'app

### La panoramica

![Panoramica](main.webp)

- Ogni pannello ha una scheda con il suo stato: verde significa disinserito, blu inserito, arancione un ritardo e rosso un allarme.
- Con i pulsanti scegli la modalità. Vengono proposte le modalità configurate per il pannello in Alarmo.
- Quando il sistema è inserito, puoi passare direttamente a un'altra modalità. Durante un conto alla rovescia o un allarme c'è solo «Disinserisci».
- Tocca la scheda per aprire la pagina dei dettagli. Puoi anche scorrere di lato o toccare i punti in basso, che mostrano lo stato di ogni pannello nel suo colore.
- Se hai scelto un solo pannello, vedi subito la sua pagina dei dettagli.

### La pagina dei dettagli

![Pagina dei dettagli](detail.webp)

- Sotto lo stato ci sono i sensori del pannello: se sono aperti o chiusi e in quali modalità Alarmo li sorveglia.
- «Eventi recenti» apre la cronologia degli ultimi 7 giorni, con il nome della persona se Alarmo lo conosce.

### Digitare un codice

![Tastierino](code.webp)

Se serve un codice si stabilisce in Alarmo, separatamente per inserire, disinserire e cambiare modalità. Alarmstrong lo chiede solo quando Alarmo lo richiede e non lo salva mai.

### Sensori aperti

![Avviso sui sensori aperti](open_sensors.webp)

Se una finestra o una porta aperta impedisce l'inserimento, l'app indica i sensori. Chiudili e riprova, oppure tocca «Inserisci comunque». In questo caso i sensori aperti non vengono sorvegliati. Alarmo controlla di nuovo i sensori alla fine del ritardo d'uscita, quindi il messaggio può comparire anche solo in quel momento. Compare solo sul dispositivo da cui hai inserito l'allarme.

### Pannello master e aree

Quando scatta l'allarme di un'area, scatta anche quello del pannello master di Alarmo. Se disinserisci solo l'area, il pannello master resta in allarme finché un'altra area è ancora inserita. Alarmstrong chiede allora se disinserire anche il pannello master. Nella scheda «Comportamento» puoi farlo fare in automatico. Disinserendo il pannello master si disinseriscono sempre tutte le aree.

## Ritardo d'ingresso e allarme

![Allarme a schermo intero](alarm.webp)

- Se qualcuno entra senza disinserire, parte il ritardo d'ingresso. Il telefono avvisa con un suono, la vibrazione e un conto alla rovescia.
- Quando scatta l'allarme, il telefono suona con un suono proprio e, se vuoi, mostra l'allarme sopra la schermata di blocco.
- Puoi disattivare il suono dal telefono. Il sistema di allarme in casa continua finché non lo disinserisci.

### Suoni e comportamento

![Scheda Comportamento](settings_behavior.webp)

- L'avviso e l'allarme hanno ciascuno il proprio suono, che puoi scegliere e provare.
- «Anche in modalità silenziosa» riproduce il suono al volume della sveglia. In «Non disturbare», per questo devono essere consentite le sveglie.
- «Mostra sopra la schermata di blocco» accende lo schermo quando scatta l'allarme.

### Sorvegliare in background

Perché gli avvisi e gli allarmi arrivino con l'app chiusa, Alarmstrong mantiene aperta la connessione a Home Assistant. Android mostra per questo una notifica silenziosa e permanente. Consenti le notifiche e disattiva l'ottimizzazione della batteria per Alarmstrong, altrimenti un avviso può arrivare troppo tardi. Il telefono deve poter raggiungere Home Assistant, anche quando sei fuori casa.

Non affidarti solo al telefono: senza rete, con la batteria scarica o da spento, non arriva nessun avviso. L'app non sostituisce una sirena.

## Condividere la configurazione

![Scheda Condividi](settings_share.webp)

- «Esporta» salva l'indirizzo, il token e i pannelli in un file, cifrato con una password a tua scelta.
- «Importa» legge il file su un altro dispositivo. Poi tocca «Salva».
- Dai il file e la password solo a chi può controllare il tuo sistema di allarme. I codici di allarme non sono mai inclusi.

## Widget

- Come widget, un pannello si può controllare anche dalla schermata Home e, sui telefoni che lì offrono i widget, dalla schermata di blocco. Aggiungi un widget per ogni pannello che vuoi. Quando lo aggiungi scegli anche il tema, il colore e l'opacità della scheda e il colore del testo. I telefoni Samsung non lo offrono nella schermata di blocco.
- Per aggiungerlo, tieni premuto un punto libero della schermata Home, scegli “Widget” e poi Alarmstrong.
- Se non serve un codice e il telefono è bloccato, il widget chiede di sbloccarlo prima di disinserire o cambiare modalità. L'inserimento è immediato.
- Se dei sensori aperti impediscono l'inserimento, il widget lo segnala. Tocca il messaggio per vederli e, se vuoi, inserire comunque.
- Con la sorveglianza in background attiva, il widget è sempre aggiornato. Senza, mostra quando lo stato era noto l'ultima volta e si aggiorna con un tocco.

<!-- Watch app: not on Google Play yet
## Orologio

![Alarmstrong sull'orologio](watch.webp)

- Alarmstrong è disponibile anche per gli orologi con Wear OS. Sull'orologio non c'è nulla da configurare: la connessione e i pannelli arrivano dal telefono.
- Vedi lo stato, inserisci e disinserisci, con un codice se serve. Scorri di lato per cambiare pannello.
- Se l'orologio non riesce a raggiungere Home Assistant da solo, tutto passa dal telefono. In quel caso mostra «Tramite telefono».
- Il ritardo d'ingresso e l'allarme vibrano al polso. Questi avvisi arrivano dal telefono, quindi lì deve essere attiva la sorveglianza in background. Silenziando dall'orologio o dal telefono si fermano entrambi.
-->

## Se qualcosa non funziona

- Nessuna connessione: controlla l'indirizzo e il token con «Prova connessione». Se funziona solo in casa, l'indirizzo non è raggiungibile dall'esterno.
- Nessun pannello trovato: Alarmo deve essere installato in Home Assistant e avere almeno una modalità configurata.
- Gli avvisi arrivano in ritardo o non arrivano: nella scheda «Comportamento» controlla la sorveglianza in background, le notifiche e l'ottimizzazione della batteria. Alcuni produttori hanno altre funzioni di risparmio energetico nelle impostazioni di Android.
- «Alarmo non consente questa azione»: il codice non è valido per questa azione, oppure la modalità non è configurata per il pannello.

## Privacy

Alarmstrong non raccoglie dati e non contiene pubblicità. Il token è salvato cifrato sul tuo dispositivo e i codici di allarme non vengono mai salvati. Apri l'informativa completa con «Informativa sulla privacy», in fondo alle impostazioni.
