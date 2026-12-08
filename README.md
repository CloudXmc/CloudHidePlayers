<p align="center">
  <img src=".github/assets/cloudxmc.png" width="112" alt="CloudXmc">
</p>

<h1 align="center">CloudHidePlayers</h1>

<p align="center"><strong>隐藏服务器列表人数与悬浮玩家名单的服务端插件。</strong></p>

<p align="center">
  <img src=".github/assets/cloudxmc-project.svg" alt="服务端插件">
  <img src=".github/assets/cloudxmc-status.svg" alt="源码迁移">
</p>

<p align="center">
  <a href="https://github.com/CloudXmc">组织首页</a> ·
  <a href="docs/organization/MIGRATION.md">来源与整理记录</a> ·
  <a href="docs/organization/CONTRIBUTING.zh-CN.md">参与贡献</a>
</p>

---

开发者：xWtree ｜ 组织：[CloudXmc](https://github.com/CloudXmc)

隐藏 Minecraft 多人游戏服务器列表右侧的在线人数和人数上限，原版客户端显示 `???`，不返回悬浮玩家名单。保留原 MOTD、图标、协议版本、实际进服上限和游戏内 Tab 列表。

## 安装

1. 把 `CloudHidePlayers-1.0.2.jar` 放到 **Folia/Paper 26.3** 服务端的 `plugins/` 目录。
2. 重启服务端。默认已经开启，无需额外前置插件。
3. 在客户端刷新多人游戏服务器列表，人数位置应显示 `???`。

本插件面向 Java 版服务器状态查询；不同第三方客户端可能用自己的缺省文本代替 `???`。旧版 Legacy Ping 的协议不能省略整段人数信息，不承诺相同显示效果。

如果玩家连接的是 Velocity/BungeeCord，服务器列表查询可能由代理自己响应，或返回代理缓存。必须确认代理转发后端完整状态响应；只在后端安装本插件不能保证代理入口也隐藏人数。其他 MOTD/协议插件若在本监听器之后重写响应，也可能覆盖效果。

## 配置与指令

首次启动生成 `plugins/CloudHidePlayers/config.yml` 和 `messages.yml`。所有配置和消息附有中文注释。

`enabled: true` 开启；`enabled: false` 停止修改查询事件，不主动覆盖其他插件已有的隐藏设置。

| 指令 | 作用 |
| --- | --- |
| `/hideplayers status` | 查询插件配置开关 |
| `/hideplayers reload` | 异步读取并校验配置，成功后整体生效 |
| `/chp ...` | 主指令别名 |

权限 `cloudhideplayers.admin`，默认 OP。支持玩家、控制台和远程控制台，配套 Tab 子命令补全。配置错误时保留上次有效设置。

消息统一使用 MiniMessage；支持 RGB、多色渐变，严格校验标签闭合。`TextUtil.gradient` 提供多色渐变，`cloudGradient` 提供固定配色。

## 兼容边界与依赖

目标为 Folia/Paper 26.3。用户规范中的 `Folia-26.326.3` 精确构建未提供，无法证明该自定义构建的运行行为。

**纯 Bukkit/Spigot API 没有完全移除状态响应 players 字段的接口，因此无法同时满足“纯 Bukkit API”与当前功能。** 本插件通过 `lib/PaperPingAdapter` 使用官方 `PaperServerListPingEvent#setHidePlayers(true)`；调度也使用官方 API，禁止反射调度。

Folia/Paper 自带 Adventure/MiniMessage，不额外下载、覆盖或打包另一份。插件无额外第三方运行依赖。缺少服务器接口/文本组件时通过内置中文日志停用。Vault、PlaceholderAPI 仅预留 `softdepend` 加载顺序；当前功能不需要它们，也不声称已经实现经济接口或占位符扩展。

所有构建 API Jar 统一放在 `lib/`，仅编译/测试引用，**不会进入成品插件 Jar**。

## 从源码构建

需要 JDK 25。提供 Gradle Wrapper 9.4.1；已缓存该分发包时可以离线构建，否则首次执行 Wrapper 需要下载 Gradle。

PowerShell 执行 `./build.ps1`，自动递增 `gradle.properties` 中的补丁版本并运行验证与打包，输出在 `build/libs/`。不要使用手改 Jar 文件名的方式升级版本。

附带的官方 Paper API 编译基线为 `1.21.11-R0.1-SNAPSHOT`，仅调用在 26.3 固定核心源码中再次核查过的现有接口；不会使用高版本新增独占接口。因在线仓库超时，本次没有获得官方 26.3 API Jar，不能把本地编译称为精确 26.3 API 构建验证。见 [审查记录](docs/审查记录.md)。

## 验证结果

`build.ps1` 的 `check` 通过：真实 API 状态事件隐藏语义、原 MOTD 与人数值保留、2000 个并发查询、无效配置回滚、禁用后禁止发布和任务登记/取消竞态检查。成品 Jar 仅含自身类与资源。

本次没有启动实际 Folia 服务端，也未用真实客户端进行端到端验证。`folia-supported: true` 只是加载声明。更换核心版本后须重新核实接口、事件和线程约束。
