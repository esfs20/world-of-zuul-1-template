package cn.edu.whut.sept.zuul;
/**命令处理器:将一个命令字映射到一段可执行逻辑
 *
 * @author 徐小川
 * @version 1.0
 */

public interface CommandHandler {
    /**
     * 处理命令
     * @param command 命令对象
     * @return 是否继续游戏
     */
    boolean execute(Command command);
}