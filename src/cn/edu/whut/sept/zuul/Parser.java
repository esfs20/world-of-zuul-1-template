package cn.edu.whut.sept.zuul;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * 命令解析器：从标准输入读取一行，取出前两个词并封装为 {@link Command}。
 *
 * @author 徐小川
 * @version 2.0
 */
public class Parser {

    private final CommandWords commands;
    private final Scanner reader;

    /**
     * @param commands 合法命令字集合，由外部注入以便测试
     */
    public Parser(CommandWords commands) {
        this.commands = commands;
        this.reader = new Scanner(System.in);
    }

    /**
     * 读取用户输入。输入流结束（如管道输入耗尽）时返回 {@code quit} 使游戏正常退出，
     * 避免 {@code nextLine()} 抛出 {@link NoSuchElementException}。
     *
     * @return 解析后的命令；未知命令返回命令字为 {@code null} 的 {@link Command}
     */
    public Command getCommand() {
        System.out.print("> ");
        String inputLine;
        try {
            inputLine = reader.nextLine();
        } catch (NoSuchElementException e) {
            return new Command("quit", null);
        }

        Scanner tokenizer = new Scanner(inputLine);
        String word1 = tokenizer.hasNext() ? tokenizer.next() : null;
        String word2 = tokenizer.hasNext() ? tokenizer.next() : null;
        tokenizer.close();

        // 修复原实现：未知命令仍把第二词塞进 Command(null, word2) 的问题
        return commands.isCommand(word1) ? new Command(word1, word2) : new Command(null, null);
    }

    /**
     * 打印当前全部可用命令。
     */
    public void showCommands() {
        System.out.println(commands.showAll());
    }
}
