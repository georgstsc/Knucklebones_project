package apps
package app199

import shared.src.main
import cs214.webapp.*
import cs214.webapp.client.*
import scalatags.JsDom.all
import scalatags.JsDom.all.*

import scala.scalajs.js.annotation.{JSExportAll, JSExportTopLevel}

@JSExportTopLevel("app199_html")
object HtmlUI extends WSClientApp:
  def appId: String = "app199"
  def uiId: String = "html"

  def init(userId: UserId, sendMessage: ujson.Value => Unit, target: Target): ClientAppInstance =
    HtmlUIInstance(userId, sendMessage, target)

class HtmlUIInstance(userId: UserId, sendMessage: ujson.Value => Unit, target: Target)
    extends StateMachineClientAppInstance[Event, View](userId, sendMessage, target):

  override val wire = app199.Wire

  override def render(userId: UserId, view: View): Frag =
    frag(
      h2(b("Knucklebones ")),
      renderGameBoard()
    )

  def renderGameBoard(): Frag = 
    div(
      style := """
        position: relative;
        width: 615px;
        height: 615px; 
      """,
      /* Render back ground */
      img(
        src := "/static/backGround.jpg",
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
      renderStatic("/static/resetButton-modified.png"),
      renderStatic("/static/yourBoard-modified.png"),
      renderStatic("/static/myBoard-modified.png"),
      renderStatic("/static/diceArrow-modified.png"),
      renderStatic("/static/opponentDice-modified.png"),
      renderStatic("/static/playerOneScore-modified.png"),
      renderStatic("/static/playerTwoScore-modified.png"),
      renderStatic("/static/rounds-modified.png"),
      renderStatic("/static/playerOneScore-modified.png"),

      /* Render buttons */
      renderSingleButton(72,85,19.5,7)(() => sendEvent(Event.Reset)),
      render3x3Grid(22.5,50,43)

      /* Render dynamic stuff */

      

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

  def renderSingleButton(x: Double, y: Double, width: Double, height: Double)(action: () => Unit): Frag = 
    button(
      "push here",
      style := s"""
        background: none;    /* Pas de couleur de fond */
        border: none;        /* Supprime la bordure */
        color: transparent;  /* Rend le texte invisible */
        position: absolute;
        z-index: 2;
        top: ${y}%; 
        left: ${x}%;
        width: ${width}%;
        height: ${height}%;
      """,
      onclick := {action}
    )

  def render3x3Grid(xPos: Double, yPos: Double, size: Double): Frag = 
    div(
      style := s"""
          position: absolute;
          top: ${yPos}%; 
          left: ${xPos}%;
          width: ${size}%;
          height: ${size}%; 
          z-index: 2;
        """,
        frag(
          for {
            i <- 0 to 2
            j <- 0 to 2
            } yield renderSingleButton(i*33,j*33, 33 ,33)(() => sendEvent(Event.PlaceDice(i,j)))
        )
      )


  