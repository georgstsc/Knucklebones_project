import apps.*
import apps.knucklebones.*
import scala.util.Failure
import scala.util.Success
import cs214.webapp.Action

/*
Grid Map build as follows : 
    (0,0) (0,1) (0,2)
    (1,0) (1,1) (1,2)
    (2,0) (2,1) (2,2)
 */

  // cases building
  val grid1: Grid = Grid(Map( //10
    (0, 0) -> 1,
    (0, 1) -> 2,
    (0, 2) -> 3,
    (1, 2) -> 4
  ))

  val grid2: Grid = Grid(Map( //17
    (0, 2) -> 5,
    (0, 1) -> 3,
    (1, 2) -> 6,
    (2, 2) -> 2,
    (0, 0) -> 1
  ))

  val grid3: Grid = Grid(Map( // 16
    (0, 0) -> 4,
    (0, 1) -> 1,
    (0, 2) -> 6,
    (1, 0) -> 3,
    (2, 0) -> 2
  ))

  val grid4:Grid = Grid(Map(  // 19
    (0, 0) -> 2,
    (0, 1) -> 6,
    (0, 2) -> 5,
    (1, 0) -> 2,
    (1, 1) -> 4
  ))

  val grid5: Grid = Grid(Map( // 21
    (0, 0) -> 6,
    (0, 1) -> 3,
    (0, 2) -> 6,
    (1, 1) -> 2,
    (2, 1) -> 4
  ))

  val grid6: Grid = Grid(Map( // 17
    (0, 0) -> 4,
    (1, 1) -> 2, 
    (0, 2) -> 6,
    (1, 0) -> 3,
    (2, 0) -> 2
  ))

  val grid7: Grid = Grid(Map( // 17
    (0, 0) -> 4,
    (1, 0) -> 4,
    (1, 1) -> 2, 
    (0, 2) -> 6,
    (1, 0) -> 3,
    (2, 0) -> 2
  ))

  val logic = Logic()

  val player1 = Player("player1", "default", grid1, (1, 2), roundsWon = 2) // score 10
  val player2 = Player("player2", "default", grid2, (3, 4), roundsWon = 1) // score 17
  val player3 = Player("player3", "default", grid3, (5, 6), roundsWon = 1) // score 16
  val player6 = Player("player4", "default", grid6, (5, 6), roundsWon = 4) // score 17
  val player7 = Player("player4", "default", grid7, (5, 6), roundsWon = 4) // score 17

  val playerWithDeletedDice = logic.deleteDice(player7,player7.board,0,4)
  val boardWithout = Grid(player7.board.cells - ((0, 0)) - ((1, 0)))


    val state = logic.init(Seq("player1","player2"))
    val verifying = state.copy(state.players, Some(3), Phase.Playing)
    
    val result = logic.transition(state)(userId = "player1", Event.ChooseRounds(3))
    val eval = 
      result match
        case Failure(exception) => false
        case Success(value) =>
          /*Should only be 1 sequence long*/
          val nbrOfActi = (value.length == 1)
          val renderingCorrect = 
            value.head match
              case Action.Alert(msg) => false 
              case Action.Pause(durationMs) => false
              case Action.Render(st) => st == verifying
          nbrOfActi && renderingCorrect

State(List(Player("player2","default",Grid(Map()),(1,4),0), Player("player1","default",Grid(Map()),(4,4),0)),None,Phase.Playing)

State(List(Player("player1","default",Grid(Map()),(2,1),0), Player("player2","default",Grid(Map()),(5,4),0)),None,Phase.SetUp)

val gridDefault = Grid(Map(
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

val playerDefault = Player("1","wood",gridDefault,(2,2),2)

val twoPlayer: List[Player] = List(playerDefault, playerDefault)
Grid.empty.addDie(0, 3)
