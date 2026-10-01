package com.authority.tictactoe

/**
 * The algorithm used here is the AlphaBeta Pruned Tree tic-tac-toe algorithm.
 * CPU  usage is lower compared to the Minimax Full Exhaustive Tree algorithm
 */
object AlphaBeta {
    fun botWillPlay(board: Array<Array<Char?>>): Int {
        val numCells = board.size * board[0].size
        var move = (0..<numCells).random()
        var bestScore = Int.MIN_VALUE
        for (idx in 0..<numCells)
            if (board[idx / 3][idx % 3] == null) {
                board[idx / 3][idx % 3] = 'O'
                val score = alphaBeta(board, 0, false, Int.MIN_VALUE, Int.MAX_VALUE)
                board[idx / 3][idx % 3] = null
                if (score > bestScore) {
                    bestScore = score
                    move = idx
                }
            }
        return move
    }

    private fun alphaBeta(
        board: Array<Array<Char?>>, depth: Int, isMax: Boolean, alpha: Int, beta: Int
    ): Int {
        var currentAlpha = alpha
        var currentBeta = beta

        val winInfo = TictactoeUtil.winner(board)
        if (winInfo != null) {
            if (winInfo.first == '0') return 10 - depth // prefer faster wins
            if (winInfo.first == 'X') return depth - 10 // prefer slower losses
        }

        if (TictactoeUtil.allCellFilled(board)) return 0

        val numCells = board.size * board[0].size - 1
        if (isMax) { // Maximizing turn for O
            var bestScore = Int.MIN_VALUE
            for (idx in 0..numCells)
                if (board[idx / 3][idx % 3] == null) {
                    board[idx / 3][idx % 3] = 'O'
                    val score = alphaBeta(board, depth + 1, false, currentAlpha, currentBeta)
                    board[idx / 3][idx % 3] = null
                    bestScore = maxOf(bestScore, score)
                    currentAlpha = maxOf(currentAlpha, score)
                    if (currentBeta <= currentAlpha) return bestScore
                }
            return bestScore
        } else { // Minimizing turn for X
            var bestScore = Int.MAX_VALUE
            for (idx in 0..numCells)
                if (board[idx / 3][idx % 3] == null) {
                    board[idx / 3][idx % 3] = 'X'
                    val score = alphaBeta(board, depth + 1, true, currentAlpha, currentBeta)
                    board[idx / 3][idx % 3] = null
                    bestScore = minOf(bestScore, score)
                    currentBeta = minOf(currentBeta, score)
                    if (currentBeta <= currentAlpha) return bestScore
                }
            return bestScore
        }
    }
}
