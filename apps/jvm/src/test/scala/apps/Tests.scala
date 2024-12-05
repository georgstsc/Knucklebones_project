package apps

import apps.knucklebones.*
import cs214.webapp.*
import cs214.webapp.Action
import cs214.webapp.utils.WebappSuite

class Test extends WebappSuite[Event, State, View] :
  val sm = Logic()

  test("I want to run this test"):
    assertEquals(1,2)

  /* wire.scala Testing 
    *  -> eventFormat & viewFormat
    *  Both have a encode and decode function 
    *  eventFormat 
    * 
    * enum Event:
    case PlaceDice(row: Int, col: Int)  // Place the dice in the specified cell. Done
    case SelectSkin(skin: String)       // Player selects their dice skin.
    case ChooseRounds(rounds: Int)      // Player selects the number of rounds to be played.
    case Ready                          // A player indicates readiness.
    case Reset                          // A player chooses to reset the game.

    */ 

  /* type.scala Testing 
    *  -> Event & Phase & State & Player & Grid & PhaseView
    */ 

    // TESTING EVENT UNIT-Testing
  
// PlaceDice   
  test("Initialization of Event elements -> case: Event.PlaceDice(row = 2, col = 3) >> returns error: Not inside boundaries") :
    val exception = intercept[IllegalMoveException] {
      Event.PlaceDice(row = 2, col = 3)               // Needs to throws an IllegalMoveException
    }
    assert(exception.getMessage.contains("Not inside boundaries"))
    

  test("Initialization of Event elements -> case: Event.PlaceDice(row = -1, col = 0) >> returns an Exception") {
    val exception = intercept[IllegalMoveException] {
      Event.PlaceDice(row = 2, col = 3)               // Needs to throws an IllegalMoveException
    }
    assert(exception.getMessage.contains("Not inside boundaries"))
  }

  test("Initialization of Event elements -> case: Event.PlaceDice(row = 1, col = 1) >> returns a success") {
    val event = Event.PlaceDice(row = 1, col = 1)
    event match {
      case Event.PlaceDice(row, col) =>
        assertEquals(row, 1)
        assertEquals(col, 1)
      case _ => fail("Event did not match PlaceDice(1,1) ")
    }
  }

  test("Initialization of Event elements -> case: Event.PlaceDice(row = 0, col = 0) >> returns a success") {
    val event = Event.PlaceDice(row = 0, col = 0)
    event match
      case Event.PlaceDice(row, col) =>
          assertEquals(row, 0)
          assertEquals(col, 0)
      case _ => fail("Event did not match PlaceDice(0,0)")
  }

// SelectSkin
/*
object DiceSkins:
    val Default = "default"
    val Wood = "wood"
    val Gold = "gold"
    val Gem = "gem"
    val allSkins = Set(Default, Wood, Gold, Gem)
    */
  test("Initialization of Event elements -> case: SelectSkin(default)"): 
    val dice = Event.SelectSkin("default")
      dice match
        case Event.SelectSkin(skin) => assertEquals(skin, "default")
        case _ => fail("Event did not set up SelectSkin(default)")
    
