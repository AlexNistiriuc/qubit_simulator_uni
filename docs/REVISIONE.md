# Revisione del progetto - 14 novembre 2026

La revisione riguarda codice, test, documentazione, sorgenti UML e tesina LaTeX. I difetti seguenti sono stati verificati sul repository; le limitazioni note non sono presentate come funzionalità completate.

## Problemi riprodotti e correzioni

| Area | Prima della revisione | Correzione ed evidenza |
|---|---|---|
| Divisione complessa | Il quadrato del divisore poteva andare in underflow o overflow. Per esempio, dividere un complesso finito molto piccolo per sé stesso sollevava erroneamente “Divisione per zero”. | Scalatura con potenze di due prima dei prodotti e ripristino dell'esponente. Test per 1e-300, 1e308, minimo subnormale, massimo finito e altri quozienti noti. |
| Contratto delle operazioni | Una strategia applicata a due qubit poteva restituire uno stato a un qubit senza essere rifiutata dal ciclo del motore. | Controllo del risultato non nullo e della dimensione del registro dopo `apply`. Test di regressione con una strategia intenzionalmente invalida. Non è una prova di correttezza matematica per ogni possibile estensione. |
| Coordinatore JavaFX | Il vincolo di uso sul thread FX era soltanto documentato; callback assenti potevano causare errori tardivi. | Controllo esplicito del thread in `measure` e `cancel`, validazione dei collaboratori prima di modificare lo stato. Verificati rifiuto ed effetto sullo stato pronto. |
| Activity diagram | Una condizione nel sorgente UML usava la disponibilità di Undo per scegliere il percorso, confondendola con l'azione richiesta. | Prima si sceglie modifica/annulla/ripristina, poi si verifica la disponibilità del comando. |
| Figure UML | Le immagini erano disegnate da uno script separato dai `.puml`, con dettagli diversi fra le due rappresentazioni. | PNG e SVG sono ora generati direttamente dai sorgenti PlantUML; i rami di errore e i comandi sono rappresentati coerentemente. |
| LaTeX | Il sorgente era stato controllato solo staticamente. La prima compilazione reale ha mostrato testo fuori margine nelle tabelle e un'ancora di pagina duplicata. | Compilazione con Tectonic, interruzione dei nomi lunghi, correzione delle ancore, collocazione controllata delle figure e verifica delle pagine renderizzate. |
| Collegamenti e conteggi | Alcuni collegamenti ai PDF del corso puntavano fuori dal repository; numero dei test ed estratti potevano diventare obsoleti dopo una modifica. | Le fonti esterne sono identificate per nome/pagine. `scripts/check_docs.py` controlla collegamenti interni, estratti Java, risorse/riferimenti LaTeX e conteggio dei test dichiarato. |

I due test nuovi del nucleo sono stati eseguiti prima di cambiare le implementazioni: entrambi fallivano, mentre i 35 precedenti passavano. Dopo la correzione sono passati tutti i 37 metodi. Questo dimostra che le prove aggiunte rilevano i due difetti riprodotti.

## Verifiche della revisione

- `./test.sh`: 37 metodi del nucleo, zero fallimenti.
- `./ui-test.sh`: caricamento FXML, target q1, direzione CNOT inversa, Bell, ricalcolo, navigazione, Undo/Redo, cambio registro, callback, thread, snapshot e cancellazione.
- `python3 scripts/check_docs.py`: coerenza di collegamenti, estratti, risorse e conteggi.
- Compilazione LaTeX con Tectonic 0.17.0 e controllo del log per errori, riferimenti irrisolti ed elementi fuori margine.
- Rendering del PDF e controllo visivo di frontespizio, indice, formule, tabelle, schermate, diagrammi, codice e bibliografia.

I comandi di compilazione e i log intermedi sono riproducibili con `build-thesis.sh`. Il PDF revisionato è in `output/pdf/tesina.pdf`. Il motore Tectonic e il JAR PlantUML sono stati usati da cartelle temporanee; non sono stati inseriti nel repository né installati come componenti dell'applicazione.

## Limiti che restano espliciti

La verifica del software riguarda macOS ARM con Java 21. Windows/Linux e macOS Intel non sono stati eseguiti direttamente. Il PDF è stato compilato con Tectonic, basato su XeTeX; la compatibilità dichiarata con pdfLaTeX non equivale a un'esecuzione già verificata con quel motore. Non è stata misurata la code coverage e non viene attribuito un voto all'elaborato.

Prima della consegna occorre compilare i dati personali del frontespizio, verificare le indicazioni correnti del docente e svolgere la validazione d'uso con lo studente. Il supporto resta esplicitamente limitato a uno o due qubit, stati puri e misura finale; non sono state aggiunte funzionalità solo per aumentare la complessità.
