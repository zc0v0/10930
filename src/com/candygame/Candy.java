package com.candygame;

public class Candy {
    private int row;
    private int col;
    private CandyColor color;
    private boolean toBeRemoved;
    private boolean isAnimating;

    public Candy(int row, int col, CandyColor color) {
        this.row = row;
        this.col = col;
        this.color = color;
        this.toBeRemoved = false;
        this.isAnimating = false;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public CandyColor getColor() {
        return color;
    }

    public void setColor(CandyColor color) {
        this.color = color;
    }

    public boolean isToBeRemoved() {
        return toBeRemoved;
    }

    public void setToBeRemoved(boolean toBeRemoved) {
        this.toBeRemoved = toBeRemoved;
    }

    public boolean isAnimating() {
        return isAnimating;
    }

    public void setAnimating(boolean animating) {
        isAnimating = animating;
    }

    public boolean isAdjacent(Candy other) {
        int rowDiff = Math.abs(this.row - other.row);
        int colDiff = Math.abs(this.col - other.col);
        return (rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1);
    }

    public void swapPosition(Candy other) {
        int tempRow = this.row;
        int tempCol = this.col;
        this.row = other.row;
        this.col = other.col;
        other.row = tempRow;
        other.col = tempCol;
    }

    @Override
    public String toString() {
        return "Candy{" +
                "row=" + row +
                ", col=" + col +
                ", color=" + color.getName() +
                '}';
    }
}
