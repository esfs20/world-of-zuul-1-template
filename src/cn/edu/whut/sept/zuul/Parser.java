package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 该类用于解析用户输入的命令，并将其转换为Command对象。
 * 
 * 是通过CommandWords类来检查输入的命令是否有效。
 * 并且提供了一个方法来显示所有有效命令。
 * 
 * @auther 徐小川
 * @version 1.0
 */

public class Parser
{
    private CommandWords commands;
    private Scanner reader;

    /** 构造函数 */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 获取用户输入的命令
     * @return Command对象
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /** 显示所有有效命令 */
    public void showCommands()
    {
        commands.showAll();
    }
}
