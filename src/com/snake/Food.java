package com.snake;

import java.awt.*;
import java.util.Random;

/**
 * 食物类 - 支持多种颜色和分值
 */
public class Food {
    
    private GamePoint position;
    private FoodType type;
    private Random random;
    private int animationFrame = 0;
    private float pulse = 0f;
    
    public enum FoodType {
        NORMAL(10, new Color(255, 107, 107), "🍎"),      // 红色 - 普通
        GOOD(20, new Color(78, 205, 196), "🍇"),        // 青色 - 好
        SUPER(30, new Color(255, 215, 0), "⭐"),         // 金色 - 超级
        BONUS(50, new Color(155, 89, 182), "💎");       // 紫色 - 奖励
        
        public final int score;
        public final Color color;
        public final String emoji;
        
        FoodType(int score, Color color, String emoji) {
            this.score = score;
            this.color = color;
            this.emoji = emoji;
        }
    }
    
    public Food() {
        this.random = new Random();
        spawn(null);
    }
    
    /**
     * 在蛇身以外的位置生成新食物
     */
    public void spawn(Snake snake) {
        int cols = GamePanel.COL_COUNT;
        int rows = GamePanel.ROW_COUNT;
        
        GamePoint newPos;
        do {
            newPos = new GamePoint(random.nextInt(cols - 2) + 1, 
                                   random.nextInt(rows - 2) + 1);
        } while (snake != null && snake.occupies(newPos));
        
        this.position = newPos;
        
        // 随机选择食物类型（越稀有分值越高）
        int r = random.nextInt(100);
        if (r < 60) {
            this.type = FoodType.NORMAL;
        } else if (r < 85) {
            this.type = FoodType.GOOD;
        } else if (r < 97) {
            this.type = FoodType.SUPER;
        } else {
            this.type = FoodType.BONUS;
        }
        
        this.animationFrame = 0;
        this.pulse = 0f;
    }
    
    public GamePoint getPosition() {
        return position;
    }
    
    public int getScore() {
        return type.score;
    }
    
    public Color getColor() {
        return type.color;
    }
    
    public String getEmoji() {
        return type.emoji;
    }
    
    public FoodType getType() {
        return type;
    }
    
    /**
     * 绘制食物（带脉冲动画）
     */
    public void draw(Graphics2D g, int cellSize, int offsetX, int offsetY) {
        int x = offsetX + position.x * cellSize;
        int y = offsetY + position.y * cellSize;
        
        animationFrame++;
        pulse = (float) Math.sin(animationFrame * 0.1) * 0.15f + 1.0f;
        
        int size = (int) (cellSize * 0.8f * pulse);
        int centerOffset = (cellSize - size) / 2;
        
        // 光晕效果
        Color glowColor = new Color(type.color.getRed(), type.color.getGreen(), 
                                     type.color.getBlue(), 60);
        g.setColor(glowColor);
        int glowSize = (int) (cellSize * 1.2f);
        int glowOffset = (cellSize - glowSize) / 2;
        g.fillOval(x + glowOffset, y + glowOffset, glowSize, glowSize);
        
        // 主食物圆形
        g.setColor(type.color);
        g.fillOval(x + centerOffset, y + centerOffset, size, size);
        
        // 高光
        Color highlight = new Color(255, 255, 255, 80);
        g.setColor(highlight);
        int hlSize = size / 3;
        g.fillOval(x + centerOffset + size / 5, 
                   y + centerOffset + size / 5, hlSize, hlSize);
        
        // 绘制标签
        g.setFont(new Font("Segoe UI Emoji", Font.BOLD, cellSize / 3));
        g.setColor(Color.WHITE);
        g.drawString(type.emoji, x + cellSize / 4, y + cellSize * 3 / 5);
    }
}
