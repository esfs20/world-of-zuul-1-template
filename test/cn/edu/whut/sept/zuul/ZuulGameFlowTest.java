package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 端到端命令流程测试：用 System.setIn / setOut 驱动 Game.play() 并捕获输出。
 *
 * <p>必须在 setIn 之后才 new Game()，因为 Parser 在构造时捕获 System.in；
 * 每个用例都在 finally 中恢复标准流，避免用例之间互相污染。
 *
 * @author 徐小川
 * @version 1.0
 */
class ZuulGameFlowTest {

    /** 用一段脚本完整跑一局游戏，返回捕获到的全部终端输出。 */
    private static String run(String script) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(script.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            new Game().play();
            System.out.flush();
            return buffer.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }

    /** 统计子串出现次数，用于验证「只提示一次」这类约束。 */
    private static int occurrences(String text, String needle) {
        int count = 0;
        int from = 0;
        while ((from = text.indexOf(needle, from)) >= 0) {
            count++;
            from += needle.length();
        }
        return count;
    }

    /** T27 help 由命令注册表自动生成，含全部 9 个命令 */
    @Test
    void t27_helpListsAllCommands() {
        String out = run("help\nquit\n");
        assertTrue(out.contains("Your command words are:"));
        assertTrue(out.contains("help  go  quit  look  back  take  drop  items  eat"));
        assertTrue(out.contains("Thank you for playing.  Good bye."));
    }

    /** T28 look 输出位置、出口、物件与总重 */
    @Test
    void t28_lookShowsRoomDetails() {
        String out = run("look\nquit\n");
        assertTrue(out.contains("You are outside the main entrance of the university."));
        assertTrue(out.contains("Exits: east south west"));
        assertTrue(out.contains("map (1kg): a campus map"));
        assertTrue(out.contains("Total weight: 1kg"));
    }

    /** T29 两层历史栈逐层回退：office -> lab -> outside */
    @Test
    void t29_backWalksThroughHistory() {
        String out = run("go south\ngo east\nback\nback\nquit\n");
        int office = out.indexOf("computing admin office");
        int lab = out.indexOf("You are in a computing lab.", office);
        int outside = out.indexOf("You are outside the main entrance", lab);
        assertTrue(office > 0, "应能到达 office");
        assertTrue(lab > office, "第一次 back 应回到 lab");
        assertTrue(outside > lab, "第二次 back 应回到起点");
    }

    /** T30 栈空时给出提示，且只提示一次 */
    @Test
    void t30_backOnEmptyHistoryWarns() {
        String out = run("go south\nback\nback\nquit\n");
        assertTrue(out.contains("You cannot go back any further."));
        assertEquals(1, occurrences(out, "You cannot go back any further."));
    }

    /** T31 传送提示，以及 back 回到「进入传送房之前」的边界 */
    @Test
    void t31_transporterAndBackBoundary() {
        String out = run("go south\ngo up\nback\nquit\n");
        int teleport = out.indexOf("A mysterious force teleports you!");
        assertTrue(teleport > 0);
        int afterOutside = out.indexOf("You are outside the main entrance", teleport);
        assertTrue(afterOutside > teleport, "传送后应落在某个已知房间");
        int backToLab = out.indexOf("You are in a computing lab.", afterOutside);
        assertTrue(backToLab > afterOutside, "back 应回到进入传送房之前的 lab");
    }

    /** T32 take / items / drop / drop all */
    @Test
    void t32_takeItemsDropAndDropAll() {
        String out = run("take map\nitems\ndrop map\nitems\nquit\n");
        assertTrue(out.contains("You take the map."));
        assertTrue(out.contains("You drop the map."));
        assertTrue(out.contains("You are carrying nothing."));
        assertTrue(out.contains("map (1kg): a campus map"));

        String all = run("take map\ndrop all\nquit\n");
        assertTrue(all.contains("You drop everything you carry."));
    }

    /** T33 超重拒绝，且物件被放回房间 */
    @Test
    void t33_overweightItemIsPutBack() {
        String out = run("go south\ngo east\ntake anvil\nitems\nquit\n");
        assertTrue(out.contains("Too heavy! anvil (20kg) exceeds your limit of 5kg."));
        assertFalse(out.contains("You take the anvil."));
        assertTrue(out.contains("anvil (20kg): a very heavy iron anvil"));
    }

    /** T34 magic cookie 提升上限；未携带时给出提示 */
    @Test
    void t34_eatCookieIncreasesLimit() {
        String out = run("go south\ntake cookie\neat cookie\nquit\n");
        assertTrue(out.contains("You eat the magic cookie! Your carrying limit is now 15kg."));

        String missing = run("eat cookie\nquit\n");
        assertTrue(missing.contains("You have no magic cookie. Find one and take it first."));
    }

    /** T35 三类错误输入的提示 */
    @Test
    void t35_invalidInputMessages() {
        String out = run("fly\ngo\ngo north\nquit\n");
        assertTrue(out.contains("I don't know what you mean..."));
        assertTrue(out.contains("Go where?"));
        assertTrue(out.contains("There is no door!"));
    }
}
