package apps
package knucklebones

import PhaseView.* 
import cs214.webapp.*
import cs214.webapp.client.*
import scalatags.JsDom.all
import scalatags.JsDom.all.*

import scala.scalajs.js.annotation.{JSExportAll, JSExportTopLevel}

@JSExportTopLevel("knucklebones_html")
object HtmlUI extends WSClientApp:
  def appId: String = "knucklebones"
  def uiId: String = "html"

  def init(userId: UserId, sendMessage: ujson.Value => Unit, target: Target): ClientAppInstance =
    HtmlUIInstance(userId, sendMessage, target)

class HtmlUIInstance(userId: UserId, sendMessage: ujson.Value => Unit, target: Target)
    extends StateMachineClientAppInstance[Event, View](userId, sendMessage, target):

  override val wire = knucklebones.Wire

  override def render(userId: UserId,view: View): Frag =
    frag(
      h2(b("Knucklebones ")),
      view.phaseView match 
        case PhaseView.SetUp => renderSetup()
        case v: PhaseView.Playing => renderGameBoard(v)
        case v: PhaseView.RoundOver => renderRoundOver(v)
        case v: PhaseView.GameOver => renderGameOver(v)
        case null => renderDefault()
    )

  def renderSetup(): Frag = 
    div(
      style := """
        position: relative;
        width: 615px;
        height: 615px;
      """,
      img(
        src := "/static/app199/setup.jpg",
        style := """
        position: absolute;
        z-index:0;
        width: 100%;
        height: auto;
        """
      ),
      button(
        label,
          style := """
            position: absolute;
            background-color: transparent; /* Transparent background */
            border: none; /* Remove border */
            width: 100%;
            height: 100%;
            z-index: 3;
          """,
          onclick := { () => sendEvent(Event.Ready) }
        )
      )

  def renderDefault(): Frag = 
    h1("DEFAULT: something went wrong...")

  /*main render function for playing view */
  def renderGameBoard(phaseView :PhaseView.Playing): Frag =
    val diceSkinPlayerSrc: String = 
      phaseView.player.diceSkin match
        case DiceSkins.Default => "/static/app199/defaultDices.png"
        case DiceSkins.Wood => "/static/app199/woodDices.png"
        case DiceSkins.Gold => "/static/app199/goldDices.png"
        case DiceSkins.Gem => "/static/app199/magicDices.png"
        case _ => "/static/app199/defaultDices.png"

    val diceSkinOpponentSrc: String = 
      phaseView.opponent.diceSkin match
        case DiceSkins.Default => "/static/app199/defaultDices.png"
        case DiceSkins.Wood => "/static/app199/woodDices.png"
        case DiceSkins.Gold => "/static/app199/goldDices.png"
        case DiceSkins.Gem => "/static/app199/magicDices.png"
        case _ => "/static/app199/defaultDices.png"

    val isPlayerOne: Boolean = (phaseView.player.id.compareTo(phaseView.opponent.id) < 0) 

        
    div(
      style := """
        position: relative;
        width: 615px;
        height: 615px;
      """,
      /* Render back ground */
      img(
        src := "/static/app199/backGround.jpg",
        style := """
          position: absolute;
          top: 0;
          left: 50%;
          transform: translateX(-50%); /* Centré horizontalement */
          width: 100%;
          height: 100%;
          z-index: 0; /* Assurez-vous que l'image se trouve derrière tout autre contenu */
          object-fit: contain; /* L'image est entièrement visible sans déformation */
        """
        ),
      /* Render static stuff */
      renderStatic("/static/app199/yourBoard-modified.png"),
      renderStatic("/static/app199/myBoard-modified.png"), 
      renderStatic("/static/app199/playerOneScore-modified.png"),
      renderStatic("/static/app199/playerTwoScore-modified.png"),
      renderStatic("/static/app199/resetButton-modified.png"),
      renderStatic("/static/app199/diceArrow-modified.png"),
      renderStatic("/static/app199/opponentDice-modified.png"),
      renderStatic("/static/app199/rounds-modified.png"),
      renderStatic("/static/app199/playerOneScore-modified.png"),
      renderOpponentPov(isPlayerOne),

  

      /* Render buttons */
      renderSingleButton(72,85,19.5,7)(() => sendEvent(Event.Reset)),
      render3x3GridButton(22.5,50,43),

      /* Render dynamic stuff */
      renderDice       (5.65,54.75,13.8,phaseView.player.dice._1,diceSkinPlayerSrc),      //current player dice
      renderDice       (5.65,81.75, 13.8,phaseView.player.dice._2,diceSkinPlayerSrc),     //incoming dice 
      renderDice       (5.65,5.6,13.8,phaseView.opponent.dice._1,diceSkinOpponentSrc ),   //opponent dice 
      render3x3GridDice(23.5,54.5,diceSkinPlayerSrc, phaseView.player.board),             //current player board 
      render3x3GridDice(23.5,5,diceSkinOpponentSrc, phaseView.opponent.board),           //opponent player board

      /*Render dynamic stuff that depends on player's pov*/
      if(isPlayerOne) then
        frag(
          renderScore(84,12,phaseView.opponent.score,"yellow"),                   //opponent score
          renderScore(84,61,phaseView.player.score,"black"),                      //player score
          renderRounds(phaseView.player.roundsWon, phaseView.opponent.roundsWon)  //rounds
        )
      else
        frag(
          renderScore(84,12,phaseView.opponent.score,"black"),                    //opponent score
          renderScore(84,61,phaseView.player.score,"yellow"),                     //player score
          renderRounds(phaseView.opponent.roundsWon, phaseView.player.roundsWon)  //rounds
        )
    )
  

  def renderStatic(source: String): Frag =
    img(
        src := source,
        style := """
          position: absolute;
          top: 0;
          left: 50%;
          transform: translateX(-50%); /* Centré horizontalement */
          width: 100%;
          height: 100%;
          z-index: 1; 
          object-fit: contain; /* L'image est entièrement visible sans déformation */
        """
        )

  def renderOpponentPov(isplayerone: Boolean): Frag = 
    if !isplayerone then
      div(
        style := s"""
        postion : absolute;
        z-index: 1;
        background: red;
        """,
        renderStatic("/static/app199/opponentGameBoard.jpg")
      )
    else 
      div()


  def renderSingleButton(x: Double, y: Double, width: Double, height: Double)(action: () => Unit): Frag = 
    button(
      "push here",
      style := s"""
        background: none;    /* Pas de couleur de fond */
        border: none;        /* Supprime la bordure */
        color: transparent;  /* Rend le texte invisible */
        position: absolute;
        z-index: 3;
        top: ${y}%; 
        left: ${x}%;
        width: ${width}%;
        height: ${height}%;
      """,
      onclick := {action}
    )

  def render3x3GridButton(xPos: Double, yPos: Double, size: Double): Frag = 
    div(
      style := s"""
          position: absolute;
          top: ${yPos}%; 
          left: ${xPos}%;
          width: ${size}%;
          height: ${size}%; 
          z-index: 3;
        """,
        frag(
          for {
            i <- 0 to 2
            j <- 0 to 2
            } yield renderSingleButton(i*33,j*33, 33 ,33)(() => sendEvent(Event.PlaceDice(i)))
        )
      )

  def renderDice(
    xPos: Double,
    yPos: Double,
    size: Double,
    diceValue: Int,
    diceSrc: String
    ): Frag =
      require(diceValue >= 0 && diceValue <= 6) 
      // val size: Double = 13.8; => cste correcte si dé sur le fond
      div(
        style := s"""
          position: absolute;
          top: ${yPos}%;
          left: ${xPos}%;
          width: ${size}%;
          height: ${size}%;
          overflow: hidden;
          z-index: 2;
          """,
        img(
          src := diceSrc,
          style := s"""
            position: absolute;
            left: ${-(diceValue-1) * 100}%;
            height: 100%;
            width: auto;
          """
        )
      )


  def render3x3GridDice(
    xPos: Double,
    yPos: Double,
    diceSrc: String,
    gridValues: Grid
    ): Frag =

      val spaceCste: Double = 33;

      div(
        style := s"""
          position: absolute;
          top: ${yPos}%; 
          left: ${xPos}%; 
          width: 41%; 
          height: 41%; 
          z-index: 2;

        """,
        for {
          x <- 0 to 2
          y <- 0 to 2
          if gridValues.cells.contains((y,x))
        } yield renderDice(x * spaceCste, y * spaceCste, 32, gridValues.cells((y,x)), diceSrc)
      )

  def renderRounds(
    player1Rounds: Int,
    player2Rounds: Int
    ): Frag =
      (player1Rounds,player2Rounds) match 
        case (0,0) =>
          renderStatic("/static/app199/roundEmpty.png") 
        case (1,0) =>
          renderStatic("/static/app199/roundBrown.png")
        case (0,1) => 
          renderStatic("/static/app199/roundBeige.png")
        case _ => 
          renderStatic("/static/app199/roundEmpty.png") 
      



  def renderRoundsOg(
    xPos: Double, 
    yPos: Double, 
    playerRounds: Int, 
    opponentRounds: Int
    ): Frag = 
    div(
      style := s"""
          position: absolute;
          top: ${yPos}%;
          left: ${xPos}%;
          width: 15%;
          height: 5%;
          z-index: 2;
          """,
          frag(
            for{
              p <- 0 until playerRounds
            } yield img (
              src := "/static/app199/beigeToken.png",
              style := s"""
                position: absolute;
                height: 100%;
                width: auto;
                left: ${p*33}%;
              """
            ),

            for{
              o <- 0 until opponentRounds
            } yield img (
              src := "/static/app199/brownToken.png",
              style := s"""
                position: absolute;
                height: 100%;
                width: auto;
                left: ${(playerRounds*33) + (o*33)}%;
              """
            )
          )
    )

  def renderDigit(xPos:Double, digit: Int, color: String): Frag =
    val offset: Int =
      if digit == 0 then 9
      else digit-1

    val colorOffset: Int = 
      color match
        case "black" => 0
        case "yellow" => 1
        case _ => 0
      

    div(
      style :=s"""
      position: absolute;
      left:${xPos}%;
      top:0%;
      height: 24px; 
      width: 18.24px; 
      overflow: hidden;
      z-index: 2;
      """,
      img(
        src := "/static/app199/digits.png",
        style := s"""
        position: absolute;
        height: 200%;
        width: auto;
        top:${-colorOffset*100}%;
        left:${-offset*100}%;
        """
      )
    )

  def renderScore(xPos: Double, yPos: Double, score: Int, color: String): Frag = 
    val hundreds: Int = 
      score / 100
    val tens: Int = 
      (score / 10) % 10
    val units: Int = 
      score % 10

    div(
      style :=s"""
      position: absolute;
      top: ${yPos}%;
      left: ${xPos}%;
      height: 4%; 
      width: 9%; 
      z-index: 2;
      """,
      

      renderDigit(0,hundreds,color), //Hundreds
      renderDigit(33,tens,color), //Tens
      renderDigit(66,units,color)  //Unitaiy

      
    )

  def renderRoundOver(ROView: PhaseView.RoundOver): Frag =
    val ROsrc: String =
      if ROView.scores._1 == ROView.scores._2 then 
        "/static/app199/Tie.jpg"

      else if ROView.scores._1 > ROView.scores._2 then{
        "/static/app199/player1Won.jpg"
      }
      else{
        "/static/app199/player2Won.jpg"
      }

      

    div(
      style := """
        position: relative;
        width: 615px;
        height: 615px;
      """,
      img(
        src := ROsrc,
        style := """
        position: absolute;
        z-index:0;
        width: 100%;
        height
        : auto;
        """
      ),
      button(
    label,
      style := """
        position: absolute;
        background-color: transparent; /* Transparent background */
        border: none; /* Remove border */
        width: 100%;
        height: 100%;
        z-index: 3;
      """,
      onclick := { () => sendEvent(Event.Ready) }
        )
      )


  def renderGameOver(GOView: PhaseView.GameOver): Frag = 
    val GOsrc: String =
      if GOView.roundScores._1 >= GOView.roundScores._2 then 
        "/static/app199/gameOverP1.jpg"
      else
        "/static/app199/gameOverP2.jpg"

    div(
      style := """
        position: relative;
        width: 615px;
        height: 615px;
      """,
      img(
        src := GOsrc,
        style := """
        position: absolute;
        z-index:0;
        width: 100%;
        height: auto;
        """
      ),
      button(
        label,
          style := """
            position: absolute;
            background-color:transparent; 
            border: none; 
            width: 100%;
            height: 100%;
            z-index: 3;
          """,
          onclick := { () => sendEvent(Event.Reset) }
        )
      )