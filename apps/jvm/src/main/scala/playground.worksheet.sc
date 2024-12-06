import apps.*
import apps.knucklebones.*

/*
Grid Map build as follows : 
    (0,0) (0,1) (0,2)
    (1,0) (1,1) (1,2)
    (2,0) (2,1) (2,2)
 */

List(1)
val sm = Logic()
val grid = Grid(Map(
    (0, 0) -> 1, // A die with value 1 at (0, 0)
    (1, 0) -> 5, // A die with value 2 at (1, 0)
    (2, 0) -> 0, // A die with value 2 at (2, 0)
    (0, 1) -> 3, // A die with value 3 at (0, 1)
    (1, 1) -> 2, // A die with value 3 at (1, 1)
    (2, 1) -> 3, // A die with value 3 at (2, 1)
    (0, 2) -> 4, // A die with value 4 at (0, 2)
    (1, 2) -> 6, // A die with value 4 at (0, 2)
    (2, 2) -> 2  // A die with value 4 at (0, 2)
  ))


val player = Player(
    id = "Player1",         // Unique player id
    diceSkin = DiceSkins.Default, // Default skin
    board = grid,           // Use the initialized grid
    dice = (5, 6),          // Current dice is 5, next dice is 6
    roundsWon = 0           // Player hasn't won any rounds yet
  )

def boardMaker (list : List[Int]): Grid = 
    Grid(Map(
    (0, 0) -> list(0), // A die with value 1 at (0, 0)
    (1, 0) -> list(1), // A die with value 2 at (1, 0)
    (2, 0) -> list(2), // A die with value 2 at (2, 0)
    (0, 1) -> list(3), // A die with value 3 at (0, 1)
    (1, 1) -> list(4), // A die with value 3 at (1, 1)
    (2, 1) -> list(5), // A die with value 3 at (2, 1)
    (0, 2) -> list(6), // A die with value 4 at (0, 2)
    (1, 2) -> list(7), // A die with value 4 at (0, 2)
    (2, 2) -> list(8)  // A die with value 4 at (0, 2)
    ))

val playerScore = player.score
val newD = player.newDice


val goalGrid = boardMaker(List(1,2,0,2,5,3,4,4,4))




 




