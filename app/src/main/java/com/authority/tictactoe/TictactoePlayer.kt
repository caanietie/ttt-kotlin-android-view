package com.authority.tictactoe

class TictactoePlayer(val symbol: Char, gameType: String) {
    val isBotPlayer = gameType == TictactoeUtil.DEFAULT_GAME_TYPE && symbol == 'O'
    var playerInfo = when (gameType == TictactoeUtil.DEFAULT_GAME_TYPE) {
        true -> "${if (symbol == 'X') "You" else "Bot"}: 0"
        false -> "${if (symbol == 'X') "Player X" else "Player O"}: 0"
    }
    private val playerName = playerInfo.split(":")[0].trim()
    private val playerScore: Int
        get() {
            return playerInfo.last().digitToInt()
        }

    fun isXPlayer(): Boolean {
        return symbol == 'X'
    }

    fun botWillPlay(board: Array<Array<Char?>>, algorithm: String?): Int {
        return when (algorithm) {
            "Minimax" -> Minimax.botWillPlay(board)
            "Alpha Beta" -> AlphaBeta.botWillPlay(board)
            "Rule Based" -> RuleBasedHeuristics.botWillPlay(board)
            else -> TictactoeUtil.botWillPlay(board)
        }
    }

    fun incrementScore() {
        playerInfo = "${playerName}:\t ${playerScore + 1}"
    }

    fun getWinStr(): String {
        return "${playerInfo.split(":")[0]} Won!"
    }
}