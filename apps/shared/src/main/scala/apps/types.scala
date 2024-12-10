package apps
package knucklebones

import cs214.webapp.*
import cs214.webapp.UserId
import scala.util.Random

enum Event:
    case PlaceDice(row: Int, col: Int)   // Place the dice in the specified cell.
    case SelectSkin(skin: String)        // Player selects their dice skin.
    case ChooseRounds(rounds: Int)       // Player selects the number of rounds to be played.
    case Ready                           // A player indicates readiness.
    case Reset                           // A player chooses to reset the game.

object Event: 
    def placeDice(row:Int, col:Int) : Event.PlaceDice =
        require(row < 3 && row >= 0 && col < 3 && col >= 0, "Dice is out of bounds.")
        Event.PlaceDice(row, col) 

    def selectSkin(skin: String) : Event.SelectSkin = 
        DiceSkins.allSkins.find(s => s == skin) match
            case None => Event.SelectSkin("default")
            case Some(value) => Event.SelectSkin(value)
    
    def chooseRounds(rounds: Int) : Event.ChooseRounds = 
        require(rounds == 1 || rounds == 3 || rounds == 5, "Need to be either 1, 3 or 5 rounds.") 
        Event.ChooseRounds(rounds) 
            
        
enum Phase: 
    case SetUp                           // Players are setting up the game (choosing skins, rounds to be played...)
    case Playing                         // Players are playing the game
    case RoundOver                       // A player has filled their 3x3 grid and the round is over
    case GameOver                        // Players have played enough rounds to declare a winner or have chosen to reset the game



case class State(
    players      : List[Player],         // List of players (2-player game)
    maxRound     : Option[Int],          // Maximum round ("None" for freeplay)
    phase        : Phase                 // Current phase of the game
):
    require(
        players.length == 2 && 
        (maxRound match
            case None => true
            case Some(value) => value == 1 || value == 3 || value == 5 
        ))


case class Player(
    id       : UserId,        // Unique player id (Player 1 or Player 2)
    diceSkin : String,        // Chosen dice skin number
    board    : Grid,
    dice     : (Dice,Dice),   // Player's current dice roll (to be played immediately, visible) and the next one (invisible)
    roundsWon: Int            // How many rounds has the player
) {
    require(
        (DiceSkins.allSkins.find(s => s == diceSkin) match
            case None => false 
            case Some(value) => true
        )
        &&
        roundsWon >= 0 
        && 
        dice._1 < 7
        &&
        dice._1 >= 0 
        && 
        dice._2 < 7
        &&
        dice._2 >= 0 
    )
    /** Finds the score of this player using the dice they have placed on their board */
    def score : Int = 
        val toSee = this.board.cells.groupBy{case((row, col), value) => col}
        val colAllValues = toSee.map { (col, sameCol) => (col, sameCol.values.toList)}
        val colNumbValue = colAllValues.map((col,allVal) => (col, allVal.groupBy(identity)))
        val colVal = colNumbValue.map((col,mapByValueGroupedDice) => (col, mapByValueGroupedDice.map(
            (value, listOfOccurences) => Math.pow(value, listOfOccurences.length).toInt
        ))).map((col, vals) => vals.sum).sum
        colVal

    /** Places players next die as their current and rolls a new one for their next */
    def newDice : (Dice, Dice) =
        (this.dice._2, Random.between(1, 7))
}

object Player {
    // Finds other player, usually player who's turn it is next
    def next(players: Vector[Player], currentPlayer: Player): Player =
        players.find(_.id != currentPlayer.id).getOrElse(currentPlayer)
}

/*
Grid Map build as follows : 
    (0,0) (0,1) (0,2)
    (1,0) (1,1) (1,2)
    (2,0) (2,1) (2,2)
 */

/* Mapping from (row, col) to dice values -> grid with origin  */
/* Mapping from (row, col) to dice values -> grid with origin  */
case class Grid(cells: Map[(Int, Int), Int]) {

    val WIDTH  = 3  // Width of the board (max columns)
    val HEIGHT = 3  // Height of the board (max rows)

    /** Checks if the row and column are within bounds */
    private def checkBounds(row: Int, col: Int): Unit = {
        if (row < 0 || row >= WIDTH) {
            throw new IllegalArgumentException(s"Invalid row: $row")
        }

        if (col < 0 || col >= WIDTH) {
            throw new IllegalArgumentException(s"Invalid column: $col")
        }
    }

    /** Adds or replaces a dice value at the specified position. */
    def addDie(col: Int, die: Dice): Grid = {
        checkBounds(0, col)
        
        // Find first (closest to 0) available (empty) row in the given column
        val firstAvailableRow = (0 until HEIGHT).find(row => !cells.contains((row, col)))
        
        firstAvailableRow match {
            case Some(row) =>
                // If a row is available, place die
                val updatedCells = cells + ((row, col) -> die)
                this.copy(cells = updatedCells)
            case None =>
                // If no rows are available, the column is full, the move is illegal
                throw new IllegalMoveException("Cannot add die on column, the column is full")
        }
    }

    /** Removes a dice value at the specified position. */
    def remove(row: Int, col: Int): Grid = {
        require(row >= 0 && row < 3 && col < 3 && col >= 0)
        val updatedCells = cells - ((row, col))
        this.copy(cells = updatedCells)
    }

    /** Retrieves the value of a dice at the specified position */
    def getValue(row: Int, col: Int): Option[Int] = {
        cells.get((row, col))
    }

    /** Checks if the board is full */
        def isFull: Boolean = cells.size == 9

    } 

object Grid {
  // Define a companion object method for empty
  def empty: Grid = Grid(Map.empty)
}

case class View(
    phaseView: PhaseView
)

case class StateView (
    phaseView    : PhaseView,                // Current pahse (Playing, SetUp, Finished)
    currentPlayer: UserId,                   // Current round number
    board        : Map[UserId, BoardView],   // Current player whose turn it is
    scores       : Map[UserId, Int],         // Board for each player
    players      : List[UserId],             // Player scores
    dice         : DiceView,                 // Current dice and next dice (for current player)
    maxRounds    : Int                       // Total number of rounds in the game
): 
    require(
        board.size == 2 &&
        scores.size == 2 &&
        players.length == 2 && 
        (maxRounds == 1 || maxRounds == 3 || maxRounds == 5)
    )

enum PhaseView:
  /** The game is being set up, waiting for player to set the rules and ready up*/
  case SetUp
  /** The game is ongoing, with the current round and whose turn it is */
  case Playing

  /** The game is finished with potential winners */
  case RoundOver

  /** The entire game has ended */
  case GameOver


type Dice      = Int
type BoardView = Array[Array[Int]]     // Represents a player's 3x3 grid
type DiceView  = (Dice, Option[Dice])  // Current dice and next dice
type ScoreView = Map[UserId, Int]      // Cumulative scores of both players


object DiceSkins:
    val Default = "default"
    val Wood = "wood"
    val Gold = "gold"
    val Gem = "gem"
    val allSkins = Set(Default, Wood, Gold, Gem)

extension (board: Array[Array[Int]])
    def scoreAfterPlacement(row: Int, col: Int, dice: Dice): Int =
        val updatedBoard = board.map(_.clone)
        updatedBoard(row)(col) = dice   
        updatedBoard.flatten
            .groupBy(identity)
            .map {case (value, group) =>
                if value != 0 then group.length * value else 0
            }
            .sum