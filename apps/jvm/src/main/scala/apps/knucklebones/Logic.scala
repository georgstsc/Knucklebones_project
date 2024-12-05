package apps
package knucklebones

import cs214.webapp.* 
import cs214.webapp.server.{StateMachine}
import ujson.Value

import scala.annotation.unused
import scala.util.{Random, Try}
/*
class Logic extends StateMachine[Event, State, View]:

    private def opponent(state: State, player: Player): Player = {
        state.players.find(_.id != player.id)
        .getOrElse(throw new NoSuchElementException("Opponent not found"))
    }

    private def calculateRoundWinner(state: State): Option[Player] = {
        val scores = state.scores
        // Find maximum score
        val maxScore = scores.values.max
        // Find all players with maximum score
        val topPlayers = scores.collect {
            case (player, score) if score == maxScore => player
        }
        // Return the winner if exactly one top player, else None (tie)
        if (topPlayers.size == 1) Some(topPlayers.head) else None
    }

    def deleteDice(opponent: Player, board: Grid, col: Int, die: Dice): Grid = {
        //all dice with the same value as die and on the same col of the opponent should be deleted
        null
    }

    override val appInfo: AppInfo = AppInfo(
        id = "knucklebones",
        name = "Knucklebones",
        description = "Test your wits at a game of luck and strategy revoliving around dice.",
        year = 2024
    )

    override val wire = knucklebones.Wire

    // Initialise the game state
    override def init(clients: Seq[UserId]): State =
        // Check exaclty 2 players are playing the game
        if (clients.size != 2) then
            throw new IllegalArgumentException("Knucklebones requires exactly two players to play.")
    
        // Randomly select first player (current player of round 0)
        val shuffledPlayers = Random.shuffle(clients)
        val player1 = Player(id = shuffledPlayers.head,
            diceSkin = "default", 
            currentDie = Random.between(1,7), 
            nextDie = Random.between(1,7), // Both players begin knowing their next dice to play
            roundsWon = 0) 

            
        val player2 = Player(id = shuffledPlayers.tail.head,  
            diceSkin = "default", 
            currentDie = Random.between(1,7), 
            nextDie = Random.between(1,7), 
            roundsWon = 0)  // Both players begin without having won anything

        // Initialise game state
        State(
            players = Vector(
                
            ),
            board = Map (
                player1 -> Grid(cells = Map.empty),
                player2 -> Grid(cells = Map.empty) // Players start with empty boards
            ),
            currentPlayer = player1,
            maxRound = None,                          // Initially no maxRound (ie freeplay)
            scores = Map(player1 -> 0, player2 -> 0), // Scores are set to 0 at the start of the game
            phase = Phase.SetUp                       // Players begin by deciding on game rules
        )

    override def transition(state: State)(userId: UserId, event: Event): Try[Seq[Action[State]]] = Try:
        state.phase match {
            case Phase.SetUp => {
                event match {
                    // Event where a player selects their dice skin
                    case Event.SelectSkin(skin) =>
                        // Update the player's dice skin directly in the players list
                        val updatedPlayers = state.players.map { player =>
                            if (player.id == state.currentPlayer.id) {
                                player.copy(diceSkin = skin)
                            } else {
                                player
                            }
                        }

                        // Return the updated state
                        Seq(Action.Render(state.copy(players = updatedPlayers)))

                    // Event where ONLY player 1 selects the number of rounds
                    case Event.ChooseRounds(rounds) =>
                        if (state.currentPlayer == state.players.head) {
                            // Validate the chosen number of rounds
                            val validRounds = Set(1, 3, 5)
                            val updatedMaxRounds = if (validRounds.contains(rounds)) {
                                Some(rounds) // Set of chosen rounds if valid (1, 3, or 5)
                            } else {
                                None // Freeplay if rounds are not valid
                            }

                            // Update the state with new maxRound value
                            val updatedState = state.copy(maxRound = updatedMaxRounds)
                            Action.Render(updatedState)
                        } else {
                            // If it's not player 1, no change in the state
                            Action.Render(state)
                        }
                    // Event where ANY player has declared the set up to be over, and the game can start
                    val gameState = state.copy(phase = Phase.Playing(state.players.head))
                        Seq(Action.Render(gameState))
                    case _ => Seq(Action.Render(state)) // No change for other events
                }
            }

            case Phase.Playing(currentPlayer) => {
                event match {
                    case Event.PlaceDice(row, col) =>
                        val currentPlayer = state.currentPlayer
                        val currentBoard = state.board(currentPlayer)

                        // Attempt to add die to the grid
                        val updatedBoard = currentBoard.addOrReplace(row, col, state.players.find(_.id == currentPlayer.id).get.currentDie)

                        // Possible delete die off the grid
                        val updatedState = state.copy()
                        // Check if updated board is full
                        if (updatedBoard.isFull) {
                            val roundWinner = calculateRoundWinner(state)
                            val updatedPlayers = roundWinner match {
                                case Some(winner) => {
                                    // If there is a clear winner, that player gets a point
                                    state.players.map { player =>
                                        if (player.id == winner.id) player.copy(roundsWon = player.roundsWon + 1)
                                        else player
                                    }
                                }
                                case None => {
                                    state.players // In case of a tie, no one gets a point
                                }
                            }
                            // Update the state with the updated players
                            val updatedState = state.copy(players = updatedPlayers)
                            Seq(Action.Render(updatedState))
                        } else {
                            // Resume game
                            val nextPlayer = Player.next(state.players, currentPlayer)
                            val updatedState = state.copy(currentPlayer = nextPlayer)
                            Seq(Action.Render(updatedState))
                        }
                    case Event.Reset =>
                        Seq(Action.Render(state.copy(
                            //todo calculate winner
                            phase = Phase.GameOver(state.scores)
                        )))
                    case _ => throw AssertionError("Impossible!")
                }
            }

            case Phase.RoundOver(scores) => {
                state.maxRound match {
                    case Some(max) if max > 0 =>
                        val roundsToWin = (max + 1)/2

                        val winningPlayer = state.players.find(player => state.scores(player) >=  roundsToWin)

                        winningPlayer match {
                            case Some(player) =>
                                // A player can be declared the winner, the game is over
                                Seq(Action.Render(state.copy(phase = Phase.GameOver(state.scores))))

                            case None =>
                                // No winner yet, players play another round and their scores are reset to 0
                                val resetScores = state.scores.map { case (player, _) => player -> 0 } 

                                Seq(Action.Render(state.copy(
                                    phase = Phase.Playing(state.currentPlayer),
                                    board = state.board.map { case (p, _) => p -> Grid.empty }, // Reset boards
                                    scores = resetScores
                                )))
                        }
                    case _ => {
                        // Freeplay mode: reset scores and continue playing
                        val resetScores = state.scores.map { case (player, _) => player -> 0 } 

                        Seq(Action.Render(state.copy(
                            phase = Phase.Playing(state.currentPlayer),
                            board = state.board.map { case (p, _) => p -> Grid.empty }, // Reset boards
                            scores = resetScores
                        )))
                    }
                }
            }

            case Phase.GameOver(finalScores) => {
                event match {
                    case Event.Reset => {
                        Seq(Action.Render(init(state.players.map(player => player.id)))) // Reset game with current players
                    }
                    case _ => throw AssertionError("Impossible!")
                }
            }
        }

    override def project(state: State)(userId: UserId): View = {
        val roundWinner: Option[UserId] = calculateRoundWinner(state).map(_.id)

        state.phase match {
            case Phase.SetUp                         => View(PhaseView.SetUp)
            case Phase.Playing(currentPlayer)        => View(PhaseView.Playing(currentPlayer.id))
            case Phase.RoundOver(scores)     => View(PhaseView.RoundOver(scores.map {case (player, score) => player.id -> score}))
            case Phase.GameOver(finalScores) => View(PhaseView.GameOver(finalScores.map {case (player, score) => player.id -> score}))
        }
    }
*/