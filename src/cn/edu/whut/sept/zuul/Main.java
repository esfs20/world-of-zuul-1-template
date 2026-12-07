package cn.edu.whut.sept.zuul;
/**
 * 该类是程序的入口类，主要用于启动游戏。
 * 仅负责创建游戏实例并启动游戏循环,不包括游戏逻辑和用户交互。
 * @auther 徐小川
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
