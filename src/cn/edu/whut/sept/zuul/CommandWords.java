package cn.edu.whut.sept.zuul;
/**
 * 该类用于存储有效命令的字符串，并检查给定的字符串是否是有效命令。
 * 具体包含的命令有：
 * go quit help
 * 
 * @auther 徐小川
 * @version 1.0
 */

public class CommandWords
{
    /** 存储有效命令的数组 */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };
    /** 构造函数 */
    public CommandWords()
    {
        // nothing to do at the moment...
    }
    /** 检查给定的字符串是否是有效命令 */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }
    /** 显示所有有效命令 */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
