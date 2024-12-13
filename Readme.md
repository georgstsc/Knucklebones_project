# Team 199

## Game description
### Team members
```
 - Marti Léonard Timothée - 364185, leonard.marti@epfl.ch
 - Philippe Cyriac Eric Arnaud - 360553, cyriac.philippe@epfl.ch
 - Schwabedal Georg Tilman Peter - 328434, georg.schwabedal@epfl.ch
```

### Starting the app

The app is started by running the 'sbt --client run' command in the terminal inside the app199 folder.   
The game is accessed by accessing 'localhost:8080' inside your prefered browser.  
There is only one app proposed. Our is Knuckelbones. It is a 2 player 1vs1 game. The first to win 2 rounds wins the game. A round is won by scoring more points than your opponent.   

### Playing the app 

After starting the app you can enter yours and your partners name. After sharing the link you can start the game, whoever klicks ready first starts the game. The goal is to fill your 3x3 grid with dices that result in more points than your opponent. The first to fill his grid starts the score evaluation. The scores are calculated by adding the values of each collumn. Collumns score are the addition of the dices or if there are dices of the same kind they are multiplied together. The rest is still added. Placing a same value dice as your opponent eliminates his dice. The dices are chosen randomnly. You can see your oponents next dice, your current dice and the next one. Latest is hidden from the opponents view.   
A reset button allows to reset the game.
