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
                case Event.PlaceDice(col) => 
                    Obj("type" -> Str("PlaceDice"),
                    "col" -> Num(col))
                case Event.Ready => 
                    Obj("type" -> Str("Ready"))
                case Event.Reset => 
                    Obj("type" -> Str("Reset"))

        
        override def decode(js: Value): Try[Event] = Try:
            val eventType = js("type").str // Safe extraction of type
            eventType match
                case "PlaceDice" =>
                    val col = js("col").num.toInt
                    Event.PlaceDice(col)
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

                    case PhaseView.Playing(player, opponent
                    ) =>
                        ujson.Obj(
                             "phase" -> ujson.Str("Playing"),
                            // Player-specific data
                            "player" -> ujson.Obj(
                                "score" -> ujson.Num(player.score),
                                "board" -> Grid.encode(player.board),
                                "currentDie" -> ujson.Num(player.dice._1),
                                "nextDie" -> ujson.Num(player.dice._2), // Only available to the player client
                                "roundsWon" -> ujson.Num(player.roundsWon)
                            ),
                            // Opponent-specific data
                            "opponent" -> ujson.Obj(
                                "score" -> ujson.Num(opponent.score),
                                "board" -> Grid.encode(opponent.board),
                                "currentDie" -> ujson.Num(opponent.dice._1),
                                // Omitting nextDie for the opponent
                                "roundsWon" -> ujson.Num(opponent.roundsWon)
                            )
                        )

                    case PhaseView.RoundOver(scores) =>
                        ujson.Obj(
                            "phase" -> ujson.Str("RoundOver"),
                            "score1" -> ujson.Num(scores._1),
                            "score2" -> ujson.Num(scores._2)
                        )

                    case PhaseView.GameOver(roundScores) =>
                        ujson.Obj(
                            "phase" -> ujson.Str("GameOver"),
                            "roundScore1" -> ujson.Num(roundScores._1),
                            "roundScore2" -> ujson.Num(roundScores._2)                        
                        )
                })
            )
        }

        override def decode(js: Value): Try[View] = Try {
            val obj = js.obj

            // Decode the phase view
            val phaseView = obj("phaseView").obj("phase").str match {
                case "SetUp" =>
                    PhaseView.SetUp

                case "Playing" =>
                    val player = decodePlayer(obj("phaseView").obj("player"))
                    val opponent = decodePlayer(obj("phaseView").obj("opponent"))
                    PhaseView.Playing(player, opponent)

                case "RoundOver" =>
                    val scores = decodeScoreView(obj("phaseView").obj("scores"))
                    PhaseView.RoundOver(scores)

                case "GameOver" =>
                    val roundScores = decodeScoreView(obj("phaseView").obj("roundScore"))
                    PhaseView.GameOver(roundScores)
            }

            View(phaseView)
        }
        def decodePlayer(js: ujson.Value): Player = {
            val id = js("id").str
            val diceSkin = js("diceSkin").str
            val board = Grid.decode(js("board"))
            val dice = (
                js("dice").arr(0).num.toInt,
                js("dice").arr(1).num.toInt
            )
            val roundsWon = js("roundsWon").num.toInt

            Player(id, diceSkin, board, dice, roundsWon)
        }

        def decodeScoreView(js: ujson.Value): ScoreView = {
            val score1 = js("score1").num.toInt
            val score2 = js("score2").num.toInt
            (score1, score2)
        }
}