# Registro delle decisioni

Le decisioni descrivono lo stato implementato. Le alternative servono a capire i compromessi, non a sostenere che una scelta sia universalmente migliore.

| ID | Problema | Decisione | Perché e conseguenza |
|---|---|---|---|
| ADR01 | Matematica dentro i controller | Estrarre dominio e motore Java puro | Test senza finestre; i controller mantengono solo compiti di presentazione. |
| ADR02 | Gate modificabili indirettamente | Complex/Matrix immutabili, copie difensive | Le trasformazioni hanno significato stabile; si allocano nuovi valori. I vecchi setter pubblici vengono eliminati. |
| ADR03 | Estensione da uno a due qubit | Stato congiunto di 2^n ampiezze, n limitato a 1/2 | Rappresenta Bell; evita due simulazioni indipendenti incapaci di conservare correlazioni quantistiche. |
| ADR04 | Ambiguità degli indici | q0 bit più significativo; base ordinata 00,01,10,11 | Convenzione visibile e testabile; potrebbe differire da quella di altri simulatori. |
| ADR05 | Operazioni di tipo diverso | QuantumOperation con SingleQubitGate/ControlledNot | Strategy con due varianti reali; il motore non distingue classi concrete. |
| ADR06 | Correzione del circuito | Command con Undo/Redo e Clear reversibile | Azioni con memoria di indice e contenuto; costo di classi aggiuntive e cronologia in memoria. |
| ADR07 | Dati persi fra viste | Sessione condivisa, iniezione tramite Navigator | Controller ricreati, stato conservato. Nessun Singleton globale. |
| ADR08 | Esecuzione concorrente sulla lista editor | Snapshot prima del Task, una misura attiva | Dati stabili e callback FX; necessario gestire successo, errore e cancellazione. |
| ADR09 | Aggiornamento dello stato UI | Binding alla proprietà running del coordinatore | Observer di JavaFX già disponibile; unbind della vecchia vista per rilasciare il collegamento. |
| ADR10 | Runtime IntelliJ privo del generatore predefinito | Random esplicito, DoubleSupplier iniettato | Compatibilità e test deterministici; non si usa casualità crittografica, non necessaria al compito. |
| ADR11 | Cambio dimensione dopo editing | Solo circuito vuoto; cambio effettivo azzera la cronologia | I vecchi comandi si riferiscono al vecchio registro. Svuotare è annullabile finché non si cambia dimensione. |
| ADR12 | Criteri dell'elaborato | Tre UC, cinque diagrammi di design e tracciabilità | Evidenze leggibili al posto di un elenco di pattern. I sorgenti UML restano modificabili. |
| ADR13 | Dipendenze nuove non scaricabili nell'ambiente | Test offline con JDK, test JavaFX separato | Nessuna nuova libreria di test. Il runner è minimale e non offre report/coverage avanzati come JUnit. |
| ADR14 | Portabilità JavaFX | Profili Maven per piattaforma, launcher con fallback IntelliJ | Avvio semplice sul Mac corrente. Windows/Linux e macOS Intel vanno ancora verificati su sistemi reali. |
| ADR15 | Circuito visuale a due qubit | Sequenza temporale di blocchi etichettati | Ordine e target espliciti con poco codice. Non è un editor completo a fili; sarebbe una successiva esigenza grafica. |
| ADR16 | Confronto con una tesina completata | Usare il PDF Bartoli come benchmark editoriale, senza copiarne struttura di classi o requisiti | Abstract, schermate commentate, estratti verificabili e contratti rafforzano la relazione; nessun nuovo pattern o feature per imitazione. Vedi [BENCHMARK.md](BENCHMARK.md). |
| ADR17 | Difetti emersi dalla revisione | Scalatura della divisione complessa, controllo della dimensione dello stato, vincoli espliciti del coordinatore FX, immagini generate da PlantUML e compilazione reale del LaTeX | I test nuovi riproducono i difetti del nucleo. Una sola fonte per ciascun diagramma limita le divergenze; il PDF viene controllato dopo la compilazione. Vedi [REVISIONE.md](REVISIONE.md). |

## Quanto è complicato arrivare a due qubit?

La difficoltà principale è concettuale: usare uno stato congiunto, convenzioni stabili e almeno un'operazione a due qubit. La dimensione numerica passa da due a quattro ampiezze: il costo di calcolo rimane piccolo. Abbiamo quindi incluso CNOT e Bell senza aggiungere persistenza, hardware o un linguaggio di descrizione dei circuiti.

L'architettura non pretende di risolvere automaticamente n qubit: i controlli di dominio limitano esplicitamente il registro. Un'estensione richiederà nuovi requisiti e una rivalutazione dell'interfaccia, dei costi esponenziali e dei test.
