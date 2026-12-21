# Qubit Simulator: progettazione di un simulatore didattico a uno e due qubit

**Stato:** versione implementata e verificata, base dell'elaborato da personalizzare con autore, matricola e indicazioni del docente. Non è una certificazione di conformità né una previsione del voto.

## Abstract

Questo elaborato descrive la progettazione e la verifica di un simulatore didattico di circuiti quantistici a uno e due qubit. Lo Studente compone operazioni locali e controllate, corregge la sequenza tramite annullamento e ripristino e confronta le probabilità teoriche con i conteggi di prove indipendenti. Il problema di design consiste nel mantenere coerenti matematica, stato dell'editor, navigazione e calcolo asincrono senza accoppiare il dominio a JavaFX.

La soluzione separa valori e trasformazioni quantistiche, casi d'uso applicativi e adapter grafici. Strategy incapsula le trasformazioni dello stato, Command rende reversibili le modifiche e Facade offre ai controller un accesso coerente alla sessione. Il contributo caratterizzante è il registro congiunto a due qubit, che consente di preparare e verificare uno stato di Bell. La verifica comprende 38 metodi di test del nucleo e un percorso di integrazione JavaFX con controlli su successo, errore, isolamento dei dati e cancellazione. Il perimetro resta limitato a stati puri, misura finale e dati in memoria.

## Percorso di lettura

L'analisi dei requisiti e i tre casi d'uso definiscono il comportamento richiesto (§3–4); il modello matematico chiarisce i risultati attesi (§5); architettura e pattern descrivono come ottenere tale comportamento (§6–8); tracciabilità, test e limiti ne delimitano le evidenze (§9–11). La guida didattica separata accompagna la lettura del codice, senza appesantire la relazione con ogni dettaglio introduttivo.

## 1. Motivazione e perimetro

Uno studente che impara i circuiti quantistici deve collegare tre rappresentazioni: la sequenza dei gate, lo stato matematico del registro e la distribuzione dei risultati di misura. Un calcolo manuale permette di ricavare probabilità, ma rende meno immediato sperimentare con l'ordine delle operazioni e confrontare probabilità teoriche e frequenze osservate.

Qubit Simulator consente di costruire una sequenza di operazioni su uno o due qubit, correggerla con annullamento e ripristino, eseguire 1000 preparazioni e misure indipendenti e confrontarne i conteggi con le probabilità teoriche. A due qubit il gate CNOT permette di osservare le correlazioni di uno stato di Bell.

Il progetto è un'applicazione desktop Java 21/JavaFX. Conserva i dati in memoria per la durata della finestra. Non include account, database, esportazione dei circuiti, rumore quantistico, misura intermedia, hardware quantistico o registri con più di due qubit. L'editor rappresenta una **sequenza di operazioni etichettate con i target**, non un diagramma circuitale completo con fili e simboli di controllo collegati.

Le 1000 misure non sono 1000 misure consecutive dello stesso registro già collassato: ciascuna prova rappresenta una nuova preparazione dello stesso circuito, seguita dalla misura finale nella base computazionale. Non modelliamo la dinamica del collasso fra operazioni.

## 2. Fonti e uso della teoria

I numeri di pagina seguenti sono quelli fisici del PDF, contando anche eventuali copertine. I documenti sono appunti forniti con il progetto: non vengono presentati come specifiche ufficiali UML o pubblicazioni originali dei pattern.

| Fonte locale | Parti utilizzate | Applicazione al progetto |
|---|---|---|
| *Ingegneria del software.pdf* | pp. 11–15, 22–26, 41–42 | Pattern, SOLID, separazione delle policy dai dettagli, livelli di test |
| *IS.pdf* | pp. 1–2, 4–10, 14–15, 22–23 | Requisiti, architettura, principi e verifica |
| *Riassunto design pattern* | pp. 2–4, 6–10, 12–13 | Intento, partecipanti e costi di Strategy, Observer, Command e Facade |
| *design pattern.pdf* | pp. 1–4 | Riepilogo didattico delle famiglie di pattern |
| *Domande e prove d'esame* | pp. 4–5, 19–20, 33–36 | Coesione, accoppiamento, SOLID, partizioni e valori limite |

I materiali del corso sono file locali nella cartella superiore del progetto e non sono distribuiti nel repository; i nomi e le pagine consentono di identificarli senza collegamenti relativi non validi su GitHub.

La teoria orienta le decisioni, mentre il codice e i test ne costituiscono l'evidenza nel progetto. Alcune formulazioni degli appunti richiedono precisione: una factory callback non è automaticamente Factory Method; creare una sola sessione non implica Singleton; un diagramma degli stati non implica l'implementazione del pattern State. Inoltre, funzionale/non funzionale e black-box/white-box sono classificazioni diverse: gli appunti di IS contengono formulazioni non uniformi a p. 22. Un test unitario può verificare il comportamento pubblico senza dipendere dalla struttura interna.

I criteri di valutazione forniti dall'utente, attribuiti al prof. Francesco Guerra e aggiornati al 27/09/2021, sono trattati come vincoli del presente lavoro, senza verificarne l'attualità presso il corso.

La tesina completata `187503_Bartoli.pdf`, *Simulatore probabilistico di un qubit*, Riccardo Bartoli, A.A. 2025/2026, è stata consultata come benchmark editoriale e di profondità espositiva. Non è una specifica del progetto né una fonte delle nostre implementazioni. Il confronto operativo è conservato in [BENCHMARK.md](BENCHMARK.md), separato dalla relazione. Le sue funzionalità, il numero di pagine e le sue affermazioni architetturali non diventano automaticamente requisiti di questo lavoro.

## 3. Analisi dei requisiti

### 3.1 Attore e obiettivi

L'attore primario è lo **Studente**. L'obiettivo non è semplicemente premere pulsanti: è formulare un circuito, osservare una previsione e verificarne le conseguenze sperimentali simulate. L'applicazione supporta un solo utente locale e una sessione per finestra.

### 3.2 Requisiti funzionali

| ID | Requisito e condizione di accettazione |
|---|---|
| RF01 | Configurare un registro da 1 o 2 qubit inizializzati a zero. Sono rifiutati altri valori. Il numero di qubit si modifica solo a circuito vuoto; un cambio effettivo apre una nuova cronologia. |
| RF02 | Comporre una sequenza ordinata di gate I, X, Y, Z, H, S, indicando il target. Ogni target deve esistere nel registro. q0 è il bit più significativo. |
| RF03 | Inserire CNOT su due qubit distinti, scegliendo q0→q1 oppure q1→q0. CNOT non è disponibile per un registro a un qubit. |
| RF04 | Rimuovere una specifica occorrenza e svuotare il circuito. Annulla/Ripristina ricostruiscono ordine, target e duplicati; una modifica dopo un annullamento elimina il ramo di ripristino precedente. |
| RF05 | Calcolare lo stato finale applicando le operazioni da sinistra a destra allo stato iniziale. La norma deve restare unitaria entro la tolleranza numerica definita. |
| RF06 | Eseguire 1000 prove per richiesta usando la distribuzione teorica finale. Il servizio accetta anche altri numeri positivi di prove, ma la UI espone 1000. I conteggi devono essere non negativi e sommare al numero di prove. |
| RF07 | Mostrare tutti i 2^n stati di base, anche quelli con conteggio zero, distinguendo probabilità teoriche e conteggi campionati. |
| RF08 | Ripetere la misura dello stesso circuito e tornare all'editor conservando registro, operazioni e cronologia. Ogni ricalcolo costituisce un nuovo campionamento. |
| RF09 | Impedire richieste di misura concorrenti dalla stessa finestra; al successo o fallimento ripristinare la disponibilità dell'interfaccia. In caso di fallimento mostrare un messaggio, senza sostituirlo con risultati apparentemente validi. |

### 3.3 Requisiti non funzionali

| ID | Requisito verificabile | Evidenza e limite |
|---|---|---|
| RNF01 | Il dominio e i casi d'uso devono essere compilabili ed eseguibili senza JavaFX. | `test.sh` compila esclusivamente questi package e i test. |
| RNF02 | I test della simulazione devono essere ripetibili, senza dipendere da 500/500 casuali. | Generatori a sequenza controllata o seed fisso; confronti numerici con tolleranza. |
| RNF03 | I dati consegnati al worker non devono cambiare a causa delle successive modifiche dell'editor. | Snapshot con liste copiate e operazioni incorporate immutabili; test di isolamento. |
| RNF04 | Il calcolo deve avvenire fuori dal thread JavaFX; gli aggiornamenti grafici devono avvenire sul thread JavaFX. | `Task` su thread dedicato e callback JavaFX; test di integrazione. Non è fissato un limite in millisecondi non misurato. |
| RNF05 | Il progetto deve selezionare le librerie JavaFX per la piattaforma e usare Java 21. | Profili Maven per Windows, macOS Intel/ARM e Linux; verifica eseguita su macOS ARM. Le altre piattaforme restano da validare. |
| RNF06 | I contratti matematici devono rifiutare input strutturalmente invalidi. | Controlli su matrici, stati, target, probabilità e conteggi; test dei casi limite. |
| RNF07 | L'utente deve poter identificare ordine, target e significato dei risultati. | Etichette esplicite, convenzione dei bit visibile, tooltip e controlli disabilitati quando inapplicabili. Usabilità da confermare con lo studente. |

Questi requisiti descrivono comportamento e qualità osservabili. Colore dei pulsanti, nomi delle variabili e scelta di una collezione non sono requisiti funzionali: sono decisioni di implementazione.

### 3.4 Interfaccia realizzata e collegamento ai requisiti

Le immagini seguenti documentano la versione eseguibile, non prototipi di funzionalità future. Home introduce l'applicazione e porta all'editor; il lavoro didattico si concentra sulle due schermate illustrate.

![Editor del circuito di Bell: H su q0 seguito da CNOT q0 verso q1](images/editor-bell.png)

**Figura UI1 — Editor, UC1.** I controlli distinguono dimensione del registro, target dei gate locali e direzione di CNOT (RF01–03). La sequenza temporale etichetta ogni operazione e permette di rimuoverne una specifica occorrenza. Annulla, Ripristina e Svuota rendono osservabile la gestione della cronologia (RF04). Il selettore del registro è disabilitato quando la sequenza non è vuota: la UI previene un'azione che il dominio rifiuterebbe comunque. Lo stato |0⟩ accanto a ciascun qubit rappresenta la preparazione iniziale, non un'anteprima dello stato finale.

![Istogramma di Bell con probabilità teoriche e conteggi campionati](images/results-bell.png)

**Figura UI2 — Risultati, UC2 e UC3.** Le probabilità teoriche sono separate dai conteggi delle 1000 prove (RF06–07). Le quattro categorie sono sempre presenti, anche con conteggio zero. Ripetere l'esperimento conserva la preparazione ma produce un nuovo campionamento; Modifica circuito riprende la stessa sessione (RF08). Il risultato 465/535 della schermata appartiene al test con seed noto e non è un valore atteso per ogni esecuzione interattiva.

Le scelte grafiche rispondono a tre domande dell'utente: quale qubit sto modificando, in quale ordine si applicano le operazioni, quali dati sono teorici e quali osservati. Non viene mostrata una sfera di Bloch: il risultato congiunto a due qubit non è rappresentabile come un singolo punto sulla sfera di un qubit puro.


## 4. Casi d'uso

![Diagramma dei casi d'uso](diagrams/00-use-cases.png)

Il confine racchiude il software e le ellissi rappresentano obiettivi dello Studente. Le associazioni indicano la partecipazione dell'attore. Non introduciamo relazioni `include` o `extend`: i tre obiettivi possono essere descritti senza forzare riuso obbligatorio o estensioni condizionali. Le precondizioni esprimono le relazioni temporali necessarie.

### UC1 — Comporre e correggere un circuito

**Attore:** Studente. **Obiettivo:** ottenere la sequenza voluta, con target e ordine corretti. **Precondizioni:** editor aperto, nessuna misura in corso. **Trigger:** scelta di un'operazione di editing.

**Flusso principale:**

1. Lo Studente sceglie 1 o 2 qubit a circuito vuoto.
2. Seleziona il target e aggiunge un gate; oppure seleziona controllo e target di CNOT.
3. Il sistema verifica la compatibilità dell'operazione con il registro e la aggiunge alla fine della sequenza.
4. Il sistema registra il comando e ridisegna la sequenza usando i dati della sessione.
5. Lo Studente ripete le operazioni finché il circuito è completo.

**Alternative:** rimozione di una specifica occorrenza; svuotamento; annullamento dell'ultima modifica; ripristino dell'ultima modifica annullata. Un'azione nuova dopo Undo elimina il ramo Redo. Cambiare registro è permesso soltanto a circuito vuoto e avvia una nuova cronologia; l'interfaccia comunica questa scelta.

**Errori/condizioni limite:** CNOT con un qubit non è selezionabile; il dominio rifiuta comunque target invalidi. Undo/Redo senza cronologia sono innocui e disabilitati nella vista. Un indice di rimozione non valido è rifiutato e non entra nella cronologia.

**Postcondizione di successo:** circuito e cronologia coerenti; la vista rappresenta lo stato del modello. **Garanzia minima:** una validazione fallita non viene registrata come modifica riuscita. Questo non garantisce rollback per un comando arbitrario che modifichi il ricevitore e poi sollevi un errore: i comandi incorporati validano prima della mutazione prevista.

**Esempio:** H(q0), X(q1), H(q0). Rimuovere il primo H e annullare deve reinserirlo in posizione zero, senza confonderlo con il secondo H.

### UC2 — Misurare e interpretare un circuito

**Attore:** Studente. **Obiettivo:** confrontare previsione matematica e risultati campionati. **Precondizioni:** editor aperto e pronto; circuito valido, anche vuoto. **Trigger:** pulsante Misura.

**Flusso principale:**

1. Il sistema cattura uno snapshot immutabile del circuito corrente.
2. Segna la misura come attiva, disabilita la vista e avvia il worker.
3. Il motore prepara lo stato tutto zero e applica le operazioni nell'ordine visualizzato.
4. Calcola le probabilità della base computazionale e campiona 1000 prove indipendenti.
5. Il sistema riceve il risultato sul thread JavaFX, sblocca l'interfaccia e apre l'istogramma.
6. Lo Studente confronta probabilità, conteggi e stati impossibili.

**Alternative:** circuito vuoto: tutti i risultati sono nello stato zero. Registro a un qubit: due stati; a due qubit: quattro stati. Una richiesta mentre esiste un Task attivo viene ignorata dal coordinatore, oltre al blocco grafico.

**Errori:** un errore del worker ripristina `running=false` e produce un messaggio. La chiusura dell'applicazione richiede la cancellazione del Task; il motore controlla l'interruzione durante evoluzione e campionamento.

**Postcondizione:** risultato riferito allo snapshot, circuito originale intatto, conteggi totali pari a 1000. **Esempio di accettazione:** H(q0) e CNOT(q0→q1) generano probabilità [0.5, 0, 0, 0.5]. I conteggi di 01 e 10 devono essere zero; quelli di 00 e 11 non devono necessariamente essere 500.

### UC3 — Ripetere l'esperimento e riprendere la modifica

**Attore:** Studente. **Obiettivo:** confrontare più campionamenti o modificare una preparazione precedente senza ricostruirla. **Precondizioni:** istogramma visualizzato dopo una misura riuscita. **Trigger:** Ripeti oppure Modifica circuito.

**Flusso principale:**

1. Lo Studente sceglie di ripetere le 1000 prove.
2. Il sistema avvia una nuova misura sul circuito conservato nella sessione.
3. L'istogramma viene aggiornato con il nuovo risultato; la distribuzione teorica rimane la stessa.
4. Lo Studente sceglie Modifica circuito.
5. Il sistema mostra nuovamente il registro e la sequenza precedentemente composti.
6. Lo Studente riprende la modifica e può annullare o ripristinare le azioni conservate nella cronologia.

**Alternative/errori:** i conteggi possono coincidere per caso fra due campionamenti: non sarebbe un errore. Un ricalcolo fallito mantiene disponibile la navigazione dopo il ripristino dello stato pronto. Il ritorno all'editor non crea una nuova sessione.

**Postcondizione:** registro, sequenza e cronologia sono conservati; il ritorno all'editor non richiede di ricomporre il circuito. Il meccanismo di condivisione della sessione è descritto nel design (§6), separatamente dall'obiettivo dell'attore.

## 5. Modello matematico essenziale

Per un qubit lo stato è `alpha|0> + beta|1>`, con ampiezze complesse e `|alpha|² + |beta|² = 1`. La probabilità di un risultato è il modulo quadro della sua ampiezza. Le ampiezze conservano informazione di fase che le sole probabilità non conservano: per questo non possiamo simulare il circuito aggiornando soltanto percentuali.

Per due qubit usiamo il vettore `[a00, a01, a10, a11]`, ordinato come `|00>, |01>, |10>, |11>`. q0 è il bit più significativo. X su q0 scambia 00↔10 e 01↔11; X su q1 scambia 00↔01 e 10↔11.

Un gate a un qubit applica la sua matrice 2×2 alle coppie di ampiezze che differiscono soltanto nel bit target. Il motore evita di costruire ogni volta una matrice globale 4×4: il risultato è equivalente al prodotto tensoriale appropriato, ma l'implementazione conserva la matrice locale e rende esplicito il target.

CNOT(q0→q1) lascia invariati 00 e 01 e scambia 10 con 11. Con direzione inversa, lascia invariati 00 e 10 e scambia 01 con 11. I test verificano tutti gli ingressi in entrambe le direzioni.

Per Bell:

```
|00> -- H(q0) --> (|00> + |10>) / sqrt(2)
     -- CNOT(q0→q1) --> (|00> + |11>) / sqrt(2)
```

Lo stato non si fattorizza nel prodotto di due stati a un qubit: occorre rappresentare l'intero registro, quindi non bastano due simulatori indipendenti. Le sole correlazioni 00/11 nella base computazionale non dimostrano sperimentalmente l'entanglement: anche una miscela classica può avere gli stessi conteggi. Qui lo stato puro è noto dal calcolo delle ampiezze; una verifica sperimentale più ampia richiederebbe altre basi di misura.

L'ordine visualizzato è quello di applicazione. Con prima A e poi B il risultato è `B A |psi>`. Il vecchio codice costruiva già il prodotto in modo coerente con questo ordine: la revisione lo rende più diretto con `state = operation.apply(state)` e aggiunge test sensibili anche alla fase.

## 6. Architettura e dipendenze

L'applicazione è un **monolite desktop con separazione in livelli e dipendenze rivolte al dominio**. Applica i principi di clean architecture in scala ridotta; non introduce servizi remoti o moduli Maven separati senza necessità.

| Package | Responsabilità | Dipendenze rilevanti |
|---|---|---|
| `model.math` | Valori complessi e matrici immutabili | JDK |
| `model.quantum` | Registro, operazioni, snapshot, risultati e invarianti | Matematica, JDK |
| `simulation` | Contratto del motore e algoritmo state-vector | Dominio, JDK |
| `application` | Sessione e casi d'uso dell'editor | Dominio, contratto SimulationEngine |
| `application.command` | Modifiche reversibili e cronologia | Circuito, JDK |
| `controller` | Eventi e presentazione | Sessione, Navigator, JavaFX |
| `ui` | Caricamento viste, esecuzione asincrona, errori | Sessione, controller, JavaFX |
| `MainApp` | Composizione e ciclo di vita | Implementazioni concrete |

Il dominio non importa controller o JavaFX. La sessione riceve `SimulationEngine` dal costruttore; non crea un motore concreto. `MainApp` sceglie `StateVectorSimulator` e `Random`. Le dipendenze di costruzione si concentrano nel punto di composizione. La presenza di riferimenti fra Navigator e controller resta un dettaglio del livello di presentazione e non si propaga al dominio.

### D1 — Class diagram del nucleo

![Classi del dominio](diagrams/01-domain-classes.png)

Il diagramma mostra il confine di estensione più importante. `SingleQubitGate` e `ControlledNot` realizzano `QuantumOperation`; il motore invoca il contratto comune. Uno snapshot contiene zero o più operazioni ordinate. Il motore realizza `SimulationEngine` e produce `MeasurementResult`. Le frecce tratteggiate indicano realizzazione o dipendenza; il triangolo vuoto identifica la realizzazione dell'interfaccia. Il diagramma è selettivo: non duplica ogni metodo di utilità del codice.

### D2 — Object diagram della sessione

![Oggetti a runtime](diagrams/02-runtime-objects.png)

Qui i rettangoli rappresentano **istanze**, con nome `istanza:Tipo` sottolineato. L'editor e il navigatore puntano alla stessa sessione; la sessione mantiene circuito, motore e cronologia. I comandi conservano il riferimento al circuito su cui operano. Quando si cambia vista viene ricreato il controller, mentre la sessione sopravvive. Questo diagramma risponde a una domanda che quello delle classi non risolve: “quali oggetti sono effettivamente condivisi?”. La figura e il sorgente PlantUML includono entrambi i comandi H e CNOT presenti nella cronologia.

### D3 — Sequence diagram della misura

![Sequenza della misura](diagrams/03-measure-sequence.png)

Il coordinatore acquisisce lo snapshot **prima** di avviare il Task. Il worker usa quello snapshot e non legge la lista mutabile dell'editor. Il motore restituisce il risultato; JavaFX consegna `succeeded` sul thread grafico. Il coordinatore libera lo stato occupato prima di chiamare il navigatore. Il diagramma presenta sia il percorso di successo sia il ramo di errore, mediante un frammento alternativo. Questo ordine evita accessi concorrenti all'editor e aggiornamenti grafici dal worker.

### D4 — Activity diagram della cronologia

![Attività di editing](diagrams/04-edit-activity.png)

La decisione iniziale distingue tre percorsi alternativi: nuova modifica, annullamento, ripristino. Non sono attività parallele. Dopo una nuova modifica riuscita il comando entra nello stack Undo e lo stack Redo viene svuotato. Undo e Redo spostano lo stesso oggetto comando solo dopo il successo dell'operazione. Il nodo di merge riunisce i percorsi alternativi prima del ridisegno. Il diagramma distingue l'azione scelta dalla sua disponibilità e rappresenta anche il ramo di fallimento della modifica; nella UI i controlli non disponibili sono disabilitati.

### D5 — State diagram del coordinatore

![Stati della misura](diagrams/05-measure-states.png)

Gli stati descrivono il comportamento del coordinatore, non una gerarchia di classi State. Da Pronto una richiesta avvia il calcolo. In calcolo una nuova richiesta è ignorata. Successo, Fallimento e Annullato sono esiti transitori: `finish()` ripristina `running=false`, e successivamente viene eseguita l'eventuale callback. La chiusura può richiedere la cancellazione; il worker è anche daemon e non deve mantenere in vita il processo.

Le sei figure complessive comprendono **un diagramma dei casi d'uso e cinque diagrammi di design**. I `.puml` sono sorgenti UML modificabili; PNG e SVG sono generati direttamente dagli stessi sorgenti PlantUML, senza un secondo disegno manuale da mantenere.

## 7. Pattern: problema, partecipanti, beneficio e costo

### 7.1 Strategy — trasformazioni quantistiche

**Problema:** applicare operazioni diverse senza accoppiare il ciclo della simulazione a ogni tipo concreto.

**Partecipanti:** Context = `StateVectorSimulator.evolve`; Strategy = `QuantumOperation`; ConcreteStrategy = `SingleQubitGate` e `ControlledNot`; stato elaborato = `StateVector`.

**Collaborazione:** il Context percorre la sequenza e delega a `apply`. Il gate locale applica una matrice su coppie di ampiezze; CNOT permuta le ampiezze in funzione del controllo. Il motore non deve aggiungere un ramo specifico per CNOT.

**Estratto dell'implementazione** ([StateVectorSimulator.java](../src/main/java/org/example/qubit/simulation/StateVectorSimulator.java)):

```java
    public StateVector evolve(CircuitSnapshot circuit) {
        StateVector state = StateVector.zero(circuit.qubitCount());
        for (QuantumOperation operation : circuit.operations()) {
            checkInterrupted();
            state = Objects.requireNonNull(operation.apply(state), "L'operazione non ha restituito uno stato");
            if (state.qubitCount() != circuit.qubitCount()) {
                throw new IllegalStateException("L'operazione ha modificato il numero di qubit del registro");
            }
        }
        return state;
    }
```

Il motore verifica anche che la strategia restituisca uno stato e non cambi la dimensione del registro: violare questo contratto produce un errore esplicito. Il riferimento `operation` ha tipo astratto; il dispatch seleziona il comportamento concreto. La chiamata `checkInterrupted()` appartiene al controllo del calcolo e non altera il contratto matematico della trasformazione.

**Beneficio:** estensione e test separati delle trasformazioni. **Costo:** un'interfaccia e oggetti per le operazioni. Il catalogo dei gate della UI resta esplicito: aggiungere un nuovo tipo supportato dall'interfaccia può richiedere aggiornamenti di presentazione. OCP non significa che ogni file sia chiuso a qualsiasi modifica futura.

`SimulationEngine` è anche un punto di sostituzione per il servizio completo. Esiste un solo motore di produzione: i test iniettano un sostituto per verificare la sessione. Non presentiamo questo come due algoritmi fisici già implementati. `DoubleSupplier` consente inoltre di sostituire la sorgente casuale con una sequenza controllata.

### 7.2 Command — editing reversibile

**Problema:** ricordare cosa è stato fatto, non soltanto lo stato attuale.

**Partecipanti:** Command = `EditCommand`; ConcreteCommand = `AddGateCommand`, `RemoveGateCommand`, `ClearCircuitCommand`; Invoker = `CommandHistory`; Receiver = `Circuit`; Client = `SimulatorSession`.

L'aggiunta conserva operazione e indice, la rimozione conserva l'operazione rimossa e la sua posizione, lo svuotamento conserva la sequenza precedente. Il contratto espone `execute()` e `undo()`. Il ripristino richiama `execute()` sul comando già noto.

**Estratto dell'Invoker** ([CommandHistory.java](../src/main/java/org/example/qubit/application/command/CommandHistory.java)):

```java
    public void undo() {
        if (!canUndo()) return;
        undo.peek().undo();
        redo.push(undo.pop());
    }
```

Prima viene tentato `undo()` sul comando in cima, poi lo stesso comando viene trasferito nell'altra pila. L'ordine delle istruzioni preserva la cronologia se l'annullamento fallisce prima di completare l'azione. Il comportamento del ricevitore dipende dai contratti dei comandi incorporati, non da un meccanismo generale di transazione.

**Beneficio:** la UI non ricostruisce lo stato precedente e la cronologia non conosce i singoli tipi di modifica. **Costo:** più classi e memoria per la cronologia, attualmente non limitata. I comandi appartengono a una sola cronologia e non vanno riusati arbitrariamente o eseguiti fuori ordine.

### 7.3 Facade — sessione applicativa

**Problema:** i controller non devono coordinare direttamente circuito, comandi, cronologia e motore.

**Partecipanti:** Client = controller e adapter; Facade = `SimulatorSession`; sottosistema = `Circuit`, `CommandHistory`, comandi e contratto del motore.

La facciata offre richieste leggibili: aggiungi, rimuovi, svuota, annulla, ripristina, acquisisci snapshot, misura. Conserva la stessa sessione attraverso la navigazione. **Beneficio:** punto d'ingresso coerente e facile da testare. **Costo:** va sorvegliata la dimensione della facciata; non deve assorbire rendering, I/O e algoritmo matematico.

**Esempio del confine della facciata** ([SimulatorSession.java](../src/main/java/org/example/qubit/application/SimulatorSession.java)):

```java
    public void addGate(QuantumOperation operation) { history.execute(new AddGateCommand(circuit, operation)); }
```

Il controller esprime una richiesta applicativa; la sessione costruisce il comando e lo affida all'Invoker. La facciata non applica matrici e non disegna nodi grafici: il suo confine di responsabilità si riconosce nel codice.

### 7.4 Observer — meccanismo JavaFX riutilizzato

`MeasurementRunner` espone una proprietà booleana in sola lettura. `Navigator` collega `disableProperty` della radice della vista a questa proprietà: quando cambia `running`, la UI si aggiorna tramite il sistema di osservazione del framework. Al cambio vista il vecchio binding viene rimosso.

Non introduciamo un bus di eventi o una seconda infrastruttura Observer. Questo è un uso del meccanismo già fornito da JavaFX, aggiuntivo rispetto ai tre pattern applicativi precedenti.

### 7.5 Alternative scartate

- **Singleton:** una sessione condivisa è sufficiente; renderla globale nasconderebbe dipendenze e ostacolerebbe test e future finestre indipendenti.
- **Factory Method GoF:** `setControllerFactory` è una callback di costruzione registrata; non è la gerarchia Creator/ConcreteCreator descritta dagli appunti. La terminologia non deve essere gonfiata per raggiungere un numero di pattern.
- **Builder:** gli oggetti hanno pochi argomenti obbligatori; i costruttori e i record rendono già espliciti i contratti.
- **Composite:** una lista di operazioni non è di per sé una struttura parte-tutto ad albero. Servirebbe un vero requisito di sottocircuiti annidati.
- **State:** il coordinatore ha un ciclo di vita semplice; il diagramma serve a descriverlo, senza obbligare a creare una classe per ogni stato.

## 8. Principi SOLID e incapsulamento

| Principio | Evidenza concreta | Limite e interpretazione |
|---|---|---|
| SRP | Matematica, evoluzione, sessione, cronologia e rendering hanno motivi di cambiamento distinti. | Non significa “una classe con un solo metodo”. Navigator coordina caricamento e navigazione, entrambi responsabilità di presentazione. |
| OCP | `evolve` invoca `QuantumOperation`; `CommandHistory` dipende da `EditCommand`. | Nuove strategie o comandi non richiedono cambiamenti dei rispettivi invocatori; il catalogo UI può cambiare. |
| LSP | Le operazioni accettano uno stato compatibile e restituiscono uno stato normalizzato della stessa dimensione. | È un contratto comportamentale, non soltanto sintattico. Le implementazioni incorporate sono testate; una futura implementazione deve mantenere le stesse garanzie. |
| ISP | `SimulationEngine` espone la misura; `EditCommand` le azioni reversibili; `QuantumOperation` trasformazione e metadati pertinenti. | Non servono interfacce per ogni classe: si astrae dove c'è una variazione concreta o un confine utile. |
| DIP | La sessione riceve `SimulationEngine`; la scelta concreta avviene in `MainApp`. | Usare il costruttore è dependency injection manuale; non è necessario introdurre un container. |

`Complex` è un record immutabile con uguaglianza e hash coerenti. `Matrix` copia gli array e non espone setter. Le collezioni dei record quantistici sono copiate e non modificabili. `Circuit` rimane mutabile perché rappresenta l'editor, ma non viene esposto dalla sessione. Il worker vede solo `CircuitSnapshot`.

La coesione aumenta quando i metodi lavorano sullo stesso problema; l'accoppiamento diventa gestibile quando una classe dipende da contratti piccoli e stabili. Non affermiamo “accoppiamento zero”: la collaborazione fra oggetti è necessaria. Cerchiamo dipendenze esplicite e unidirezionali verso il nucleo.

## 9. Verifica, tracciabilità e validazione

La verifica automatica è descritta in [TESTING.md](TESTING.md). I 38 metodi di test del nucleo comprendono più combinazioni di input; il test grafico è separato e apre realmente JavaFX. Non viene dichiarata una percentuale di code coverage, perché non è stata misurata.

| Requisiti | Componenti | Evidenza |
|---|---|---|
| RF01–03 | CircuitSnapshot, SingleQubitGate, ControlledNot, StateVector | registri/target invalidi, convenzione dei bit, tabella CNOT in entrambe le direzioni |
| RF04 | CommandHistory e comandi | duplicati, ordine, clear/undo, ramo redo, modifica fallita |
| RF05 | StateVectorSimulator, operazioni | fase e ordine, H-H, X-X, Bell e circuito inverso, norma |
| RF06–07 | campionamento, MeasurementResult, HistogramController | soglie controllate, somma conteggi, stati impossibili, etichette e 2/4 barre |
| RF08 | sessione e navigatore | test grafico ricalcolo/ritorno all'editor con circuito conservato |
| RF09 | MeasurementRunner, Navigator | blocco UI durante ricalcolo; interruzione nel nucleo; rami errore/cancellazione testati nell'adapter |
| RNF01–03, RNF06 | nucleo Java | compilazione senza JavaFX, seed, snapshot, contratti |
| RNF04–05, RNF07 | adapter e UI | integrazione JavaFX e ispezione delle schermate su macOS ARM; altre piattaforme e usabilità finale da validare |

**Validazione con lo studente:** costruire Bell e spiegare perché 01/10 sono impossibili; invertire l'ordine H/CNOT e prevedere il cambiamento; correggere il circuito usando Undo; leggere probabilità e conteggi senza confonderli. Queste prove verificano l'utilità didattica con l'utente e non possono essere sostituite da una sola compilazione riuscita.

### 9.1 Esempio di test con input e oracolo espliciti

L'oracolo di un test è la regola che stabilisce quale risultato sia corretto. Per Bell gli esiti 01 e 10 sono impossibili; per verificare la soglia del campionamento controlliamo inoltre la sorgente casuale. Il seguente estratto proviene da [SimulationTest.java](../src/test/java/org/example/qubit/SimulationTest.java):

```java
    @Test void samplingBoundarySkipsImpossibleStates() {
        double[] values = {0, 0.49, 0.5, Math.nextDown(1.0)};
        int[] index = {0};
        var controlled = new StateVectorSimulator(() -> values[index[0]++]);
        var result = controlled.measure(circuit(2, gate(Gate.H, 0), new ControlledNot(0, 1)), 4);
        assertEquals(List.of(2, 0, 0, 2), result.counts());
    }
```

Gli helper `circuit` e `gate`, definiti nello stesso file, costruiscono lo snapshot e un gate locale. L'annotazione `@Test` appartiene al runner offline del progetto. I primi due valori cadono nell'intervallo di 00 e gli altri in quello di 11. Non stimiamo una frequenza statisticamente: verifichiamo in modo ripetibile le soglie, la conservazione dei conteggi e l'esclusione degli stati impossibili. Il test della norma, preso isolatamente, non sarebbe sufficiente: anche applicare sempre l'identità conserverebbe la norma senza simulare correttamente il circuito.

### 9.2 Contratti che rendono difendibili i principi

| Confine | Precondizione | Postcondizione o garanzia |
|---|---|---|
| `QuantumOperation.apply` | Stato normalizzato, registro compatibile con i target | Stato della stessa dimensione, trasformazione prevista, norma conservata entro tolleranza; operazione incorporata immutabile |
| `SimulationEngine.measure` | Snapshot valido e shots positivo | Risultato riferito allo snapshot; conteggi totali uguali a shots e distribuzione teorica coerente |
| `CommandHistory` | Comandi appartenenti alla stessa cronologia, eseguiti nell'ordine gestito dall'Invoker | Undo/Redo conservano ordine e significato delle modifiche; un nuovo ramo elimina Redo |
| `MeasurementRunner` | Richieste coordinate dal thread FX | Un Task attivo; snapshot catturato prima del worker; callback sul thread FX; ripristino dello stato pronto agli esiti gestiti |

Queste garanzie sono intenzioni contrattuali documentate e verificate per le implementazioni incorporate. Una futura estensione non diventa corretta solo perché implementa l'interfaccia: deve mantenere le stesse proprietà e superare test pertinenti.

## 10. Complessità, limiti ed evoluzione

Con n qubit uno stato puro richiede 2^n ampiezze; g operazioni locali richiedono circa O(g·2^n) lavoro. Il campionamento attuale scorre fino a 2^n probabilità per ciascuna prova, quindi O(shots·2^n). Con n≤2 entrambe le dimensioni sono piccole. La cronologia conserva i comandi; un comando di svuotamento conserva anche la sequenza precedente.

L'algoritmo usa double e tolleranze: non è aritmetica simbolica. Non viene costruita o verificata una matrice unitaria arbitraria fornita dall'utente; i gate sono quelli incorporati. Operazioni future devono rispettare il contratto di immutabilità e conservazione della norma. Non si promettono validità numerica illimitata o prestazioni per sequenze arbitrariamente lunghe.

L'estensione a tre o più qubit non è semplicemente “togliere un if”: richiede rivalutare limiti di memoria, target, UI, test, etichette e valore didattico. Gli algoritmi di indicizzazione sono già formulati per un registro, ma la versione consegnata **valida esplicitamente soltanto 1 e 2 qubit**.

Possibili sviluppi motivati da requisiti futuri sono salvataggio di circuiti con un adapter di persistenza, visualizzazione circuitale a fili, numero di prove selezionabile, gate parametrizzati e un registro più grande. Non vengono presentati come funzionalità già implementate.

## 11. Lettura rispetto ai criteri di valutazione

| Criterio fornito | Contenuto del progetto |
|---|---|
| Motivazione, precisione e funzionamento comprensibile | sezioni 1, 3 e 5 |
| Requisiti funzionali e non funzionali non banali | RF01–09 e RNF01–07 con criteri verificabili |
| 2–3 use case completi e coerenti | UC1, UC2, UC3 con flussi, alternative e postcondizioni |
| Diagrammi introdotti e spiegati | use case + D1–D5, immagini e sorgenti UML |
| 2–3 pattern adeguati | Strategy, Command, Facade; Observer del framework come supporto |
| SOLID e clean architecture | sezioni 6–8 e test del nucleo senza JavaFX |
| Corrispondenza fra analisi e implementazione | matrice di tracciabilità e test eseguibili |

L'elaborato spiega il progetto esistente. Prima della consegna occorre aggiungere i dati dello studente, verificare eventuali vincoli ulteriori del corso, verificare il formato finale richiesto, ricompilare il LaTeX con i dati personali e svolgere la validazione d'uso. Non sono necessari altri pattern solo per aumentare il numero di nomi citati.
