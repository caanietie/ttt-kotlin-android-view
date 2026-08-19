package com.authority.tictactoe

class TictactoeGame(
    val board: Array<Array<Char?>>, val viewsId: IntArray,
    val xPlayer: TictactoePlayer, val oPlayer: TictactoePlayer
) {
    var currentPlayer = xPlayer
    fun setCell(viewId: Int, symbol: Char?) {
        val idx = viewsId.indexOf(viewId)
        board[idx / 3][idx % 3] = symbol
    }

    fun nextPlayer() {
        currentPlayer = if (currentPlayer == xPlayer) oPlayer else xPlayer
    }

    fun over(): Boolean {
        return allCellFilled() || currentPlayerWins()
    }

    fun currentPlayerWins(): Boolean {
        return TictactoeUtil.winner(board) == currentPlayer.symbol
    }

    fun allCellFilled(): Boolean {
        return TictactoeUtil.allCellFilled(board)
    }
}