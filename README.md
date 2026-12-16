# MoBoxGame-MOTD

MoBoxGame 系列 BungeeCord MOTD 插件。用于把旧服由 MiniMOTD 生成的服务器列表 MOTD 迁移到新代理环境，并随机显示多套内容。

## 功能

- 监听 BungeeCord `ProxyPingEvent`，只修改 `ServerPing.description` 和可选的玩家数。
- 支持 `players.max`、`players.online` 覆盖；未配置的字段保持真实值。
- 生产默认 `players.max: 2026`；默认不覆盖 `players.online`，继续显示真实在线人数。
- 覆盖玩家数时保留玩家样本、版本、favicon 和 `ServerPing` 原对象字段。
- 支持两套或更多 MOTD，支持 `random: true` 随机选择和 `random: false` 固定默认项。
- 每套 MOTD 配置 `line1` / `line2`，保留第二行前导空格。
- 支持传统 `&` 颜色码，也支持旧 MiniMessage 标签的内置轻量转换。
- 支持 `motd.version-text` 配置和 `{version}` 占位符。
- `/motd reload` 重载失败时保留当前 MOTD，不会清空。
- `/motd test` 预览当前 MOTD；维护时显示维护提示。
- 配置、消息、日志和模板注释均为中文。
- 不写入任何凭据；插件没有数据库或远程服务配置。

> 服务器头像由生产环境对话复制到 Bungee 的 `server-icon.png`，本插件不处理头像文件，也不修改 Ping 返回的 favicon。

## 环境与依赖

- Java 8 字节码目标。
- BungeeCord API 编译基线：`1.16-R0.4`。
- 共享 Lib：`MoBoxGame-Lib-Bungee`，`provided` 作用域。
- 运行时必须同时部署 `MoBoxGame-Lib-Bungee-*.jar`，并在 `bungee.yml` 中依赖 `MoBoxGame-Lib`。
- 通过 `BungeeLibProvider` 获取共享 `LibApi`，不创建新的 Lib 实例，也不停止共享 Lib。

## 构建

在工作区根目录已安装共享 Lib 到 `.m2repo` 后：

```powershell
cd D:\CodeX\Projects\MoBoxGames\MoBoxGame-MOTD
.\build.ps1
```

或：

```powershell
.\mvnw.cmd -B '-Dmaven.repo.local=D:\CodeX\Projects\MoBoxGames\.m2repo' clean verify
```

产物：

```text
target/MoBoxGame-MOTD-0.1.0-SNAPSHOT.jar
```

`build.ps1` 会检查：

- JAR 包含 `bungee.yml`、主类、`config.yml`、`messages.yml`。
- JAR 不包含 `MoBoxGame-Lib` 类。
- JAR 不包含 Bungee API 与 SnakeYAML。
- 主类字节码 `major version = 52`。

## 部署

1. 把 `MoBoxGame-MOTD-*.jar` 放进 BungeeCord 的 `plugins/`。
2. 确认同目录有且只有一个 `MoBoxGame-Lib-Bungee-*.jar`。
3. 启动一次代理，生成 `plugins/MoBoxGame-MOTD/config.yml` 与 `messages.yml`。
4. 修改配置后执行 `/motd reload`，或重启代理。
5. 执行 `/motd test` 检查两行内容、颜色和缩进。
6. 服务器头像由生产环境对话复制到 Bungee 的 `server-icon.png`，插件运行时不修改 favicon。

### 必须停用旧 MiniMOTD

生产环境如果仍安装旧 MiniMOTD，请先停用或移除 MiniMOTD。两个插件都会监听 BungeeCord Ping 并尝试接管 description，同时运行会造成重复接管、随机结果不可预期或看起来像配置未生效。

**部署顺序：停止代理 → 移除/停用 MiniMOTD → 放入 MoBoxGame-MOTD 与 MoBoxGame-Lib → 复制 server-icon.png → 启动代理 → 检查 `/motd test`。**

## 配置

首次启动释放的模板位于：

```text
src/main/resources/moboxgame/motd/config.yml
src/main/resources/moboxgame/motd/messages.yml
```

核心配置结构：

```yaml
config-version: 1

motd:
  enabled: true
  random: true
  default-entry: 'a'
  version-text: 'PC 1.8-26.3'
  entries:
    - id: 'a'
      line1: '<grey><bold>-=| <yellow><bold>MoBoxMC 墨盒次元 <grey><bold>| <light_purple><bold>{version} <grey><bold>|=-'
      line2: '        <grey><bold>[ <aqua>交流群788524912 <grey><bold>]'

players:
  enabled: true
  max: 2026
  # online: 0
```

### 玩家数覆盖

| 配置 | 行为 |
|---|---|
| `players.enabled: false` 或缺少 `players` 节 | 不修改真实人数 |
| `players.max` 存在 | 覆盖最大人数；生产模板默认 `2026` |
| `players.max` 缺失 | 保留 BungeeCord 返回的真实 max |
| `players.online` 缺失、留空或注释 | 保留真实在线人数 |
| `players.online` 填写整数 | 显式覆盖在线人数 |

覆盖 max 时会保留真实 online，覆盖 online 时会保留真实 max。玩家样本数组不会被替换，版本和 favicon 也不会改变。

### 版本文案

`motd.version-text` 是服务器列表中的展示文案，不是协议版本号。默认值按要求为：

```text
PC 1.8-26.3
```

MOTD 行中的 `{version}` 会被替换为这个值。上线前请按 Via 实际支持范围调整；`players.max: 2026` 是人数上限，不是 Minecraft 版本号。

`line2` 的 8 个前导空格会原样保留。旧 MiniMessage 颜色与格式映射包括：

| MiniMessage | 传统颜色码 |
|---|---|
| `<grey>` | `&7` |
| `<yellow>` | `&e` |
| `<light_purple>` | `&d` |
| `<aqua>` | `&b` |
| `<bold>` | `&l` |

也支持 `&7&l`、`&e&l`、`&b` 等传统写法，以及常用 `red`、`green`、`blue`、`white`、`black`、`dark_*`、`italic`、`underline`、`strikethrough`、`obfuscated`、`reset` 标签。未识别的标签会作为普通文本保留，不会引入 MiniMessage 运行时依赖。

## 命令与权限

在 **Bungee 控制台**输入以下命令时去掉 `/`。游戏内管理员须已通过 Auth，并在代理端持有 `moboxgame.motd.admin`。后端 OP、维护白名单都不自动获得该权限。

| 命令 | 说明 |
|---|---|
| `/motd maintenance on` | 开启维护，立即限制新登录，不踢已在线玩家 |
| `/motd maintenance status` | 只查询状态，简写 `/motd maintenance` |
| `/motd maintenance off` | 关闭维护，恢复普通 MOTD 和登录流程 |
| `/motd test` | 预览当前描述；维护时只显示维护提示 |
| `/motd reload` | 重载配置与消息，失败保留旧配置；不切换维护状态 |

### 维护模式

首次安装默认关闭。开启后，列表最终描述为 `服务器维护中......`，保留原有头像、协议版本、玩家样本和人数展示规则（默认真实在线数 / 2026）。即使 `motd.enabled: false`，维护提示仍生效。

**白名单默认空。** 只从代理数据目录的 `plugins/MoBoxGame-MOTD/maintenance-whitelist.txt` 读取，不随 JAR 生成，不从公开 YAML、权限组或 OP 名单取值。文件不存在、为空、不可读或有任一非法行时，维护期间拒绝全部新登录。请保留 Bungee 控制台访问。

1. 在代理上单独创建此私有文件，只允许运维与代理进程读取，勿提交、打包或上传。UTF-8，每行一个名字（1–16 个英文字母、数字或下划线），忽略行首尾空白、空行和 `#` 开头的注释。示例仅说明格式：

   ```text
   # 示例，不要直接用于生产
   Example_One
   Example_Two
   ```

2. 启动、`/motd maintenance on` 和 `/motd reload` 时读取。修改或删除文件后执行 `/motd reload`；登录只读内存快照。名单异常时不沿用旧名单，日志不打印名单。普通 MOTD 配置重载失败也不阻止撤销白名单。
3. 仅完整名称匹配，忽略大小写，无通配符、OP 或管理权限旁路。其他新登录收到 `服务器维护中，请稍后`；已有拒绝及其原因优先。白名单不授予权限、不跳过 Auth。**离线模式下用户名并非身份证明。** 已在线玩家不受影响，断开重连按新登录处理。

开关由本代理数据目录中的空标记文件 `plugins/MoBoxGame-MOTD/maintenance.enabled` 持久化，开启时创建、关闭时删除。保存失败时保留原状态。升级无需改写旧配置或消息文件。重启后可在控制台执行 `motd maintenance status` 核对。若管理员在名单外，使用控制台关闭维护。

**与 Proxy 的维护开关独立。** 请先用 `moboxproxy maintenance status` 核对另一道限制。若希望名单内玩家正常进入，不要同时开启 Proxy 的全局维护。此插件不更改 Proxy、Auth 或其他插件的决策。

## 旧 MOTD 复现

默认模板内置两套：

- 方案 A：`交流群788524912`
- 方案 B：`你可曾玩过1.20的猎人游戏？`

两套共享第一行（`{version}` 会替换为 `PC 1.8-26.3`）：

```text
<grey><bold>-=| <yellow><bold>MoBoxMC 墨盒次元 <grey><bold>| <light_purple><bold>{version} <grey><bold>|=-
```

第二行均为 8 个前导空格加颜色标签。插件加载时转换为 `§7§l`、`§e§l`、`§d§l`、`§b§l`（`<aqua>` 后未关闭 `<bold>`，因此粗体继续生效），再写入 Bungee `ServerPing.description`，客户端看到的颜色、粗体和两行缩进与旧服一致。

## 测试与 CI

当前 26 个单元测试覆盖：

- `MaintenanceTest`：命令鉴权、重启恢复、写失败、旧配置、私有名单缺失/变更/撤销、事件优先级与拒绝原因。
- `MotdConfigLoaderTest`：两套配置、版本文本、max=2026、online 保持真实或显式覆盖、未来版本拒绝、重复 ID 拒绝。
- `MotdConfigServiceTest`：首次启动释放默认模板并解析 max/version。
- `BungeeApiCompatibilityTest`：Ping description 与 ServerPing 必需 API 存在。
- `MotdServiceTest`：随机开关、固定默认项、两套随机条目、禁用状态。
- `MiniMessageCompatTest`：旧 MiniMessage、传统 `&` 码、关闭标签、8 空格缩进。
- `PingDescriptionApplierTest`：description、max、online 覆盖，样本/版本/favicon 不变。
- `.github/workflows/build.yml`：构建、测试、JAR 边界与 Java 8 字节码检查。
- `.github/workflows/release.yml`：`v*` 标签触发构建并发布 JAR 与 `SHA256SUMS.txt`。
