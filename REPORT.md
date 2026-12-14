# 软件工程实践一 实训报告 —— World of Zuul 样例工程分析与扩充

| 项目 | 内容 |
|---|---|
| 姓名 / 学号 | 徐小川 / 1024003579 |
| 专业 / 课程 | 软件工程 / 软件工程实践（2026 秋季） |
| 模板仓库 | `https://github.com/wutaise/world-of-zuul-1-template` |
| 个人仓库（Fork） | `https://github.com/esfs20/world-of-zuul-1-template` |
| 开发分支 | `dev`（仓库默认分支为 `master`，完成后向 `master` 提交 PR） |
| 开发环境 | Windows 10 / JDK 24.0.2 / Git 2.55.0 |
| 报告日期 | 2026-12-14 |

---

## 1 任务概述与环境

本次实训以模板仓库 `world-of-zuul-1-template` 为对象，按 README 的任务 1–5 依次完成：阅读并描述样例工程结构、用 UML 类图表达类与类之间的关系、基于 Javadoc 规范对全部源码进行标注、分析设计缺陷并完成重构、扩充功能、编写单元测试，最后形成本报告。全部开发在个人 Fork 仓库的 `dev` 分支上进行。

**编译与运行命令**（项目根目录执行）：

```bash
javac -encoding UTF-8 -d out src/cn/edu/whut/sept/zuul/*.java
java -cp out cn.edu.whut.sept.zuul.Main
```

**原始版本运行记录**：首次编译运行后，程序打印欢迎语并把玩家放在 `outside the main entrance of the university`，出口为 `east south west`；输入 `help` 只列出 `go quit help` 三个命令。这是重构与扩充之前的基线。

![模板初次运行与 help 指令输出](截图/初次运行与help指令.png)

*图 1-1　模板初次运行：欢迎语、起点房间信息与仅 3 个命令的 help 输出*

继续输入 `go east` 进入 lecture theater、`go west` 回到起点、`go west` 进入 campus pub，再输入 `go south` 时因该方向没有出口而打印 `There is no door!`；输入 `quit` 打印 `Thank you for playing.  Good bye.` 结束程序。基线交互说明了模板的核心逻辑：`Parser` 读一行 → `Command` 封装前两个词 → `Game.processCommand()` 分派 → `Room.getExit()` 决定能否移动。

![模板中的简单移动操作与无出口提示](截图/几个简单的操作.png)

*图 1-2　基线交互：`go east` / `go west` / `go south`，以及 `There is no door!`*

![quit 命令正常退出](截图/退出程序.png)

*图 1-3　输入 `quit` 后程序正常结束*

---

## 2 样例工程代码结构分析

### 2.1 类的职责

模板原始工程只有 6 个类，位于 `src/cn/edu/whut/sept/zuul/`，职责如下：

| 类 | 职责 | 关键成员 |
|---|---|---|
| `Main` | 程序入口，创建 `Game` 并调用 `play()` | `main(String[] args)` |
| `Game` | 创建房间图、驱动主循环、分派命令、维护当前房间 | `play()`、`processCommand()`、`createRooms()`、`goRoom()` |
| `Parser` | 从标准输入读一行，取前两个词，校验命令字并封装成 `Command` | `getCommand()`、`showCommands()` |
| `CommandWords` | 保存合法命令字（模板中为硬编码数组） | `isCommand()`、`showAll()` |
| `Command` | 封装一条命令的命令字与可选的第二词 | `getCommandWord()`、`getSecondWord()`、`isUnknown()`、`hasSecondWord()` |
| `Room` | 保存房间描述与各方向出口，出口表是自关联的 `Map<String, Room>` | `setExit()`、`getExit()`、`getLongDescription()` |

重构与扩充后工程共 **11 个类**：新增 `CommandHandler`、`CommandRegistry`（命令分派）、`Item`（物件）、`Player`（玩家与背包）、`TransporterRoom`（传送房间），并把 `Game`、`Room`、`CommandWords`、`Parser` 的职责重新划分。

### 2.2 UML 类图（模板原始结构）

下图为依据模板源码绘制的类图，展示了 6 个类及其关系：`Main` 创建 `Game`；`Game` 使用 `Parser`、持有当前 `Room`、处理 `Command`；`Parser` 通过 `CommandWords` 校验并创建 `Command`；`Room` 通过 `exits` 与自身形成 0..\* 的自关联。

![模板原始 6 个类的 UML 类图](截图/类图.png)

*图 2-1　样例工程原始类图*

Mermaid 文本源码如下：

```mermaid
classDiagram
    class Main { +main(String[] args) }
    class Game {
        -Parser parser
        -Room currentRoom
        +play()
        -processCommand(Command) boolean
        -createRooms()
        -goRoom(Command)
    }
    class Parser { -CommandWords commands ; -Scanner reader ; +getCommand() Command ; +showCommands() }
    class CommandWords { -String[] validCommands ; +isCommand(String) boolean ; +showAll() }
    class Command { -String commandWord ; -String secondWord ; +isUnknown() boolean ; +hasSecondWord() boolean }
    class Room { -String description ; -HashMap~String, Room~ exits ; +setExit(String, Room) ; +getExit(String) Room ; +getLongDescription() String }
    Main ..> Game : creates
    Game --> Parser : uses
    Game --> Room : currentRoom
    Game ..> Command : processes
    Parser --> CommandWords : validates
    Parser ..> Command : creates
    Room --> Room : exits 0..*
```

### 2.3 主控流程与关键调用链

```
Main.main()
  └─ new Game()  →  createRooms()（建 5 个房间 + 出口 + 物件 + 传送房 + cookie）
                  →  new Player("Xiaochuan", startRoom)
                  →  registerCommands()（9 条命令写入注册表）
                  →  new Parser(new CommandWords(registry.words()))
  └─ Game.play()
       ├─ printWelcome() → player.getCurrentRoom().getLongDescription()
       └─ while (!finished)
            ├─ Parser.getCommand() → Command
            ├─ Game.processCommand(Command)
            │    └─ CommandRegistry.execute(Command) → CommandHandler.execute(Command)
            └─ 各处理器 → goRoom / look / back / take / drop / items / eat / printHelp / quit
```

构造顺序是一个关键约束：**必须先 `registerCommands()` 再创建 `Parser`**，因为 `CommandWords` 的数据来自注册表；顺序颠倒会让 `help` 输出空列表。

### 2.4 重构与扩充后的结构

![重构后的 UML 类图](截图/refactored-class-diagram.png)
*图 2-1　样例工程重构扩充后类图*


Mermaid 文本源码如下：
```mermaid
classDiagram
    class Game { -CommandRegistry registry ; -Deque~Room~ history ; -Player player ; +play() ; -registerCommands() ; -processCommand(Command) boolean }
    class CommandRegistry { -Map~String, CommandHandler~ handlers ; +register(String, CommandHandler) ; +words() Set~String~ ; +execute(Command) boolean }
    class CommandHandler { <<interface>> +execute(Command) boolean }
    class CommandWords { -Set~String~ validCommands ; +isCommand(String) boolean ; +showAll() String }
    class Parser { -CommandWords commands ; +getCommand() Command ; +showCommands() }
    class Command { -String commandWord ; -String secondWord }
    class Player { -String name ; -Room currentRoom ; -List~Item~ carried ; -int maxWeight ; +canCarry(Item) boolean ; +eatCookie() boolean }
    class Room { -String description ; -Map~String, Room~ exits ; -List~Item~ items ; +getLongDescription() String }
    class Item { -String name ; -String description ; -int weight }
    class TransporterRoom { -List~Room~ targets ; -Random random ; +teleport() Room }
    Game --> CommandRegistry : registers / dispatches
    CommandRegistry o-- CommandHandler : handlers
    CommandRegistry ..> CommandWords : words()
    Parser --> CommandWords : validates
    Parser ..> Command : creates
    Game --> Player : holds
    Game --> Room : via Player
    Player --> Room : currentRoom
    Room o-- Item : items 0..*
    Room <|-- TransporterRoom
    TransporterRoom --> Room : teleport target
```


---

## 3 代码规范与 Javadoc 标注

### 3.1 标注范围

模板中**只有 `Game` 带有完整 Javadoc**，其余 5 个类均为裸代码。本次按 `Game` 的注释格式逐层补全，覆盖包、类、字段、构造器、方法、参数、返回值与关键分支。

| 文件 | 处理 | 主要内容 |
|---|---|---|
| `Game.java` | 保留模板原有类注释与 `@author Michael Kölling and David J. Barnes`，补充方法注释 | 主控循环、`processCommand` 的 `@param`/`@return`、房间创建与命令注册说明 |
| `Command.java` | 补全 | 类职责、两个字段、构造器 2 个 `@param`、4 个 getter 的 `@return` |
| `CommandWords.java` | 补全并改写 | 类职责、`@param words`、`isCommand` 的 `@param`/`@return`、`showAll` 的 `@return` |
| `Parser.java` | 补全并改写 | 类职责、构造器注入说明、`getCommand` 的 `@return`、EOF 分支行内注释 |
| `Room.java` | 补全并扩充 | 类职责、构造器、`setExit`/`getExit`、物件清单方法、`exits`/`items` 字段 |
| `Main.java` | 补全 | 类注释、`main` 的 `@param args` |
| `CommandHandler.java` | 新增即带注释 | 函数式接口职责、`execute` 的 `@param`/`@return` |
| `CommandRegistry.java` | 新增即带注释 | 注册表职责、`register`/`isCommand`/`words`/`execute` 全套标签 |
| `Item.java` | 新增即带注释 | 三个字段与 getter、`isMagicCookie()`、`toString()` |
| `Player.java` | 新增即带注释 | 常量、构造器重载、`canCarry`/`drop`/`dropAll`/`eatCookie`/`getCarriedDescription` |
| `TransporterRoom.java` | 新增即带注释 | 继承关系、构造器参数校验、`teleport()` |



### 3.2 采用的规范条目

1. 每个类/接口写职责说明 + `@author` + `@version`；保留模板原作者署名，不以自己的名字覆盖。
2. 每个 public 方法写明用途，写全所有 `@param`，非 `void` 方法写 `@return`。
3. 用 `{@code}` 标记命令字、类名与代码片段，用 `{@link}` 做交叉引用。
4. 字段注释说明「为什么保存这一状态」，关键分支（EOF、超重、传送、栈空）写行内注释解释设计原因，不复述代码。
5. 注释与代码同步：命令字从硬编码数组改为注册表后，同步改写 `CommandWords` 的类注释，避免文档说谎。
6. 统一 UTF-8 编码、4 空格缩进、无尾随空格、文件末尾保留换行。
7. 所有 `javac` / `javadoc` 命令带 `-encoding UTF-8`，避免中文注释乱码。

标注完成后程序仍可正常编译运行，说明注释未引入逻辑改动：

![补全 Javadoc 后仍可正常运行](截图/修改备注后可以正常运行.png)

*图 3-1　标注完成后 `go east` 依然正确进入 lecture theater*

---

## 4 设计缺陷与重构

### 4.1 缺陷分析：if-else 链与开闭原则

模板 `Game.processCommand()` 用一串 `if / else if` 按命令字分派，而合法命令又单独硬编码在 `CommandWords.validCommands` 数组里。这带来三个问题：

1. **新增一条命令必须改两处**（`processCommand()` 加分支 + 数组加元素），遗漏任一处就会出现「`help` 不显示但能执行」或「显示但不能执行」的不一致；
2. 分派方法随命令数线性膨胀，最终难以阅读和维护，违反**开闭原则**（对扩展开放、对修改关闭）；
3. 命令逻辑与主控类强耦合，无法针对单条命令独立实例化并做单元测试。

本项目最终有 9 条命令（`help go quit look back take drop items eat`），若沿用 if-else 链，`processCommand()` 会变成 9 分支的大方法，恰好印证了 README 提示题指出的问题。

### 4.2 方案：命令模式 + 注册表

引入函数式接口 `CommandHandler` 与注册表 `CommandRegistry`，让 `Map<String, CommandHandler>` 同时成为**分派表**、**合法命令表**与 **`help` 输出**的唯一数据源：

```java
@FunctionalInterface
public interface CommandHandler {
    /** @param command 解析后的命令  @return true 表示结束游戏 */
    boolean execute(Command command);
}

public class CommandRegistry {
    private final Map<String, CommandHandler> handlers = new LinkedHashMap<>();
    public void register(String word, CommandHandler handler) {
        Objects.requireNonNull(word, "word");
        Objects.requireNonNull(handler, "handler");
        handlers.put(word, handler);
    }
    public Set<String> words() { return Collections.unmodifiableSet(handlers.keySet()); }
    public boolean execute(Command command) {
        if (command == null || command.isUnknown()) { return false; }
        CommandHandler handler = handlers.get(command.getCommandWord());
        return handler != null && handler.execute(command);
    }
}
```

`Game` 侧只需集中注册，`processCommand()` 退化为 3 行：

```java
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

private boolean processCommand(Command command) {
    if (command.isUnknown()) {
        System.out.println("I don't know what you mean...");
        return false;
    }
    return registry.execute(command);
}
```

`CommandWords` 改为从注册表构造，`Parser` 通过构造器注入：

```java
parser = new Parser(new CommandWords(registry.words()));
```

重构前后对比：

| 维度 | 重构前 | 重构后 |
|---|---|---|
| 新增命令 | 改 `processCommand()` + `CommandWords` 数组两处 | 只在 `registerCommands()` 加一行 |
| `help` 一致性 | 依赖人工同步数组 | 由 `registry.words()` 自动生成 |
| 分派方法长度 | 随命令数增长的 if-else 链 | 固定 3 行 |
| 单测可行性 | 命令逻辑藏在 `Game` 私有方法里 | `CommandRegistry` 可独立实例化并断言 |

### 4.3 「新增命令只改一处」验证

临时执行 `registry.register("test", c -> { System.out.println("test ok"); return false; });` 后，`help` 自动列出 `test`、输入 `test` 能被执行，而 `Game.processCommand()` 源码一行未改；验证完成后删除该临时注册。项目现有 9 条命令中，后 6 条（`look`、`back`、`take`、`drop`、`items`、`eat`）都是在任务 4 阶段按「只加一行注册」的方式接入的，本身就是该设计有效性的持续证据：

![扩充后 help 自动列出 9 条命令](截图/修改后.png)

*图 4-1　`help` 输出随注册表自动同步为 9 条命令（`修改后.png` 上半部分）*

### 4.4 其它缺陷修复

| 缺陷 | 原实现 | 修复 |
|---|---|---|
| 输入流结束崩溃 | `nextLine()` 遇 EOF 抛 `NoSuchElementException` | 捕获异常并返回 `quit` 命令，游戏正常退出 |
| 未知命令携带第二词 | 返回 `new Command(null, word2)` | 返回 `new Command(null, null)` |
| 字符串拼接低效 | `getExitString()` 循环 `+=` | 改用 `StringBuilder` |
| 出口顺序不稳定 | `HashMap` 遍历顺序不确定 | 改用 `LinkedHashMap`，`look`/测试可稳定断言顺序 |
| 输出与逻辑耦合 | 领域方法直接 `System.out.println` | 领域层返回 `String`（如 `getItemsDescription()`），由 `Game` 负责打印，便于断言 |
| 随机源不可控 | 类内部 `new Random()` / `Math.random()` | `TransporterRoom` 构造器注入 `Random`，cookie 放置使用独立固定种子实例 |

---

## 5 功能扩充实现

> 本章覆盖 README「功能扩充点」第 **1–5 全部五项**，超过「3 项左右」的基本要求。

### 5.1 房间物件与 `look` 命令

**需求**：房间可存放任意数量物件，每件有描述与重量；玩家用 `look` 查看房间信息与全部物件。

**设计**：新增 `Item`（名称、描述、重量，`isMagicCookie()` 判定魔法饼干，负重量钳为 0）；`Room` 增加 `List<Item>` 与 `addItem` / `removeItem` / `getItems` / `getItemsDescription`，并把物件清单并入 `getLongDescription()`。

**关键代码**：

```java
public String getItemsDescription() {
    if (items.isEmpty()) { return "There are no items here."; }
    StringBuilder sb = new StringBuilder("Items here:");
    int total = 0;
    for (Item item : items) {
        sb.append("\n  ").append(item);
        total += item.getWeight();
    }
    return sb.append("\nTotal weight: ").append(total).append("kg").toString();
}
```

**运行示例**（见 `修改后.png`）：

```text
> look
You are outside the main entrance of the university.
Exits: east south west
Items here:
  map (1kg): a campus map
Total weight: 1kg
```

### 5.2 `back` 命令与逐层回退（第 2、3 项）

**需求**：`back` 回到上一个房间；重复使用可逐层回退直到起点。

**设计**：`Game` 持有 `Deque<Room> history`。**只有 `goRoom()` 真正移动成功才 `history.push()` 压栈**——方向不存在、参数缺失都不会污染历史；`back()` 用 `pop()` 逐层回退，栈空时打印 `You cannot go back any further.`。

**关键代码**：

```java
history.push(player.getCurrentRoom());          // 放在 null 出口判断之后
...
private void back() {
    if (history.isEmpty()) {
        System.out.println("You cannot go back any further.");
        return;
    }
    Room previous = history.pop();
    player.setCurrentRoom(previous);
    System.out.println(previous.getLongDescription());
}
```

**边界说明**：`goRoom()` 先压栈再处理传送，因此进入传送房后执行 `back`，回到的是**进入传送房之前**的房间，而不是传送目的地。此行为已由端到端用例 T31 固定下来。

### 5.3 传送房间（第 4 项）

**需求**：增加进入时随机传送到另一个房间的房间。

**设计**：`TransporterRoom extends Room`，持有目标房间列表与**构造器注入**的 `Random`；`Game.createRooms()` 用 `lab.setExit("up", transporter)` 把它接入地图。`up` 不是新命令，只是 `go` 的第二词（`Room` 的出口表是 `Map<String, Room>`，键可为任意字符串）；选 `up` 是因为 `lab` 的 `north`/`east` 已被占用，复用会覆盖原有连接。

**关键代码**：

```java
public Room teleport() {
    return targets.get(random.nextInt(targets.size()));
}
```

**可复现性**：演示与测试使用固定种子 `new Random(20261209L)`（该种子下 `go up` 落到 `outside`）；cookie 放置另用独立实例 `new Random(20261208L)`，避免两个随机源互相推进状态。改为 `new Random()` 即为真随机，类本身无需修改。

### 5.4 `Player` 类与 `take` / `drop` / `items`（第 5 项前半）

**需求**：独立 `Player` 类保存姓名与当前房间；背包有负重上限；`take` 拾取、`drop` 丢弃单件或全部、`items` 同时打印房间与背包清单及总重。

**设计**：`Player` 持有 `currentRoom`、`List<Item> carried`、`maxWeight`（默认 5kg），并提供可指定上限的构造器便于测试；`Game` **不再自己保存 `currentRoom`**，统一通过 `player.getCurrentRoom()` 访问，避免两份状态不同步。`canCarry()` 集中做上限校验；超重时 `Game.take()` 把物件**放回原房间**再提示，保证不丢物件。

**关键代码**：

```java
public boolean canCarry(Item item) {
    return getCarriedWeight() + item.getWeight() <= maxWeight;
}
// Game.take()：超重分支
if (!player.canCarry(item)) {
    room.addItem(item);                       // 放回房间
    System.out.println("Too heavy! " + item.getName() + " ("
            + item.getWeight() + "kg) exceeds your limit of "
            + player.getMaxWeight() + "kg.");
    return;
}
```

**运行示例**（见 `修改后.png`）：

```text
> take map
You take the map.
> items
There are no items here.
You are carrying:
  map (1kg): a campus map
Total weight: 1kg / limit 5kg
```

![功能扩充后的 look / take / items 运行输出](截图/修改后.png)

*图 5-1　9 条命令的 help、`look` 物件清单、`take map`、`items` 背包清单与上限显示*


### 5.5 magic cookie 与 `eat cookie`（第 5 项后半）

**需求**：在某些房间随机放置 magic cookie，吃掉后提升负重能力。

**设计**：`placeMagicCookie()` 用固定种子从 `theater / pub / lab / office` 中随机挑一个房间放入重量 0 的 `Item("cookie", ...)`；玩家必须 `take cookie` 后才能 `eat cookie`；`Player.eatCookie()` 从背包移除饼干并把上限由 5kg 提升到 15kg（`COOKIE_BONUS = 10`）。`Command` 只保留两个词，`eat cookie` 刚好够用。

**关键代码**：

```java
public boolean eatCookie() {
    Item cookie = drop("cookie");
    if (cookie == null || !cookie.isMagicCookie()) { return false; }
    maxWeight += COOKIE_BONUS;
    return true;
}
```

**运行示例**：

```text
> go south
> take cookie
You take the cookie.
> eat cookie
You eat the magic cookie! Your carrying limit is now 15kg.
```

---

## 6 单元测试

### 6.1 框架与目录

项目无 Maven/Gradle，源码采用 `src/cn/...` 非标准布局，因此选用 JUnit 5.10.2 的 `junit-platform-console-standalone-1.10.2.jar`（2,680,679 字节，已随提交放入 `lib/` 以便评测一键复现）。测试源码位于 `test/cn/edu/whut/sept/zuul/`，包名与生产代码一致，共两个测试类：`ZuulDomainTest.java`（26 个领域层用例）与 `ZuulGameFlowTest.java`（9 个端到端用例）。

### 6.2 执行命令

```bash
javac -encoding UTF-8 -d out src/cn/edu/whut/sept/zuul/*.java
javac -encoding UTF-8 -cp "out;lib/junit-platform-console-standalone-1.10.2.jar" -d test-out test/cn/edu/whut/sept/zuul/*.java
java -jar lib/junit-platform-console-standalone-1.10.2.jar execute --class-path "out;test-out" --scan-classpath --details=summary
```

Windows 的 classpath 分隔符为 `;`；用 `execute` 子命令可消除 1.10.x 的弃用警告。`out/`、`test-out/`、`*.class` 均已在 `.gitignore` 中忽略。

### 6.3 运行结果

```text
Test run finished after 143 ms
[        35 tests found           ]
[        35 tests successful      ]
[         0 tests failed          ]
[         0 tests skipped         ]
[         0 tests aborted         ]
```

**35 / 35 全部通过**。领域层 26 个用例覆盖 `Item`、`Room`、`Command`、`CommandWords`、`CommandRegistry`、`Parser`、`TransporterRoom`、`Player`；端到端 9 个用例通过 `System.setIn/setOut` 驱动 `Game.play()`，覆盖 `help`、`look`、逐层 `back` 与栈空、传送边界、`take`/`drop`/`items`、超重拒绝、magic cookie 与三类错误输入。

![单元测试通过图](截图/S-01-junit-35-tests.png)

### 6.4 用例表（T1–T35）

| 编号 | 被测对象 | 输入 | 预期结果 | 实际结果 | 通过 |
|---|---|---|---|---|---|
| T1 | `Item` 属性与 `toString` | map / 1kg | 三个 getter 正确，`toString()` = `map (1kg): a campus map` | 同预期 | 是 |
| T2 | `Item` 重量与饼干判定 | -5kg；名称 `COOKIE` | 重量钳为 0；`isMagicCookie()` 忽略大小写 | 同预期 | 是 |
| T3 | `Room.setExit/getExit` | south → lab | `getExit("south")` 返回 lab；未设置的 north 返回 null | 同预期 | 是 |
| T4 | `Room` 出口顺序 | 依次设置 east、south | 长描述含 `Exits: east south`（LinkedHashMap） | 同预期 | 是 |
| T5 | `Room.getItemsDescription` | 空房间 | `There are no items here.` | 同预期 | 是 |
| T6 | `Room.getItemsDescription` | 1kg + 3kg 两件 | 含两件描述与 `Total weight: 4kg` | 同预期 | 是 |
| T7 | `Room.removeItem` | 用 `COOKIE` 取 `cookie` | 忽略大小写；取走后清单为空；重复取返回 null | 同预期 | 是 |
| T8 | `Room.getItems` 只读 | 对返回视图 add | 抛 `UnsupportedOperationException` | 同预期 | 是 |
| T9 | `Room.getLongDescription` | 房间 + east 出口 + 3kg 物件 | 含位置、`Exits: east`、物件、`Total weight: 3kg` | 同预期 | 是 |
| T10 | `Command` | `go east` / `help` / `null` | 两词、无第二词、`isUnknown()` 语义正确 | 同预期 | 是 |
| T11 | `CommandWords` | `["go","help"]` | `isCommand` 正确、null 返回 false、`showAll()` = `go  help` | 同预期 | 是 |
| T12 | `CommandRegistry` | 注册 `test` 后再覆盖注册 | words/isCommand/execute 同步；覆盖后返回 false；`CommandWords` 同源 | 同预期 | 是 |
| T13 | `CommandRegistry` 防御性 | unknown / null / missing；`words().add` | 全部安全返回 false；只读集合抛异常 | 同预期 | 是 |
| T14 | `Parser.getCommand` | `go east` | commandWord = go，secondWord = east | 同预期 | 是 |
| T15 | `Parser` 三词与未知命令 | `go east now` / `xyz extra` | 第三词被忽略；未知命令的 secondWord 为 null | 同预期 | 是 |
| T16 | `Parser` EOF | 空输入流 | 返回 `quit` 命令，不抛 `NoSuchElementException` | 同预期 | 是 |
| T17 | `TransporterRoom.teleport` | `Random(20261209L)`，5 个目标 | 返回索引 0 的房间（可复现） | 同预期 | 是 |
| T18 | `TransporterRoom.teleport` | `Random(1)` 连续 20 次 | 每次结果都在目标集合内 | 同预期 | 是 |
| T19 | `TransporterRoom` 参数校验 | 空 targets / null random | 分别抛 `IllegalArgumentException` / `NullPointerException` | 同预期 | 是 |
| T20 | `Player` 初始状态与 `canCarry` | 上限 5kg，5kg / 6kg 物件 | 5kg 可携带、6kg 拒绝；满载后 0kg 饼干仍可 | 同预期 | 是 |
| T21 | `Player.getCarried` 只读 | 对返回视图 add | 抛 `UnsupportedOperationException` | 同预期 | 是 |
| T22 | `Player.drop/dropAll` | 两件物件后用 `MAP` 取、再 dropAll | 忽略大小写；dropAll 返回剩余 1 件并清空背包 | 同预期 | 是 |
| T23 | `Player.eatCookie` | 无 / 有 cookie，连续吃两次 | false→上限不变；true→5 变 15、cookie 移除；再吃 false | 同预期 | 是 |
| T24 | `Player.getCarriedDescription` | 空背包 / 1kg 物件 | 空提示；非空含 `Total weight: 1kg / limit 5kg` | 同预期 | 是 |
| T25 | `Player.setCurrentRoom` | a → b | `getCurrentRoom()` 返回 b | 同预期 | 是 |
| T26 | `Player` 指定上限构造器 | `maxWeight = 20` | 20kg 可携带、21kg 拒绝 | 同预期 | 是 |
| T27 | `help` 与退出 | `help`, `quit` | 列出 9 个命令；打印 `Thank you for playing.` | 同预期 | 是 |
| T28 | `look` | `look` | 含位置、`Exits: east south west`、map 1kg、总重 1kg | 同预期 | 是 |
| T29 | 逐层 `back` | `go south` → `go east` → `back` ×2 | office → lab → outside 的输出顺序成立 | 同预期 | 是 |
| T30 | 栈空 `back` | `go south` → `back` ×2 | 恰好出现一次 `You cannot go back any further.` | 同预期 | 是 |
| T31 | 传送 + `back` 边界 | `go south` → `go up` → `back` | 出现传送提示；之后落在 outside；`back` 回到 lab | 同预期 | 是 |
| T32 | `take`/`items`/`drop`/`drop all` | take map → items → drop map → items | 四条提示与物件描述齐全；`drop all` 单独验证 | 同预期 | 是 |
| T33 | 超重拒绝 | office 的 anvil 20kg，上限 5kg | `Too heavy! ... 5kg.`；不出现 `You take the anvil.`；anvil 仍在房间 | 同预期 | 是 |
| T34 | magic cookie | `go south` → `take cookie` → `eat cookie` | 上限变 15kg；未携带时给出提示 | 同预期 | 是 |
| T35 | 错误输入 | `fly` / `go` / `go north` | 未知命令、Go where?、There is no door! 三条提示齐全 | 同预期 | 是 |

### 6.5 可测试性设计

- 领域方法返回 `String` 而非直接打印，断言稳定，不需解析控制台格式；
- `Random` 由构造器注入，随机行为可用固定种子复现；cookie 与传送使用两个独立实例，互不干扰状态；
- `Player` 提供可指定负重上限的构造器，边界值（5kg / 6kg / 20kg）无需构造特殊场景；
- `Game` 的私有 `history` **不使用反射**，改由端到端流程验证真实行为；
- 端到端用例在 `finally` 中恢复 `System.in` / `System.out`，避免用例间相互污染；`Parser` 构造时会捕获 `System.in`，所以必须先 `setIn` 再 `new Game()`。

---

## 7 Git 版本记录

仓库为个人 Fork，采用 `dev` 分支开发、`master` 保持默认分支的策略（`.github/workflows/linter.yml` 配置了 `branches-ignore: [master]`，在非默认分支 push 才会触发 super-linter）。开发过程中共产生 6 次本人提交，分布在 3 个日期，未使用一次性打包提交：

| 提交 | 日期 | 说明 | 作用 |
|---|---|---|---|
| `4e86b78` | 2026-12-07 | `chore: ignore IDE files and build outputs` | 修正 `.gitignore`，忽略深层 `.idea/`、`out/`、`test-out/`、`*.class` |
| `9d06b3a` | 2026-12-07 | `add notes` | 5 个原有类的 Javadoc 标注 |
| `c1d2a6e` | 2026-12-08 | `refactor: replace if-else` | 引入 `CommandHandler` / `CommandRegistry`，改写 `Parser`、`CommandWords`、`Game` |
| `61c911e` | 2026-12-10 | `feat: implement task 4 extensions (items, back, transporter, player, cookie)` | 新增 `Item` / `Player` / `TransporterRoom`，改写 `Game` / `Room`，完成第 1–5 项扩充 |
| `f8a426e` | 2026-12-10 | `fix: correct Javadoc tags and trailing whitespace` | 修正 5 处 `@auther` → `@author`、补全空标签、清理尾随空格 |
| `b26d458` | 2026-12-10 | `test: add JUnit 5 unit tests (35 cases)` | 加入两份测试类与 standalone jar，35 个用例全部通过 |

更早的 3 个提交（`477f3c3` / `4fe9a7e` / `9c68839`，2021 年）为模板原始历史，予以保留。

本地与远程始终保持同步（`git rev-list --left-right --count origin/dev...dev` = `0  0`），工作区干净，无编译产物或 IDE 配置混入版本库。

---

## 8 总结与不足

### 收获

1. **理解了代码结构决定可维护性**：模板 6 个类职责清晰但命令分派耦合严重；把「分派表 / 合法命令表 / help 输出」收敛到注册表后，新增 6 条命令都只改注册处，切身体会到开闭原则的价值。
2. **掌握了 Javadoc 规范的实际落地**：从类、字段、构造器到 `@param`/`@return`、交叉引用与行内注释逐层标注，并学会用 `javadoc` 的 doclint 结果反过来检查注释质量（本次 0 error / 0 warning）。
3. **建立了个人软件过程的痕迹意识**：分 3 个日期、6 次语义化提交逐步推进，每次提交前先编译、生成文档或跑测试，而不是最后一次性打包。
4. **建立了可测试性意识**：领域逻辑返回 `String`、随机源注入、端到端用标准流重定向驱动 `Game.play()`，35 个用例可一键复现。

### 不足与后续计划

1. **包级 Javadoc 未补**：`package-info.java` 尚未创建，包的职责说明目前分散在各类的注释里；后续补上并重新生成 API 文档。
2. **`Game.java` 修改者署名未追加**：类注释仍只有模板原作者，按「保留原作者 + 追加修改者」的规范应补一条 `@author`。
3. **CI 尚未启用**：Fork 仓库的 GitHub Actions 未在网页启用，super-linter 未产生检查记录；启用后需推送一次提交、按 lint 结果修正并在 3.3 节补充证据。
4. **随机源仍为固定种子**：为可复现而使用 `Random(20261208L)` / `Random(20261209L)`；正式交付若改为真随机，需同步删除 T17 中「索引 0」的确定性断言，只保留「落在目标集合内」。
5. **尚未向 `master` 合并**：`dev` 开发完成后需提 PR 并合并，使默认分支也能看到最终成果。
6. **未实现的可选扩充**：GUI、网络多人、数据库持久化等 README 第 6–8 项未做；若继续扩展，可基于现有 `Player` 与 `Item` 模型增加存档与多玩家状态同步。

---
