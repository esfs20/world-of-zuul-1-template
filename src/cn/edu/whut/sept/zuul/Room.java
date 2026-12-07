package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**该类表示游戏中的一个房间
 * 
 * 一个房间通过其描述和出口来表示。
 * 描述是一个简单的字符串，出口是一个指向其他房间的映射。
 * 
 * 
 * @author 徐小川
 * @version 1.0
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;

    /** 构造函数 */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /** 设置房间的出口 */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }
    /**获取房间的简短描述 */
    public String getShortDescription()
    {
        return description;
    }
    /**获取房间的详细描述 */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }
    /**获取出口字符串 */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }
    /**获取指定方向的出口 */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


