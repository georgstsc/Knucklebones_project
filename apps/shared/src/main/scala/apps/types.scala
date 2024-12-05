package apps.knucklebones

import cs214.webapp.*
import cs214.webapp.UserId

enum Event:
    case PlaceDice(row: Int, col: Int)  // Place the dice in the specified cell.
    case SelectSkin(skin: String)       // Player selects their dice skin.
    case ChooseRounds(rounds: Int)      // Player selects the number of rounds to be played.
    case Ready                          // A player indicates readiness.
    case Reset                          // A player chooses to reset the game.

enum Phase: 
    case SetUp                                    // Players are setting up the game (choosing skins, rounds to be played...)
    case Playing(currentPlayer: Player)           // Players are playing the game
    case RoundOver(scores: Map[Player, Int])      // A player has filled their 3x3 frgrid and the roudn is over
    case GameOver(finalScores: Map[Player, Int])  // Players have played enough rounds to declare a winner or have chosen to reset the game



case class State(
    players      : Vector[Player],      // List of players (2-player game)
    currentPlayer: Player,              // Player whose turn it is
    maxRound     : Option[Int],         // Maximum round ("None" for freeplay)
    scores       : Map[Player, Int],    // Cumulative scores for each player
    phase        : Phase                // Current phase of the game
)   

case class Player(
    id        : UserId,   // Unique player id (Player 1 or Player 2)
    diceSkin  : String,   // Chosen dice skin number
    board     : Grid,     // Player's board on which they play their dice
    currentDie: Dice,     // Player's current dice roll (to be played immediately)
    nextDie   : Dice,     // Player's next dice roll (hidden from opponent)
    roundsWon : Int,      // How many rounds has the player
) {
    // Finds opponent of player
    def opponent(players: Vector[Player]): Player =
        players.find(_.id != this.id)
            .getOrElse(this) // If no opponent is available, return the current player
}

/* Mapping from (row, col) to dice values */
case class Grid(cells: Map[(Int, Int), Int]) {

    val WIDTH  = 2; // Width of board (ie maximum col)
    val HEIGHT = 2; // Height of board (ie maximum row)

    /** Makes sure that dice are not being played out of bounds of the board */
    private def checkBounds(row: Int, col: Int): Unit = {
        checkBounds(row, col)
        if (row < 0 || row >= HEIGHT)
            throw new IllegalArgumentException(s"Row $row is out of bounds (0 to ${HEIGHT - 1})")
        if (col < 0 || col >= WIDTH)
            throw new IllegalArgumentException(s"Column $col is out of bounds (0 to ${WIDTH - 1})")
    }

    /** Adds or replaces a dice value at the specified position. */
    def addOrReplace(row: Int, col: Int, dice: Int): Grid = {
        checkBounds(row, col)
        // Update the cell with the new dice value
        val updatedCells = cells + ((row, col) -> dice)
        this.copy(cells = updatedCells)
    }

    /** Removes a dice value at the specified position. */
    def remove(row: Int, col: Int): Grid = {
        checkBounds(row, col)
        val updatedCells = cells - ((row, col))
        this.copy(cells = updatedCells)
    }

    /** Finds the value of a die in a given position */
    def getValue(row: Int, col: Int): Option[Int] = {
        cells.get(row, col)
    }

    /** Checks if the board is full */
    def isFull: Boolean = cells.size == 9

} 

object Grid {
  // Define a companion object method for `empty`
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
)

enum PhaseView:
  /** The game is being set up, waiting for player to set the rules and ready up*/
  case SetUp

  /** The game is ongoing, with the current round and whose turn it is */
  case Playing(currentPlayerId: UserId)

  /** The game is finished with potential winners */
  case RoundOver(scoresWithId: Map[UserId, Int])

  /** The entire game has ended */
  case GameOver(finalScoresWithId: Map[UserId, Int])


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