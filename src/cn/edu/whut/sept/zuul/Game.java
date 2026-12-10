package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Random;
/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */


public class Game
{
    private final CommandRegistry registry = new CommandRegistry();
    private final Deque<Room> history = new ArrayDeque<>();
    private final Random cookieRandom = new Random(20261208L);

    private Parser parser;
    private Player player;
    private Room startRoom;

    /** 创建游戏并初始化内部数据和解析器 */
    public Game()
    {
        createRooms();
        player = new Player("Xiaochuan", startRoom);
        registerCommands();
        parser = new Parser(new CommandWords(registry.words()));

    }

    /** 注册游戏命令 */
    private void registerCommands() {
        registry.register("help",  c -> { printHelp(); return false; });
        registry.register("go",    c -> { goRoom(c);  return false; });
        registry.register("quit",  this::quit);
        registry.register("look",  c -> { look();     return false; });
        registry.register("back",  c -> { back();     return false; });
        registry.register("take",  c -> { take(c);    return false; });
        registry.register("drop",  c -> { drop(c);    return false; });
        registry.register("items", c -> { items();    return false; });
        registry.register("eat",   c -> { eat(c);     return false; });
    }


    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms() {
        Room outside = new Room("outside the main entrance of the university");
        Room theater = new Room("in a lecture theater");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");

        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        theater.setExit("west", outside);
        pub.setExit("east", outside);
        lab.setExit("north", outside);
        lab.setExit("east", office);
        office.setExit("west", lab);

        //传送房间的随机源固定
        Room transporter = new TransporterRoom("in a shimmering teleport chamber",
                Arrays.asList(outside, theater, pub, lab, office), new Random(20261209L));
        lab.setExit("up", transporter);

        //房间物件
        outside.addItem(new Item("map", "a campus map", 1));
        theater.addItem(new Item("book", "a software engineering textbook", 2));
        pub.addItem(new Item("mug", "a heavy beer mug", 3));
        lab.addItem(new Item("laptop", "an old laptop", 3));
        office.addItem(new Item("anvil", "a very heavy iron anvil", 20));

        //随机挑一个房间放 magic cookie
        placeMagicCookie(Arrays.asList(theater, pub, lab, office));
        startRoom = outside;
    }

    /** 将魔法饼干放置在指定的房间列表中的随机房间 */
    private void placeMagicCookie(List<Room> candidates) {
        Room target = candidates.get(cookieRandom.nextInt(candidates.size()));
        target.addItem(new Item("cookie", "a magic cookie that increases your carrying limit", 0));
    }

    /** 游戏主控循环，直到用户输入退出命令后结束整个程序. */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 处理用户输入的命令，分派给对应的命令处理器执行.
     * 如果命令字未知，则打印提示信息。
     * @param command 解析器产生的命令对象
     * @return {@code true} 表示游戏结束，{@code false} 表示继续循环
     */

    private boolean processCommand(Command command) {
        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return registry.execute(command);
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    private void look() {
        System.out.println(player.getCurrentRoom().getLongDescription());
    }



    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，
     * 否则打印输出错误提示信息.
     */
    private void goRoom(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }
        Room next = player.getCurrentRoom().getExit(command.getSecondWord());
        if (next == null) {
            System.out.println("There is no door!");
            return;
        }
        history.push(player.getCurrentRoom());
        if (next instanceof TransporterRoom) {
            next = ((TransporterRoom) next).teleport();
            System.out.println("A mysterious force teleports you!");
        }
        player.setCurrentRoom(next);
        System.out.println(next.getLongDescription());
    }

    /** 回退一个房间；重复使用可逐层回到起点，栈空时给出提示。 */
    private void back() {
        if (history.isEmpty()) {
            System.out.println("You cannot go back any further.");
            return;
        }
        Room previous = history.pop();
        player.setCurrentRoom(previous);
        System.out.println(previous.getLongDescription());
    }

    /**
     * 拾取房间内的指定物件；超重时把物件放回房间并提示。
     *
     * @param command 形如 {@code take laptop} 的命令
     */
    private void take(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }
        String name = command.getSecondWord();
        Room room = player.getCurrentRoom();
        Item item = room.removeItem(name);
        if (item == null) {
            System.out.println("There is no " + name + " here.");
            return;
        }
        if (!player.canCarry(item)) {
            room.addItem(item);
            System.out.println("Too heavy! " + item.getName() + " (" + item.getWeight()
                    + "kg) exceeds your limit of " + player.getMaxWeight() + "kg.");
            return;
        }
        player.take(item);
        System.out.println("You take the " + item.getName() + ".");
    }

    /**
     * 丢弃背包中的某件物件（{@code drop <name>}）或全部物件（{@code drop all}），
     * 被丢弃的物件放回当前房间。
     *
     * @param command 形如 {@code drop map} 或 {@code drop all} 的命令
     */
    private void drop(Command command) {
        if (!command.hasSecondWord()) {
            System.out.println("Drop what? (or 'drop all')");
            return;
        }
        String name = command.getSecondWord();
        Room room = player.getCurrentRoom();
        if ("all".equalsIgnoreCase(name)) {
            for (Item item : player.dropAll()) {
                room.addItem(item);
            }
            System.out.println("You drop everything you carry.");
            return;
        }
        Item item = player.drop(name);
        if (item == null) {
            System.out.println("You are not carrying " + name + ".");
            return;
        }
        room.addItem(item);
        System.out.println("You drop the " + item.getName() + ".");
    }

    /** 同时打印当前房间物件清单与玩家背包清单（各自带总重量）。 */
    private void items() {
        System.out.println(player.getCurrentRoom().getItemsDescription());
        System.out.println(player.getCarriedDescription());
    }

    /**
     * 吃掉背包中的魔法饼干并提升负重上限。
     * 玩家必须先用 {@code take cookie} 拾取饼干，才能执行 {@code eat cookie}。
     *
     * @param command 形如 {@code eat cookie} 的命令
     */
    private void eat(Command command) {
        if (!command.hasSecondWord() || !"cookie".equalsIgnoreCase(command.getSecondWord())) {
            System.out.println("Eat what? (try 'eat cookie')");
            return;
        }
        if (!player.eatCookie()) {
            System.out.println("You have no magic cookie. Find one and take it first.");
            return;
        }
        System.out.println("You eat the magic cookie! Your carrying limit is now "
                + player.getMaxWeight() + "kg.");
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}