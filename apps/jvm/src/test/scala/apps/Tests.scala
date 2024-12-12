package apps
package knucklebones

import apps.knucklebones.*
import cs214.webapp.*
import cs214.webapp.Action
import cs214.webapp.DecodingException
import cs214.webapp.utils.WebappSuite
import ujson.Value
import scala.util.{Failure, Success}
import apps.knucklebones.Wire.viewFormat.matchedWire

import ujson.*
import ujson.Value
import scala.util.Random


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

class TypeTest extends WebappSuite[Event, State, View] :
  val sm = Logic()

  test("I want to run this test inside TypeTest."):
    assertEquals(1,2)

// Ready
  test("Type: Initialization of Event elements -> case: Event.Ready >> returns a success."):
    val ready = Event.Ready
      ready match
        case Event.Ready => assert(true)
        case _ => fail("Player should be ready.")

// Reset    
  test("Type: Initialization of Event elements -> case: Event.Reset >> returns a success."):
    val reset = Event.Reset
      reset match
        case Event.Reset => assert(true)
        case _ => fail("Player should be reset.")

// PHASE UNIT-Testing
  test(("Type: Initialization of Phase elements -> case: Phase.SetUp >> returns a success.")): 
    val setUp = Phase.SetUp
    setUp match
      case Phase.SetUp => assert(true)
      case _           => fail("Phase should be setUp.")

  test(("Type: Initialization of Phase elements -> case: Phase.Playing >> returns a success.")): 
    val playing = Phase.Playing
    playing match
      case Phase.Playing => assert(true)
      case _           => fail("Phase should be playing.")

  test(("Type: Initialization of Phase elements -> case: Phase.RoundOver >> returns a success.")): 
    val roundOver = Phase.RoundOver
    roundOver match
      case Phase.RoundOver => assert(true)
      case _           => fail("Phase should be playing.")   

  test(("Type: Initialization of Phase elements -> case: Phase.GameOver >> returns a success.")): 
    val gameOver = Phase.GameOver
    gameOver match
      case Phase.GameOver => assert(true)
      case _           => fail("Phase should be playing.")   


// STATE UNIT-Testing
  test("Type: Initialization of State class -> case: Empty List of players >> returns an Exception."):
    intercept[IllegalArgumentException] {
      val state = State(List.empty,Some(3),Phase.Playing)
    } 
  
  test("Type: Initialization of State class -> case: List of 1 player >> returns an Exception."):
    val onePlayer : List[Player] = List(Player("1","wood",gridDefault,(2,2),2)) 
    intercept[IllegalArgumentException] {
      val state = State(onePlayer,Some(3),Phase.Playing)
    } 

  test("Type: Initialization of State class -> case: List of 2 players >> returns a successs."):
    val twoPlayer : List[Player] = List(playerDefault,playerDefault) 
    val state = State(twoPlayer,Some(3),Phase.GameOver)
    state match
      case State(players, maxRound, phase) => assertEquals(players.length, 2)

  test("Type: Initialization of State class -> case: List of 5 players >> returns an Exception."):
    val twoPlayer : List[Player] = List(playerDefault,playerDefault) 
    val state = State(twoPlayer,Some(3),Phase.GameOver)
    state match
      case State(players, maxRound, phase) => assertEquals(players.length, 2)

  test("Type: Initialization of State class -> case: List of 2 players but 0 games>> returns an Exception."):
      val twoPlayer: List[Player] = List(playerDefault, playerDefault)
      intercept[IllegalArgumentException] {
        State(twoPlayer, Some(0), Phase.GameOver)
      }

  test("Type: Initialization of State class -> case: List of 2 players but negative -> -3 games>> returns an Exception."):
      val twoPlayer: List[Player] = List(playerDefault, playerDefault)
      intercept[IllegalArgumentException] {
        State(twoPlayer, Some(-3), Phase.GameOver)
      }

// PLAYER UNIT-Testing
  test("Type: Initialization of Player class -> case: roundsWon is negative -> -3 games >> returns an Exception."): 
    intercept[IllegalArgumentException] {
        Player("1","wood",gridDefault,(3,3),-3)
      }
  
  test("Type: Initialization of Player class -> case: roundsWon is positive >> returns a success."):
    val player = Player("1","wood",gridDefault,(3,3),3)
    player match
      case Player(id, diceSkin, board, dice, roundsWon) => assert(roundsWon > 0)
  /*Start in the top left and do colloumn by colloumn*/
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
  
  test("Type: Testing of score method of Player class -> list should return 29."): 
    val list = List(1,5,0,3,2,3,4,6,2)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,29)
  
  test("Type: Testing of score method of Player class only 1 -> list should return 0."): 
    val list = List(1,1,1,1,1,1,1,1,1)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,3)

  test("Type: Testing of score method of Player class -> list should return 75."): 
    val list = List(1,0,0,2,5,3,4,4,4)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,75)
  
  test("Type: Testing of score method of Player class -> list should return 61."): 
    val list = List(4,4,0,1,1,3,5,6,6)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,61)
  
  test("Type: Testing of newDice method of Player class -> should generate a randomn number between 1 and 6."):
    val newD = playerDefault.newDice._2  
    assert( newD < 7 && 0 < newD )
  
// GRID - UNIT-Testing

  val emptyGrid: Grid = Grid.empty

  test("Type: Grid -> addDie throws exception when column is non-existant") : 
    intercept[IllegalArgumentException] {
      emptyGrid.addDie(3, 3) // Add die with value 3 to column 0
    }

  test("Type: Grid -> addDie adds a die to an empty column") {
    val updatedGrid = emptyGrid.addDie(0, 3) // Add die with value 3 to column 0
    assertEquals(updatedGrid.getValue(0, 0), Some(3))
  }

  test("Type: Grid -> addDie adds multiple dice to the same column in order") {
    val grid = emptyGrid.addDie(0, 2).addDie(0, 5)
    assertEquals(grid.getValue(0, 0), Some(2))
    assertEquals(grid.getValue(1, 0), Some(5))
  }

  test("Type: Grid -> addDie throws exception when column is full") {
    val fullGrid = (0 until 3).foldLeft(emptyGrid)((g, _) => g.addDie(0, 1))
    intercept[IllegalMoveException] {
      fullGrid.addDie(0, 2)
    }
  }

  test("Type: Grid -> remove removes a die from a specified position") {
    val grid = emptyGrid.addDie(0, 4).addDie(1, 6).addDie(2,2).addDie(0,3).addDie(1,4)
    val updatedGrid = grid.remove(0, 0).remove(1,0)
    assertEquals(updatedGrid.getValue(0, 0), None)
    assertEquals(updatedGrid.getValue(1, 0), None)    // Make sure only specific cell is removed
    assertEquals(updatedGrid.getValue(1, 1), Some(4))
  }

  test("Type: Grid -> addDie throws exception when adding to an invalid column (-1)") {
    intercept[IllegalArgumentException] {
      emptyGrid.addDie(-1, 3)
    }
  }

  test("Type: Grid -> addDie throws exception when adding to an invalid column (3)") {
    intercept[IllegalArgumentException] {
      emptyGrid.addDie(3, 3)
    }
  }

  test("Type: Grid -> cascade returns an empty Grid if input is an empty Grid - returns a success."): 
    assertEquals(Grid.empty.cascadeValues,Grid.empty)
    

  test("Type: Grid -> cascade, doesn't change if not necessary - returns a success."): 
    val gridt = Grid(Map(
      (0, 0) -> 1,
      (2, 0) -> 2
    ))
    val gridC = Grid(Map(
      (0, 0) -> 1,
      (1, 0) -> 2,
    ))
    assertEquals(gridt.cascadeValues,gridC) 

  test("Typ: Grid -> cascade, gives expected behaviour - returns a success."): 
    val gridt = Grid(Map(
      (0, 0) -> 1, (0, 2) -> 3,
                   (1, 1) -> 4, 
      (2, 0) -> 2, 
    ))
    val gridC = Grid(Map(
      (0, 0) -> 1, (1, 0) -> 2, 
      (0, 1) -> 4, 
      (0, 2) -> 3, 
    ))
    assertEquals(gridt.cascadeValues,gridC) 

  
  test("Typ: Grid -> cascade, doesn't change if not necessary - returns a success."): 
    val gridt = Grid(Map(
      (1, 0) -> 5,
      (2, 0) -> 6
    ))
    val gridC = Grid(Map(
      (0, 0) -> 5,
      (1, 0) -> 6,
    ))
    assertEquals(gridt.cascadeValues,gridC) 
  
  test("Typ: Grid -> cascade, one value per collumn - returns a success."): 
    val gridt = Grid(Map(
      (0, 1) -> 8, 
      (1, 0) -> 3, (1, 2) -> 9
    ))
    val gridC = Grid(Map(
      (0, 0) -> 3,
      (0, 1) -> 8, 
      (0, 2) -> 9, 
    ))
    assertEquals(gridt.cascadeValues,gridC) 

  // Test: Retrieving dice value
  test("Type: Grid -> getValue retrieves None for empty position") {
    assertEquals(emptyGrid.getValue(1, 1), None)
  }

  test("Type: Grid -> getValue retrieves Some(die) for a non-empty position") {
    val grid = emptyGrid.addDie(0, 4)
    assertEquals(grid.getValue(0, 0), Some(4))
  }

  // Test: Removing from an invalid position
  test("Type: Grid -> remove throws exception when removing from an invalid position (-1, 0)") {
    intercept[IllegalArgumentException] {
      emptyGrid.remove(-1, 0)
    }
  }

  test("Type: Grid -> remove throws exception when removing from an invalid position (3, 0)") {
    intercept[IllegalArgumentException] {
      emptyGrid.remove(3, 0)
    }
  }

  // Test: Board full
  test("Type: Grid -> isFull returns true for a full board") {
    val fullGrid = (0 until 3).foldLeft(emptyGrid) { (grid, col) =>
      (0 until 3).foldLeft(grid) { (g, row) => g.addDie(col, 1) }
    }
    assert(fullGrid.isFull)
  }

  test("Type: Grid -> isFull returns false for a non-full board") {
    val grid = emptyGrid.addDie(0, 1).addDie(1, 2)
    assert(!grid.isFull)
  }

  // Test: Adding dice to multiple columns
  test("Type: Grid -> addDie adds dice correctly to multiple columns") {
    val grid = emptyGrid.addDie(0, 1).addDie(1, 2).addDie(2, 3)
    assertEquals(grid.getValue(0, 0), Some(1))
    assertEquals(grid.getValue(0, 1), Some(2))
    assertEquals(grid.getValue(0, 2), Some(3))
  }

  // Test: Replacing a die in the same cell
  test("Type: Grid -> addDie replaces a die in the same cell") {
    val grid = emptyGrid.addDie(0, 1).remove(0, 0).addDie(0, 5)
    assertEquals(grid.getValue(0, 0), Some(5))
  }

  // Test: Ensure bounds check throws exceptions correctly
  test("Type: Grid -> checkBounds throws exception for out-of-bounds rows or columns") {
    intercept[IllegalArgumentException] {
      emptyGrid.addDie(-1, 1)
    }
  }
  // Helper Methods and Constants
  val emptyBoard: BoardView = Grid.empty
  val sampleDice: DiceView = (3, 5)
  val defaultScores: Map[UserId, Int] = Map("Player1" -> 10, "Player2" -> 20)

  // Test: PhaseView functionality
  test("Type: PhaseView enum covers all possible phases") {
    val phases = Set(PhaseView.SetUp, PhaseView.Playing, PhaseView.RoundOver, PhaseView.GameOver)
    assertEquals(phases.size, 4)
  }

  
class WireTest extends WebappSuite[Event, State, View] :

  test("Wire: I want to run this test inside WireTest."):
    assertEquals(1,2)

  // Dummy StateMachine for testing (replace with actual implementation if needed)
  override val sm  = new Logic() 

  test("Wire: decode(encode(event)) should be identity for Event") {
    val events = Seq(
      Event.PlaceDice(2),
      Event.Ready,
      Event.Reset
    )
    events.foreach { event =>
      val roundTripEvent = event.testEventWire
      assertEquals(roundTripEvent, event, s"Failed for event: $event")
    }
  }

  test("Wire: Invalid Event decoding should fail") {
    val invalidJson = ujson.Obj("type" -> ujson.Str("UnknownEvent"))
    val failure = sm.wire.eventFormat.decode(invalidJson)

    assert(failure.isFailure, "Expected decoding to fail for invalid event")
    assert(failure.failed.get.isInstanceOf[DecodingException])
  }

  test("Wire: Decode invalid event (empty JSON)") {
    val result = Wire.eventFormat.decode(Obj())
    assert(result.isFailure, "Decoding should fail for empty JSON")
  }

  test("Wire: All View decode(encode()) should be identity"):
    val allViews = Seq(
      View(PhaseView.SetUp), 
      View(PhaseView.Playing(playerDefault,playerDefault)), 
      View(PhaseView.RoundOver((1,2))),
      View(PhaseView.GameOver((1,2)))
    )
    allViews.foreach(each => 
      val roundTrip = each.testViewWire
      assertEquals(roundTrip, each, s"Failed for event: $each")
    )

  test("Wire: Invalid View decoding should fail") {
    val invalidJson = ujson.Obj(
      "phaseView" -> ujson.Obj("phase" -> ujson.Str("InvalidPhase"))
    )
    val failure = sm.wire.viewFormat.decode(invalidJson)

    assert(failure.isFailure, "Expected decoding to fail for invalid view")
  }

  test("Wire: View has unknown event type during decoding") {
    val js = Obj("type" -> Str("UnknownType"))
    val result = Wire.eventFormat.decode(js)
    assert(result.isFailure, "Decoding should fail for an unknown event type")
    result match {
      case Failure(e: DecodingException) =>
        assert(true, "Expected decoding to fail for invalid view")
      case _ => fail("Expected a DecodingException")
    }
  }


class LogicTest extends WebappSuite[Event, State, View] :
  val sm = Logic()
  val logic = Logic()

  def randomBetween[T](value1: T, value2: T): T =
    if (Random.nextBoolean()) value1 else value2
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
    (2, 0) -> 2
  ))


  val player1 = Player("player1", "default", grid1, (1, 2), roundsWon = 2) // score 10
  val player2 = Player("player2", "default", grid2, (3, 4), roundsWon = 1) // score 17
  val player3 = Player("player3", "default", grid3, (5, 6), roundsWon = 1) // score 16
  val player6 = Player("player4", "default", grid6, (5, 6), roundsWon = 4) // score 17
  val player7 = Player("player4", "default", grid7, (5, 6), roundsWon = 4) // score 17

  test(" I am within LogicTest and I wish to test it."):
    assertEquals(1,1)

  // score decision
  test("Logic: calculateRoundWinner: should return the player with the highest score") :
    val players = List(player1, player3)
    val winner = logic.calculateRoundWinner(players)
    assertEquals(winner, Some(player3)) // Player2 has a higher score
  

  test("Logic: calculateRoundWinner: should return None in case of a tie") :
    val players = List(player2, player6)
    val winner = logic.calculateRoundWinner(players)
    assertEquals(winner, None) // Both have the same score

  // rounds won decision
  test("Logic: calculateGameWinner: should return the player with the highest roundsWon accounting for the last round - clear margin.") :
    val players = List(player1, player6)
    val winner = logic.calculateGameWinner(players)
    assertEquals(winner, Some(player6)) 
  
  
  test("Logic: calculateGameWinner: should return None if the last round has made an equalizer.") :
    val players = List(player7, player6.copy(id = "player5"))
    val winner = logic.calculateGameWinner(players)
    assertEquals(winner, None) // Both have the same roundsWon at the end of the round
  
  test("Logic: calculateGameWinner: should return the player with the highest roundsWon accounting for the last round - out of equalizer."):
    val players = List(player1, player2)
    val winner = logic.calculateGameWinner(players)
    assertEquals(winner, Some(player1)) // Both have the same roundsWon at the end of the round
    
// stateWithNewBoards
  test("Logic: stateWithNewBoards: should everything the same, just the players with empty boards."):
    val players = List(player1, player2)
    val playersEmptyState = State(
      List(
      Player("player1", "default", Grid.empty, (1, 2), roundsWon = 2),
      Player("player2", "default", Grid.empty, (3, 4), roundsWon = 1)
      ),
      Some(3),
      Phase.Playing
    )
    val playersEmptied = logic.stateWithNewBoards(
      State(players,Some(3),Phase.Playing)
    )
    assertEquals(playersEmptyState,playersEmptied)

// deleteDice 
  test("Logic: deleteDice: deletes an opponents dice from his map - only one present."):
      val playerWithDeletedDice = logic.deleteDice(player1,player1.board,2,4)
      val boardWithout = player1.board.cells - ((1, 2))
      assertEquals(Grid(boardWithout), playerWithDeletedDice)

  test("Logic: deleteDice: deletes an opponents dice from his map - multiple present."):
      val playerWithDeletedDice = logic.deleteDice(player7,player7.board,0,4)
      val boardWithout = Grid(Map((0,1) -> 2, (0,0) -> 2, (0,2) -> 6))
      assertEquals(boardWithout, playerWithDeletedDice)
  

// init 
  test("Logic: init: intialization of the game should fail if there are less than 2 players - return an Exception "): 
    intercept[IllegalArgumentException]{
      logic.init(Seq("Cyriac"))
    }

  test("Logic: init: intialization of the game should fail if there are more than 2 players - return an Exception "): 
    intercept[IllegalArgumentException]{
      logic.init(Seq("Cyriac","Leonard","Georg"))
    }

  test("Logic: init: intialization of the game should fail if there are less than 2 players/None - return an Exception "): 
    intercept[IllegalArgumentException]{
      logic.init(Seq())
    }
  
// transition 
  test("Logic: SetUp Phase - One of the two players presses ready."): 
    val state= State( 
      players = List(player1.copy(board = Grid.empty), player2.copy(board = Grid.empty)),
      maxRound = Some(3), 
      phase = Phase.SetUp
    )
    val event = Event.Ready
    val playingState = State(
      state.players,
      Some(3), 
      Phase.SetUp
    )
    val result= logic.transition(state)(randomBetween(state.players.head, state.players.tail.head).id, event)

    result match
      case Failure(exception) => fail(f"$exception")
      case Success(value) => value.head match
        case Action.Alert(msg) => fail("We had an alert")
        case Action.Pause(durationMs) => fail("We had a Pause")
        case Action.Render(st) => assertEquals(Phase.Playing, st.phase)
      
    

  test("Logic: Playing Phase - Place Dice") :
    val state = State(
      players = List(player1.copy(board = Grid.empty), player2.copy(board = Grid.empty)),
      maxRound = Some(3),
      phase = Phase.Playing
    )
    val event = Event.PlaceDice(1) // Player places a dice at row 1, column 1
    val playingState = State(
      state.players,
      Some(3), 
      Phase.Playing
    )

    val result = logic.transition(playingState)(userId = state.players.head.id, event)
    result match
      case Failure(exception) => fail(f"$exception")
      case Success(value) => 
        val nbrOfActi = (value.length == 1)
        val renderingCorrect = 
          value.head match
            case Action.Alert(msg) => false 
            case Action.Pause(durationMs) => false
            case Action.Render(st) => 
              val playerThatPlayed = st.players.find(p => p.id == state.players.head.id) match
                case None => fail("Player disappeared")
                case Some(value) => value
              assertEquals(playerThatPlayed.id, "player1")
              assertEquals(playerThatPlayed.board.cells, Grid.empty.cells + ((0,1)->1))
              assert(playerThatPlayed.dice._2 < 7 && playerThatPlayed.dice._2 > 0 )

          
  test("Logic: Phase Playing: Rounds increment."): 
    val gridFull: Grid = Grid(Map( // 17
      (0, 0) -> 4,
      (1, 0) -> 4,
      (2, 0) -> 4,
      (0, 1) -> 2, 
      (1, 1) -> 4,
      (2, 1) -> 4,
      (0, 2) -> 6,
      (1, 2) -> 2
    ))
    val player8 = Player("playerfull","default",gridFull,(4,1),0)
    val player7 = Player("player7","default",Grid.empty,(2,1),0)
    val state = State(List(player8,player7), Some(3), Phase.Playing)
    val event = Event.PlaceDice(2)
    val result = logic.transition(state)("playerfull",event)
    result match
      case Failure(exception) => fail(f"$exception")
      case Success(value) => 
        val nbrOfActi = (value.length == 1)
        val renderingCorrect = 
          value.head match
            case Action.Alert(msg) => false
            case Action.Pause(durationMs) => false
            case Action.Render(st) => 
              assertEquals(st.phase, Phase.RoundOver)
              val playerThatPlayed = st.players.find(p => p.id == "playerfull") match
                case None => fail("Playerfull disappeared")
                case Some(value) => value
              assertEquals(playerThatPlayed.roundsWon , 1)

  test("Logic: Phase Playing-> event Reset while game is not finished, goes to GameOver second Reset makes go to SetUp."): 
    val players = List(player1, player3)
    val state = State(players, Some(3), Phase.Playing)
    val event = Event.Reset
    val result1 = logic.transition(state)(player1.id,event)
                     
    val res1 = result1 match
      case Failure(exception) => fail(f"$exception")
      case Success(value) => value.head match
        case Action.Alert(msg) => fail("We had an alert")
        case Action.Pause(durationMs) => fail("We had a Pause")
        case Action.Render(st) => st

    val result2 = logic.transition(res1)(player1.id,event)

    val res2 = result2 match
      case Failure(exception) => fail(f"$exception")
      case Success(value) => value.head match
        case Action.Alert(msg) => fail("We had an alert")
        case Action.Pause(durationMs) => fail("We had a Pause")
        case Action.Render(st) => st
    assertEquals(res1.phase, Phase.GameOver)
    assertEquals(res2.phase, Phase.SetUp)
    assert(res2.players.forall(p => p.board == Grid.empty))
    
  test("Logic: Phase Playing: Transition to RoundOver.") : 
    val gridFull: Grid = Grid(Map( // 17
      (0, 0) -> 4,
      (1, 0) -> 4,
      (2, 0) -> 4,
      (0, 1) -> 2, 
      (1, 1) -> 4,
      (2, 1) -> 4,
      (0, 2) -> 6,
      (1, 2) -> 2
    ))
    val player8 = Player("playerfull","default",gridFull,(4,1),1)
    val player7 = Player("player7","default",Grid.empty,(2,1),0)
    val state = State(List(player8,player7), Some(3), Phase.Playing)
    val event = Event.PlaceDice(2)
    val result = logic.transition(state)("playerfull",event)
    result match
      case Failure(exception) => fail(f"$exception")
      case Success(value) => 
        val nbrOfActi = (value.length == 1)
        val renderingCorrect = 
          value.head match
            case Action.Alert(msg) => false
            case Action.Pause(durationMs) => false
            case Action.Render(st) => 
              assertEquals(st.phase, Phase.RoundOver)
    
    test("Logic: Phase RoundOver -> transitions to whatever event to Playing with initial values."):
      val players = List(player1, player3)
      val state = State(players, Some(3), Phase.Playing)
  
  test("Logic: Phase GameOver, Event Reset"): 
    val gridFull: Grid = Grid(Map( // 17
      (0, 0) -> 4,
      (1, 0) -> 4,
      (2, 0) -> 4,
      (0, 1) -> 2, 
      (1, 1) -> 4,
      (2, 1) -> 4,
      (0, 2) -> 6,
      (1, 2) -> 2
    ))
    val player8 = Player("playerfull","default",gridFull,(4,1),1)
    val player7 = Player("player7","default",Grid.empty,(2,1),0)
    val state = State(List(player8,player7), Some(3), Phase.GameOver)
    val event = Event.Reset
    val result = logic.transition(state)("playerfull",event)
    result match
      case Failure(exception) => fail(f"$exception")
      case Success(value) => 
        val nbrOfActi = (value.length == 1)
        val renderingCorrect = 
          value.head match
            case Action.Alert(msg) => fail("we are in msg")
            case Action.Pause(durationMs) => fail("we are in durationMs")
            case Action.Render(st) => 
              assertEquals(st.phase, Phase.SetUp)
              for player <- st.players do
                assertEquals(player.board , Grid.empty)
                assertEquals(player.roundsWon, 0)


          
    


              
          
    
    





          


              
            
    

