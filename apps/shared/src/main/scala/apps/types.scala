package apps.app199

import cs214.webapp.UserID

enum Event:
    case PlaceDice(row: Int, col: Int)  // Place the dice in the specified cell.
    case SelectSkin(skin: String)       // Player selects their dice skin.
    case ChooseRounds(rounds: Int)      // Player selects the number of rounds to be played.
    case Ready                          // A player indicates readiness.
    case Reset                          // A player chooses to reset the game.

enum Phase: 
    case SetUp      // Players are setting up the game (choosing skins, rounds to be played...)
    case Playing    // Players are playing the game
    case RoundOver  // A player has filled their 3x3 frgrid and the roudn is over
    case GameOver   // Players have played enough rounds to declare a winner or have chosen to reset the game



case class State(
    players      : Vector[Player],      // List of players (2-player game)
    board        : Map[Player, Grid],   // Each player's 3x3 grid for dice placement
    currentPlayer: Player,              // Player whose turn it is
    round        : Int,                 // Current round number (cannot exceed maxRound)
    maxRound     : Option[Int],         // Maximum round ("None" for freeplay)
    scores       : Map[Player, Int],    // Cumulative scores for each player
    phase        : Phase                // Current phase of the game
)   

case class Player(
    id        : UserId,   // Unique player id (Player 1 or Player 2)
    diceSkin  : String,   // Chosen dice skin number
    currentDie: Dice,     // Player's current dice roll (to be played immediately)
    nextDie   : Dice,     // Player's next dice roll (hidden from opponent)
    roundsWon : Int,      // How many rounds has the player
)

object Player {
    // Finds other player, usually player who's turn it is next
    def next(players: Vector[Player], currentPlayer: Player): Player =
        players.find(_.id != currentPlayer.id).getOrElse(currentPlayer)
}

/* Mapping from (row, col) to dice values */
case class Grid(cells: Map[(Int, Int), Int]) {

    /** Adds or replaces a dice value at the specified position. */
  def addOrReplace(row: Int, col: Int, dice: Int): Grid = {
    // Update the cell with the new dice value
    val updatedCells = cells + ((row, col) -> dice)
    this.copy(cells = updatedCells)
  }

  /** Removes a dice value at the specified position. */
  def remove(row: Int, col: Int): Grid = {
    val updatedCells = cells - ((row, col))
    this.copy(cells = updatedCells)
  }

  /** Checks if the board is full */
  def isFull: Boolean = cells.size == 9

} 


/** A view of the game's state
 * 
 * @param phaseView
 *   A projection of the current phase of the game
 * @param scoresView
 *   The score of each player
 */ 
case class View(
    phaseView: PhaseView,
    scoresView: ScoresView
)

enum PhaseView:
    /** The game is being set up */
    case SetUp
    
    /** The game is ongoing */
    case Playing(round: Int)

    /** The game is finished */
    case Finished


type Dice      = Int
type BoardView = Array[Array[Int]]     // Represents a player's 3x3 grid
//todo check if option is required
type DiceView  = (Dice, Option[Dice])  // Current dice and next dice
type ScoreView = Map[UserId, Int]      // Cumulative scores of both players


object DiceSkins:
    val Default = "default"
    val Wood = "wood"
    val Gold = "gold"
    val Magic = "magic"
    val allSkins = Set(Default, Wood, Gold, Magic)

extension (board: Array[Array[Int]])
    def scoreAfterPlacement(row: Int, col: Int, dice: Dice): Int =
        val updatedBoard = board.map(_.clone)
        updatedBoard(row)(col) = dice   
        updatedBoard.flatten
            groupBy(identity).
            .map {caseeee (value, gorup) =>
                if value != 0 then group.length * value else 0
            }
            .sum