package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 游戏中的一个房间：保存描述、各方向的出口，以及房间内存放的物件。
 *
 * @author 徐小川
 * @version 2.0
 */
public class Room {
    private final String description;
    private final Map<String, Room> exits = new LinkedHashMap<>();
    private final List<Item> items = new ArrayList<>();

    /**
     * 创建房间。
     *
     * @param description 房间的文字描述
     */
    public Room(String description) {
        this.description = description;
    }

    /**
     * 设置一个方向的出口。
     *
     * @param direction 方向词，如 {@code east}
     * @param neighbor 该方向通向的房间
     */
    public void setExit(String direction, Room neighbor) {
        exits.put(direction, neighbor);
    }

    /**
     * 取得某方向的出口。
     *
     * @param direction 方向词
     * @return 对应房间；没有该出口时返回 {@code null}
     */
    public Room getExit(String direction) {
        return exits.get(direction);
    }

    /** @return 房间的简短描述 */
    public String getShortDescription() { return description; }

    /**
     * 向房间放入一件物件。
     *
     * @param item 待放入的物件
     */
    public void addItem(Item item) { items.add(item); }

    /** @return 房间内物件的只读视图 */
    public List<Item> getItems() { return Collections.unmodifiableList(items); }

    /**
     * 按名称从房间移走一件物件，供 {@code take} 使用。
     *
     * @param name 物件名称，忽略大小写
     * @return 被移走的物件；房间内没有该物件时返回 {@code null}
     */
    public Item removeItem(String name) {
        Iterator<Item> it = items.iterator();
        while (it.hasNext()) {
            Item item = it.next();
            if (item.getName().equalsIgnoreCase(name)) {
                it.remove();
                return item;
            }
        }
        return null;
    }

    /**
     * 生成房间物件清单及总重量，供 {@code look} 与 {@code items} 复用。
     *
     * @return 含每件物件描述与总重量的多行文本
     */
    public String getItemsDescription() {
        if (items.isEmpty()) {
            return "There are no items here.";
        }
        StringBuilder sb = new StringBuilder("Items here:");
        int total = 0;
        for (Item item : items) {
            sb.append("\n  ").append(item);
            total += item.getWeight();
        }
        return sb.append("\nTotal weight: ").append(total).append("kg").toString();
    }

    /** @return 以 {@code Exits:} 开头的出口列表，顺序与设置顺序一致 */
    private String getExitString() {
        StringBuilder sb = new StringBuilder("Exits:");
        for (String exit : exits.keySet()) {
            sb.append(" ").append(exit);
        }
        return sb.toString();
    }

    /**
     * 生成进入房间时打印的完整信息：位置、出口、物件清单。
     *
     * @return 多行房间描述文本
     */
    public String getLongDescription() {
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemsDescription();
    }
}
