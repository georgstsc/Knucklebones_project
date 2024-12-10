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
    
        // Randomly shuffle dice skins to assign to players
        val skins: Set[String] = Set("Default", "Wood", "Gold", "Gem") 
        val shuffledSkins: Seq[String] = Random.shuffle(skins.toSeq) 

        // Randomly select first player (current player of round 0)
        val shuffledPlayers = Random.shuffle(clients)
        val player1 = Player(
            id        = shuffledPlayers.head,                         // Player is the frist player 
            diceSkin  = shuffledSkins.head,                           // Player 1 is assigned a random skin
            board     = Grid.empty,                                   // Both players begin with empty boards
            dice      = (Random.between(1,7), Random.between(1,7)),   // Both players begin knowing their next dice to play
            roundsWon = 0                                             // Both players begin having not won anything
            )
        val player2 = player1.copy(
            id       = shuffledPlayers.tail.head,                  // Player 2 is the second player
            diceSkin = shuffledSkins(1),                           // Player 2 is assigne a random skin different from player 1
            dice     = (Random.between(1,7), Random.between(1,7))  // Roll new dice for player2
            ) 

        // Initialise game state
        State(
            players  = List(player1, player2),
            maxRound = Some(3),                  // By default, maxRound is set to 3
            phase    = Phase.SetUp               // Players begin by deciding on game rules
        )

    override def transition(state: State)(userId: UserId, event: Event): Try[Seq[Action[State]]] = Try:
        state.phase match {
            case Phase.SetUp => {
                event match {
                    // If any player is Ready, the game starts
                    case Event.Ready => {
                        Seq(Action.Render(state.copy(phase = Phase.Playing)))
                    }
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
    // Match the current phase of the game to determine the appropriate view
    state.phase match {
        // During the SetUp phase, the view is simple and contains no additional data
        case Phase.SetUp => 
            View(PhaseView.SetUp)

        // During the Playing phase, we need to construct a detailed view for the player
        case Phase.Playing => {
            // Ensure exactly two players exist and extract them
            state.players match {
                case List(player1, player2) =>
                    // Determine which player is the current player and who is their opponent
                    val (player, opponent) = if (player1.id == userId) (player1, player2) 
                                             else (player2, player1)

                    // Extract relevant data for the view
                    val playerBoard = player.board               // Current player's board
                    val opponentBoard = opponent.board           // Opponent's board
                    val playerDice = player.dice                 // Current player's dice
                    val opponentDice = opponent.dice._1          // Opponent's next dice roll
                    val roundScore = Map(                        // Map of rounds won by players
                        player1.id -> player1.roundsWon, 
                        player2.id -> player2.roundsWon
                    )

                    // Return the constructed Playing phase view
                    View(
                        PhaseView.Playing(
                            myBoard       = playerBoard,
                            opponentBoard = opponentBoard,
                            myDice        = playerDice,
                            opponentDice  = opponentDice,
                            roundScore    = roundScore
                        )
                    )
                case _ =>
                    // If there are not exactly two players, the game state is invalid
                    throw new IllegalStateException("Players list must have exactly two players.")
            }
        }

        // During the RoundOver phase, we show the scores of both players
        case Phase.RoundOver => {
            // Ensure exactly two players exist and extract them
            state.players match {
                case List(player1, player2) => 
                    val scores = Map(                          // Map of current scores
                        player1.id -> player1.score, 
                        player2.id -> player2.score
                    )
                    
                    // Return the constructed RoundOver phase view
                    View(PhaseView.RoundOver(scores = scores))
                case _ =>
                    // If there are not exactly two players, the game state is invalid
                    throw new IllegalStateException("Players list must have exactly two players.")
            }
        }

        // During the GameOver phase, we show the final round scores
        case Phase.GameOver => {
            // Ensure exactly two players exist and extract them
            state.players match {
                case List(player1, player2) => 
                    val roundScore = Map(                      // Map of rounds won by players
                        player1.id -> player1.roundsWon, 
                        player2.id -> player2.roundsWon
                    )
                    
                    // Return the constructed GameOver phase view
                    View(PhaseView.GameOver(roundScore = roundScore))
                case _ =>
                    // If there are not exactly two players, the game state is invalid
                    throw new IllegalStateException("Players list must have exactly two players.")
            }
        }
    }
}

