package com.candygame;

import javax.swing.*;

public class CandyGame {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new CandyGameGUI();
        });
        
        System.out.println("三消益智小游戏已启动！");
        System.out.println("游戏规则:");
        System.out.println("1. 点击一个糖果选中它");
        System.out.println("2. 再点击相邻的糖果进行交换");
        System.out.println("3. 三个或以上相同颜色糖果连成一线即可消除");
        System.out.println("4. 完成关卡目标即可进入下一关");
        System.out.println("5. 步数用完游戏结束");
    }
}
