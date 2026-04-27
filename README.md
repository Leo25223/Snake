# Snake Game 🐍

经典贪吃蛇游戏 - Java Swing 实现

## 项目简介

这是一个使用 Java Swing 开发的经典贪吃蛇游戏，包含完整的游戏界面、分数记录和方向控制功能。

## 功能特性

- 🎮 键盘方向键控制蛇的移动
- 🍎 随机生成食物
- 📊 实时显示当前分数
- 🏆 最高分记录（持久化存储）
- 🎨 美观的游戏界面
- ⏸️ 游戏暂停/继续功能

## 技术栈

- **语言**: Java 21
- **GUI**: Java Swing
- **构建工具**: Eclipse IDE
- **版本控制**: Git

## 项目结构

```
Snake/
├── src/com/snake/
│   ├── Direction.java    # 方向枚举
│   ├── Food.java         # 食物类
│   ├── GameFrame.java    # 游戏主窗口
│   ├── GamePanel.java    # 游戏面板（核心逻辑）
│   ├── GamePoint.java    # 坐标点类
│   ├── Snake.java        # 蛇类
│   └── StartPanel.java   # 开始面板
├── snake_highscore.dat   # 最高分数据文件
├── README.md             # 本文件
└── .classpath / .project # Eclipse 项目配置
```

## 运行方式

### 方式一：Eclipse IDE
1. 导入项目到 Eclipse
2. 运行 `GameFrame.java` 主类

### 方式二：命令行
```bash
# 编译
javac -d bin src/com/snake/*.java

# 运行
java -cp bin com.snake.GameFrame
```

## 操作说明

| 按键 | 功能 |
|------|------|
| ↑ ↓ ← → | 控制蛇移动方向 |
| 空格键 | 暂停/继续游戏 |
| Enter | 重新开始游戏 |

## 游戏规则

1. 蛇吃到食物后长度增加 1，分数加 10
2. 蛇撞到墙壁或自身则游戏结束
3. 游戏速度随分数提高而逐渐加快
4. 最高分会自动保存在本地文件中

## 许可证

本项目仅供学习参考使用。

---

🎮 Happy Gaming!
