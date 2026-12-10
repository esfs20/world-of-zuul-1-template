package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * 传送房间：玩家一进入就会随机传送到预设房间集合中的某一个。
 *
 * @author 徐小川
 * @version 1.0
 */
public class TransporterRoom extends Room {
    private final List<Room> targets;
    private final Random random;

    /** 创建传送房间 */
    public TransporterRoom(String description, List<Room> targets, Random random) {
        super(description);
        Objects.requireNonNull(targets, "targets");
        if (targets.isEmpty()) {
            throw new IllegalArgumentException("targets must not be empty");
        }
        this.targets = new ArrayList<>(targets);
        this.random = Objects.requireNonNull(random, "random");
    }

    /** 随机挑选一个传送目标。 */
    public Room teleport() {
        return targets.get(random.nextInt(targets.size()));
    }
}
