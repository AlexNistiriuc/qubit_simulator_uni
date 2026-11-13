# Qubit Simulator

Simulatore didattico Java 21/JavaFX per circuiti a **uno e due qubit**, con gate I/X/Y/Z/H/S, scelta del target, CNOT in entrambe le direzioni, Undo/Redo, misure e confronto fra probabilità e conteggi.

## Avvio e verifica

```sh
./run.sh           # avvia l'applicazione
./test.sh          # 35 test del nucleo, offline e senza JavaFX
./ui-test.sh       # test d'integrazione, apre una finestra temporanea
```

Servono JDK 21 e Maven. Su macOS i launcher possono usare quelli inclusi in IntelliJ IDEA CE se non sono configurati nel sistema. Le librerie JavaFX vengono selezionate dai profili Maven. Il primo avvio richiede accesso a Maven Central; successivamente `./run.sh -o javafx:run` usa la cache. Per altre installazioni è possibile usare `mvn javafx:run` con `JAVA_HOME` configurato.

I test del nucleo usano un piccolo runner Java senza dipendenze aggiuntive: il comando è `./test.sh`, non `mvn test`. Il test grafico cerca JavaFX 21.0.8 nella cache `~/.m2/repository`, modificabile con `QUBIT_MAVEN_REPO`.

## Primo esperimento: Bell

1. Apri l'editor, lascia 2 qubit e target q0.
2. Aggiungi H, poi CNOT q0→q1.
3. Misura: soltanto 00 e 11 hanno probabilità non nulla, ciascuno 50%.
4. Ripeti le prove o torna all'editor; circuito e cronologia rimangono disponibili.

q0 è il bit a sinistra in `|q0 q1⟩`. Le operazioni si applicano da sinistra a destra. Ogni prova prepara nuovamente il circuito e misura alla fine; non sono misure consecutive di un registro già collassato. Per cambiare numero di qubit svuota prima il circuito: il cambio effettivo avvia una nuova cronologia.

![Circuito Bell nell'editor](docs/images/editor-bell.png)

## Documentazione

- [Guida dai principi primi, passo per passo](docs/GUIDA_PASSO_PASSO.md): percorso per comprendere le scelte e leggere il codice.
- [Elaborato di ingegneria del software](docs/ELABORATO.md): motivazione, requisiti, 3 casi d'uso, 5 diagrammi di design, pattern, SOLID, clean architecture e tracciabilità.
- [Confronto con la tesina di riferimento](docs/BENCHMARK.md): benchmark editoriale, differenze e miglioramenti applicati.
- [Registro delle decisioni](docs/DECISIONI.md): alternative, motivazioni e compromessi.
- [Test e validazione](docs/TESTING.md): comandi, casi verificati e limiti delle evidenze.
- [Diagrammi](docs/diagrams): sorgenti PlantUML, figure PNG e SVG. Le figure sono generate con `python3 docs/diagrams/render.py` usando matplotlib; i `.puml` si possono elaborare separatamente con PlantUML.

## Struttura

```text
model/math       valori matematici immutabili
model/quantum    registro, operazioni, snapshot e risultati
simulation       contratto e motore state-vector
application      sessione applicativa e comandi reversibili
controller       eventi e presentazione
ui               navigazione e coordinamento asincrono
MainApp          costruzione e collegamento delle dipendenze
```

Pattern applicativi: **Strategy**, **Command**, **Facade**; il binding JavaFX riutilizza Observer. La sessione condivisa viene iniettata, senza Singleton globale.

Il programma conserva soltanto dati in memoria e supporta esplicitamente massimo due qubit. L'editor è una sequenza di blocchi etichettati, non un disegno circuitale completo a fili. Non sono implementati rumore, misure intermedie, salvataggio o hardware quantistico. La verifica locale riguarda macOS ARM; le altre piattaforme vanno ancora validate.
