package com.authority.tictactoe

class TictactoePlayer(val symbol: Char, private val gameType: String) {
    var score = 0
    var nameScore = "${playerName()}: $score"
    val isBotPlayer = gameType == TictactoeUtil.DEFAULT_GAME_TYPE && symbol == TictactoeUtil.O
    fun isX(): Boolean {
        return symbol == TictactoeUtil.X
    }

    fun botWillPlay(board: Array<Array<Char?>>, algorithm: String?): Int {
        return when (algorithm) {
            "Minimax" -> Minimax.botWillPlay(board)
            "Alpha Beta" -> AlphaBeta.botWillPlay(board)
            "Rule Based" -> RuleBasedHeuristics.botWillPlay(board)
            else -> TictactoeUtil.botWillPlay(board)
        }
    }

    fun updateNameScore() {
        nameScore = "${playerName()}:\t ${++score}"
    }

    fun getWinStr(isGame: Boolean): String {
        val str = if (isGame) "the game" else "this round"
        return "${playerName()} Won ${str}!"
    }

    fun reset() {
        score = 0
        nameScore = "${playerName()}: $score"
    }

    private fun playerName(): String {
        return when (gameType == TictactoeUtil.DEFAULT_GAME_TYPE) {
            true -> if (symbol == 'X') "You" else "Bot"
            false -> if (symbol == 'X') "Player X" else "Player O"
        }
    }
}