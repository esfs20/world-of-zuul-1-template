package cn.edu.whut.sept.zuul;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 命令注册表:将命令字映射到处理器
 *
 * @author 徐小川
 * @version 1.0
 */


public class CommandRegistry {

    private final Map<String, CommandHandler> handlers = new LinkedHashMap<>();

    /**
     * 注册一条命令。重复注册同一命令字会覆盖旧处理器。
     *
     * @param word    命令字，不可为 {@code null}
     * @param handler 该命令的执行逻辑，不可为 {@code null}
     */
    public void register(String word, CommandHandler handler) {
        Objects.requireNonNull(word, "word");
        Objects.requireNonNull(handler, "handler");
        handlers.put(word, handler);
    }

    /**
     * 判断一个词是否为已注册命令。
     *
     * @param word 待判断的词，允许为 {@code null}
     * @return 已注册返回 {@code true}
     */
    public boolean isCommand(String word) {
        return word != null && handlers.containsKey(word);
    }

    /**
     * @return 按注册顺序排列的只读命令字集合，供 {@code help} 与 {@link CommandWords} 使用
     */
    public Set<String> words() {
        return Collections.unmodifiableSet(handlers.keySet());
    }

    /**
     * 分派并执行命令。
     *
     * @param command 待执行命令
     * @return {@code true} 表示处理器要求结束游戏
     */
    public boolean execute(Command command) {
        if (command == null || command.isUnknown()) {
            return false;
        }
        CommandHandler handler = handlers.get(command.getCommandWord());
        return handler != null && handler.execute(command);
    }
}