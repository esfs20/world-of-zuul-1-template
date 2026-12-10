package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * 玩家：保存姓名、当前所在房间、随身携带的物件与负重上限。
 *
 * @author 徐小川
 * @version 1.0
 */
public class Player {
    /** 初始负重上限（kg） */
    public static final int DEFAULT_MAX_WEIGHT = 5;
    /** 吃掉魔法饼干后增加的负重上限（kg） */
    public static final int COOKIE_BONUS = 10;

    private final String name;
    private final List<Item> carried = new ArrayList<>();
    private Room currentRoom;
    private int maxWeight;

    /** 创建玩家，使用默认负重上限 */
    public Player(String name, Room startRoom) {
        this(name, startRoom, DEFAULT_MAX_WEIGHT);
    }

    /**
     * 创建玩家并指定负重上限，便于单元测试。
     *
     * @param name 玩家姓名
     * @param startRoom 初始所在房间
     * @param maxWeight 负重上限（kg）
     */
    public Player(String name, Room startRoom, int maxWeight) {
        this.name = Objects.requireNonNull(name, "name");
        this.currentRoom = Objects.requireNonNull(startRoom, "startRoom");
        this.maxWeight = maxWeight;
    }

    /** @return 玩家姓名 */
    public String getName() { return name; }

    /** @return 玩家当前所在房间 */
    public Room getCurrentRoom() { return currentRoom; }

    /**
     * 改变玩家所在房间，由 {@link Game} 在移动成功或 {@code back} 时调用。
     *
     * @param room 新的所在房间
     */
    public void setCurrentRoom(Room room) { this.currentRoom = room; }

    /** @return 当前负重上限（kg） */
    public int getMaxWeight() { return maxWeight; }

    /** @return 背包内物件的只读视图 */
    public List<Item> getCarried() { return Collections.unmodifiableList(carried); }

    /** @return 背包内物件总重量（kg） */
    public int getCarriedWeight() {
        int total = 0;
        for (Item item : carried) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断再拾取一件物件是否会超重。
     *
     * @param item 待拾取物件
     * @return 拾取后总重不超过上限时返回 {@code true}
     */
    public boolean canCarry(Item item) {
        return getCarriedWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 把物件放入背包（调用前应先通过 {@code canCarry} 校验）。
     *
     * @param item 待放入物件
     */
    public void take(Item item) { carried.add(item); }

    /**
     * 从背包移走指定物件，供 {@code drop <item>} 使用。
     *
     * @param name 物件名称，忽略大小写
     * @return 被移走的物件；背包中没有时返回 {@code null}
     */
    public Item drop(String name) {
        Iterator<Item> it = carried.iterator();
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
     * 丢弃背包中的全部物件，供 {@code drop all} 使用。
     *
     * @return 被丢弃物件的副本列表，由调用方放回房间
     */
    public List<Item> dropAll() {
        List<Item> dropped = new ArrayList<>(carried);
        carried.clear();
        return dropped;
    }

    /**
     * 吃掉背包中的魔法饼干并提升负重上限。
     *
     * @return 背包中有 {@code cookie} 并成功吃掉时返回 {@code true}
     */
    public boolean eatCookie() {
        Item cookie = drop("cookie");
        if (cookie == null || !cookie.isMagicCookie()) {
            return false;
        }
        maxWeight += COOKIE_BONUS;
        return true;
    }

    /**
     * 生成背包清单及当前/上限重量，供 {@code items} 命令打印。
     *
     * @return 多行背包描述文本
     */
    public String getCarriedDescription() {
        if (carried.isEmpty()) {
            return "You are carrying nothing.";
        }
        StringBuilder sb = new StringBuilder("You are carrying:");
        int total = 0;
        for (Item item : carried) {
            sb.append("\n  ").append(item);
            total += item.getWeight();
        }
        return sb.append("\nTotal weight: ").append(total)
                 .append("kg / limit ").append(maxWeight).append("kg").toString();
    }
}
