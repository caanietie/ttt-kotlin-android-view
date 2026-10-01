package com.authority.tictactoe

object Minimax {
    fun botWillPlay(board: Array<Array<Char?>>): Int {
        val numCells = board.size * board[0].size
        var move = (0..<numCells).random()
        var bestScore = Int.MIN_VALUE
        for (idx in 0..<numCells)
            if (board[idx / 3][idx % 3] == null) {
                board[idx / 3][idx % 3] = 'O'
                val score = minimax(board, 0, false)
                board[idx / 3][idx % 3] = null
                if (score > bestScore) {
                    bestScore = score
                    move = idx
                }
            }
        return move
    }

    private fun minimax(board: Array<Array<Char?>>, depth: Int, isMax: Boolean): Int {
        val winInfo = TictactoeUtil.winner(board)
        if (winInfo != null) {
            if (winInfo.first == 'O') return 10 - depth // prefer faster wins
            if (winInfo.first == 'X') return depth - 10 // prefer slower losses
        }

        if (TictactoeUtil.allCellFilled(board)) return 0

        val numCells = board.size * board[0].size - 1
        if (isMax) { // Maximizing turn for O
            var bestScore = Int.MIN_VALUE
            for (idx in 0..numCells)
                if (board[idx / 3][idx % 3] == null) {
                    board[idx / 3][idx % 3] = 'O'
                    bestScore = maxOf(bestScore, minimax(board, depth + 1, false))
                    board[idx / 3][idx % 3] = null
                }
            return bestScore
        } else { // Minimizing turn for X
            var bestScore = Int.MAX_VALUE
            for (idx in 0..numCells)
                if (board[idx / 3][idx % 3] == null) {
                    board[idx / 3][idx % 3] = 'X'
                    bestScore = minOf(bestScore, minimax(board, depth + 1, true))
                    board[idx / 3][idx % 3] = null
                }
            return bestScore
        }
    }
}
