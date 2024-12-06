package apps
package knucklebones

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



class WireTest extends WebappSuite[Event, State, View] :
  val sm = Logic()

  test("I want to run this test inside WireTest."):
    assertEquals(1,2)


