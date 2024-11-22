# Team 199

## Team members

```
 - Marti Léonard Timothée - 364185, leonard.marti@epfl.ch
 - Philippe Cyriac Eric Arnaud - 360553, cyriac.philippe@epfl.ch
 - Schwabedal Georg Tilman Peter - 328434, georg.schwabedal@epfl.ch
```
## WebApp Proposal: Knucklebones
### User Stories
As a player, I want to select my preferred dice skin before starting the game so that my dice are personalised.
As a player, I want to choose the number of rounds to play such as “best of 1,3, or 5” or even “freeplay” so that the game fits my preferences.
As a player, I want to play the game with a clear display of my board, my opponent’s board, my current dice roll,and my next dice roll so that I can strategize effectively (last one is hidden from my opponent).
As a player, I want to be able to reset the game and start another match immediately afterwards.

### Requirements
The Knucklebones web app will replicate the code mechanics of the game, with additional customisation and gameplay options.
#### Customisation
    Before the game begins, each player will select their dice skin. 
    Players will also decide on the number of rounds to play. They will either choose best out of 1, 3 or 5, OR select “Free Play” for an unlimited number of rounds.
    Player Interaction
    The app will ensure fair play, with turn-based dice rolling and clear visual indicators of whose turn it is.

### Game Mechanics
The app will follow the traditional Knucklebones rules, where players roll dice and strategically place them on a 3x3 grid to score points.
The interface will update dynamically after each roll, showing the current board state for both players' ongoing scores.
Players will also know the next dice they can place a round in advance to better strategise. This information will be hidden from the opponent’s sight.

### Winning and Scoring
The App will calculate scores automatically, applying multipliers for matching dice in the same column and eliminating opponents same numbered dices in same collumn. 
At the end of each round, the winner will be declared based on the final scores. 
In multi-round games, the app will track and display wins for each player until a final winner is declared based on how many rounds they have won.
In freeplay, scores will be shown until the players choose to reset the game.

### Mock Up

![](mockups/app.png)

### Roles

Tasks will be distributed as follows: Léonard will be in charge of designing and implementing the UI, Cyriac will handle the core logic and functionality, and Georg will focus on testing and ensuring the quality of the final product, with all team members contributing equal effort overall.
