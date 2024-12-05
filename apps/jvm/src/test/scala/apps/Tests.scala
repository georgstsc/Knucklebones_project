package apps

import apps.knucklebones.*
import cs214.webapp.*
import cs214.webapp.Action
import cs214.webapp.utils.WebappSuite

class TypeTest extends WebappSuite[Event, State, View] :
  val sm = Logic()

  test("I want to run this test inside TypeTest."):
    assertEquals(1,2)

  /* wire.scala Testing 
    *  -> eventFormat & viewFormat
    *  Both have a encode and decode function 
    *  eventFormat 
    */ 

  /* type.scala Testing 
    *  -> Event & Phase & State & Player & Grid & PhaseView
    */ 
// -------------------TYPES------------------------------
// EVENT UNIT-Testing
// PlaceDice   
  test("Initialization of Event elements -> case: Event.PlaceDice(row = 2, col = 3) >> returns error: Not inside boundaries."):
    val exception = intercept[IllegalMoveException] {
      Event.PlaceDice(row = 2, col = 3)               // Needs to throws an IllegalMoveException
    }
    assert(exception.getMessage.contains("Not inside boundaries."))
    

  test("Initialization of Event elements -> case: Event.PlaceDice(row = -1, col = 0) >> returns an Exception."):
    val exception = intercept[IllegalMoveException] { 
      Event.PlaceDice(row = 2, col = 3)               // Needs to throws an IllegalMoveException
    }
    assert(exception.getMessage.contains("Not inside boundaries."))
  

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
    val exception = intercept[IllegalMoveException] { 
      Event.ChooseRounds(-1)               // Needs to throws an IllegalMoveException
    }
    assert(exception.getMessage.contains("You need to play at least 1 game."))

  test("Initialization of Event elements -> case: Event.ChooseRounds(0) >> returns an Exception."):
    val exception = intercept[IllegalMoveException] { 
      Event.ChooseRounds(-1)               // Needs to throws an IllegalMoveException
    }
    assert(exception.getMessage.contains("You need to play at least 1 game."))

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

/*
enum Phase: 
    case SetUp                                    // Players are setting up the game (choosing skins, rounds to be played...)
    case Playing(currentPlayer: Player)           // Players are playing the game
    case RoundOver(scores: Map[Player, Int])      // A player has filled their 3x3 frgrid and the roudn is over
    case GameOver(finalScores: Map[Player, Int])  // Players have played enough rounds to declare a winner or have chosen to reset the game
 */

// SetUp
  test("Initialization of Phase elements -> case: Phase.SetUp >> returns a success."):
    val settingUp = Phase.SetUp
    settingUp match
      case Phase.SetUp => assert(true)
      case _ => fail("We wish to SetUp.")
    
// Playing
  val possiblePLayers : Vector[Player]= Vector(
                                          Player("001": UserId,"default",4,3,0),
                                          Player("002","gold",1,2,1),
                                          Player("003","gem",6,6,0)
                                          )
  val playingPlayer : Vector[Player] = Vector(Player("001": UserId,"default",4,3,0),
                                          Player("002","gold",1,2,1))

  // check that the player is allowed to play                                        
  for each <- possiblePLayers do 
    playingPlayer.find(p => p.id == each.id) match
      // If he is not inside the list of possible playing candidates check there is an Exception thrown
      case None => 
        val currentID = each.id
        test(f"Initialization of Phase elements -> case: Phase.Playing(Player: $each) - should not be playing in this game >> returns an Exception."):
          val exception = intercept[IllegalMoveException] { 
            Phase.Playing(each)               // Needs to throws an IllegalMoveException
          }
          assert(exception.getMessage.contains("This player is not allowed to play."))

      // If he is inside the list of possible playing candidates check the initialization is correct
      case Some(value) =>
        test(f"Initialization of Phase elements -> case: Phase.Playing(Player: $each) >> returns a success."):
          val currentID = Phase.Playing(each)   
          currentID match
            case Phase.Playing(currentPlayer) => assertEquals(currentPlayer,value)
            case _ => fail("Phase.Playing did not set up the ID correctly.")
          
// RoundOver
  test("Initialization of Phase elements -> case: Phase.RoundOver() - All scores are coherent >> returns a success."):
    val scores : Map[Player, Int] = Map(Player("001": UserId,"default",4,3,0) -> 9,
                                        Player("002","gold",1,2,1) -> 7)
    val roundFinished = Phase.RoundOver(scores) 
    roundFinished match
      case Phase.RoundOver(scores) => 
        scores.find((p,s)=> s < 0) match
          case None => assert(true)
          case Some(value) => fail("There cannot be a negative score.")
      case _ =>
        fail("Round over was not correctly initialized")
     
  test("Initialization of Phase elements -> case: Phase.RoundOver() - A player has a negative score >> returns an Exception."):     
    val scores : Map[Player, Int] = Map(Player("001": UserId,"default",4,3,0) -> 9,
                                        Player("002","gold",1,2,1) -> -2)     
    val exception = intercept[IllegalMoveException] { 
      Phase.RoundOver(scores)              // Needs to throws an IllegalMoveException
    }
    assert(exception.getMessage.contains("There cannot be a negative score."))    

  test("Initialization of Phase elements -> case: Phase.RoundOver() - A player has a negative score >> returns an Exception."):     
    val scores : Map[Player, Int] = Map(Player("001": UserId,"default",4,3,0) -> 9,
                                        Player("002","gold",1,2,1) -> -2)     
    val exception = intercept[IllegalMoveException] { 
      Phase.RoundOver(scores)              // Needs to throws an IllegalMoveException
    }
    assert(exception.getMessage.contains("There cannot be a negative score.")) 

  test("Initialization of Phase elements -> case: Phase.RoundOver() - A player has a score above the limit 3*(6^3)>> returns an Exception."):     
    val scores : Map[Player, Int] = Map(Player("001": UserId,"default",4,3,0) -> 9,
                                        Player("002","gold",1,2,1) -> 9*(6*6*6))     
    val exception = intercept[IllegalMoveException] { 
      Phase.RoundOver(scores)              // Needs to throws an IllegalMoveException
    }
    assert(exception.getMessage.contains("Score must be positive below 649."))   

// Game over


  
class WireTest extends WebappSuite[Event, State, View] :
  val sm = Logic()

  test("I want to run this test inside WireTest."):
    assertEquals(1,2)


