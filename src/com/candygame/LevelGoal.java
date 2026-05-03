package com.candygame;

import java.util.HashMap;
import java.util.Map;

public class LevelGoal {
    private int level;
    private int targetScore;
    private int movesAllowed;
    private Map<CandyColor, Integer> colorTargets;
    private int movesUsed;
    private int currentScore;
    private Map<CandyColor, Integer> colorProgress;

    public LevelGoal(int level) {
        this.level = level;
        this.colorTargets = new HashMap<>();
        this.colorProgress = new HashMap<>();
        initLevel(level);
    }

    private void initLevel(int level) {
        switch (level) {
            case 1:
                targetScore = 500;
                movesAllowed = 20;
                colorTargets.put(CandyColor.RED, 10);
                colorTargets.put(CandyColor.BLUE, 5);
                break;
            case 2:
                targetScore = 1000;
                movesAllowed = 18;
                colorTargets.put(CandyColor.GREEN, 12);
                colorTargets.put(CandyColor.YELLOW, 8);
                break;
            case 3:
                targetScore = 2000;
                movesAllowed = 15;
                colorTargets.put(CandyColor.ORANGE, 15);
                colorTargets.put(CandyColor.PURPLE, 10);
                break;
            default:
                targetScore = 500 * level;
                movesAllowed = Math.max(10, 25 - level);
                for (CandyColor color : CandyColor.values()) {
                    colorTargets.put(color, 5 + level);
                }
        }
        
        movesUsed = 0;
        currentScore = 0;
        for (CandyColor color : CandyColor.values()) {
            colorProgress.put(color, 0);
        }
    }

    public void addScore(int score) {
        this.currentScore += score;
    }

    public void addColorProgress(CandyColor color, int count) {
        if (colorProgress.containsKey(color)) {
            colorProgress.put(color, colorProgress.get(color) + count);
        }
    }

    public void useMove() {
        movesUsed++;
    }

    public int getMovesRemaining() {
        return movesAllowed - movesUsed;
    }

    public boolean isScoreGoalAchieved() {
        return currentScore >= targetScore;
    }

    public boolean isColorGoalsAchieved() {
        for (Map.Entry<CandyColor, Integer> entry : colorTargets.entrySet()) {
            CandyColor color = entry.getKey();
            int target = entry.getValue();
            int progress = colorProgress.getOrDefault(color, 0);
            if (progress < target) {
                return false;
            }
        }
        return true;
    }

    public boolean isLevelComplete() {
        return isScoreGoalAchieved() && isColorGoalsAchieved();
    }

    public boolean isGameOver() {
        return getMovesRemaining() <= 0 && !isLevelComplete();
    }

    public int getLevel() {
        return level;
    }

    public int getTargetScore() {
        return targetScore;
    }

    public int getMovesAllowed() {
        return movesAllowed;
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public int getMovesUsed() {
        return movesUsed;
    }

    public Map<CandyColor, Integer> getColorTargets() {
        return new HashMap<>(colorTargets);
    }

    public Map<CandyColor, Integer> getColorProgress() {
        return new HashMap<>(colorProgress);
    }

    public void reset() {
        initLevel(level);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("第 ").append(level).append(" 关\n");
        sb.append("目标分数: ").append(targetScore).append("\n");
        sb.append("可用步数: ").append(movesAllowed).append("\n");
        sb.append("颜色目标: ");
        for (Map.Entry<CandyColor, Integer> entry : colorTargets.entrySet()) {
            sb.append(entry.getKey().getName()).append(": ").append(entry.getValue()).append(", ");
        }
        return sb.toString();
    }
}
