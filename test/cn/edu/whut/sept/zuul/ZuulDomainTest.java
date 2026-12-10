package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 领域层单元测试：Item / Room / Command / CommandWords / CommandRegistry /
 * Parser / TransporterRoom / Player。
 *
 * <p>断言只针对可独立实例化的对象与返回 String 的领域方法，不驱动 Game 的控制台循环。
 * Parser 通过 System.setIn 注入输入；随机相关用例一律使用固定种子。
 *
 * @author 徐小川
 * @version 1.0
 */
class ZuulDomainTest {

    /** 在指定输入下执行断言，并抑制 Parser 打印的 {@code > } 提示符。 */
    private static void withInput(String text, Runnable body) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
            body.run();
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    // ---------- Item ----------

    /** T1 物件属性与 toString */
    @Test
    void t1_itemProperties() {
        Item item = new Item("map", "a campus map", 1);
        assertEquals("map", item.getName());
        assertEquals("a campus map", item.getDescription());
        assertEquals(1, item.getWeight());
        assertEquals("map (1kg): a campus map", item.toString());
    }

    /** T2 负重量钳为 0；魔法饼干判定忽略大小写 */
    @Test
    void t2_itemWeightAndMagicCookie() {
        assertEquals(0, new Item("ghost", "weightless", -5).getWeight());
        assertTrue(new Item("COOKIE", "magic", 0).isMagicCookie());
        assertFalse(new Item("map", "a map", 1).isMagicCookie());
    }

    // ---------- Room ----------

    /** T3 出口设置与查询；未设置方向返回 null */
    @Test
    void t3_roomExits() {
        Room room = new Room("outside");
        Room lab = new Room("lab");
        room.setExit("south", lab);
        assertSame(lab, room.getExit("south"));
        assertNull(room.getExit("north"));
        assertEquals("outside", room.getShortDescription());
    }

    /** T4 出口顺序与设置顺序一致（LinkedHashMap） */
    @Test
    void t4_exitOrderIsStable() {
        Room room = new Room("outside");
        room.setExit("east", new Room("theater"));
        room.setExit("south", new Room("lab"));
        assertTrue(room.getLongDescription().contains("Exits: east south"));
    }

    /** T5 空房间物件清单 */
    @Test
    void t5_emptyRoomHasNoItems() {
        assertEquals("There are no items here.", new Room("lab").getItemsDescription());
    }

    /** T6 物件清单与总重量 */
    @Test
    void t6_itemsDescriptionWithTotalWeight() {
        Room room = new Room("lab");
        room.addItem(new Item("map", "a campus map", 1));
        room.addItem(new Item("laptop", "an old laptop", 3));
        String info = room.getItemsDescription();
        assertTrue(info.contains("map"));
        assertTrue(info.contains("laptop"));
        assertTrue(info.contains("Total weight: 4kg"));
    }

    /** T7 removeItem 忽略大小写；找不到返回 null */
    @Test
    void t7_removeItemIsCaseInsensitive() {
        Room room = new Room("lab");
        room.addItem(new Item("cookie", "magic", 0));
        Item taken = room.removeItem("COOKIE");
        assertNotNull(taken);
        assertEquals("cookie", taken.getName());
        assertTrue(room.getItems().isEmpty());
        assertNull(room.removeItem("cookie"));
    }

    /** T8 getItems 返回只读视图 */
    @Test
    void t8_itemsViewIsReadOnly() {
        Room room = new Room("lab");
        List<Item> view = room.getItems();
        assertThrows(UnsupportedOperationException.class,
                () -> view.add(new Item("x", "y", 1)));
    }

    /** T9 长描述含位置、出口、物件、总重 */
    @Test
    void t9_longDescriptionContainsAllParts() {
        Room room = new Room("in a computing lab");
        room.setExit("east", new Room("office"));
        room.addItem(new Item("laptop", "an old laptop", 3));
        String info = room.getLongDescription();
        assertTrue(info.contains("You are in a computing lab."));
        assertTrue(info.contains("Exits: east"));
        assertTrue(info.contains("laptop"));
        assertTrue(info.contains("Total weight: 3kg"));
    }

    // ---------- Command / CommandWords / CommandRegistry ----------

    /** T10 Command 两词、无第二词、未知命令 */
    @Test
    void t10_commandState() {
        Command go = new Command("go", "east");
        assertEquals("go", go.getCommandWord());
        assertEquals("east", go.getSecondWord());
        assertTrue(go.hasSecondWord());
        assertFalse(go.isUnknown());

        Command help = new Command("help", null);
        assertFalse(help.hasSecondWord());
        assertTrue(new Command(null, null).isUnknown());
    }

    /** T11 CommandWords 与注册表同源、顺序一致 */
    @Test
    void t11_commandWords() {
        CommandWords words = new CommandWords(Arrays.asList("go", "help"));
        assertTrue(words.isCommand("go"));
        assertTrue(words.isCommand("help"));
        assertFalse(words.isCommand("fly"));
        assertFalse(words.isCommand(null));
        assertEquals("go  help", words.showAll());
    }

    /** T12 注册表新增命令后自动进入 help 与分派；重复注册覆盖 */
    @Test
    void t12_registryDispatchAndOverride() {
        CommandRegistry registry = new CommandRegistry();
        registry.register("go", c -> false);
        registry.register("test", c -> true);
        assertTrue(registry.isCommand("test"));
        assertTrue(registry.words().contains("test"));
        assertTrue(registry.execute(new Command("test", null)));

        registry.register("test", c -> false);
        assertFalse(registry.execute(new Command("test", null)));

        CommandWords words = new CommandWords(registry.words());
        assertTrue(words.isCommand("test"));
        assertEquals("go  test", words.showAll());
    }

    /** T13 未知命令 / null 安全；words() 只读 */
    @Test
    void t13_registryIsDefensive() {
        CommandRegistry registry = new CommandRegistry();
        registry.register("go", c -> false);
        assertFalse(registry.execute(new Command(null, null)));
        assertFalse(registry.execute(new Command("missing", null)));
        assertFalse(registry.execute(null));
        assertThrows(UnsupportedOperationException.class,
                () -> registry.words().add("hack"));
    }

    // ---------- Parser ----------

    /** T14 两词命令解析 */
    @Test
    void t14_parserReadsTwoWords() {
        withInput("go east\n", () -> {
            Parser parser = new Parser(new CommandWords(Arrays.asList("go", "quit")));
            Command c = parser.getCommand();
            assertEquals("go", c.getCommandWord());
            assertEquals("east", c.getSecondWord());
        });
    }

    /** T15 第三词被忽略；未知命令不再携带第二词 */
    @Test
    void t15_parserIgnoresThirdWordAndClearsUnknownSecondWord() {
        withInput("go east now\nxyz extra\n", () -> {
            Parser parser = new Parser(new CommandWords(Arrays.asList("go", "quit")));
            Command c = parser.getCommand();
            assertEquals("go", c.getCommandWord());
            assertEquals("east", c.getSecondWord());
            Command unknown = parser.getCommand();
            assertTrue(unknown.isUnknown());
            assertNull(unknown.getSecondWord());
        });
    }

    /** T16 输入流结束（EOF）时返回 quit，不抛异常 */
    @Test
    void t16_parserReturnsQuitOnEof() {
        withInput("", () -> {
            Parser parser = new Parser(new CommandWords(Arrays.asList("go", "quit")));
            assertEquals("quit", parser.getCommand().getCommandWord());
        });
    }

    // ---------- TransporterRoom ----------

    /** T17 固定种子下传送落点确定 */
    @Test
    void t17_fixedSeedIsReproducible() {
        List<Room> targets = Arrays.asList(
                new Room("outside"), new Room("theater"), new Room("pub"),
                new Room("lab"), new Room("office"));
        TransporterRoom t = new TransporterRoom("chamber", targets, new Random(20261209L));
        assertSame(targets.get(0), t.teleport());
    }

    /** T18 连续传送始终落在目标集合内 */
    @Test
    void t18_teleportAlwaysInsideTargets() {
        List<Room> targets = Arrays.asList(new Room("a"), new Room("b"));
        TransporterRoom t = new TransporterRoom("chamber", targets, new Random(1));
        for (int i = 0; i < 20; i++) {
            assertTrue(targets.contains(t.teleport()));
        }
    }

    /** T19 构造参数校验 */
    @Test
    void t19_transporterRejectsInvalidArguments() {
        Room a = new Room("a");
        assertThrows(IllegalArgumentException.class,
                () -> new TransporterRoom("chamber", Collections.emptyList(), new Random(1)));
        assertThrows(NullPointerException.class,
                () -> new TransporterRoom("chamber", Arrays.asList(a), null));
    }

    // ---------- Player ----------

    /** T20 初始状态与 canCarry 边界 */
    @Test
    void t20_playerInitialStateAndCarryBoundary() {
        Room room = new Room("outside");
        Player p = new Player("Xiaochuan", room);
        assertEquals("Xiaochuan", p.getName());
        assertSame(room, p.getCurrentRoom());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, p.getMaxWeight());
        assertEquals(5, p.getMaxWeight());
        assertTrue(p.canCarry(new Item("exact", "", 5)));
        assertFalse(p.canCarry(new Item("over", "", 6)));

        p.take(new Item("exact", "", 5));
        assertEquals(5, p.getCarriedWeight());
        assertTrue(p.canCarry(new Item("cookie", "", 0)));
        assertFalse(p.canCarry(new Item("map", "", 1)));
    }

    /** T21 背包只读视图 */
    @Test
    void t21_carriedViewIsReadOnly() {
        Player p = new Player("X", new Room("r"));
        assertThrows(UnsupportedOperationException.class,
                () -> p.getCarried().add(new Item("x", "", 1)));
    }

    /** T22 drop 与 dropAll */
    @Test
    void t22_dropAndDropAll() {
        Player p = new Player("X", new Room("r"));
        p.take(new Item("map", "", 1));
        p.take(new Item("book", "", 2));
        assertNull(p.drop("missing"));
        assertEquals("map", p.drop("MAP").getName());
        assertEquals(1, p.getCarried().size());

        List<Item> dropped = p.dropAll();
        assertEquals(1, dropped.size());
        assertTrue(p.getCarried().isEmpty());
        assertEquals(0, p.getCarriedWeight());
    }

    /** T23 magic cookie 提升负重上限，且只能吃一次 */
    @Test
    void t23_eatCookieRaisesLimit() {
        Player p = new Player("X", new Room("r"));
        assertFalse(p.eatCookie());
        assertEquals(5, p.getMaxWeight());

        p.take(new Item("cookie", "magic", 0));
        assertTrue(p.eatCookie());
        assertEquals(15, p.getMaxWeight());
        assertTrue(p.getCarried().isEmpty());
        assertFalse(p.eatCookie());
        assertEquals(15, p.getMaxWeight());
    }

    /** T24 背包清单文本 */
    @Test
    void t24_carriedDescription() {
        Player p = new Player("X", new Room("r"));
        assertEquals("You are carrying nothing.", p.getCarriedDescription());
        p.take(new Item("map", "a campus map", 1));
        String text = p.getCarriedDescription();
        assertTrue(text.contains("You are carrying:"));
        assertTrue(text.contains("map (1kg): a campus map"));
        assertTrue(text.contains("Total weight: 1kg / limit 5kg"));
    }

    /** T25 当前房间可切换 */
    @Test
    void t25_currentRoomCanBeChanged() {
        Room a = new Room("a");
        Room b = new Room("b");
        Player p = new Player("X", a);
        p.setCurrentRoom(b);
        assertSame(b, p.getCurrentRoom());
    }

    /** T26 可指定负重上限的构造器 */
    @Test
    void t26_customMaxWeight() {
        Player p = new Player("X", new Room("r"), 20);
        assertEquals(20, p.getMaxWeight());
        assertTrue(p.canCarry(new Item("anvil", "", 20)));
        assertFalse(p.canCarry(new Item("huge", "", 21)));
    }
}
