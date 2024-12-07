package apps
package knucklebones

import apps.knucklebones.*
import cs214.webapp.*
import cs214.webapp.Action
import cs214.webapp.DecodingException
import cs214.webapp.utils.WebappSuite
import ujson.Value
import scala.util.{Failure, Success}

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

// EVENT UNIT-Testing
// PlaceDice   
  test("Initialization of Event elements -> case: Event.PlaceDice(row = 2, col = 3) >> returns error: Not inside boundaries."):
    intercept[IllegalMoveException] {
      Event.PlaceDice(row = 2, col = 3)               // Needs to throws an IllegalMoveException
    }    

  test("Initialization of Event elements -> case: Event.PlaceDice(row = -1, col = 0) >> returns an Exception."):
    intercept[IllegalMoveException] { 
      Event.PlaceDice(row = 2, col = 3)               // Needs to throws an IllegalMoveException
    }
  

  test("Initialization of Event elements -> case: Event.PlaceDice(row = 1, col = 1) >> returns a success."):
    val event = Event.PlaceDice(row = 1, col = 1)
    event match 
      case Event.PlaceDice(row, col) =>
        assertEquals(row, 1)
        assertEquals(col, 1)
      case _ => fail("Event did not match PlaceDice(1,1).")
    
  

  test("Initialization of Event elements -> case: Event.PlaceDice(row = 0, col = 0) >> returns a success."):
    val event = Event.PlaceDice(row = 0, col = 0)
    event match
      case Event.PlaceDice(row, col) =>
          assertEquals(row, 0)
          assertEquals(col, 0)
      case _ => fail("Event did not match PlaceDice(0,0).")
  

// SelectSkin
  test("Initialization of Event elements -> case: SelectSkin(default) >> returns a success."): 
    val dice = Event.SelectSkin("default")
      dice match
        case Event.SelectSkin(skin) => assertEquals(skin, "default")
        case _ => fail("Event did not set up SelectSkin(default).")
  
  test("Initialization of Event elements -> case: SelectSkin(wood) >> returns a success."): 
    val dice = Event.SelectSkin("wood")
      dice match
        case Event.SelectSkin(skin) => assertEquals(skin, "wood")
        case _ => fail("Event did not set up SelectSkin(wood).")
  
  test("Initialization of Event elements -> case: SelectSkin(gold) >> returns a success."): 
    val dice = Event.SelectSkin("gold")
      dice match
        case Event.SelectSkin(skin) => assertEquals(skin, "gold")
        case _ => fail("Event did not set up SelectSkin(gold).")

  test("Initialization of Event elements -> case: SelectSkin(gem) >> returns a success."): 
    val dice = Event.SelectSkin("gem")
      dice match
        case Event.SelectSkin(skin) => assertEquals(skin, "gem")
        case _ => fail("Event did not set up SelectSkin(gem).")
  
  test("Initialization of Event elements -> case: Event.SelectSkin(silver)  >> returns a succes - dice set to default."):
    val dice = Event.SelectSkin("silver") 
      dice match
        case Event.SelectSkin(skin) =>
          assertEquals(skin , "default")
        case _ => fail("Event did not use default set up SelectSkin(default).")


  test("Initialization of Event elements -> case: Event.SelectSkin() - emtpy string >> returns a succes - dice set to default."):
    val dice = Event.SelectSkin("") 
      dice match
        case Event.SelectSkin(skin) =>
          assertEquals(skin , "default")
        case _ => fail("Event did not use default set up SelectSkin(default).")

// ChooseRounds
  test("Initialization of Event elements -> case: Event.ChooseRounds(3) >> returns a success."):
    val rounds = Event.ChooseRounds(3)
      rounds match
        case Event.ChooseRounds(rounds) => 
          assertEquals(rounds , 3)
        case _ =>
    
  test("Initialization of Event elements -> case: Event.ChooseRounds(-2) >> returns an Exception."):
    intercept[IllegalMoveException] { 
      Event.ChooseRounds(-1)               // Needs to throws an IllegalMoveException
    }

  test("Initialization of Event elements -> case: Event.ChooseRounds(0) >> returns an Exception."):
    intercept[IllegalMoveException] { 
      Event.ChooseRounds(-1)               // Needs to throws an IllegalMoveException
    }

// Ready
  test("Initialization of Event elements -> case: Event.Ready >> returns a success."):
    val ready = Event.Ready
      ready match
        case Event.Ready => assert(true)
        case _ => fail("Player should be ready.")

// Reset    
  test("Initialization of Event elements -> case: Event.Reset >> returns a success."):
    val reset = Event.Reset
      reset match
        case Event.Reset => assert(true)
        case _ => fail("Player should be reset.")

// PHASE UNIT-Testing


  test(("Initialization of Phase elements -> case: Phase.SetUp >> returns a success.")): 
    val setUp = Phase.SetUp
    setUp match
      case Phase.SetUp => assert(true)
      case _           => fail("Phase should be setUp.")

  test(("Initialization of Phase elements -> case: Phase.Playing >> returns a success.")): 
    val playing = Phase.Playing
    playing match
      case Phase.Playing => assert(true)
      case _           => fail("Phase should be playing.")

  test(("Initialization of Phase elements -> case: Phase.RoundOver >> returns a success.")): 
    val roundOver = Phase.RoundOver
    roundOver match
      case Phase.RoundOver => assert(true)
      case _           => fail("Phase should be playing.")   

  test(("Initialization of Phase elements -> case: Phase.GameOver >> returns a success.")): 
    val gameOver = Phase.GameOver
    gameOver match
      case Phase.GameOver => assert(true)
      case _           => fail("Phase should be playing.")   


// STATE UNIT-Testing
  test("Initialization of State class -> case: Empty List of players >> returns an Exception."):
    intercept[IllegalMoveException] {
      val state = State(List.empty,Some(3),Phase.Playing)
    } 
  
  test("Initialization of State class -> case: List of 1 player >> returns an Exception."):
    val onePlayer : List[Player] = List(Player("1","wood",gridDefault,(2,2),2)) 
    intercept[IllegalMoveException] {
      val state = State(onePlayer,Some(3),Phase.Playing)
    } 

  test("Initialization of State class -> case: List of 2 players >> returns a successs."):
    val twoPlayer : List[Player] = List(playerDefault,playerDefault) 
    val state = State(twoPlayer,Some(3),Phase.GameOver)
    state match
      case State(players, maxRound, phase) => assertEquals(players.length, 2)

  test("Initialization of State class -> case: List of 5 players >> returns an Exception."):
    val twoPlayer : List[Player] = List(playerDefault,playerDefault) 
    val state = State(twoPlayer,Some(3),Phase.GameOver)
    state match
      case State(players, maxRound, phase) => assertEquals(players.length, 2)

  test("Initialization of State class -> case: List of 2 players but 0 games>> returns an Exception."):
      val twoPlayer: List[Player] = List(playerDefault, playerDefault)
      intercept[IllegalMoveException] {
        State(twoPlayer, Some(0), Phase.GameOver)
      }

  test("Initialization of State class -> case: List of 2 players but negative -> -3 games>> returns an Exception."):
      val twoPlayer: List[Player] = List(playerDefault, playerDefault)
      intercept[IllegalMoveException] {
        State(twoPlayer, Some(-3), Phase.GameOver)
      }

// PLAYER UNIT-Testing
  test("Initialization of Player class -> case: roundsWon is negative -> -3 games >> returns an Exception."): 
    intercept[IllegalMoveException] {
        Player("1","wood",gridDefault,(3,3),-3)
      }
  
  test("Initialization of Player class -> case: roundsWon is positive >> returns a success."):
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
  
  test("Testing of score method of Player class -> list should return 29."): 
    val list = List(1,5,0,3,2,3,4,6,2)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,29)
  
  test("Testing of score method of Player class only 1 -> list should return 0."): 
    val list = List(1,1,1,1,1,1,1,1,1)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,3)

  test("Testing of score method of Player class -> list should return 75."): 
    val list = List(1,0,0,2,5,3,4,4,4)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,75)
  
  test("Testing of score method of Player class -> list should return 61."): 
    val list = List(4,4,0,1,1,3,5,6,6)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,61)
  
  test("Testing of newDice method of Player class -> should generate a randomn number between 1 and 6."):
    val newD = playerDefault.newDice._2  
    assert( newD < 7 && 0 < newD )
  
// GRID - UNIT-Testing

  val emptyGrid: Grid = Grid.empty

  test("Grid -> addDie adds a die to an empty column") {
    val updatedGrid = emptyGrid.addDie(0, 3) // Add die with value 3 to column 0
    assertEquals(updatedGrid.getValue(0, 0), Some(3))
  }

  test("Grid -> addDie adds multiple dice to the same column in order") {
    val grid = emptyGrid.addDie(0, 2).addDie(0, 5)
    assertEquals(grid.getValue(0, 0), Some(2))
    assertEquals(grid.getValue(1, 0), Some(5))
  }

  test("Grid -> addDie throws exception when column is full") {
    val fullGrid = (0 until 3).foldLeft(emptyGrid)((g, _) => g.addDie(0, 1))
    intercept[IllegalMoveException] {
      fullGrid.addDie(0, 2)
    }
  }

  test("Grid -> remove removes a die from a specified position") {
    val grid = emptyGrid.addDie(0, 4).addDie(1, 6).addDie(2,2).addDie(0,3).addDie(1,4)
    val updatedGrid = grid.remove(0, 0).remove(1,0)
    assertEquals(updatedGrid.getValue(0, 0), None)
    assertEquals(updatedGrid.getValue(1, 0), None)    // Make sure only specific cell is removed
    assertEquals(updatedGrid.getValue(1, 1), Some(4))
  }

  test("Grid -> addDie throws exception when adding to an invalid column (-1)") {
    intercept[IllegalArgumentException] {
      emptyGrid.addDie(-1, 3)
    }
  }

  test("Grid -> addDie throws exception when adding to an invalid column (3)") {
    intercept[IllegalArgumentException] {
      emptyGrid.addDie(3, 3)
    }
  }

  // Test: Retrieving dice value
  test("Grid -> getValue retrieves None for empty position") {
    assertEquals(emptyGrid.getValue(1, 1), None)
  }

  test("Grid -> getValue retrieves Some(die) for a non-empty position") {
    val grid = emptyGrid.addDie(0, 4)
    assertEquals(grid.getValue(0, 0), Some(4))
  }

  // Test: Removing from an invalid position
  test("Grid -> remove throws exception when removing from an invalid position (-1, 0)") {
    intercept[IllegalArgumentException] {
      emptyGrid.remove(-1, 0)
    }
  }

  test("Grid -> remove throws exception when removing from an invalid position (3, 0)") {
    intercept[IllegalArgumentException] {
      emptyGrid.remove(3, 0)
    }
  }

  // Test: Board full
  test("Grid -> isFull returns true for a full board") {
    val fullGrid = (0 until 3).foldLeft(emptyGrid) { (grid, col) =>
      (0 until 3).foldLeft(grid) { (g, row) => g.addDie(col, 1) }
    }
    assert(fullGrid.isFull)
  }

  test("Grid -> isFull returns false for a non-full board") {
    val grid = emptyGrid.addDie(0, 1).addDie(1, 2)
    assert(!grid.isFull)
  }

  // Test: Adding dice to multiple columns
  test("Grid -> addDie adds dice correctly to multiple columns") {
    val grid = emptyGrid.addDie(0, 1).addDie(1, 2).addDie(2, 3)
    assertEquals(grid.getValue(0, 0), Some(1))
    assertEquals(grid.getValue(0, 1), Some(2))
    assertEquals(grid.getValue(0, 2), Some(3))
  }

  // Test: Replacing a die in the same cell
  test("Grid -> addDie replaces a die in the same cell") {
    val grid = emptyGrid.addDie(0, 1).remove(0, 0).addDie(0, 5)
    assertEquals(grid.getValue(0, 0), Some(5))
  }

  // Test: Ensure bounds check throws exceptions correctly
  test("Grid -> checkBounds throws exception for out-of-bounds rows or columns") {
    intercept[IllegalArgumentException] {
      emptyGrid.addDie(-1, 1)
    }
    intercept[IllegalArgumentException] {
      emptyGrid.addDie(0, 3)
    }
  }
  // Helper Methods and Constants
  val emptyBoard: BoardView = Array.fill(3, 3)(0)
  val sampleDice: DiceView = (3, Some(5))
  val defaultScores: Map[UserId, Int] = Map("Player1" -> 10, "Player2" -> 20)

  // Test: PhaseView functionality
  test("PhaseView enum covers all possible phases") {
    val phases = Set(PhaseView.SetUp, PhaseView.Playing, PhaseView.RoundOver, PhaseView.GameOver)
    assertEquals(phases.size, 4)
  }

  // Test: Creating a StateView object
  test("StateView -> Correct creation with valid parameters") {
    val stateView = StateView(
      phaseView = PhaseView.Playing,
      currentPlayer = "Player1",
      board = Map("Player1" -> emptyBoard, "Player2" -> emptyBoard),
      scores = defaultScores,
      players = List("Player1", "Player2"),
      dice = sampleDice,
      maxRounds = 5
    )
    assertEquals(stateView.phaseView, PhaseView.Playing)
    assertEquals(stateView.currentPlayer, "Player1")
    assertEquals(stateView.board.size, 2)
    assertEquals(stateView.scores, defaultScores)
    assertEquals(stateView.players, List("Player1", "Player2"))
    assertEquals(stateView.dice, sampleDice)
    assertEquals(stateView.maxRounds, 5)
  }

  // Test: Invalid StateView parameters
  test("StateView -> Throws exception for negative maxRounds") {
    intercept[IllegalArgumentException] {
      StateView(
        phaseView = PhaseView.SetUp,
        currentPlayer = "Player1",
        board = Map("Player1" -> emptyBoard, "Player2" -> emptyBoard),
        scores = defaultScores,
        players = List("Player1", "Player2"),
        dice = sampleDice,
        maxRounds = -1
      )
    }
  }

  // Test: Invalid board with mismatched players
  test("StateView -> Throws exception for board with missing player keys") {
    intercept[IllegalArgumentException] {
      StateView(
        phaseView = PhaseView.Playing,
        currentPlayer = "Player1",
        board = Map("Player1" -> emptyBoard), // Missing Player2
        scores = defaultScores,
        players = List("Player1", "Player2"),
        dice = sampleDice,
        maxRounds = 5
      )
    }
  }

  
class WireTest extends WebappSuite[Event, State, View] :

  test("I want to run this test inside WireTest."):
    assertEquals(1,2)

  // Dummy StateMachine for testing (replace with actual implementation if needed)
  override val sm  = new Logic() 

  test("decode(encode(event)) should be identity for Event") {
    val events = Seq(
      Event.PlaceDice(1, 2),
      Event.SelectSkin("wood"),
      Event.ChooseRounds(3),
      Event.Ready,
      Event.Reset
    )

    events.foreach { event =>
      val roundTripEvent = event.testEventWire
      assertEquals(roundTripEvent, event, s"Failed for event: $event")
    }
  }

  test("decode(encode(view)) should be identity for View") {
    val views = Seq(
      View(PhaseView.SetUp),
      View(PhaseView.Playing),
      View(PhaseView.RoundOver),
      View(PhaseView.GameOver)
    )

    views.foreach { view =>
      val roundTripView = view.testViewWire
      assertEquals(roundTripView, view, s"Failed for view: $view")
    }
  }

  test("Invalid Event decoding should fail") {
    val invalidJson = ujson.Obj("type" -> ujson.Str("UnknownEvent"))
    val failure = sm.wire.eventFormat.decode(invalidJson)

    assert(failure.isFailure, "Expected decoding to fail for invalid event")
    assert(failure.failed.get.isInstanceOf[DecodingException])
  }

  test("Invalid View decoding should fail") {
    val invalidJson = ujson.Obj(
      "phaseView" -> ujson.Obj("phase" -> ujson.Str("InvalidPhase"))
    )
    val failure = sm.wire.viewFormat.decode(invalidJson)

    assert(failure.isFailure, "Expected decoding to fail for invalid view")
    assert(failure.failed.get.isInstanceOf[DecodingException])
  }

