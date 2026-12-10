package cn.edu.whut.sept.zuul;

/**
 * 房间内或玩家背包中的物品,包含名称,描述和重量属性
 * 
 * 重量用于限制玩家背包的容量,魔法饼干是一类重量为0的特殊物品,吃下它可以增加背包大小
 * 
 * @auther 徐小川
 * @version 1.0
 */
public class Item {
    private final String name;
    private final String description;
    private final int weight;

    /** 创建一件物品 */
    public Item(String name, String description, int weight) {
        this.name = name;
        this.description = description;
        this.weight = Math.max(weight, 0);
    }

    /** 获取物品名称 */
    public String getName() {return name;}

    /** 获取物品描述 */
    public String getDescription() {return description;}

    /** 获取物品重量 */
    public int getWeight() {return weight;}

    /** 判断物品是否为魔法饼干 */
    public boolean isMagicCookie() {
        return "cookie".equalsIgnoreCase(name);
    }

    @Override 
    public String toString() {
        return name + " (" + weight + "kg): " + description;
    }
}


