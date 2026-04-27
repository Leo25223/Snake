package com.snake;

import java.util.Objects;

/**
 * 网格点坐标
 */
public class GamePoint {
    public int x, y;
    
    public GamePoint(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GamePoint that = (GamePoint) o;
        return x == that.x && y == that.y;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
