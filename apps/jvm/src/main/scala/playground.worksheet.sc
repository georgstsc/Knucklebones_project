import apps.*
import apps.knucklebones.*
import cs214.webapp.*
import cs214.webapp.Action
import cs214.webapp.DecodingException
import ujson.Value
import scala.util.{Failure, Success}
import apps.knucklebones.Wire.viewFormat.matchedWire

import ujson.*
import ujson.Value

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
    (2, 0) -> 2
  ))

  val grid8 : Grid = Grid(Map(
    (0,0)-> 1, 
    (0,1)-> 2, 
    (0,2)-> 3,
    (2,0)-> 4, 
    (2,1)-> 5,
    (2,2)-> 6 
  ))

  val grid0 : Grid=Grid(Map(
  ))
val see = grid0 
val newGrid = grid0.cascadeValues

val sm = Logic()
val player7 = Player("player4", "default", grid7, (5, 6), roundsWon = 4) // score 17

val playerWithDeletedDice = sm.deleteDice(player7,player7.board,0,4)
val boardWithout = Grid(player7.board.cells - ((0, 0)) - ((1, 0)))

val invalidJson = ujson.Obj(
  "phaseView" -> ujson.Obj("phase" -> ujson.Str("InvalidPhase"))
)
val failure = sm.wire.viewFormat.decode(invalidJson)

assert(failure.isFailure, "Expected decoding to fail for invalid view")
assert(failure.failed.get.isInstanceOf[DecodingException])