# Worlds I18n（Fabric 26.4）

mc-worlds 本地化引擎的**独立子模组**（纯服务端，客户端免装资源包）。

- 服务端：**Minecraft 26.4 + Fabric Loader 0.20.1 + Fabric API 0.169.4+26.4**
- 依赖：只需 **Worlds（mc-worlds）** 存在于同一服务器（本模组不 import 它，按翻译键前缀识别它的文本）
- 纯服务端：`fabric.mod.json` 里 `"environment": "server"`

## 解决什么问题

mc-worlds 3.8 的命令输出全是 `Component.translatable(...)`，只带 `en_us.json`；
中文客户端没有 zh_cn，查不到键会回退到英文原文——且它的部分句子被拆成几个键拼接
（`create.creating` + 世界 id + `create.creating.progress`），中文客户端里会渲染成
「中文提示 + 英文键名/残句」的混排。

本模组在服务端就按内置 `zh_cn.json` 把文本解析成最终字符串（保留颜色/样式），
再以纯文本 `Component` 下发——客户端**不需要任何资源包**，也不受客户端语言设置影响。

## 组成

| 文件 | 作用 |
|---|---|
| `WorldsLanguage` | 启动时加载内置 `assets/mc-worlds/lang/zh_cn.json`（163 键） |
| `WorldsText` | 递归解析含 `dev.wroud.mc.worlds.*` / `gamerule.mc-worlds.*` 键的 Component 树；支持 `%s`/`%1$s` 与嵌套 Component 参数；不含 worlds 键的文本返回 `null` 原样放行 |
| `mixin/ServerPlayerMixin` | 拦截 `ServerPlayer.sendSystemMessage(Component, boolean)`（聊天栏、动作栏 overlay 都走这个重载），把结果替换为解析后的中文后再发射 |

## 构建

需要 **JDK 25**（26.4 的 class 文件是 69，Loom 1.19 也要 JVM 25）。

```powershell
$env:JAVA_HOME = 'D:\Java\jdk-25.0.4.1+1'
$env:GRADLE_USER_HOME = 'D:\Gradle\home'
.\gradlew.bat build
```

产物 `build/libs/WorldsI18n-1.0.0.jar`；`deployToServer` 任务会复制到
`../../server/26.4-fabric-localtest/mods/`（默认不随 `build` 执行，构建不会偷偷改服务器）。

## 与 MultiManhunt 的关系

此前这份本地化代码是揉在 MultiManhunt 里的（3aef44b）。现按用户要求拆成独立 submod：
- MultiManhunt **不再**含 `WorldsText`/`WorldsLanguage`/`ServerPlayerMixin`/`zh_cn.json`/`multimanhunt.mixins.json`；
- 两个模组生命周期独立，可单独装/卸。