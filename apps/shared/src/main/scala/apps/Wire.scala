package apps
package knucklebones

import cs214.webapp.*
import cs214.webapp.DecodingException
import cs214.webapp.UserId

import scala.util.{Failure, Success, Try}

object Wire extends AppWire[Event, View]:
    import Event.*
    import View.*
    import ujson.*


    override object eventFormat extends WireFormat[Event]:
        override def encode(event: Event): Value = 
            event match
                case Event.PlaceDice => 
                    Obj("type" -> Str("RollDice"))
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

                case PhaseView.Playing(currentPlayer) =>
                    ujson.Obj(
                        "phase" -> ujson.Str("Playing"),
                        "currentPlayer" -> ujson.Str(currentPlayer.toString)
                    )

                case PhaseView.RoundOver(winner, scores) =>
                    ujson.Obj(
                        "phase" -> ujson.Str("RoundOver"),
                        "winner" -> Str(winner.map(_.id).getOrElse("tie")),
                        "scores" -> ujson.Obj.from(scores.map {
                            case (player, score) => player.id -> ujson.Num(score)
                        })
                    )

                case PhaseView.GameOver(winner, finalScores) =>
                    ujson.Obj(
                        "phase" -> ujson.Str("GameOver"),
                        "winner" -> Str(winner.map(_.toString).getOrElse("tie")),
                        "finalScores" -> ujson.Obj.from(finalScores.map {
                            case (userId, score) => userId -> ujson.Num(score)
                        })
                    )
            }),
            "diceView" -> ujson.Arr(
                ujson.Num(v.diceView._1), 
                v.diceView._2.map(ujson.Num(_)).getOrElse(ujson.Null)
            ),
            "boardView" -> ujson.Obj.from(v.boardView.asInstanceOf[Map[UserId, BoardView]].map {
                case (userId, board) =>
                    userId -> ujson.Arr.from(
                        board.map(row => ujson.Arr.from(row.map(ujson.Num(_))))
                    )
            }),
            "scoreView" -> ujson.Obj.from(v.scoreView.map {
                case (userId, score) => userId -> ujson.Num(score)
            })
        )
    }

    override def decode(js: Value): Try[View] = Try {
        val obj = js.obj

        val phaseView = obj("phaseView").obj("phase").str match {
            case "SetUp" => PhaseView.SetUp
            case "Playing" =>
                PhaseView.Playing((obj("phaseView").obj("currentPlayer").str))
            case "RoundOver" =>
                val winner = obj("phaseView").obj.get("winner").flatMap {
                    case ujson.Null => None
                    case v          => Some(Player((v.str), "", 0, 0, 0))
                }
                val scores = obj("phaseView").obj("scores").obj.map {
                    case (id, score) => Player((id), "", 0, 0, 0) -> score.num.toInt
                }.toMap
                PhaseView.RoundOver(winner, scores)
            case "GameOver" =>
                val winner = obj("phaseView").obj.get("winner").flatMap {
                    case ujson.Null => None
                    case v          => Some((v.str))
                }
                val finalScores = obj("phaseView").obj("finalScores").obj.map {
                    case (id, score) => id -> score.num.toInt
                }.toMap
                PhaseView.GameOver(winner, finalScores)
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

        View(phaseView, diceView, boardView, scoreView)
    }
}
