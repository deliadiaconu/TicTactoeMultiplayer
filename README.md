# TicTacToe Multiplayer
Joc de retea in Java cu 3 moduri de joc — Proiect Retele de Calculatoare, UniTBv

## Versiuni software
- Java: 17 LTS (Temurin) — https://adoptium.net
- IDE: IntelliJ IDEA 2024.x Community — https://jetbrains.com/idea
- Testat pe: Windows 10/11, macOS 12+

## Instalare
1. Instaleaza JDK 17: https://adoptium.net
2. Verifica instalarea: `java -version`
3. Deschide proiectul in IntelliJ: File -> Open -> selecteaza folderul

## Rulare Server
```bash
# In IntelliJ: click dreapta pe server/GameServer.java -> Run
# Sau din terminal:
cd src
javac server/GameServer.java
java server.GameServer
# Serverul porneste pe portul 5555
```

## Rulare Client (pe fiecare calculator)
```bash
# In IntelliJ: click dreapta pe ui/MainFrame.java -> Run
# Sau din terminal:
java ui.MainFrame
```

## Conectare la joc
1. Porneste serverul pe un calculator
2. Afla IP-ul serverului: `ipconfig` (Windows) sau `ifconfig` (macOS)
3. Ambii jucatori ruleaza clientul si introduc IP-ul serverului
4. Jocul porneste automat cand sunt conectati 2 jucatori

## Moduri de joc
- **Clasic 3x3** — primul cu 3 in linie castiga
- **Gomoku 15x15** — primul cu 5 in linie castiga  
- **Ultimate 9x9** — 9 table mici intr-o tabla mare

## Structura proiect
```
src/
├── game/       # Logica jocului
├── server/     # Server TCP
├── client/     # Client retea
└── ui/         # Interfata grafica
```
