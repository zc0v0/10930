package com.candygame;

import java.util.ArrayList;
import java.util.List;

public class ScoreSystem {
    private int totalScore;
    private int lastMatchScore;
    private int comboCount;
    private List<Integer> scoreHistory;
    private int baseScorePerCandy;
    private LevelGoal levelGoal;

    public ScoreSystem(LevelGoal levelGoal) {
        this.totalScore = 0;
        this.lastMatchScore = 0;
        this.comboCount = 0;
        this.scoreHistory = new ArrayList<>();
        this.baseScorePerCandy = 10;
        this.levelGoal = levelGoal;
    }

    public int calculateMatchScore(int matchCount, int chainLevel) {
        int baseScore = baseScorePerCandy * matchCount;
        
        int bonusScore = 0;
        if (matchCount > 3) {
            bonusScore += (matchCount - 3) * 5;
        }
        
        int chainMultiplier = 1 + chainLevel;
        
        int totalMatchScore = (baseScore + bonusScore) * chainMultiplier;
        
        return totalMatchScore;
    }

    public void addScore(int matchCount, int chainLevel) {
        int matchScore = calculateMatchScore(matchCount, chainLevel);
        totalScore += matchScore;
        lastMatchScore = matchScore;
        comboCount++;
        scoreHistory.add(matchScore);
        
        if (levelGoal != null) {
            levelGoal.addScore(matchScore);
        }
    }

    public void addColorProgress(CandyColor color, int count) {
        if (levelGoal != null) {
            levelGoal.addColorProgress(color, count);
        }
    }

    public void resetCombo() {
        comboCount = 0;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getLastMatchScore() {
        return lastMatchScore;
    }

    public int getComboCount() {
        return comboCount;
    }

    public List<Integer> getScoreHistory() {
        return new ArrayList<>(scoreHistory);
    }

    public int getBaseScorePerCandy() {
        return baseScorePerCandy;
    }

    public void setBaseScorePerCandy(int baseScorePerCandy) {
        this.baseScorePerCandy = baseScorePerCandy;
    }

    public void setLevelGoal(LevelGoal levelGoal) {
        this.levelGoal = levelGoal;
    }

    public void reset() {
        this.totalScore = 0;
        this.lastMatchScore = 0;
        this.comboCount = 0;
        this.scoreHistory.clear();
    }

    @Override
    public String toString() {
        return "当前分数: " + totalScore + 
               " | 本次消除得分: " + lastMatchScore + 
               " | 连击数: " + comboCount;
    }
}
