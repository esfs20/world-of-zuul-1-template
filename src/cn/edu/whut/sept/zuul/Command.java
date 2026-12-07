package cn.edu.whut.sept.zuul;

/**
 * 该类用于封装用户在终端中输入的命令。它包含两个字符串
 * 游戏中,解析器将输入行切分为命令字和第二个词,
 * 构造成本类的实例后交给Game类处理。
 * 
 * 一条命令由两部分组成:命令字和第二个词。命令字是用户输入的第一个单词,用于标识要执行的操作,
 * 第二个词是用户输入的第二个单词,用于指定操作的目标或参数。
 * 若解析器无法识别输入，则构造命令字为 null,此时命令对象表示一个未知命令。
 *
 * @author 徐小川
 * @version 1.0
 */


public class Command
{
    private String commandWord;
    private String secondWord;

    /** 创建一条命令对象。*/
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }
    /** 返回本条命令的命令字。 */
    public String getCommandWord()
    {
        return commandWord;
    }

    /** 返回本条命令的第二个词。 */
    public String getSecondWord()
    {
        return secondWord;
    }

    /** 判断本条命令是否为未知命令。 */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /** 判断本条命令是否有第二个词。 */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
