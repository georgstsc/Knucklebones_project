package apps
package knucklebones

import cs214.webapp.* 
import cs214.webapp.server.{StateMachine}
import ujson.Value

import scala.annotation.unused
import scala.util.{Random, Try}

class Logic extends StateMachine[Event, State, View]: 

    override val appInfo: AppInfo = AppInfo(
        id = "knucklebones",
        name = "Knucklebones",
        description = "Test your wits at a game of luck and strategy revoliving around dice."
        year = 2024
    )

    override val wire = knucklebones.Wire

    // Initialise the game state
    override def init(clients: Seq[UserId]): State = State
        // Check exaclty 2 players are playing the game
        if (clients.size != 2) then
            throw new IllegalArgumentException("Knucklebones requires exactly two players to play.")
    
        // Randomly select first player (current player of round 0)
        val shuffledPlayers = Random.shuffle(clients)
        val player1 = shuffledPlayers.head
        val player2 = shuffledPlayers.tail.head

        // Initialise game state
        State(
            players = Vector(
                Player(id = player1,  diceSkin = "default", currentDie = Random.between(1,7), nextDie = Random.between(1,7), roundsWon = 0), // Both players begin knowing their next dice to play
                Player(id = player2,  diceSkin = "default", currentDie = Random.between(1,7), nextDie = Random.between(1,7), roundsWon = 0)  // Both players begin without having won anything
            ),
            board = Map (
                player1 -> Grid(cells = Map.empty),
                player2 -> Grid(cells = Map.empty) // Players start with empty boards
            ),
            currentPlayer = player1,
            round = 0,                                // Game starts at round 0
            maxRound = None,                          // Initially no maxRound (ie freeplay)
            scores = Map(player1 -> 0, player2 -> 0), // Scores are set to 0 at the start of the game
            phase = phase.SetUp                       // Players begin by deciding on game rules
        )

    override def transition(state: State, event: Event): Try[Seq[Action[State]]] = Try:
        state.phase match {
            case Phase.SetUp => {
                event match {
                    // Event where a player selects their dice skin
                    case Event.SelectSkin(skin) =>
                        val updatedPlayer = state.players.find(_.id == state.currentPlayer) match {
                            case Some(player) =>
                                player.copy(diceSkin = Some(skin)) // Update player's selected skin
                            case None => player // No change if player is not found
                        }

                        val updatedPlayer = state.players.map {
                            case player if player.id == updatedPlayer.id => updatedPlayer
                            case player => player 
                        }

                        // Return updated state
                        Action.UpdateState(state.copy(players = updatedPlayers))

                    // Event where ONLY player 1 selects the number of rounds
                    case Event.ChooseRounds(rounds) =>
                        if (state.currentPlayer == state.players.head.id) {
                            // Validate the chosen number of rounds
                            val validRound = Set(1, 3, 5)
                            val updatedMaxRounds = if (validRounds.contains(rounds)) {
                                Some(rounds) // Set of chosen rounds if valid (1, 3, or 5)
                            } else {
                                None // Freeplay if rounds are not valid
                            }

                            // Update the state with new maxRound value
                                val updatedState = state.copy(maxRound = updatedMaxRounds)
                                Action.UpdateState(updatedState)
                        } else {
                            // If it's not player 1, no change in the state
                            Action.UpdateState(state)
                        }
                    // Event where ANY player has declared the set up to be over, and the game can start
                    case Event.Ready => {
                        // Transition directly to Playing phase
                        State gameState = State(
                            players = state.players
                            board = Map (
                                player1 -> Grid(cells = Map.empty),
                                player2 -> Grid(cells = Map.empty) // Players start with empty boards
                            ),
                            currentPlayer = state.currentPlayer                // Current player begins to play
                            round         = 0,                                 // Game starts at round 0
                            maxRound      = state.maxRound,                    // Initially no maxRound (ie freeplay)
                            scores        = Map(player1 -> 0, player2 -> 0),   // Scores are set to 0 at the start of the game
                            phase         = Phase.Playing                      // Transition to Playing phase
                        )

                        Action.UpdateState(gameState)
                    }
                
                }
            }

            case Phase.Playing => {
                event match {
                    case Event.PlaceDice(row, col) =>
                        val currentPlayer = state.currentPlayer
                        val currentBoard = state.board(currentPlayer)

                        // Attempt to add die to the grid
                        val updatedBoard = currentBoard.addOrReplace(row, col, state.player.find(_.id == currentPlayer).get.currentDie)
                        
                        // Check if updated board is full
                        if (updatedBoard.isFull) {
                            // Transition to RoundOver
                            Action.UpdateState(state.copy(
                                board = state.board.updated(currentplayer, updatedBoard)
                                phase Phase.RoundOver
                            ))
                        } else {
                            // Resume game
                            val nextPlayer = Player.next(state.players, currentPlayer)
                            Action.UpdateState(state.copy(
                                currentPlayer = nextPlayer
                                board = state.board.updated(currentPlayer, updatedBoard)
                            ))
                            }
                    case Event.Reset =>
                        Action.UpdateState(state.copy(
                            phase = Phase.GameOver
                        ))
                }
            }

            case Phase.RoundOver => {
                state.maxRound match {
                    case Some(max) if max > 0 =>
                        val roundsToWin = (max + 1)/2

                        val winningPlayer = state.players.find(player => state.scores(player) >=  roundsToWin)

                        winningPlayer match {
                            case Some(player) =>
                                // A player can be decalred the winner, the game is over
                                Action.UpdateState(state.copy(phase = Phase.GameOver))

                            case None =>
                                // No winner yet, players play another round and their scores are reset to 0
                                val resetScores = state.scores.map { case (player, _) => player -> 0 } 

                                Action.UpdateState(state.copy(
                                    phase = Phase.Playing,
                                    board = staet.board.map { case (p, _) => p -> Grid.empty } // Reset boards
                                    scores = resetScores
                                ))
                        }
                    case None => {
                        // Freeplay mode: reset scores and continue playing
                        val resetScores = state.scores.map { case (player, _) => player -> 0 } 

                        Action.UpdateState(state.copy(
                            phase = Phase.Playing,
                            board = staet.board.map { case (p, _) => p -> Grid.empty } // Reset boards
                            scores = resetScores
                        ))
                    }
                }
            }

            case Phase.GameOver => {
                event match {
                    case Event.Reset => {
                        Action.UpdateState(init(state.players)) // Reset game with current players
                    }
                }
            }
        }


    override def project(state: GameState)(userId: UserId): View =
        val State(players, baord, currentPlayer, round, maxRound, scores, phase) = state

        // Helper to calculate winner for the round
        val roundWinner: Option[UserId] = calculateRoundWInner(state)

        // Phase-specific logic
        val stateView = {
            phase match {
                case Phase.SetUp => {
                    PhaseView.SetUp
                }

                case Phase.Playing(currentPlayer) => {
                    PhaseView.Playing(currentPlayer)
                }

                case Phase.RoundOver(winner, scores) => {
                    PhaseView.RoundOver(winner, scores)
                }

                case Phase.GameOver(winner, finalScores) => {
                    // GameOver phase with winner(s) and final scores
                    PhaseView.GameOver(bestPlayers.headOption, state.scores)
                }
            }
        }

    // Generate initial view for UI
    override def view(state: State): View = Veiw(
        phaseView  = PhaseView.SetUp,   // Game is in the setup phase
        scoresView = Map.empty          // No scores to display initially
    )