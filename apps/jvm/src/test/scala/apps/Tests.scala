package apps
package knucklebones

import apps.knucklebones.*
import cs214.webapp.*
import cs214.webapp.Action
import cs214.webapp.utils.WebappSuite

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
/*
case class Player(
    id       : UserId,        // Unique player id (Player 1 or Player 2)
    diceSkin : String,        // Chosen dice skin number
    board    : Grid,
    dice     : (Dice,Dice),   // Player's current dice roll (to be played immediately, visible) and the next one (invisible)
    roundsWon: Int            // How many rounds has the player
) {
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
*/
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
  
  test("Testing of score method of Player Class -> list should return 29."): 
    val list = List(1,5,0,3,2,3,4,6,2)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,29)
  
  test("Testing of score method of Player Class only 1 -> list should return 0."): 
    val list = List(1,1,1,1,1,1,1,1,1)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,3)

  test("Testing of score method of Player Class -> list should return 75."): 
    val list = List(1,0,0,2,5,3,4,4,4)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,75)
  
  test("Testing of score method of Player Class -> list should return 61."): 
    val list = List(4,4,0,1,1,3,5,6,6)
    val board = boardMaker(list) 
    assertEquals(Player("1","default",board,(3,3),3).score,61)
  
    
    
    



class WireTest extends WebappSuite[Event, State, View] :
  val sm = Logic()

  test("I want to run this test inside WireTest."):
    assertEquals(1,2)


