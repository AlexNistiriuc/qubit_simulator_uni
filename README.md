# Qubit Simulator

Simulatore didattico in Java 21 e JavaFX per circuiti a uno e due qubit. Permette di comporre gate I, X, Y, Z, H, S sul qubit scelto, aggiungere CNOT in entrambe le direzioni, annullare e ripristinare le modifiche e confrontare le probabilità teoriche con i conteggi di 1000 misure simulate.

Il progetto nasce come esame di Programmazione a Oggetti (un solo qubit) ed è stato rivisto ed esteso per la tesina di Ingegneria del Software.

## Avvio

Servono JDK 21 e Maven.

```sh
./run.sh            # avvia l'applicazione (equivale a mvn javafx:run)
mvn test            # test di unità JUnit 5 del dominio e della sessione
./ui-test.sh        # test di integrazione JavaFX, apre una finestra temporanea
```

Esempio rapido con lo stato di Bell

1. Apri l'editor con 2 qubit e target q0
2. Aggiungi H e poi CNOT q0 → q1
3. Premi Misura, risultano solo 00 e 11, ciascuno con probabilità 50%

## Struttura

```text
model/math        numeri complessi e matrici immutabili
model/quantum     stato, operazioni, circuito, snapshot e risultati
simulation        contratto del motore e simulatore state-vector
application       sessione applicativa (Facade) e comandi reversibili (Command)
controller        controller JavaFX delle tre viste
ui                navigazione e misura asincrona
MainApp           punto di composizione delle dipendenze
```

## Tesina

Il sorgente è `tesina.tex`, le figure sono in `docs/diagrams` (sorgenti PlantUML e PNG) e `docs/images`. Per compilare

```sh
./build-thesis.sh   # pdflatex, il PDF finisce in output/pdf/tesina.pdf
```
