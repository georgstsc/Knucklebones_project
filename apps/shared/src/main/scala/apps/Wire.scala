package apps.app199

override object eventFormat extends WireFormat[Event]:
    override def encode(event: Event): Value = 
        event match
            case Event.RollDice => 
                Obj("type" -> Str("RollDive"))
            case Event.PlaceDice(row, col) => 
                Obj("type" -> Str("PlaceDice"),
                "row" -> Num(row),
                "col" -> Num(col))
            case Event.SelectSkin(skin) => 
                Obj("type" -> Str("SelectSkin"), "skin" -> Str(skin))
            case Event.ChooseRounds(rounds) => 
                Obj("type" -> Str("SelectSkin"), "skin" -> Str(skin))
            case Event.Ready => 
                Obj("type" -> Str("Ready"))
            case Event.Reset => 
                Obj("type" -> Str("Reset"))

    
    override def decode(js: Value): Try[Event] = Try:
        val eventType = js("type").str // Safe extraction of type
        eventType match
            case "RollDice" =>
                Event.RollDice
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

override object viewFormat extends WireFormat[View]:
    val matchedWire = MapWire(StringWire, VectorWire(StringWire))

    override def encode(v: View): Value =
        ujson.Obj(
            "phaseView" -> (view.phaseView match {
                case PhaseView.Setup  => ujson.Obj("phase" -> ujson.Str("SetUp"))
                case PhaseView.Playing(round) => ujson.Obj("phase" -> ujson.Str("Playing"), "round" -> ujson.Num(round))
                case PhaseView.Finished(round) => ujson.Obj("phase" -> ujson.Str("Finished"))
            }),
            "scoresView" -> ujson.Obj.from(view.scoresView.map {case (userId, score) =>
                userId -> ujson.Num(score)}),
            "boards" -> ujson.obj.from(view.boards.map {
                case (userId, board) =>
                    userId -> ujson.Arr.from(board.map(row => ujson.Arr.from(row)))
            })
        )

    override def decode (js: Value): Try[View] = Try { 
        val obj = json.obj
        val phaseView = obj("phaseView").obj("phase").str match {
            case "SetUp" => PhaseView.SetUp
            case "Playing" => PhaseView.Playing(obj("phaseView").obj("round").num.toInt)
            case "Finished" => PhaseView.Finished
        }
        val scoresView = obj("scoresView").obj.map { case (userId, score) =>
            userId -> score.num.toInt}.toMap
        val boards = obj("board").obj.map {case (userId, board) =>
            userId -> board.arr.map(_.arr.map(_.num.toInt).toArray).toArray}.toMap
            View(phaseView, scoresView, boards)
    }