package com.snake;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

/**
 * 贪吃蛇游戏主面板 - 负责渲染和游戏逻辑
 */
public class GamePanel extends JPanel implements ActionListener {
    
    private static final long serialVersionUID = 1L;
    
    // 网格常量
    public static final int COL_COUNT = 30;
    public static final int ROW_COUNT = 22;
    
    private Timer timer;
    private Snake snake;
    private Food food;
    private Random random;
    
    // 游戏状态
    private boolean isRunning = false;
    private boolean isPaused = false;
    private boolean isGameOver = false;
    private int score = 0;
    private int level = 1;
    private int foodEaten = 0;
    private int highScore = 0;
    
    // 速度配置（10级）
    private static final int[] LEVEL_SPEEDS = {
        200, 180, 160, 140, 120, 100, 85, 70, 55, 40
    };
    
    // 颜色主题
    private static final Color BG_COLOR = new Color(15, 15, 25);
    private static final Color GRID_COLOR = new Color(25, 30, 40);
    private static final Color WALL_COLOR = new Color(50, 60, 80);
    private static final Color INFO_BG = new Color(20, 22, 35, 200);
    private static final Color TEXT_GLOW = new Color(100, 200, 255, 80);
    
    private int cellSize;
    private int gameWidth;
    private int gameHeight;
    private int offsetX;
    private int offsetY;
    
    // 粒子特效
    private java.util.List<Particle> particles = new java.util.ArrayList<>();
    
    public GamePanel() {
        setBackground(BG_COLOR);
        setDoubleBuffered(true);
        
        random = new Random();
        snake = new Snake();
        food = new Food();
        
        // 加载最高分
        highScore = loadHighScore();
        
        isRunning = true;
        startTimer();
    }
    
    private void startTimer() {
        int delay = LEVEL_SPEEDS[level - 1];
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(delay, this);
        timer.start();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!isRunning || isPaused || isGameOver) {
            return;
        }
        
        // 移动蛇
        GamePoint newHead = snake.move();
        
        // 检查是否吃到食物
        if (newHead.equals(food.getPosition())) {
            snake.grow();
            score += food.getScore();
            foodEaten++;
            
            // 生成粒子特效
            spawnParticles(food.getPosition(), food.getColor());
            
            // 检查升级
            int newLevel = Math.min(foodEaten / 5 + 1, 10);
            if (newLevel != level) {
                level = newLevel;
                startTimer();
            }
            
            // 生成新食物
            food.spawn(snake);
            
            // 更新最高分
            if (score > highScore) {
                highScore = score;
                saveHighScore(highScore);
            }
        }
        
        // 碰撞检测
        if (snake.hitsWall() || snake.hitsSelf()) {
            isGameOver = true;
            timer.stop();
        }
        
        // 更新粒子
        updateParticles();
        
        repaint();
    }
    
    private void spawnParticles(GamePoint pos, Color color) {
        for (int i = 0; i < 20; i++) {
            particles.add(new Particle(
                pos.x * cellSize + cellSize / 2 + offsetX,
                pos.y * cellSize + cellSize / 2 + offsetY,
                color
            ));
        }
    }
    
    private void updateParticles() {
        particles.removeIf(p -> !p.update());
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        calculateDimensions();
        drawBackground(g2d);
        drawGrid(g2d);
        drawWalls(g2d);
        
        if (!isGameOver) {
            food.draw(g2d, cellSize, offsetX, offsetY);
            snake.draw(g2d, cellSize, offsetX, offsetY);
            drawParticles(g2d);
        }
        
        drawInfoPanel(g2d);
        
        if (isPaused && !isGameOver) {
            drawOverlay(g2d, "⏸ 暂停", "按 空格键 继续");
        }
        
        if (isGameOver) {
            drawOverlay(g2d, "💀 游戏结束", "按 重新开始 再来一局");
            drawGameOverStats(g2d);
        }
    }
    
    private void calculateDimensions() {
        int panelWidth = getWidth();
        int panelHeight = getHeight();
        
        cellSize = Math.min((panelWidth - 60) / COL_COUNT, (panelHeight - 60) / ROW_COUNT);
        cellSize = Math.max(cellSize, 12);
        
        gameWidth = cellSize * (COL_COUNT - 2);
        gameHeight = cellSize * (ROW_COUNT - 2);
        
        offsetX = (panelWidth - gameWidth) / 2 - cellSize;
        offsetY = (panelHeight - gameHeight) / 2 - cellSize;
    }
    
    private void drawBackground(Graphics2D g) {
        g.setColor(BG_COLOR);
        g.fillRect(0, 0, getWidth(), getHeight());
        
        // 星空背景装饰
        g.setColor(new Color(255, 255, 255, 10));
        for (int i = 0; i < 50; i++) {
            int sx = random.nextInt(getWidth());
            int sy = random.nextInt(getHeight());
            g.fillOval(sx, sy, 2, 2);
        }
    }
    
    private void drawGrid(Graphics2D g) {
        g.setColor(GRID_COLOR);
        for (int i = 1; i < COL_COUNT - 1; i++) {
            g.drawLine(offsetX + i * cellSize, offsetY + cellSize,
                      offsetX + i * cellSize, offsetY + (ROW_COUNT - 1) * cellSize);
        }
        for (int i = 1; i < ROW_COUNT - 1; i++) {
            g.drawLine(offsetX + cellSize, offsetY + i * cellSize,
                      offsetX + (COL_COUNT - 1) * cellSize, offsetY + i * cellSize);
        }
    }
    
    private void drawWalls(Graphics2D g) {
        g.setColor(WALL_COLOR);
        g.setStroke(new BasicStroke(3));
        
        // 上
        g.fillRect(offsetX + cellSize, offsetY + cellSize / 2,
                  (COL_COUNT - 2) * cellSize, cellSize / 2);
        // 下
        g.fillRect(offsetX + cellSize, offsetY + (ROW_COUNT - 1) * cellSize,
                  (COL_COUNT - 2) * cellSize, cellSize / 2);
        // 左
        g.fillRect(offsetX + cellSize / 2, offsetY + cellSize,
                  cellSize / 2, (ROW_COUNT - 2) * cellSize);
        // 右
        g.fillRect(offsetX + (COL_COUNT - 1) * cellSize, offsetY + cellSize,
                  cellSize / 2, (ROW_COUNT - 2) * cellSize);
        
        // 墙壁装饰光效
        g.setColor(new Color(100, 150, 200, 30));
        g.setStroke(new BasicStroke(1));
        g.drawRect(offsetX + cellSize, offsetY + cellSize,
                  (COL_COUNT - 2) * cellSize, (ROW_COUNT - 2) * cellSize);
    }
    
    private void drawInfoPanel(Graphics2D g) {
        int panelWidth = getWidth();
        
        // 半透明背景
        g.setColor(INFO_BG);
        g.fillRoundRect(10, 10, panelWidth - 20, 50, 10, 10);
        
        g.setFont(new Font("微软雅黑", Font.BOLD, 16));
        
        // 分数
        g.setColor(new Color(255, 215, 0));
        String scoreText = String.format("🏆 得分: %d", score);
        g.drawString(scoreText, 30, 43);
        
        // 最高分
        g.setColor(new Color(155, 89, 182));
        String highScoreText = String.format("👑 最高: %d", highScore);
        g.drawString(highScoreText, 180, 43);
        
        // 等级
        Color levelColor = Color.getHSBColor((level - 1) / 10f, 0.8f, 1.0f);
        g.setColor(levelColor);
        String levelText = String.format("📊 等级: %d / 10", level);
        g.drawString(levelText, 340, 43);
        
        // 速度条
        g.setColor(new Color(60, 60, 80));
        g.fillRoundRect(500, 30, 200, 14, 7, 7);
        
        float speedRatio = level / 10f;
        
        // 渐变色速度条
        for (int i = 0; i < 200 * speedRatio; i++) {
            float ratio = i / 200f;
            Color barColor = Color.getHSBColor(0.5f - ratio * 0.3f, 0.8f, 0.9f);
            g.setColor(barColor);
            g.fillRect(500 + i, 30, 1, 14);
        }
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        g.drawString("速度", 480, 42);
        
        // 已吃食物数
        g.setColor(new Color(100, 200, 150));
        String eatenText = String.format("🍎 %d / 5", foodEaten % 5);
        g.drawString(eatenText, 720, 43);
    }
    
    private void drawOverlay(Graphics2D g, String title, String subtitle) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        
        // 标题
        g.setFont(new Font("微软雅黑", Font.BOLD, 48));
        g.setColor(new Color(255, 255, 255, 200));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(title, centerX - fm.stringWidth(title) / 2, centerY - 20);
        
        // 副标题
        g.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        g.setColor(new Color(200, 200, 200, 180));
        fm = g.getFontMetrics();
        g.drawString(subtitle, centerX - fm.stringWidth(subtitle) / 2, centerY + 40);
    }
    
    private void drawGameOverStats(Graphics2D g) {
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2 + 80;
        
        g.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        g.setColor(new Color(255, 215, 0));
        String scoreStr = "最终得分: " + score;
        FontMetrics fm = g.getFontMetrics();
        g.drawString(scoreStr, centerX - fm.stringWidth(scoreStr) / 2, centerY);
        
        g.setColor(new Color(155, 89, 182));
        String levelStr = "达到等级: " + level;
        fm = g.getFontMetrics();
        g.drawString(levelStr, centerX - fm.stringWidth(levelStr) / 2, centerY + 30);
        
        g.setColor(new Color(100, 200, 150));
        String foodStr = "吃掉食物: " + foodEaten + " 个";
        fm = g.getFontMetrics();
        g.drawString(foodStr, centerX - fm.stringWidth(foodStr) / 2, centerY + 60);
        
        if (score == highScore && score > 0) {
            g.setColor(new Color(255, 50, 50));
            String newBest = "🎉 新纪录！";
            fm = g.getFontMetrics();
            g.drawString(newBest, centerX - fm.stringWidth(newBest) / 2, centerY - 30);
        }
    }
    
    private void drawParticles(Graphics2D g) {
        for (Particle p : particles) {
            p.draw(g);
        }
    }
    
    /**
     * 粒子特效内部类
     */
    private static class Particle {
        float x, y;
        float vx, vy;
        float life;
        float maxLife;
        Color color;
        int size;
        Random rand = new Random();
        
        Particle(float x, float y, Color color) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.vx = (rand.nextFloat() - 0.5f) * 6;
            this.vy = (rand.nextFloat() - 0.5f) * 6;
            this.life = 1.0f;
            this.maxLife = 1.0f;
            this.size = rand.nextInt(5) + 3;
        }
        
        boolean update() {
            x += vx;
            y += vy;
            vy += 0.1f;
            life -= 0.03f;
            return life > 0;
        }
        
        void draw(Graphics2D g) {
            int alpha = (int) (life * 255);
            Color c = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
            g.setColor(c);
            g.fillOval((int)x, (int)y, size, size);
        }
    }
    
    // ========== 公共控制方法 ==========
    
    public void setDirection(Direction dir) {
        snake.setDirection(dir);
    }
    
    public void togglePause() {
        if (isGameOver) return;
        isPaused = !isPaused;
        if (!isPaused) {
            startTimer();
        } else {
            timer.stop();
        }
        repaint();
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    public boolean isGameOver() {
        return isGameOver;
    }
    
    public void restartGame() {
        if (timer != null) {
            timer.stop();
        }
        snake.reset();
        score = 0;
        level = 1;
        foodEaten = 0;
        isPaused = false;
        isGameOver = false;
        isRunning = true;
        particles.clear();
        food.spawn(snake);
        startTimer();
        repaint();
    }
    
    /**
     * 加载保存的最高分
     */
    private int loadHighScore() {
        try {
            java.io.File file = new java.io.File("snake_highscore.dat");
            if (file.exists()) {
                try (java.io.DataInputStream dis = 
                    new java.io.DataInputStream(new java.io.FileInputStream(file))) {
                    return dis.readInt();
                }
            }
        } catch (Exception e) {
            // 忽略读取错误
        }
        return 0;
    }
    
    /**
     * 保存最高分
     */
    private void saveHighScore(int score) {
        try {
            try (java.io.DataOutputStream dos = 
                new java.io.DataOutputStream(new java.io.FileOutputStream("snake_highscore.dat"))) {
                dos.writeInt(score);
            }
        } catch (Exception e) {
            // 忽略写入错误
        }
    }
}
