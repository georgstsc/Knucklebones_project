package apps
package knucklebones

import cs214.webapp.*
import cs214.webapp.DecodingException
import cs214.webapp.UserId

import ujson.*
import ujson.Value

import scala.util.{Failure, Success, Try}

object Wire extends AppWire[Event, View]:
    import Event.*
    import View.*
    import ujson.*

    override object eventFormat extends WireFormat[Event]:
        override def encode(event: Event): Value = 
            event match
                case Event.PlaceDice(row, col) => 
                    Obj("type" -> Str("PlaceDice"),
                    "row" -> Num(row),
                    "col" -> Num(col))
                case Event.SelectSkin(skin) => 
                    Obj("type" -> Str("SelectSkin"), "skin" -> Str(skin))
                case Event.ChooseRounds(rounds) => 
                    Obj("type" -> Str("SelectSkin"), "rounds" -> Num(rounds))
                case Event.Ready => 
                    Obj("type" -> Str("Ready"))
                case Event.Reset => 
                    Obj("type" -> Str("Reset"))

        
        override def decode(js: Value): Try[Event] = Try:
            val eventType = js("type").str // Safe extraction of type
            eventType match
                case "PlaceDice" =>
                    val row = js("row").num.toInt
                    val col = js("col").num.toInt
                    Event.PlaceDice(row, col)
                case "SelectSkin" =>
                    val skin = js("skin").str
                    Event.SelectSkin(skin)
                case "ChooseRounds" =>
                    val rounds = js("rounds").num.toInt
                    Event.ChooseRounds(rounds)
                case "Ready" =>
                    Event.Ready
                case "Reset" =>
                    Event.Reset
                case _ =>
                    throw DecodingException(f"Invalid memory event $js")

    override object viewFormat extends WireFormat[View] {
    val matchedWire = MapWire(StringWire, VectorWire(StringWire))

    override def encode(v: View): Value = {
        ujson.Obj(
            "phaseView" -> (v.phaseView match {
                case PhaseView.SetUp =>
                    ujson.Obj("phase" -> ujson.Str("SetUp"))

                case PhaseView.Playing =>
                    ujson.Obj(
                        "phase" -> ujson.Str("Playing")
                    )

                case PhaseView.RoundOver =>
                    ujson.Obj(
                        "phase" -> ujson.Str("RoundOver")
                    )

                case PhaseView.GameOver =>
                    ujson.Obj(
                        "phase" -> ujson.Str("GameOver")
                    )
            })
        )
    }

    override def decode(js: Value): Try[View] = Try {
        val obj = js.obj

        val phaseView = obj("phaseView").obj("phase").str match {
            case "SetUp" => PhaseView.SetUp
            case "Playing" => PhaseView.Playing
            case "RoundOver" => PhaseView.RoundOver
            case "GameOver" => PhaseView.GameOver
        }

        val diceView = (
            obj("diceView").arr(0).num.toInt,
            obj("diceView").arr.lift(1).flatMap {
                case ujson.Null => None
                case v          => Some(v.num.toInt)
            }
        )


        val boardView: Array[Array[Int]] = obj("boardView").obj.head._2.arr.map { row =>
            row.arr.map(_.num.toInt).toArray
        }.toArray


        val scoreView = obj("scoreView").obj.map {
            case (userId, score) => userId -> score.num.toInt
        }.toMap

        View(phaseView)
    }
}
