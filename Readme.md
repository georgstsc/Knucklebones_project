# Team 199

## Game Description

### Team Members

'
- Marti Léonard Timothée - 364185, leonard.marti@epfl.ch  
- Philippe Cyriac Eric Arnaud - 360553, cyriac.philippe@epfl.ch  
- Schwabedal Georg Tilman Peter - 328434, georg.schwabedal@epfl.ch  
'

### Starting the App  
To start the app, navigate to the app199 folder in your terminal and run the following command:
'sbt --client run'
Once the app is running, open your preferred browser and navigate to:

'localhost:8080'
The game provided is Knucklebones, a 2-player, 1-vs-1 game. The objective is to win 2 rounds before your opponent. A round is won by scoring more points than your opponent.

### Playing the App    
#### Setup  
After starting the app, enter your name and your partner's name. Share the link with your opponent, and whoever clicks "Ready" first starts the game.

#### Objective     
Fill your 3x3 grid with dice to score more points than your opponent. The first player to win 2 rounds wins.

#### Scoring Rules      
When the grid is filled, scores are calculated by summing the values in each column.
Dice of the same value in a column are multiplied together, while the rest are summed.
Placing a dice of the same value as your opponent in the same column will eliminate their dice.

#### Gameplay     
Dice are chosen randomly.   
You can see your opponent's next dice, your current dice, and your upcoming dice. However, your upcoming dice is hidden from your opponent.

#### Reset   
A reset button is available to restart the game. It brings to the Game Over screen and allows to play a new game using 'play again'

