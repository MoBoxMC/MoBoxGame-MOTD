# MoBoxGame-MOTD

MoBoxGame 系列 BungeeCord MOTD 插件。用于把旧服由 MiniMOTD 生成的服务器列表 MOTD 迁移到新代理环境，并随机显示多套内容。

## 功能

- 监听 BungeeCord `ProxyPingEvent`，只修改 `ServerPing.description`。
- 不修改版本、在线人数、玩家样本、favicon 或 Ping 返回对象本身。
- 支持两套或更多 MOTD，支持 `random: true` 随机选择和 `random: false` 固定默认项。
- 每套 MOTD 配置 `line1` / `line2`，保留第二行前导空格。
- 支持传统 `&` 颜色码，也支持旧 MiniMessage 标签的内置轻量转换。
- `/motd reload` 重载失败时保留当前 MOTD，不会清空。
- `/motd test` 在聊天栏预览当前随机 MOTD。
- 配置、消息、日志和模板注释均为中文。
- 不写入任何凭据；插件没有数据库或远程服务配置。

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

### 必须停用旧 MiniMOTD

生产环境如果仍安装旧 MiniMOTD，请先停用或移除 MiniMOTD。两个插件都会监听 BungeeCord Ping 并尝试接管 description，同时运行会造成重复接管、随机结果不可预期或看起来像配置未生效。

**部署顺序：停止代理 → 移除/停用 MiniMOTD → 放入 MoBoxGame-MOTD 与 MoBoxGame-Lib → 启动代理 → 检查 `/motd test`。**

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
  entries:
    - id: 'a'
      line1: '<grey><bold>-=| <yellow><bold>MoBoxMC 墨盒次元 <grey><bold>| <light_purple><bold>PC 1.8-1.20 <grey><bold>|=-'
      line2: '        <grey><bold>[ <aqua>交流群788524912 <grey><bold>]'
```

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

| 命令 | 说明 |
|---|---|
| `/motd reload` | 原子重载配置与消息；失败时保留当前 MOTD |
| `/motd test` | 在聊天栏预览当前随机 MOTD |

| 权限 | 默认 | 说明 |
|---|---|---|
| `moboxgame.motd.admin` | op | 允许执行 `/motd reload` 与 `/motd test` |

## 旧服 MOTD 复现

默认模板内置两套：

- 方案 A：`交流群788524912`
- 方案 B：`你可曾玩过1.20的猎人游戏？`

两套共享第一行：

```text
<grey><bold>-=| <yellow><bold>MoBoxMC 墨盒次元 <grey><bold>| <light_purple><bold>PC 1.8-1.20 <grey><bold>|=-
```

第二行均为 8 个前导空格加颜色标签。插件加载时转换为 `§7§l`、`§e§l`、`§d§l`、`§b§l`（`<aqua>` 后未关闭 `<bold>`，因此粗体继续生效），再写入 Bungee `ServerPing.description`，因此客户端看到的是旧服相同的颜色、粗体和两行缩进。

## 测试与 CI

- `MotdConfigLoaderTest`：YAML 两套配置、未来版本拒绝、重复 ID 拒绝。
- `MotdConfigServiceTest`：首次启动释放并解析默认配置模板。
- `BungeeApiCompatibilityTest`：Ping description 与 ServerPing 必需 API 存在。
- `MotdServiceTest`：随机开关、固定默认项、禁用状态。
- `MiniMessageCompatTest`：旧 MiniMessage、传统 `&` 码、关闭标签。
- `PingDescriptionApplierTest`：只改 description，版本/人数/样本/favicon 对象不变。
- `.github/workflows/build.yml`：构建、测试、JAR 边界与 Java 8 字节码检查。
- `.github/workflows/release.yml`：`v*` 标签触发构建并发布 JAR 与 `SHA256SUMS.txt`。