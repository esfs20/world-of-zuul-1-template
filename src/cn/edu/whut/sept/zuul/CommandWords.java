package cn.edu.whut.sept.zuul;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 合法命令字集合。命令字不再硬编码，而是由CommandRegistry统一提供，
 * 避免「新增命令要改两处」的问题。
 *
 * @author 徐小川
 * @version 2.0
 */
public class CommandWords {

    private final Set<String> validCommands;

    /**
     * @param words 已注册的命令字集合
     */
    public CommandWords(Collection<String> words) {
        this.validCommands = new LinkedHashSet<>(words);
    }

    /**
     * @param aString 待判断的词
     * @return 是合法命令返回 {@code true}
     */
    public boolean isCommand(String aString) {
        return aString != null && validCommands.contains(aString);
    }

    /**
     * @return 以两个空格分隔的命令字列表，供终端打印
     */
    public String showAll() {
        return String.join("  ", validCommands);
    }
}
