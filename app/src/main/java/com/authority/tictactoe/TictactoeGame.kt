package com.authority.tictactoe

class TictactoeGame(
    val board: Array<Array<Char?>>, val viewsId: IntArray,
    val xPlayer: TictactoePlayer, val oPlayer: TictactoePlayer
) {
    var currentPlayer = xPlayer
    var round = 0
    fun setCell(viewId: Int, symbol: Char?) {
        val idx = viewsId.indexOf(viewId)
        board[idx / 3][idx % 3] = symbol
    }

    fun nextPlayer() {
        currentPlayer = if (currentPlayer == xPlayer) oPlayer else xPlayer
    }

    fun roundOver(): Boolean {
        return allCellFilled() || currentPlayerWins()
    }

    fun over(): Boolean {
        return round == TictactoeUtil.getRounds()
    }

    fun currentPlayerWins(): Boolean {
        val winInfo = TictactoeUtil.winner(board)
        return winInfo != null && winInfo.first == currentPlayer.symbol
    }

    fun currentPlayerInfo(): String {
        return currentPlayer.nameScore
    }

    fun allCellFilled(): Boolean {
        return TictactoeUtil.allCellFilled(board)
    }

    fun winner(): TictactoePlayer? {
        return if (xPlayer.score > oPlayer.score) xPlayer
        else if (xPlayer.score < oPlayer.score) oPlayer
        else null
    }

    fun reset() {
        round = 0
        xPlayer.reset()
        oPlayer.reset()
        currentPlayer = xPlayer
    }
}