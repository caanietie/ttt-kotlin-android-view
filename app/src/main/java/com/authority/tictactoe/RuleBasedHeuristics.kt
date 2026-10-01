package com.authority.tictactoe

/**
 * The Rule-based heuristics system evaluates a board against a fixed,
 * ordered set of strategic rules. It executes the highest priority rule
 */
object RuleBasedHeuristics {
    fun botWillPlay(board: Array<Array<Char?>>): Int {
        // Priority 1: Win if possible
        findWinningMove(board, 'O')?.let { return it }
        // Priority 2: Block X from winning on next turn
        findWinningMove(board, 'X')?.let { return it }
        // Priority 3: Create a fork (two setup lines to win)
        findForkMove(board)?.let { return it }
        // Priority 4: Block opponent's potential fork
        findForkBlockMove(board)?.let { return it }
        // Priority 5: Take the center if open
        if (board[1][1] == null) return 4
        // Priority 6: Take opposite corner of opponent
        findOppositeCorner(board)?.let { return it }
        // Priority 7: Take any open corner
        findOpenMove(board, listOf(0, 2, 6, 8))?.let { return it }
        // Priority 8: Take any open side (edge)
        findOpenMove(board, listOf(1, 3, 5, 7))?.let { return it }
        return (0..<board.size * board[0].size).random()
    }

    private fun findWinningMove(board: Array<Array<Char?>>, player: Char): Int? {
        for (idx in 0..<board.size * board[0].size)
            if (board[idx / 3][idx % 3] == null) {
                board[idx / 3][idx % 3] = player
                val winInfo = TictactoeUtil.winner(board)
                if (winInfo != null && winInfo.first == player) return idx
                board[idx / 3][idx % 3] = null
            }
        return null
    }

    private fun findForkMove(board: Array<Array<Char?>>): Int? {
        for (idx in 0..<board.size * board[0].size)
            if (board[idx / 3][idx % 3] == null) {
                board[idx / 3][idx % 3] = 'O'
                if (countWinningThreats(board, 'O') >= 2) return idx
                board[idx / 3][idx % 3] = null
            }
        return null
    }

    private fun findForkBlockMove(board: Array<Array<Char?>>): Int? {
        val forkPositions = mutableListOf<Int>()
        for (idx in 0..<board.size * board[0].size)
            if (board[idx / 3][idx % 3] == null) {
                board[idx / 3][idx % 3] = 'X'
                if (countWinningThreats(board, 'X') >= 2) forkPositions.add(idx)
                board[idx / 3][idx % 3] = null
            }

        if (forkPositions.isEmpty()) return null

        // if the opponent has a double-corner fork threat (e.g. opposite corners),
        // O must play an edge to force X to respond rather than fork
        if (forkPositions.size > 1) return findOpenMove(board, listOf(1, 3, 5, 7))
        return forkPositions.first()
    }

    private fun countWinningThreats(board: Array<Array<Char?>>, player: Char): Int {
        var count = 0
        for (idx in 0..<board.size * board[0].size)
            if (board[idx / 3][idx % 3] == null) {
                board[idx / 3][idx % 3] = player
                val winInfo = TictactoeUtil.winner(board)
                if (winInfo != null && winInfo.first == player) count++
                board[idx / 3][idx % 3] = null
            }
        return count
    }

    private fun findOppositeCorner(board: Array<Array<Char?>>): Int? {
        val pairs = listOf(Pair(0, 8), Pair(2, 6), Pair(6, 2), Pair(8, 0))
        for ((idx, emp) in pairs)
            if (board[idx / 3][idx % 3] == 'X' && board[emp / 3][emp % 3] == null)
                return emp
        return null
    }

    private fun findOpenMove(board: Array<Array<Char?>>, list: List<Int>): Int? {
        return list.firstOrNull { idx -> board[idx / 3][idx % 3] == null }
    }
}