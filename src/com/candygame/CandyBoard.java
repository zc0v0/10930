package com.candygame;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CandyBoard {
    public static final int ROWS = 8;
    public static final int COLS = 8;
    private Candy[][] board;
    private ScoreSystem scoreSystem;
    private LevelGoal levelGoal;
    private Candy selectedCandy;
    private boolean isAnimating;

    public CandyBoard(LevelGoal levelGoal) {
        this.levelGoal = levelGoal;
        this.scoreSystem = new ScoreSystem(levelGoal);
        this.board = new Candy[ROWS][COLS];
        this.selectedCandy = null;
        this.isAnimating = false;
        initializeBoard();
    }

    private void initializeBoard() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                board[row][col] = new Candy(row, col, CandyColor.getRandom());
            }
        }
        
        while (hasMatches()) {
            removeMatches();
            refillBoard();
        }
        
        ensureValidMoves();
        
        scoreSystem.reset();
        levelGoal.reset();
    }

    public Candy getCandy(int row, int col) {
        if (isValidPosition(row, col)) {
            return board[row][col];
        }
        return null;
    }

    public void selectCandy(Candy candy) {
        if (isAnimating) return;
        
        if (selectedCandy == null) {
            selectedCandy = candy;
        } else if (selectedCandy == candy) {
            selectedCandy = null;
        } else {
            if (selectedCandy.isAdjacent(candy)) {
                attemptSwap(selectedCandy, candy);
            }
            selectedCandy = null;
        }
    }

    public void selectCandy(int row, int col) {
        Candy candy = getCandy(row, col);
        if (candy != null) {
            selectCandy(candy);
        }
    }

    private void attemptSwap(Candy candy1, Candy candy2) {
        swap(candy1, candy2);
        
        if (hasMatches()) {
            levelGoal.useMove();
            processMatches();
        } else {
            swap(candy1, candy2);
        }
    }

    private void swap(Candy candy1, Candy candy2) {
        int row1 = candy1.getRow();
        int col1 = candy1.getCol();
        int row2 = candy2.getRow();
        int col2 = candy2.getCol();

        board[row1][col1] = candy2;
        board[row2][col2] = candy1;

        candy1.swapPosition(candy2);
    }

    public boolean hasMatches() {
        return !findMatches().isEmpty();
    }

    public Set<Candy> findMatches() {
        Set<Candy> matches = new HashSet<>();
        
        for (int row = 0; row < ROWS; row++) {
            List<Candy> horizontalMatch = findHorizontalMatch(row);
            if (horizontalMatch != null) {
                matches.addAll(horizontalMatch);
            }
        }
        
        for (int col = 0; col < COLS; col++) {
            List<Candy> verticalMatch = findVerticalMatch(col);
            if (verticalMatch != null) {
                matches.addAll(verticalMatch);
            }
        }
        
        return matches;
    }

    private List<List<Candy>> findAllHorizontalMatches(int row) {
        List<List<Candy>> allMatches = new ArrayList<>();
        List<Candy> currentMatch = new ArrayList<>();
        CandyColor currentColor = null;

        for (int col = 0; col < COLS; col++) {
            Candy candy = board[row][col];
            if (candy == null) {
                if (currentMatch.size() >= 3) {
                    allMatches.add(new ArrayList<>(currentMatch));
                }
                currentMatch.clear();
                currentColor = null;
                continue;
            }

            if (candy.getColor() == currentColor) {
                currentMatch.add(candy);
            } else {
                if (currentMatch.size() >= 3) {
                    allMatches.add(new ArrayList<>(currentMatch));
                }
                currentMatch.clear();
                currentMatch.add(candy);
                currentColor = candy.getColor();
            }
        }

        if (currentMatch.size() >= 3) {
            allMatches.add(currentMatch);
        }

        return allMatches;
    }

    private List<List<Candy>> findAllVerticalMatches(int col) {
        List<List<Candy>> allMatches = new ArrayList<>();
        List<Candy> currentMatch = new ArrayList<>();
        CandyColor currentColor = null;

        for (int row = 0; row < ROWS; row++) {
            Candy candy = board[row][col];
            if (candy == null) {
                if (currentMatch.size() >= 3) {
                    allMatches.add(new ArrayList<>(currentMatch));
                }
                currentMatch.clear();
                currentColor = null;
                continue;
            }

            if (candy.getColor() == currentColor) {
                currentMatch.add(candy);
            } else {
                if (currentMatch.size() >= 3) {
                    allMatches.add(new ArrayList<>(currentMatch));
                }
                currentMatch.clear();
                currentMatch.add(candy);
                currentColor = candy.getColor();
            }
        }

        if (currentMatch.size() >= 3) {
            allMatches.add(currentMatch);
        }

        return allMatches;
    }

    private List<Candy> findHorizontalMatch(int row) {
        List<List<Candy>> allMatches = findAllHorizontalMatches(row);
        if (allMatches.isEmpty()) {
            return null;
        }
        List<Candy> result = new ArrayList<>();
        for (List<Candy> match : allMatches) {
            result.addAll(match);
        }
        return result;
    }

    private List<Candy> findVerticalMatch(int col) {
        List<List<Candy>> allMatches = findAllVerticalMatches(col);
        if (allMatches.isEmpty()) {
            return null;
        }
        List<Candy> result = new ArrayList<>();
        for (List<Candy> match : allMatches) {
            result.addAll(match);
        }
        return result;
    }

    public void processMatches() {
        int chainLevel = 0;
        scoreSystem.resetCombo();
        
        while (hasMatches()) {
            Set<Candy> matches = findMatches();
            
            for (Candy candy : matches) {
                candy.setToBeRemoved(true);
            }
            
            if (matches.isEmpty()) {
                break;
            }
            
            for (Candy candy : matches) {
                scoreSystem.addColorProgress(candy.getColor(), 1);
            }
            
            int matchCount = matches.size();
            scoreSystem.addScore(matchCount, chainLevel);
            
            removeMatches();
            dropCandies();
            refillBoard();
            
            chainLevel++;
        }
        
        if (!hasValidMoves()) {
            ensureValidMoves();
        }
    }

    private void removeMatches() {
        Set<Candy> matches = findMatches();
        for (Candy candy : matches) {
            board[candy.getRow()][candy.getCol()] = null;
        }
    }

    private void dropCandies() {
        for (int col = 0; col < COLS; col++) {
            List<Candy> candiesInColumn = new ArrayList<>();
            
            for (int row = ROWS - 1; row >= 0; row--) {
                if (board[row][col] != null) {
                    candiesInColumn.add(board[row][col]);
                }
            }
            
            for (int row = 0; row < ROWS; row++) {
                board[row][col] = null;
            }
            
            int newRow = ROWS - 1;
            for (Candy candy : candiesInColumn) {
                candy.setRow(newRow);
                candy.setCol(col);
                board[newRow][col] = candy;
                newRow--;
            }
        }
    }

    private void refillBoard() {
        for (int col = 0; col < COLS; col++) {
            for (int row = 0; row < ROWS; row++) {
                if (board[row][col] == null) {
                    board[row][col] = new Candy(row, col, CandyColor.getRandom());
                }
            }
        }
    }

    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    public boolean hasValidMoves() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (col + 1 < COLS) {
                    Candy candy1 = board[row][col];
                    Candy candy2 = board[row][col + 1];
                    if (candy1 != null && candy2 != null) {
                        swap(candy1, candy2);
                        boolean hasMatch = hasMatches();
                        swap(candy1, candy2);
                        if (hasMatch) {
                            return true;
                        }
                    }
                }
                
                if (row + 1 < ROWS) {
                    Candy candy1 = board[row][col];
                    Candy candy2 = board[row + 1][col];
                    if (candy1 != null && candy2 != null) {
                        swap(candy1, candy2);
                        boolean hasMatch = hasMatches();
                        swap(candy1, candy2);
                        if (hasMatch) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public void shuffleBoard() {
        List<Candy> allCandies = new ArrayList<>();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (board[row][col] != null) {
                    allCandies.add(board[row][col]);
                }
            }
        }
        
        java.util.Collections.shuffle(allCandies);
        
        int index = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (index < allCandies.size()) {
                    Candy candy = allCandies.get(index);
                    candy.setRow(row);
                    candy.setCol(col);
                    board[row][col] = candy;
                    index++;
                }
            }
        }
    }

    public void ensureValidMoves() {
        int attempts = 0;
        while (!hasValidMoves() && attempts < 100) {
            shuffleBoard();
            attempts++;
        }
        
        while (hasMatches()) {
            removeMatches();
            refillBoard();
        }
        
        attempts = 0;
        while (!hasValidMoves() && attempts < 100) {
            shuffleBoard();
            while (hasMatches()) {
                removeMatches();
                refillBoard();
            }
            attempts++;
        }
        
        if (attempts >= 100) {
            initializeBoard();
        }
    }

    public Candy getSelectedCandy() {
        return selectedCandy;
    }

    public ScoreSystem getScoreSystem() {
        return scoreSystem;
    }

    public LevelGoal getLevelGoal() {
        return levelGoal;
    }

    public boolean isAnimating() {
        return isAnimating;
    }

    public void setAnimating(boolean animating) {
        isAnimating = animating;
    }

    public void reset() {
        initializeBoard();
        selectedCandy = null;
        isAnimating = false;
    }

    public void printBoard() {
        System.out.println("当前棋盘:");
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Candy candy = board[row][col];
                if (candy == null) {
                    System.out.print("  ");
                } else {
                    System.out.print(candy.getColor().getName() + " ");
                }
            }
            System.out.println();
        }
    }
}
