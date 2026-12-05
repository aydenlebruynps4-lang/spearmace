# SpearDash (Paper 1.21.11)

## Commands
- `/speardash give <player>` — Gives the custom tagged Dash Spear.
- `/speardash cd <seconds>` — Sets the dash cooldown (default: 10s).
- `/speardash power <value>` — Sets the dash strength (default: 10).

## How to Compile into a .jar
1. Make sure you have **Java 21** and **Maven** installed.
2. Open a terminal inside this folder and run:
   ```bash
   mvn clean package
   ```
3. Grab `target/SpearDash-1.0.0.jar` and drop it into your Paper 1.21.11 server's `plugins/` folder.
