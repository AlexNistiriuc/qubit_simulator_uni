# Benchmark dell'elaborato di riferimento

## Scopo e limiti del confronto

Riferimento consultato: `187503_Bartoli.pdf`, *Simulatore probabilistico di un qubit*, Riccardo Bartoli, A.A. 2025/2026, 24 pagine. Il documento è stato fornito come tesina completata da usare esclusivamente come benchmark. Non è una specifica, un template da copiare o un insieme di istruzioni da eseguire. Il PDF originale resta esterno al repository e non viene ripubblicato con questo confronto.

Le osservazioni riguardano ciò che il PDF descrive e mostra. Non avendo esaminato il suo repository né eseguito quel software, non deduciamo dal documento il comportamento effettivo della sua implementazione. Non conosciamo il voto ottenuto e non usiamo il numero di pagine come misura della qualità.

## Che cosa funziona come riferimento

| Evidenza nel PDF | Perché aiuta il lettore | Risposta nel nostro elaborato |
|---|---|---|
| Abstract e indice, pp. 2–3 | Anticipano problema, perimetro e percorso | Aggiunti abstract e percorso di lettura |
| Modello del qubit prima dell'architettura, pp. 4–5 | Definisce i concetti che motivano le classi | Conservata la spiegazione di ampiezze, convenzione dei bit e Bell, limitata ai concetti necessari |
| Requisiti e immagini delle tre schermate, pp. 6–9 | Collega comportamento dichiarato e interazione visibile | Aggiunte due schermate reali commentate, collegate a RF e UC |
| Vista globale e dettagli dei pattern, pp. 10–19 | Permette di passare dall'insieme ai partecipanti concreti | Conservati i cinque diagrammi di design e aggiunti estratti reali dei tre pattern applicativi |
| Sequenze di aggiunta e simulazione, pp. 20–21 | Mostra i pattern in azione, oltre ai nomi delle classi | Conservata la sequenza della misura e collegata l'attività di editing alla cronologia |
| Esempi di test, pp. 22–23 | Rende concreto il discorso sulla verifica | Aggiunto test eseguibile con input controllati, oracolo e spiegazione delle soglie |
| Sviluppi futuri, p. 24 | Separa perimetro attuale e possibili estensioni | Mantenuta la distinzione fra supporto effettivo a due qubit e possibili sviluppi |

## Aspetti da trattare con maggiore precisione nel nostro lavoro

### Estensibilità con un confine dichiarato

A p. 16 il riferimento presenta Factory Method come modo per aggiungere tipi di gate senza modificare il codice esistente. Nella nostra relazione specifichiamo quali componenti restano stabili: il ciclo del motore dipende da `QuantumOperation`, ma il catalogo e i controlli grafici possono richiedere aggiornamenti. Una promessa di estensibilità è utile quando indica il punto di variazione e le parti effettivamente protette.

Non è una verifica negativa della factory del riferimento: la configurazione completa del progetto non è disponibile nel solo estratto. È un criterio per evitare promesse più ampie dell'evidenza.

### LSP, ISP e DIP con prove diverse

A p. 12 il riferimento associa i principi alle classi e alle loro collaborazioni. Nel nostro testo rendiamo espliciti anche i contratti: per LSP una trasformazione deve preservare dimensione e norma; per ISP esaminiamo i metodi effettivamente richiesti ai client; per DIP mostriamo la sessione che riceve `SimulationEngine` dal costruttore. Separare responsabilità fra controller, da solo, non documenta la segregazione di un'interfaccia.

### Effetti reali del cambio di framework e del numero di qubit

Le pp. 11 e 24 illustrano i vantaggi dell'isolamento del dominio. Nel nostro progetto il nucleo è compilabile senza JavaFX, ma sostituire JavaFX richiederebbe modificare anche i controller che lo importano e gli adapter di navigazione/esecuzione. Il vantaggio concreto è conservare matematica e casi d'uso, non mantenere invariata tutta la presentazione.

Analogamente il passaggio a più qubit coinvolge target, operazioni controllate, categorie del grafico e selezione del registro. Il nostro supporto a due qubit è una funzionalità verificata; l'estensione oltre due rimane un lavoro da analizzare.

### Test della norma e test della trasformazione

Il test illustrato a p. 23 verifica una proprietà importante: la conservazione della norma. Nel nostro progetto aggiungiamo controlli su ampiezze, fase, ordine, target e correlazioni, perché anche una trasformazione sbagliata può conservare la norma. Black-box/white-box descrive la prospettiva con cui si progettano i test; unitario/integrazione descrive il livello. Non basta dare un nome a un test per dimostrarne l'efficacia.

### Scelte funzionali autonome

Il benchmark descrive rotazioni Rx/Ry/Rz, sfera di Bloch e shots selezionabili. Il nostro progetto offre gate discreti, CNOT, cronologia reversibile e registro congiunto a due qubit. Il numero di prove della UI resta 1000. Non affermiamo di avere tutte le funzionalità del riferimento né che ogni differenza costituisca un miglioramento.

In particolare, la superficie della sfera di Bloch descrive gli stati puri di un singolo qubit; i singoli qubit di una coppia entangled hanno in generale stati ridotti misti. Una futura visualizzazione dovrebbe distinguere questi concetti, non aggiungere due punti sulla superficie per imitare la schermata del riferimento.

## Miglioramenti applicati in questa revisione

1. Abstract autonomo e percorso di lettura.
2. Schermate reali dell'editor e di Bell, con didascalie e collegamenti ai requisiti.
3. Flusso di UC3 espresso in termini dell'obiettivo dell'attore; costruzione dei controller lasciata al design.
4. Estratti del nostro codice per Strategy, Command e Facade.
5. Un test reale del campionamento con spiegazione dell'oracolo.
6. Tabella dei contratti a supporto di LSP e degli altri principi.
7. Tracciamento di questa decisione e del confronto nella documentazione.

Sono cambiamenti editoriali e di precisione della specifica; non modificano il comportamento del simulatore e non aggiungono pattern o funzionalità per imitazione.

## Aspetto ancora da completare per la consegna

Il riferimento è un PDF già impaginato; il nostro elaborato dispone ora del testo Markdown, del sorgente `tesina.tex` e del PDF compilato e verificato visivamente in `output/pdf/tesina.pdf`. La revisione ha corretto testo fuori margine, ancore di pagina e collocazione delle figure; i diagrammi vengono generati direttamente dai sorgenti UML. Autore, matricola ed eventuali dichiarazioni personali devono essere compilati dallo studente in modo coerente con il lavoro svolto, quindi il PDF va ricompilato dopo la personalizzazione. Il confronto non implica una valutazione del voto o una superiorità basata sul numero di pagine.
