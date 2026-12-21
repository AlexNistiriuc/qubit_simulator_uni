# Verifica del progetto

## Comandi

Dalla radice del repository:

```sh
./test.sh                 # nucleo, offline, nessuna finestra
python3 scripts/check_docs.py  # coerenza fra relazione, sorgenti e risorse
./run.sh -o compile       # compilazione UI se le dipendenze sono già in cache
./ui-test.sh              # integrazione: apre una finestra temporanea
./run.sh                 # applicazione interattiva
```

Prerequisiti: JDK 21. Sul Mac corrente i launcher possono usare il JDK e Maven inclusi in IntelliJ CE. JavaFX 21.0.8 deve essere disponibile nella cache Maven per i comandi offline. Per un primo avvio su una macchina nuova serve la rete per le dipendenze della UI. Il test grafico richiede un display; non è progettato per un server headless.

`test.sh` compila sorgenti di dominio/applicazione/simulazione e test in `target/offline-tests`; non usa classi JavaFX. Le asserzioni sono controlli espliciti che sollevano `AssertionError`, quindi non dipendono dal flag JVM `-ea`. `TestSuite` esegue i metodi marcati con l'annotazione locale `@Test`, conta i fallimenti e termina con codice diverso da zero se almeno uno fallisce. **Non è JUnit e `mvn test` non è il comando di verifica di questa suite.**

## Casi coperti

- `MathTest`: aritmetica complessa anche per divisori finiti estremamente piccoli/grandi, contratto equals/hashCode, copie difensive, rifiuto di matrici invalide e dimensioni incompatibili, operandi non modificati.
- `SimulationTest`: uno e due qubit, target e convenzione dei bit, fase, interferenza, norma per ogni gate su entrambi i target, CNOT su tutti gli ingressi in entrambe le direzioni, Bell, inversione di Bell, ordine H/CNOT, distribuzione uniforme, soglie di campionamento, seed, input e risultati invalidi, rifiuto delle operazioni che cambiano la dimensione del registro, interruzione.
- `SessionTest`: duplicati e ordine durante Undo/Redo, svuotamento reversibile, ramo Redo eliminato da nuove modifiche, errore che non entra nella cronologia, snapshot, cambio registro, sostituzione del motore.
- `FxSmokeTest`: caricamento dei veri FXML, pulsanti, scelta del target q1 e della direzione CNOT inversa, Bell e quattro barre, ricalcolo con blocco della vista, ritorno all'editor, svuotamento/annullamento, cambio registro e X con due barre. Verifica anche errore worker, callback sul thread FX, richieste duplicate, snapshot durante editing, rifiuto di chiamate fuori dal thread FX e callback assenti, cancellazione cooperativa.

Le soglie 0, 0.49, 0.5 e `nextDown(1)` verificano entrambi i lati del confine di campionamento. Per shots proviamo valori negativi, zero e il minimo valido 1. Gli errori dei target vengono verificati indipendentemente da quelli della normalizzazione: un errore non deve nasconderne un altro.

## Risultato della verifica locale

La suite del nucleo ha eseguito **38 metodi di test, tutti passati**. Alcuni metodi verificano più combinazioni (per esempio 8 ingressi/direzioni di CNOT e 12 combinazioni gate/target). Il test JavaFX e la compilazione Maven hanno esito positivo sul Mac ARM con runtime IntelliJ 21.0.8. La data di questa revisione è il 14 novembre 2026.

Le schermate di controllo sono in `target/ui-check/`; le figure rappresentative sono copiate in `docs/images/`. Il test usa un seed noto per essere ripetibile: nello screenshot Bell compaiono 465 risultati 00 e 535 risultati 11, con 01/10 a zero. Il seed non è fissato nell'applicazione interattiva.

## Che cosa non dimostrano questi test

Non è stata misurata la code coverage e non viene dichiarata una percentuale. I test non provano l'assenza di tutti i difetti. Non è stato eseguito un benchmark con un requisito temporale concordato. Windows, Linux e macOS Intel non sono stati provati direttamente. Il test grafico verifica la logica dei controlli, mentre la leggibilità è stata controllata sulle schermate generate; la facilità d'uso va validata con l'utente.

## Prova di accettazione guidata

1. Avvia e apri l'editor: il registro iniziale ha due qubit.
2. Lascia il target su q0, aggiungi H, poi CNOT con direzione q0→q1.
3. Misura: probabilità 50%/0%/0%/50%, somma conteggi 1000, 01/10 impossibili.
4. Ripeti: la previsione non cambia; i conteggi possono cambiare oppure coincidere per caso.
5. Torna all'editor: conserva H e CNOT. Annulla CNOT, poi ripristinalo.
6. Svuota e annulla: la sequenza deve ricomparire.
7. Svuota, scegli un qubit, aggiungi X e misura: 1000 risultati nello stato 1.
8. Spiega a voce perché un registro diverso avvia una nuova cronologia e perché Bell richiede lo stato congiunto.

## Revisione di codice e relazione

Il riepilogo dei difetti riprodotti, delle correzioni e delle verifiche è in [REVISIONE.md](REVISIONE.md). I due nuovi test del nucleo fallivano prima delle correzioni: divisione complessa con valori estremi e operazione che cambia il numero di qubit. La compilazione della tesina utilizza Tectonic 0.17.0 (motore basato su XeTeX); il percorso pdfLaTeX rimane disponibile nel sorgente ma non è stato eseguito in questa revisione.
