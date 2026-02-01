# Infinity Hunt
  
A 2D maze-based action game with LibGDX, featuring procedurally generated Mazes, enemies, power-ups, player progression, skills, toolboxes, achievements, and leaderboard.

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

## UML Diagram

_The UML diagram for the game can be found in the root folder of the project. This has been created only to represent the relationship between GameObjects._ 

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

## Skill Tree

The Skill Tree button can be found on the top right side of the Lobby. Initially the Skill Tree will be locked and as the player level goes up each node in the Skill Tree will be unlocked and the player will be able to buy new Skills using the Skill Points. Every node can only be bought once and when the entire Skill Tree has been unlocked and all Skills bought Stamina will be the only one which will be able to upgrade.

## Tool Box

The Tool Box button can be found right below the Skill Tree button. Players can buy new upgrades for the Power-Ups using Essence. Once the player clicks the Tool Box button they will enter the Screen showing the current upgrades they own on the bottom slots. The slots on top are the once players can drag and drop the upgrades they own so they would be applied during the game. The top slots are not all available at the beginning and will only be unlocked as the player progresses in level. 

There is a maximum of 5 slots to place upgrades when all slots are unlocked. The button on the top right of the screen will direct the player to another screen where he will be able to purchase new upgrades by clicking on a box. There are 5 boxes named Common, Uncommon, Rare, Epic and Legendary. These boxes are not unlocked at first and will unlock as the player progresses in level. When an unlocked box is clicked the upgrades will move horizontally and the player will have to press `Space` to select an upgrade.

## Leaderboard

The leaderboard takes in the top 10 scores of Survival Mode. By the end of the Survival Mode, when the player dies, the Game Over Screen will show and on that there will be a text field available to fill in the players name. Once the username has been typed in and the score is within the top 10, it will be entered into the leaderboard and saved locally. If the player fails to provide a username the leaderboard will automatically assign the score the name "Player" and enter it into the leaderboard should it be in the top 10. There is also a button available to clear the locally saved scores in the leaderboard

## Achievements

Milestones completed by the player when playing the game is recorded in the Achievements Screen. When they are completed a message will also be posted on the game screen exactly when it is achieved.

## Settings

This Screen includes sliders to adjust the volume of the background music and the volume of the game as well as the buttons to change the key binding of the controls of the game. Simply click on a button and then click on the button on you keyboard to which you wish to change the control to.

## Hud

The Hud contains the green colour Health bar in the top right corner and below that is the blue colour stamina bar. Below the stamina bar will be the combo. Combo will increase as you kill enemies or counter their attacks without receiving damage yourself, and with each increase in combo the player will be able to cause more damage faster. Additionally the combo will start to decay if the player dosn't engage in combat with an enemy for a long time. The starting combo can be increased to X5 by purchasing it from the Skill Tree. 

On the left side will be the time of the game, compass and the power up countdowns. The compass points to the key if the key is not picked up. If the key is picked up the compass will point to the nearest exit. The power-up countdown will appear when the power-up is picked up by the player. The hud will also indicate whether the key is picked up or not. In the bottom right corner the Hud will display the picked up items such as the gauntlet and the Stones. Each time a stone is picked up it will be displayed on the Gauntlet.

## Console

By pressing `Tab` when playing the game the player can access the Developer Console of the game. There are a number of commands which can be executed on the console.

1. `var` - The game provides a set of game variables that can be inspected, modified, and reset using the `var` command. Each variable is identified by a variable path, and all variables are organized in a tree structure. 
    - You can view detailed information about any variable using `var ? [path]`, which shows its description and allowed value range. 
    - To read the current value of a variable, use `var get [path]`. 
    - If cheats are enabled, you can change a variable’s value with `var set [path] [value]`, as long as the new value stays within the permitted range shown by `var ?`. 
    - Variables can be reset individually with `var reset [path]`, which restores the specified variable to its default state. 
    - You can reset the entire variable system by running `var reset` with no path, which restores every variable in the tree to its default value.
2. `sethealth [Health]` - Sets the health in the health bar
3. `god` - Set Thanos invincible/ god-mode.
4. `human` - Deactivates god mode.
5. `cheats` - Enables cheats.
6. `nocheats` - Disables cheats.
7. `stoptime` - Disable Avenger movement.
8. `starttime` - Enable Avenger movement.
9. `kill` - Sets the health in the health bar to 0 and kills Thanos.
10. `givekey` - Gives the key for this level.
11. `tpexit` - Teleports Thanos to the exit
12. `skip` - Shortcut for `givekey` and `tpexit`
13. `tp [X] [Y]` - Teleport to the corresponding X and Y coordinates.
14. `help` - Display command options.
15. `clear` - Clears the console.
16. `map [Path]` - Try to load the map file at given path.
17. `status` - Display the validity of the current run (if submissible for online leaderboard)
18. `online` - Enable online mode for leaderboard submission.
19. `offline` - Enable local variable tree, disabling leaderboard submission

## Obstacles

There are 3 types of obstacles Thanos will encounter in the game.
1. The Ironman Shield - Reduces the health of Thanos if he were to step over it.
2. The Avengers - Dynamic enemies able to attack, follow and retreat. The weakest to strongest Avengers are the following: Tony Stark, Captain America without the helmet, Captain America with the helmet, Thor, Iron man, Thor with one eye
3. Lightning Zone - Randomized Zone in the game which will reduce the health of both the player and the enemies should either or both be within the radius of the zone.

## Screens

- Lobby - Contains all the buttons directing to other Screens. `New Game`, `Resume`, `Achievements`, `Leaderboard`, `Help` and `Exit` are he buttons included in the Lobby.
- Game Menu - This is accessed when the escape button on the keyboard is pressed while playing the game. `Resume`, `Restart`, `Maps`,`Settings`, `Help`, `Maps` are the buttons available in the in Game Menu.
- Map Selection - The level games as well as the Survival Mode can be selected to play in this Screen.
- Preview Screens -  Give instructions and context related to the Story line.

---

## Authors

- Simon Kawohl (go35sen) - [go35sen@mytum.de](mailto:go35sen@mytum.de)
- Vihanga Udan Marapperuma (go97hid) - [udan.marapperuma@tum.de](mailto:udan.marapperuma@tum.de)
- Nishen Fabian Nissanka (go97yel) - [fabian.nissanka@tum.de](mailto:fabian.nissanka@tum.de)
- Asith Gayasha Abhishka Mallika Kankanamalage (go93ser) - [go93ser@mytum.de](mailto:go93ser@mytum.de)