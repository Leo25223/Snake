package com.snake;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * 贪吃蛇游戏 - 主入口类
 * 支持全屏、暂停、10级速度、精美色彩
 */
public class SnakeGame extends JFrame {
    
    private static final long serialVersionUID = 1L;
    
    private GamePanel gamePanel;
    private JMenuBar menuBar;
    private JMenu gameMenu, helpMenu;
    private JMenuItem pauseItem, restartItem, fullScreenItem, exitItem;
    private JMenuItem aboutItem, howToPlayItem;
    private JCheckBoxMenuItem fullScreenCheck;
    
    private boolean isFullScreen = false;
    private GraphicsDevice device;
    private Rectangle normalBounds;
    
    public SnakeGame() {
        setTitle("🐍 贪吃蛇 Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        
        // 获取屏幕设备
        device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        
        // 创建游戏面板
        gamePanel = new GamePanel();
        add(gamePanel, BorderLayout.CENTER);
        
        // 创建菜单栏
        createMenuBar();
        
        // 设置窗口大小
        setSize(800, 650);
        setLocationRelativeTo(null);
        
        // 键盘控制
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();
                
                // F11 切换全屏
                if (key == KeyEvent.VK_F11) {
                    toggleFullScreen();
                    return;
                }
                
                // 空格键暂停/继续
                if (key == KeyEvent.VK_SPACE) {
                    gamePanel.togglePause();
                    updatePauseMenuText();
                    return;
                }
                
                // 方向键控制蛇
                if (!gamePanel.isPaused() && !gamePanel.isGameOver()) {
                    switch (key) {
                        case KeyEvent.VK_UP:
                            gamePanel.setDirection(Direction.UP);
                            break;
                        case KeyEvent.VK_DOWN:
                            gamePanel.setDirection(Direction.DOWN);
                            break;
                        case KeyEvent.VK_LEFT:
                            gamePanel.setDirection(Direction.LEFT);
                            break;
                        case KeyEvent.VK_RIGHT:
                            gamePanel.setDirection(Direction.RIGHT);
                            break;
                        case KeyEvent.VK_W:
                            gamePanel.setDirection(Direction.UP);
                            break;
                        case KeyEvent.VK_S:
                            gamePanel.setDirection(Direction.DOWN);
                            break;
                        case KeyEvent.VK_A:
                            gamePanel.setDirection(Direction.LEFT);
                            break;
                        case KeyEvent.VK_D:
                            gamePanel.setDirection(Direction.RIGHT);
                            break;
                    }
                }
            }
        });
        
        setFocusable(true);
        requestFocusInWindow();
    }
    
    private void createMenuBar() {
        menuBar = new JMenuBar();
        menuBar.setBackground(new Color(45, 45, 45));
        menuBar.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        
        // 游戏菜单
        gameMenu = new JMenu("游戏");
        gameMenu.setForeground(Color.WHITE);
        gameMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        pauseItem = new JMenuItem("暂停 (空格)");
        pauseItem.addActionListener(e -> {
            gamePanel.togglePause();
            updatePauseMenuText();
        });
        
        restartItem = new JMenuItem("重新开始");
        restartItem.addActionListener(e -> gamePanel.restartGame());
        
        fullScreenCheck = new JCheckBoxMenuItem("全屏模式 (F11)");
        fullScreenCheck.addActionListener(e -> toggleFullScreen());
        
        exitItem = new JMenuItem("退出");
        exitItem.addActionListener(e -> System.exit(0));
        
        gameMenu.add(pauseItem);
        gameMenu.addSeparator();
        gameMenu.add(restartItem);
        gameMenu.addSeparator();
        gameMenu.add(fullScreenCheck);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        menuBar.add(gameMenu);
        
        // 帮助菜单
        helpMenu = new JMenu("帮助");
        helpMenu.setForeground(Color.WHITE);
        helpMenu.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        howToPlayItem = new JMenuItem("如何游戏");
        howToPlayItem.addActionListener(e -> showHowToPlay());
        
        aboutItem = new JMenuItem("关于");
        aboutItem.addActionListener(e -> showAbout());
        
        helpMenu.add(howToPlayItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutItem);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    private void updatePauseMenuText() {
        if (gamePanel.isPaused()) {
            pauseItem.setText("继续 (空格)");
        } else {
            pauseItem.setText("暂停 (空格)");
        }
    }
    
    private void toggleFullScreen() {
        isFullScreen = !isFullScreen;
        dispose();
        
        if (isFullScreen) {
            normalBounds = getBounds();
            setUndecorated(true);
            setExtendedState(JFrame.MAXIMIZED_BOTH);
            if (device.isFullScreenSupported()) {
                device.setFullScreenWindow(this);
            }
        } else {
            setUndecorated(false);
            device.setFullScreenWindow(null);
            setBounds(normalBounds);
            setLocationRelativeTo(null);
        }
        
        setVisible(true);
        fullScreenCheck.setSelected(isFullScreen);
        requestFocusInWindow();
    }
    
    private void showHowToPlay() {
        String message = "🐍 贪吃蛇游戏指南\n\n"
            + "控制方式：\n"
            + "  ↑ ↓ ← → 或 W A S D 控制方向\n"
            + "  空格键 - 暂停/继续\n"
            + "  F11 - 切换全屏\n\n"
            + "游戏规则：\n"
            + "  1. 控制蛇头吃到食物即可增长并得分\n"
            + "  2. 撞到墙壁或自身则游戏结束\n"
            + "  3. 每吃5个食物等级提升，速度加快\n"
            + "  4. 共有10个等级，等级越高速度越快\n\n"
            + "💡 提示：不同颜色的食物分值不同！";
        
        JOptionPane.showMessageDialog(this, message, "如何游戏", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showAbout() {
        String message = "🐍 贪吃蛇 Snake Game\n\n"
            + "版本：1.0\n"
            + "开发语言：Java (JavaSE-21)\n"
            + "包名：com.snake\n\n"
            + "✨ 特色功能：\n"
            + "  · 全屏模式\n"
            + "  · 暂停/继续\n"
            + "  · 10级速度\n"
            + "  · 彩色渐变蛇身\n"
            + "  · 特效食物系统\n"
            + "  · 精美UI界面";
        
        JOptionPane.showMessageDialog(this, message, "关于", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            SnakeGame game = new SnakeGame();
            game.setVisible(true);
        });
    }
}
