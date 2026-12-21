# Capire il progetto, partendo dai problemi

Questa guida segue le decisioni in ordine logico. L'[elaborato](ELABORATO.md) presenta il risultato come relazione tecnica; qui ricostruiamo il ragionamento e gli esempi per poterlo spiegare a voce.

## 1. Prima domanda: che cosa vogliamo imparare con il programma?

Vogliamo costruire un circuito e rispondere a due domande diverse: “quali risultati sono possibili?” e “quanti ne osservo in un esperimento?”. Un circuito con H su un qubit ha due risultati equiprobabili. In 1000 prove potrebbero uscire 493 zeri e 507 uni; la probabilità teorica resta 50%.

Per due qubit aggiungiamo una domanda: “i risultati dei due qubit sono indipendenti?”. H su q0 e CNOT(q0→q1) preparano uno stato puro di Bell. Escono soltanto 00 e 11. Il modello deve conservare le ampiezze dell'intero registro per rappresentare questa preparazione.

Questa motivazione determina il lavoro: editor, evoluzione matematica, campionamento, lettura dei risultati. Le classi arrivano dopo aver individuato questi problemi.

**Prova mentale:** un'applicazione che mostra un istogramma gradevole ma perde il circuito tornando indietro soddisfa il bisogno? No: non permette di confrontare facilmente un esperimento con una sua modifica. Per questo la conservazione della sessione è un requisito, non un dettaglio cosmetico.

## 2. Distinguere dati, regole e presentazione

Immagina la richiesta “misura questo circuito”. Ci sono tre passaggi:

1. rappresentare il circuito;
2. calcolare il risultato;
3. disegnarlo.

La matematica non deve sapere se il risultato finirà in un grafico, in un terminale o in un file. La ragione è pratica: vogliamo verificarla senza aprire finestre e modificarla senza toccare il layout.

La vecchia `SimulatorController` conteneva tutto. Il nuovo controller raccoglie i clic e richiama la sessione; `StateVectorSimulator` esegue il calcolo; `HistogramController` disegna il risultato. La divisione non è “più classi = meglio”: ogni classe protegge una parte del ragionamento dalle modifiche delle altre.

Questo è il senso del Single Responsibility Principle: **un motivo coerente per cambiare**. Se cambiamo il modo di campionare, lavoriamo sul simulatore. Se cambiamo il grafico, lavoriamo sulla presentazione.

## 3. Un oggetto valido deve restare comprensibile

Un numero complesso è una coppia: parte reale e parte immaginaria. Se `z = 2 + 3i`, allora `|z|² = 2² + 3² = 13`. Il software conserva questa coppia in `Complex`.

Perché renderlo immutabile? Supponi che una matrice contenga un oggetto `Complex` e un'altra parte del programma possa cambiarne la parte reale. Il gate cambierebbe senza che il simulatore abbia eseguito alcuna operazione esplicita. Diventerebbe difficile capire perché lo stesso circuito produce una previsione diversa.

Con un record immutabile l'operazione genera un nuovo valore:

```java
Complex result = Complex.sum(new Complex(2, 3), new Complex(4, -1));
// result = 6 + 2i; gli operandi restano quelli di prima.
```

`Matrix` copia gli array del chiamante e non offre setter. Una copia soltanto dell'array esterno non sarebbe sufficiente se gli elementi fossero modificabili. Qui anche gli elementi `Complex` sono immutabili: possiamo condividerli in sicurezza.

I costruttori rifiutano numeri non finiti, matrici vuote o irregolari e componenti assenti. Il vantaggio è ricevere un errore vicino alla sua causa. Non affermiamo che questa piccola libreria gestisca ogni caso numerico estremo: usa double ed è progettata per i gate incorporati.

**Principio primo:** se una classe promette una proprietà, deve stabilirla quando nasce e proteggerla durante l'uso. Questa proprietà si chiama *invariante*.

## 4. Perché due qubit non sono due probabilità separate

Un qubit puro usa due ampiezze: `[a0, a1]`. Due qubit usano quattro ampiezze: `[a00, a01, a10, a11]`.

La probabilità di 10 è `|a10|²`. La somma delle quattro probabilità deve essere uno. Questo vincolo viene verificato da `StateVector`, con una tolleranza per l'aritmetica in virgola mobile.

Per un registro iniziale a due qubit:

```
[1, 0, 0, 0]  corrisponde a |00>
```

La convenzione scelta è `|q0 q1>`: q0 è il bit a sinistra. Applicando X:

```
X su q0: |00> -> |10>
X su q1: |00> -> |01>
```

La convenzione alternativa è possibile, ma mescolarle genererebbe errori. Per questo la scelta compare nel codice, nelle etichette, nei test e nell'elaborato.

Ora considera Bell: `[1/sqrt(2), 0, 0, 1/sqrt(2)]`. Se conservassimo soltanto “q0 vale 0 col 50%, q1 vale 0 col 50%”, perderemmo la correlazione: due estrazioni indipendenti produrrebbero anche 01 e 10. Ci serve lo stato congiunto.

Attenzione: osservare soltanto 00/11 non basta, da solo, a dimostrare che uno stato sperimentale sia entangled. Nel nostro simulatore conosciamo la preparazione e calcoliamo lo stato puro. L'entanglement si ricava da quello stato; la sola distribuzione in una base potrebbe anche provenire da una miscela classica.

## 5. Che cosa significa applicare un gate?

Un gate a un qubit trasforma due ampiezze mediante una matrice 2×2. H trasforma lo stato zero in una sovrapposizione:

```
[1, 0] -> [1/sqrt(2), 1/sqrt(2)]
```

Sul registro a due qubit raggruppiamo le ampiezze che differiscono nel solo bit target. Per q0 le coppie sono (00,10) e (01,11); per q1 sono (00,01) e (10,11). Applichiamo la stessa matrice a ogni coppia.

Il metodo è equivalente ad applicare una matrice globale ottenuta con il prodotto tensoriale appropriato. Non costruire tutte le matrici globali rende chiari il gate locale e il suo target.

CNOT usa una regola diversa: se il controllo è 1, inverte il target. Il caso q0→q1 è:

| Ingresso | Uscita |
|---|---|
| 00 | 00 |
| 01 | 01 |
| 10 | 11 |
| 11 | 10 |

Abbiamo dunque due modi diversi di trasformare lo stesso tipo di dato. Questo è il punto in cui un pattern aiuta.

## 6. Strategy: separare il ciclo dalla trasformazione

Il motore deve fare una cosa semplice:

```java
StateVector state = StateVector.zero(circuit.qubitCount());
for (QuantumOperation operation : circuit.operations()) {
    state = operation.apply(state);
}
```

Per capire questo ciclo non dobbiamo conoscere la formula di H né la permutazione di CNOT. Sappiamo soltanto che ciascuna operazione sa trasformare uno stato compatibile.

`QuantumOperation` è il contratto comune. `SingleQubitGate` e `ControlledNot` sono due implementazioni concrete. Questo è Strategy: il contesto delega un comportamento variabile a oggetti intercambiabili.

Perché non scrivere `if` nel motore? Sarebbe possibile con due casi. Ma ogni nuova trasformazione obbligherebbe a riaprire il ciclo e mescolerebbe algoritmo di percorrenza e dettagli delle operazioni. La separazione ha già due varianti reali e ci permette di testarle singolarmente.

Il motore rifiuta anche un risultato assente o con un numero di qubit diverso da quello del circuito. Questo controllo non prova che ogni algoritmo futuro sia matematicamente corretto; protegge il confine strutturale del registro.

Il contratto è più ricco della firma `apply`: l'operazione deve essere immutabile, rispettare i target, conservare dimensione e normalizzazione. Altrimenti sostituire un'implementazione romperebbe il significato del ciclo. Questo è il collegamento concreto con Liskov.

Non tutte le future estensioni sono gratuite: un'operazione parametrizzata richiederebbe anche controlli grafici per raccogliere il parametro. OCP protegge una scelta di variazione; non promette che l'intero software non cambierà mai.

## 7. Perché l'ordine richiede un test specifico

Se sul foglio vediamo A seguito da B, lo stato diventa `B(A|psi>)`. Il prodotto delle matrici si scrive quindi `B A`.

Il vecchio algoritmo costruiva già un prodotto coerente. Il nuovo passa direttamente da uno stato al successivo, seguendo l'ordine della lista. Non abbiamo “corretto un ordine sbagliato” senza evidenza: abbiamo reso più leggibile e verificabile quello corretto.

Un test con H-H non scopre un'inversione, perché la lista è identica letta al contrario. Anche due circuiti diversi possono avere le stesse probabilità finali ma fasi diverse. Per questo un test confronta le ampiezze, mentre un altro confronta H prima di CNOT con CNOT prima di H. I test vanno scelti per il difetto che possono scoprire.

## 8. Command: ricordare un'azione per annullarla

Supponi che il circuito contenga:

```
0: H(q0)
1: X(q1)
2: H(q0)
```

L'utente elimina il primo H. Per annullare non basta ricordare “era un H”: dobbiamo ricordare anche **dove** era.

`RemoveGateCommand` conserva il circuito ricevitore, l'indice e l'operazione rimossa. `execute()` rimuove; `undo()` reinserisce nello stesso punto.

La cronologia usa due pile:

```
esegui A:       undo=[A]       redo=[]
esegui B:       undo=[B,A]     redo=[]
annulla:        undo=[A]       redo=[B]
ripristina:     undo=[B,A]     redo=[]
annulla, poi C: undo=[C,A]     redo=[]
```

L'ultimo passaggio è essenziale: dopo aver scelto un percorso nuovo, non possiamo ripristinare B come se non fosse successo nulla. La cronologia lineare scarta il vecchio futuro.

`CommandHistory` conosce soltanto `EditCommand`, non i dettagli di aggiunta/rimozione/svuotamento. Il controllo grafico richiama la sessione, la sessione costruisce il comando, la cronologia lo esegue sul circuito. Questi sono i ruoli Client, Invoker, Command e Receiver.

Il prezzo è più codice e memoria. Per un editor che deve annullare modifiche è un prezzo giustificato. Senza Undo/Redo il pattern potrebbe essere superfluo: non sarebbe corretto aggiungerlo solo per nominarlo all'esame.

## 9. Facade: rendere semplice usare le parti interne

Il controller non dovrebbe costruire e gestire manualmente circuito, comandi e pile. Chiede invece:

```java
session.addGate(new SingleQubitGate(Gate.H, 0));
session.undo();
CircuitSnapshot input = session.snapshot();
```

`SimulatorSession` è una Facade: propone un ingresso semplice a un sottosistema fatto da più oggetti. Non è il posto in cui mettere tutte le cose “che non sappiamo dove mettere”. Non contiene FXML, grafici, formula del campionamento o creazione del thread.

La sessione riceve `SimulationEngine` dal costruttore. Questo permette a un test di passarle un motore controllato e verificare che gli trasmetta il circuito corretto. Il punto che sceglie l'implementazione reale è `MainApp`.

Questa scelta combina Facade e dependency injection manuale. Non servono framework aggiuntivi per costruire pochi oggetti.

## 10. Una sessione condivisa non deve essere globale

Nella versione iniziale l'istogramma costruiva un nuovo `SimulatorController`. Quel controller non era quello creato dal caricamento FXML. Veniva usato come contenitore di dati e per rilanciare una misura; tornando all'editor un altro caricamento non recuperava la sequenza.

La soluzione è conservare la sessione e passare lo stesso riferimento ai nuovi controller. `Navigator` registra una callback che JavaFX usa per costruirli con i costruttori corretti.

Perché non Singleton? Perché “ho scelto di creare un oggetto” è diverso da “il programma vieta globalmente di crearne altri”. Un Singleton aggiungerebbe un accesso globale e stato condiviso fra test. Con l'iniezione possiamo avere due finestre indipendenti o due test con sessioni diverse.

La callback `setControllerFactory` è una factory nel senso ampio di funzione di costruzione. Il Factory Method GoF richiede una struttura specifica con Creator e sottoclassi che ridefiniscono la creazione. Il nostro codice non introduce quella gerarchia: usare il nome preciso dimostra comprensione.

## 11. Perché uno snapshot prima del worker?

La UI ha una lista modificabile. Il worker deve leggere un circuito stabile. Se i due lavorassero sulla stessa lista mentre l'utente modifica il circuito, il risultato potrebbe dipendere dal momento esatto dei clic.

Uno snapshot è una fotografia dei dati, non una fotografia dello schermo:

```java
CircuitSnapshot input = session.snapshot();
// Da qui il worker usa input, non legge più l'editor.
```

La lista viene copiata e non è modificabile; le operazioni incorporate sono record immutabili. Cambiare il circuito originale non cambia la fotografia.

L'editor rimane mutabile: sarebbe scomodo vietare qualsiasi cambiamento. Separiamo quindi **stato di lavoro modificabile** e **input del calcolo immutabile**. L'immutabilità serve dove elimina un rischio, non come regola applicata senza guardare il problema.

## 12. Un solo calcolo attivo e Observer del framework

JavaFX gestisce la UI su un thread dedicato. Il calcolo gira su un worker tramite `Task`; le callback di completamento tornano sul thread JavaFX.

`MeasurementRunner` espone `runningProperty`. Il navigatore collega a quella proprietà lo stato disabilitato della vista. Quando il valore cambia, il framework notifica chi lo osserva e il controllo si aggiorna. Questa è una collaborazione di tipo Observer già implementata da JavaFX.

Il blocco grafico da solo non basta come protezione: il coordinatore rifiuta anche una seconda richiesta mentre è occupato. Al successo, fallimento o annullamento ripristina lo stato pronto. Il test dell'adapter verifica pure i rami di errore e cancellazione, oltre al percorso normale.

Non introduciamo una gerarchia State solo perché abbiamo due stati. Un diagramma degli stati serve a ragionare sul ciclo di vita; un pattern è una decisione di implementazione da giustificare separatamente.

## 13. Come estraiamo un risultato casuale?

Per un qubit possiamo pensare a un segmento da 0 a 1. Se P(0)=0.3, i valori in [0,0.3) rappresentano 0 e quelli in [0.3,1) rappresentano 1.

Per quattro stati dividiamo lo stesso segmento in quattro intervalli con le rispettive probabilità. Per Bell:

```
[0, 0.5) -> 00
intervallo vuoto -> 01
intervallo vuoto -> 10
[0.5, 1) -> 11
```

Il motore somma le probabilità fino a superare il valore casuale. Una probabilità zero non deve diventare un risultato possibile per un errore di soglia. Il test usa valori precisi: 0, 0.49, 0.5 e il double immediatamente inferiore a 1.

La sorgente casuale è ricevuta come `DoubleSupplier`. Nell'app usiamo `new Random()::nextDouble`, compatibile anche con il runtime IntelliJ in cui mancava l'algoritmo predefinito. Nei test usiamo sequenze controllate o seed fisso. Non cambiamo il motore per testarlo: cambiamo un suo collaboratore esplicito.

## 14. Come decidiamo che un test è utile?

Un test deve rispondere a una possibile domanda di correttezza:

- X agisce sul qubit giusto?
- CNOT lascia il target invariato quando il controllo è zero?
- invertire la sequenza viene rilevato?
- uno snapshot cambia dopo un'aggiunta nell'editor?
- Undo rimuove proprio l'ultima occorrenza aggiunta?
- il totale delle misure resta 1000?
- tornando dall'istogramma ritrovo il circuito?

Non controlliamo che un esperimento casuale produca esattamente 500/500: sarebbe un test errato. Non usiamo nemmeno una tolleranza statistica larga per nascondere una distribuzione sbagliata: verifichiamo prima le probabilità teoriche e poi il campionamento con valori noti.

I 38 test del nucleo non importano JavaFX. Il test grafico carica i veri FXML e aziona i controlli. Il piccolo runner offline è dichiarato come tale, non come JUnit. La rete non rendeva disponibili nuove dipendenze; quando sarà utile si potrà migrare a JUnit senza cambiare il comportamento che i test verificano.

## 15. Che cosa significa rispettare clean architecture qui?

La regola utile è: **il cuore del problema non deve dipendere da come lo mostriamo o avviamo**.

Il dominio importa matematica e JDK. La sessione dipende dal contratto del motore. JavaFX si trova all'esterno. `MainApp` conosce le implementazioni concrete per collegarle, poi delega il lavoro.

Non abbiamo trasformato un piccolo programma in un sistema distribuito. Non abbiamo aggiunto interfacce davanti a ogni classe. `Complex` e `Matrix`, per esempio, sono valori concreti e stabili: crearne un'interfaccia non risolverebbe un problema attuale.

La separazione si dimostra compilando ed eseguendo il nucleo senza il toolkit grafico. La prova vale più di una cartella chiamata “clean”.

## 16. Percorso pratico per seguire il codice

1. Leggi `MainApp`: vedrai chi costruisce motore, sessione e navigatore.
2. Leggi `SingleQubitGate` e `ControlledNot`: sono due trasformazioni dello stesso contratto.
3. Leggi `StateVector`: collega indici binari e ampiezze.
4. Leggi `StateVectorSimulator.evolve`, poi `measure`: distingui evoluzione esatta e campionamento.
5. Leggi `SimulatorSession`: individua le richieste disponibili per la UI.
6. Segui una rimozione attraverso `RemoveGateCommand` e `CommandHistory`.
7. Segui Misura attraverso `Navigator`, `MeasurementRunner` e le callback.
8. Esegui i test, poi confronta le sei figure con gli oggetti che hai appena letto.

## 17. Esperimenti da svolgere prima di discuterlo

**Esperimento A:** a un qubit aggiungi X. Prevedi tutti uni, misura e verifica. Aggiungi un secondo X: prevedi tutti zeri.

**Esperimento B:** aggiungi H. Prevedi metà/metà in probabilità. Ripeti le prove e osserva che i conteggi cambiano. Aggiungi un secondo H: l'interferenza riporta allo stato zero, quindi non è una semplice estrazione casuale intermedia.

**Esperimento C:** a due qubit applica X a q0 e poi, in un nuovo circuito, X a q1. Verifica la convenzione dei bit.

**Esperimento D:** prepara H(q0), poi CNOT(q0→q1). Prevedi soltanto 00/11. Torna all'editor, annulla CNOT e misura di nuovo: ora i risultati possibili sono 00/10.

**Esperimento E:** svuota, annulla lo svuotamento, torna all'istogramma e poi all'editor. Spiega perché la sequenza sopravvive anche se il controller è stato ricreato.

Se sai prevedere questi risultati e indicare quale classe protegge ciascuna regola, hai gli strumenti per spiegare il progetto dai principi primi, oltre a riconoscerne i pattern.
