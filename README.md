# Infinity Hunt
  
A 2D maze-based action game with LibGDX, featuring procedurally generated Mazes, enemies, power-ups, player progression, skills, lootboxes, achievements, and leaderboard.

## Storyline 

Thanos must retrieve the Infinity Stones to restore balance to the Universe. However, retrieving the Stones won't be easy. They are lost deep in a dangerous magical Maze filled with traps and evil earthlings called the Avengers. Your job is to help Thanos navigate the Maze safely, retrieve the Infinity Stones and exit the Maze. Each time he balances the universe by snapping his finger with the Infinity Stones, he must enter another universe where he will have to repeat the mission of finding the Stones.

---

## Running the Game
1. Clone the repository.
2. Make sure you have Java 17 or above installed.
3. Make sure the run configuration is adjusted for your device.
4. Run the game.
5. Click the Help Button in the Lobby to find basic instructions on how to play the game.

### Note
The `-cp` (classpath) argument must end in `.desktop.main` in the run configuration.

### For Mac Users
Mac users must add the following VM option when running the game:
```bash
-XstartOnFirstThread
```
This can be configured in your IDE or command-line execution.

### For Windows & Linux Users
If you are on Windows or Linux, please remove the `-XstartOnFirstThread` VM option in the run configuration

---

## Project Structure

There are few components included in the project:

- Screen - Implements the LibGDX `Screen` for all the Screens.
- GameObjects - Different entities found within the game.
- Helpers - Assists functionality of classes by storing variables and keys
- Progression - Keeps track of the player progress.
- MazeRunnerGame - Handles the overall functionality of the program.

## Gameplay Overview

- Navigate through the Maze
- Collect keys to unlock the exit
- Avoid or survive enemies
- Use power-ups like hearts, shields, and speed boosts
- Reach the exit as fast as possible to maximize score and XP
- The game ends when:
  - The player reaches the exit (victory)
  - The player's health reaches zero (game over)

---

## Features

- Procedural Maze Generation
- Player Progression
- XP System
- Skill points and upgrades
- Skill Tree and Tool Box
- Upgrade player abilities via skill points
- Dynamic enemies and Traps
- HUD
  - Health 
  - keys 
  - direction indicating arrow
  - power-up timer
- Survival and performance-based achievements
- Score based on time, performance, and difficulty

---

## Controls

The default settings for the control keys are,

- `Up`, `Down`, `Left`, `Right` - Walking
- `Left Shit` - Running
- `Tab` - Console
- `I`, `O` - Zoom In and Out
- `Q`, `W`, `E`, `R` - Attack(Slay, Stab, Swing, Throw)
- `A`, `S`, `D`, `F` - Counter for respective Attacks

These keys can be changed in the SettingsScreen by clicking the respective buttons and then clicking the new key one would desire to change the function into.

## Procedural Maze 

The Procedural Maze is given as Survival Mode in the MapSelectionScreen when starting a new game. After entering this game mode you will first require to collect the Gauntlet as the key of the Maze and then for the next 6 mazes the keys will be the 6 Infinity Stones. After collecting all 6 Stones Thanos will span his fingers causing some of the Avengers to fade away. Next he enters a new maze to restart the hunt for the Gauntlet and Stones again. This procedure will repeat forever. Therefore, only a GameOverScreen will be displayed at the end of your game should Thanos reduce his Health bar to 0%.

## Player Progression, Point System and Upgrades

The player gains XP and Skill points each time they complete a maze. Bonus XP will be awarded for winning a game and killing enemies. Player level wil be increased based on the accumulated XP. 50 Skill Points will be awarded for gaining 1 level. Essence are gained by killing Avengers.

A player's progress through the game is recorded locally so that each time they play the game they start off from where they stopped last. The player Level, XP, Skill Points and Essence are saved so. With the points of the player, their Upgrades done through the Tool Box and Skill Tree are also saved.

Additionally, the volume settings adjust by the player is also saved to make it convenient for the player

## Skill Tree and Tool Box

The Skill Tree button can be found on the top right side of the Lobby. Initially the Skill Tree will be locked and as the player level goes up each node in the Skill Tree will be unlocked and the player will be able to buy new Skills using the Skill Points. Every node can only be bought once and when the entire Skill Tree has been unlocked and all Skills bought Stamina will be the only one which will be able to upgrade.

The Tool Box button can be found right below the Skill Tree button. Players can buy new upgrades for the 

## Authors

- Simon Kawohl (go35sen) - [go35sen@mytum.de](mailto:go35sen@mytum.de)
- Vihanga Udan Marapperuma (go97hid) - [udan.marapperuma@tum.de](mailto:udan.marapperuma@tum.de)
- Nishen Fabian Nissanka (go97yel) - [fabian.nissanka@tum.de](mailto:fabian.nissanka@tum.de)
- Asith Gayasha Abhishka Mallika Kankanamalage (go93ser) - [go93ser@mytum.de](mailto:go93ser@mytum.de)