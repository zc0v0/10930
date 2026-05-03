package com.candygame;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;

public class CandyGameGUI extends JFrame {
    private static final int CELL_SIZE = 80;
    private static final int PADDING = 15;
    
    private CandyBoard board;
    private LevelGoal levelGoal;
    private ScoreSystem scoreSystem;
    private int currentLevel;
    
    private JPanel boardPanel;
    private JLabel scoreLabel;
    private JLabel movesLabel;
    private JLabel levelLabel;
    private JLabel targetScoreLabel;
    private JPanel colorProgressPanel;
    private CandyButton[][] candyButtons;
    
    public CandyGameGUI() {
        currentLevel = 1;
        initializeGame();
        initializeUI();
    }
    
    private void initializeGame() {
        levelGoal = new LevelGoal(currentLevel);
        board = new CandyBoard(levelGoal);
        scoreSystem = board.getScoreSystem();
    }
    
    private void initializeUI() {
        setTitle("三消益智小游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        
        JPanel topPanel = createTopPanel();
        mainPanel.add(topPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = createCenterPanel();
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        topPanel.setBorder(BorderFactory.createTitledBorder("游戏信息"));
        
        JPanel infoRow1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        levelLabel = new JLabel("关卡: 第 " + currentLevel + " 关");
        levelLabel.setFont(new Font("宋体", Font.BOLD, 14));
        scoreLabel = new JLabel("当前分数: 0");
        scoreLabel.setFont(new Font("宋体", Font.BOLD, 14));
        targetScoreLabel = new JLabel("目标分数: " + levelGoal.getTargetScore());
        targetScoreLabel.setFont(new Font("宋体", Font.BOLD, 14));
        
        infoRow1.add(levelLabel);
        infoRow1.add(scoreLabel);
        infoRow1.add(targetScoreLabel);
        
        JPanel infoRow2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        movesLabel = new JLabel("剩余步数: " + levelGoal.getMovesRemaining());
        movesLabel.setFont(new Font("宋体", Font.BOLD, 14));
        
        infoRow2.add(movesLabel);
        
        topPanel.add(infoRow1);
        topPanel.add(infoRow2);
        
        return topPanel;
    }
    
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        
        boardPanel = new JPanel(new GridLayout(CandyBoard.ROWS, CandyBoard.COLS));
        boardPanel.setBorder(BorderFactory.createTitledBorder("游戏棋盘"));
        boardPanel.setPreferredSize(new Dimension(
            CandyBoard.COLS * CELL_SIZE,
            CandyBoard.ROWS * CELL_SIZE
        ));
        
        candyButtons = new CandyButton[CandyBoard.ROWS][CandyBoard.COLS];
        
        for (int row = 0; row < CandyBoard.ROWS; row++) {
            for (int col = 0; col < CandyBoard.COLS; col++) {
                CandyButton button = new CandyButton(row, col);
                button.setPreferredSize(new Dimension(CELL_SIZE - 2, CELL_SIZE - 2));
                button.addMouseListener(new CandyMouseListener(row, col));
                candyButtons[row][col] = button;
                boardPanel.add(button);
            }
        }
        
        updateBoardDisplay();
        
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("颜色目标进度"));
        
        colorProgressPanel = new JPanel();
        colorProgressPanel.setLayout(new BoxLayout(colorProgressPanel, BoxLayout.Y_AXIS));
        updateColorProgressDisplay();
        
        rightPanel.add(colorProgressPanel, BorderLayout.NORTH);
        
        centerPanel.add(boardPanel, BorderLayout.CENTER);
        centerPanel.add(rightPanel, BorderLayout.EAST);
        
        return centerPanel;
    }
    
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton restartButton = new JButton("重新开始");
        restartButton.setFont(new Font("宋体", Font.BOLD, 14));
        restartButton.addActionListener(e -> restartGame());
        
        JButton nextLevelButton = new JButton("下一关");
        nextLevelButton.setFont(new Font("宋体", Font.BOLD, 14));
        nextLevelButton.addActionListener(e -> nextLevel());
        
        bottomPanel.add(restartButton);
        bottomPanel.add(nextLevelButton);
        
        return bottomPanel;
    }
    
    private void updateBoardDisplay() {
        for (int row = 0; row < CandyBoard.ROWS; row++) {
            for (int col = 0; col < CandyBoard.COLS; col++) {
                Candy candy = board.getCandy(row, col);
                if (candy != null) {
                    candyButtons[row][col].setCandyColor(candy.getColor());
                    
                    Candy selected = board.getSelectedCandy();
                    if (selected != null && selected.getRow() == row && selected.getCol() == col) {
                        candyButtons[row][col].setSelected(true);
                    } else {
                        candyButtons[row][col].setSelected(false);
                    }
                }
            }
        }
        boardPanel.revalidate();
        boardPanel.repaint();
    }
    
    private void updateColorProgressDisplay() {
        colorProgressPanel.removeAll();
        
        Map<CandyColor, Integer> targets = levelGoal.getColorTargets();
        Map<CandyColor, Integer> progress = levelGoal.getColorProgress();
        
        for (Map.Entry<CandyColor, Integer> entry : targets.entrySet()) {
            CandyColor color = entry.getKey();
            int target = entry.getValue();
            int current = progress.getOrDefault(color, 0);
            
            JPanel colorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            
            JLabel colorLabel = new JLabel();
            colorLabel.setOpaque(true);
            colorLabel.setBackground(color.getColor());
            colorLabel.setPreferredSize(new Dimension(30, 30));
            colorLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            
            JLabel progressLabel = new JLabel(color.getName() + ": " + current + "/" + target);
            progressLabel.setFont(new Font("宋体", Font.PLAIN, 12));
            
            colorPanel.add(colorLabel);
            colorPanel.add(progressLabel);
            
            colorProgressPanel.add(colorPanel);
        }
        
        colorProgressPanel.revalidate();
        colorProgressPanel.repaint();
    }
    
    private void updateInfoDisplay() {
        scoreLabel.setText("当前分数: " + scoreSystem.getTotalScore());
        movesLabel.setText("剩余步数: " + levelGoal.getMovesRemaining());
        targetScoreLabel.setText("目标分数: " + levelGoal.getTargetScore());
        levelLabel.setText("关卡: 第 " + currentLevel + " 关");
    }
    
    private class CandyButton extends JPanel {
        private int row;
        private int col;
        private CandyColor candyColor;
        private boolean isSelected;
        
        public CandyButton(int row, int col) {
            this.row = row;
            this.col = col;
            this.isSelected = false;
            setOpaque(true);
            setBorder(BorderFactory.createLineBorder(Color.GRAY));
        }
        
        public void setCandyColor(CandyColor color) {
            this.candyColor = color;
            repaint();
        }
        
        public void setSelected(boolean selected) {
            this.isSelected = selected;
            if (selected) {
                setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
            } else {
                setBorder(BorderFactory.createLineBorder(Color.GRAY));
            }
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (candyColor != null) {
                int width = getWidth();
                int height = getHeight();
                int padding = 5;
                
                g2d.setColor(candyColor.getColor());
                g2d.fillRoundRect(padding, padding, width - 2 * padding, height - 2 * padding, 15, 15);
                
                g2d.setColor(Color.WHITE);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                g2d.fillRoundRect(padding + 5, padding + 5, (width - 2 * padding) / 2, (height - 2 * padding) / 3, 10, 10);
                
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                g2d.setColor(candyColor.getColor().darker());
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(padding, padding, width - 2 * padding, height - 2 * padding, 15, 15);
            }
        }
    }
    
    private class CandyMouseListener extends MouseAdapter {
        private int row;
        private int col;
        
        public CandyMouseListener(int row, int col) {
            this.row = row;
            this.col = col;
        }
        
        @Override
        public void mouseClicked(MouseEvent e) {
            if (levelGoal.isGameOver() || levelGoal.isLevelComplete()) {
                return;
            }
            
            board.selectCandy(row, col);
            updateBoardDisplay();
            updateInfoDisplay();
            updateColorProgressDisplay();
            
            checkGameState();
        }
    }
    
    private void checkGameState() {
        if (levelGoal.isLevelComplete()) {
            JOptionPane.showMessageDialog(this, 
                "恭喜！你通过了第 " + currentLevel + " 关！\n" +
                "最终分数: " + scoreSystem.getTotalScore(),
                "关卡完成！", 
                JOptionPane.INFORMATION_MESSAGE);
        } else if (levelGoal.isGameOver()) {
            JOptionPane.showMessageDialog(this, 
                "游戏结束！\n" +
                "当前分数: " + scoreSystem.getTotalScore() + "\n" +
                "目标分数: " + levelGoal.getTargetScore(),
                "游戏结束", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void restartGame() {
        int choice = JOptionPane.showConfirmDialog(this, 
            "确定要重新开始当前关卡吗？",
            "确认", 
            JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            initializeGame();
            updateBoardDisplay();
            updateInfoDisplay();
            updateColorProgressDisplay();
        }
    }
    
    private void nextLevel() {
        if (levelGoal.isLevelComplete()) {
            currentLevel++;
            initializeGame();
            updateBoardDisplay();
            updateInfoDisplay();
            updateColorProgressDisplay();
            JOptionPane.showMessageDialog(this, 
                "开始第 " + currentLevel + " 关！",
                "新关卡", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                "请先完成当前关卡！",
                "提示", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
}
