package com.snake;

import java.awt.*;
import java.util.LinkedList;

/**
 * 蛇类 - 支持彩色渐变蛇身
 */
public class Snake {
    
    private LinkedList<GamePoint> body;
    private Direction direction;
    private Direction nextDirection;
    private boolean growing = false;
    
    // 蛇身颜色配置
    private static final Color HEAD_COLOR = new Color(46, 204, 113);
    private static final Color HEAD_BORDER = new Color(39, 174, 96);
    private static final Color BODY_START = new Color(46, 204, 113);
    private static final Color BODY_END = new Color(52, 152, 219);
    private static final Color EYE_COLOR = Color.WHITE;
    private static final Color PUPIL_COLOR = new Color(44, 62, 80);
    
    public Snake() {
        body = new LinkedList<>();
        initSnake();
    }
    
    private void initSnake() {
        body.clear();
        int startX = GamePanel.COL_COUNT / 2;
        int startY = GamePanel.ROW_COUNT / 2;
        
        body.add(new GamePoint(startX, startY));       // 蛇头
        body.add(new GamePoint(startX - 1, startY));   // 身体
        body.add(new GamePoint(startX - 2, startY));   // 尾巴
        
        direction = Direction.RIGHT;
        nextDirection = Direction.RIGHT;
        growing = false;
    }
    
    public void setDirection(Direction dir) {
        // 防止原地掉头
        if ((direction == Direction.UP && dir == Direction.DOWN) ||
            (direction == Direction.DOWN && dir == Direction.UP) ||
            (direction == Direction.LEFT && dir == Direction.RIGHT) ||
            (direction == Direction.RIGHT && dir == Direction.LEFT)) {
            return;
        }
        // 防止一帧内多次转向导致穿身
        if ((nextDirection == Direction.UP && dir == Direction.DOWN) ||
            (nextDirection == Direction.DOWN && dir == Direction.UP) ||
            (nextDirection == Direction.LEFT && dir == Direction.RIGHT) ||
            (nextDirection == Direction.RIGHT && dir == Direction.LEFT)) {
            return;
        }
        nextDirection = dir;
    }
    
    public Direction getDirection() {
        return direction;
    }
    
    /**
     * 移动蛇
     * @return 新的蛇头位置
     */
    public GamePoint move() {
        direction = nextDirection;
        GamePoint head = body.getFirst();
        GamePoint newHead = switch (direction) {
            case UP -> new GamePoint(head.x, head.y - 1);
            case DOWN -> new GamePoint(head.x, head.y + 1);
            case LEFT -> new GamePoint(head.x - 1, head.y);
            case RIGHT -> new GamePoint(head.x + 1, head.y);
            case NONE -> new GamePoint(head.x, head.y);
        };
        
        body.addFirst(newHead);
        
        if (!growing) {
            body.removeLast();
        } else {
            growing = false;
        }
        
        return newHead;
    }
    
    public void grow() {
        growing = true;
    }
    
    /**
     * 检查是否撞墙
     */
    public boolean hitsWall() {
        GamePoint head = body.getFirst();
        return head.x <= 0 || head.x >= GamePanel.COL_COUNT - 1 ||
               head.y <= 0 || head.y >= GamePanel.ROW_COUNT - 1;
    }
    
    /**
     * 检查是否撞到自己
     */
    public boolean hitsSelf() {
        GamePoint head = body.getFirst();
        for (int i = 1; i < body.size(); i++) {
            if (body.get(i).equals(head)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 检查某点是否被蛇占据
     */
    public boolean occupies(GamePoint point) {
        for (GamePoint p : body) {
            if (p.equals(point)) return true;
        }
        return false;
    }
    
    public GamePoint getHead() {
        return body.getFirst();
    }
    
    public int getLength() {
        return body.size();
    }
    
    /**
     * 绘制蛇（渐变蛇身 + 立体蛇头）
     */
    public void draw(Graphics2D g, int cellSize, int offsetX, int offsetY) {
        int size = body.size();
        
        for (int i = size - 1; i >= 0; i--) {
            GamePoint p = body.get(i);
            int x = offsetX + p.x * cellSize;
            int y = offsetY + p.y * cellSize;
            
            float ratio = (size > 1) ? (float) i / (size - 1) : 0;
            
            if (i == 0) {
                // 蛇头
                drawHead(g, x, y, cellSize);
            } else {
                // 蛇身渐变
                int r = (int) (BODY_START.getRed() + (BODY_END.getRed() - BODY_START.getRed()) * ratio);
                int gr = (int) (BODY_START.getGreen() + (BODY_END.getGreen() - BODY_START.getGreen()) * ratio);
                int b = (int) (BODY_START.getBlue() + (BODY_END.getBlue() - BODY_START.getBlue()) * ratio);
                
                Color bodyColor = new Color(r, gr, b);
                g.setColor(bodyColor);
                
                int margin = cellSize / 8;
                g.fillRoundRect(x + margin, y + margin, cellSize - margin * 2,
                               cellSize - margin * 2, cellSize / 4, cellSize / 4);
                
                // 身体光泽
                Color shine = new Color(255, 255, 255, 30);
                g.setColor(shine);
                g.fillRoundRect(x + margin + 2, y + margin + 2, 
                               cellSize - margin * 2 - 4, cellSize / 4,
                               cellSize / 6, cellSize / 6);
            }
        }
    }
    
    /**
     * 绘制蛇头（带眼睛）
     */
    private void drawHead(Graphics2D g, int x, int y, int cellSize) {
        int margin = cellSize / 12;
        
        // 圆角蛇头
        g.setColor(HEAD_COLOR);
        g.fillRoundRect(x + margin, y + margin, cellSize - margin * 2,
                       cellSize - margin * 2, cellSize / 3, cellSize / 3);
        
        // 边框
        g.setStroke(new BasicStroke(2));
        g.setColor(HEAD_BORDER);
        g.drawRoundRect(x + margin, y + margin, cellSize - margin * 2,
                       cellSize - margin * 2, cellSize / 3, cellSize / 3);
        
        // 眼睛
        int eyeSize = cellSize / 5;
        int eyeOffsetX = cellSize / 4;
        int eyeOffsetY = cellSize / 3;
        
        g.setColor(EYE_COLOR);
        g.fillOval(x + eyeOffsetX, y + eyeOffsetY, eyeSize, eyeSize);
        g.fillOval(x + cellSize - eyeOffsetX - eyeSize, y + eyeOffsetY, eyeSize, eyeSize);
        
        // 瞳孔
        int pupilSize = eyeSize / 2;
        g.setColor(PUPIL_COLOR);
        
        int pupilOffX, pupilOffY = eyeOffsetY + eyeSize / 4;
        
        switch (direction) {
            case UP:
                pupilOffX = eyeOffsetX + eyeSize / 4;
                g.fillOval(x + pupilOffX, y + eyeOffsetY, pupilSize, pupilSize);
                g.fillOval(x + cellSize - eyeOffsetX - eyeSize + eyeSize / 4, 
                          y + eyeOffsetY, pupilSize, pupilSize);
                break;
            case DOWN:
                pupilOffX = eyeOffsetX + eyeSize / 4;
                g.fillOval(x + pupilOffX, y + eyeOffsetY + eyeSize / 2, pupilSize, pupilSize);
                g.fillOval(x + cellSize - eyeOffsetX - eyeSize + eyeSize / 4,
                          y + eyeOffsetY + eyeSize / 2, pupilSize, pupilSize);
                break;
            case LEFT:
                g.fillOval(x + eyeOffsetX, y + eyeOffsetY + eyeSize / 4, pupilSize, pupilSize);
                g.fillOval(x + cellSize - eyeOffsetX - eyeSize, 
                          y + eyeOffsetY + eyeSize / 4, pupilSize, pupilSize);
                break;
            case RIGHT:
                g.fillOval(x + eyeOffsetX + eyeSize / 2, y + eyeOffsetY + eyeSize / 4, pupilSize, pupilSize);
                g.fillOval(x + cellSize - eyeOffsetX - eyeSize + eyeSize / 2,
                          y + eyeOffsetY + eyeSize / 4, pupilSize, pupilSize);
                break;
            default:
                break;
        }
    }
    
    public void reset() {
        initSnake();
    }
}
