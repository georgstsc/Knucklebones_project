package apps
package knucklebones

import cs214.webapp.* 
import cs214.webapp.server.{StateMachine}
import ujson.Value

import scala.annotation.unused
import scala.util.{Random, Try}


class Logic extends StateMachine[Event, State, View]:
    override def wire: AppWire[Event, View] = Wire

    /** Finds possible winner based on a given score system */
    def calculateWinner(players: List[Player])(s: Player => Int): Option[Player] = {
        val sortedPlayers = players.sortBy(player => -s(player))
        val p1 = sortedPlayers.head
        val p2 = sortedPlayers.tail.head

        // There can only be one winner, otherwise it's a tie
        if s(p1) == s(p2) then None else Some(p1)
    }

    /** Finds the possible winner of the round based on the players and their scores */
    def calculateRoundWinner(players: List[Player]): Option[Player] = {
        calculateWinner(players)(_.score)
    }

    /** Finds the possible winner of the game based on the players and their roundsWon */
    def calculateGameWinner(players: List[Player]): Option[Player] = {
        calculateWinner(players)(_.roundsWon)
    }

    /** Returns an identical state but the players have empty boards (ie scores = 0) */
    def stateWithNewBoards(state: State): State = {
        val playersWithNewBoards = state.players.map { case player => player.copy(board = Grid.empty)}
        state.copy(players = playersWithNewBoards)
    }

    /** Deletes dice of a given value, on a given column, for a given board */
    def deleteDice(opponent: Player, board: Grid, col: Int, die: Dice): Grid = {
        // Get all positions in column
        val rows = 0 until board.HEIGHT
        val positionsToDelete = rows.filter { row =>
            board.getValue(row, col) match {
                case Some(d) => d == die  // Match dice value
                case None    => false     // Ignore empty cells
            }
        }
        // Remove all matching positions
        positionsToDelete.foldLeft(board)((updatedBoard, row) => updatedBoard.remove(row, col))
    }

    override val appInfo: AppInfo = AppInfo(
        id = "knucklebones",
        name = "Knucklebones",
        description = "Test your wits at a game of luck and strategy revoliving around dice.",
        year = 2024
    )

    // Great question for tommorow because i have no clue what's going on here
    // override val wire = Wire

    // Initialise the game state
    override def init(clients: Seq[UserId]): State =
        // Check exaclty 2 players are playing the game
        if (clients.size != 2) then
            throw new IllegalArgumentException("Knucklebones requires exactly two players to play.")
    
        // Randomly select first player (current player of round 0)
        val shuffledPlayers = Random.shuffle(clients)
        val player1 = Player(
            id         = shuffledPlayers.head,                         // Player is the frist player 
            diceSkin   = "default",                                    // By default, players have the "default" skin
            Grid.empty,                                                // Both players begin with empty boards
            dice       = (Random.between(1,7), Random.between(1,7)),   // Both players begin knowing their next dice to play
            roundsWon  = 0                                             // Both players begin having not won anything
            )
        val player2 = player1.copy(
            id   = shuffledPlayers.tail.head,                   // Player 2 is the second player
            dice = (Random.between(1,7), Random.between(1,7))   // Roll new dice for player2
            ) 

        // Initialise game state
        State(
            players = List(player1, player2),
            maxRound = None,                          // Initially no maxRound (ie freeplay)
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
                            if (player.id == state.players.head.id) {
                                player.copy(diceSkin = skin)
                            } else {
                                player
                            }
                        }

                        // Return the updated state
                        Seq(Action.Render(state.copy(players = updatedPlayers)))

                    // Event where ONLY player 1 selects the number of rounds
                    case Event.ChooseRounds(rounds) =>
                        if (state.players.head.id == "player1") {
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
                    val gameState = state.copy(phase = Phase.Playing)
                        Seq(Action.Render(gameState))
                    case _ => Seq(Action.Render(state)) // No change for other events
                }
            }

            case Phase.Playing => {
                event match {
                    case Event.PlaceDice(col) => // Player plays their turn by placing their dice
                        val currentPlayer = state.players.head
                        val currentBoard = currentPlayer.board
                        val currentDie = currentPlayer.dice._1

                        // Attempt to add die to the grid
                        val updatedBoard = currentBoard.addDie(col, currentDie)
                        // Remove placed die from player's hand and add new one
                        val newCurrentPlayer = currentPlayer.copy(
                            dice = (
                                currentPlayer.dice._2,
                                Random.between(1, 7)  
                            )
                        )

                        // Possibly delete die off opponent's grid
                        val opponent = state.players.tail.head
                        val opponentBoard = deleteDice(
                            opponent,
                            opponent.board,
                            col,
                            currentDie
                            )
                        // Update players with new boards
                        val playersWithNewBoards = List(
                            newCurrentPlayer.copy(board = updatedBoard),   
                            opponent.copy(board = opponentBoard)
                            )

                        // Check if updated board is full
                        if (updatedBoard.isFull) {
                            val roundWinner = calculateRoundWinner(state.players)
                            val updatedPlayers = roundWinner match {
                                case Some(winner) => {
                                    // If there is a clear winner, that player gets a point
                                    playersWithNewBoards.map { player =>
                                        if (player.id == winner.id) player.copy(roundsWon = player.roundsWon + 1)
                                        else player
                                    }
                                }
                                case None => {
                                    state.players // In case of a tie, no one gets a point
                                }
                            }
                            /** Update the state with the updated players
                            * Note: the player that fills their board first and thus causes the round to end 
                            * get's to play first on the next round
                            */
                            val updatedState = state.copy(
                                players = updatedPlayers,
                                phase = Phase.RoundOver)
                            Seq(Action.Render(updatedState))
                        } else {
                            // If the round isn't over, the game continues
                            val newOrderedPlayers = List(
                                playersWithNewBoards.tail.head,
                                playersWithNewBoards.head
                                ) // Switch the order of players
                            Seq(Action.Render(state.copy(players = newOrderedPlayers)))
                        }
                    case Event.Reset =>
                        val gameOverPlayers = calculateGameWinner(state.players)

                        Seq(Action.Render(state.copy(
                            players = gameOverPlayers.toList,
                            phase = Phase.GameOver
                        )))
                    case _ => throw AssertionError("Impossible!")
                }
            }

            case Phase.RoundOver => {
                state.maxRound match {
                    case Some(max) if max > 0 =>
                        val roundsToWin = (max + 1)/2
  
                        if (state.players.exists(player => player.roundsWon <= roundsToWin)) then
                            // A player is victorious and we move on to GameOver
                            Seq(Action.Render(state.copy(
                                phase = Phase.GameOver
                            ))) 
                        else
                            // No winner can be declared, players play another round
                            Seq(Action.Render(stateWithNewBoards(state)))

                    case _ => {
                        // Freeplay mode: reset boards and continue playing
                        Seq(Action.Render(stateWithNewBoards(state)))
                    }
                }
            }

            case Phase.GameOver => {
                //TODO check what to with winner in terms of UI moslty
                event match {
                    case Event.Reset => {
                        Seq(Action.Render(init(state.players.map(player => player.id)))) // Reset game with current players
                    }
                    case _ => throw AssertionError("Impossible!")
                }
            }
        }

    override def project(state: State)(userId: UserId): View = {
        state.phase match {
            case Phase.SetUp     => View(PhaseView.SetUp)
            case Phase.Playing   => View(PhaseView.Playing)
            case Phase.RoundOver => View(PhaseView.RoundOver)
            case Phase.GameOver  => View(PhaseView.GameOver)
        }
    }
