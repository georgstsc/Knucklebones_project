package apps.app199

import cs214.webapp.UserId

enum Event:
    case PlaceDice(row: Int, col: Int)  // Place the dice in the specified cell.
    case SelectSkin(skin: String)       // Player selects their dice skin.
    case ChooseRounds(rounds: Int)      // Player selects the number of rounds to be played.
    case Ready                          // A player indicates readiness.
    case Reset                          // A player chooses to reset the game.


case class GameState(
    players      : Vector[Player],      // List of players (2-player game)
    board        : Map[Player, Grid],   // Each player's 3x3 grid for dice placement
    currentPlayer: Player,              // Player whose turn it is
    round        : Int,                 // Current round number (cannot exceed maxRound)
    maxRound     : Option[Int],         // Maximum round ("None" for freeplay)
    scores       : Map[Player, Int],    // Cumulative scores for each player
    winner       : Option[Player]       // Winner of the game, if
)   

case class Player(
    id      : UserId,   // Unique player id (Player 1 or Player 2)
    name    : String,   // Display name chosen by player
    diceSkin: String,   // Chosen dice skin number
    nextDice: Dice      // Player's next dice roll (hidden from opponent)
)

case class Grid(cells: Map[(Int, Int), Int]) // Mapping from (row, col) to dice values


/** A view of the game's state
 * 
 * @param phaseView
 *   A projection of the current phase of the game
 * @param scoresView
 *   The score of each player
 */ 
case class View(
    phaseView: PhaseView,
    scoresView: ScoreView
)

enum PhaseView:
    /** The game is being set up */
    case SetUp
    
    /** The game is ongoing */
    case Playing(
        round: RoundView,           // Current winning rounds scoreboard
        myBoard: BoardView,         // Current player board 
        opponentBoard : BoardView,  // Opponent board 
        myDice: DiceView,           // Current player dice view (dice to place and next one)
        opponentDice: Dice          // Current opponent dice 
        )

    /** The game is finished */
    case Finished(round: RoundView) // Final rounds scoreboard

type Dice      = Int
type BoardView = Array[Array[Int]]     /* Represents a player's 3x3 grid => inner arrays represent each rows */
//todo check if option is required
type DiceView  = (Dice, Option[Dice])  // Current dice and next dice
type ScoreView = Map[UserId, Int]      // Cumulative scores of both players
type RoundView = Map[UserId, Int]      // winning rounds for each players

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
            .groupBy(identity)
            .map {case (value, gorup) =>
                if value != 0 then group.length * value else 0
            }
            .sum