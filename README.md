# CommandHelper | 命令助手

一个为 Minecraft 1.21.4 设计的 Fabric 客户端模组，为命令中的 NBT 和数据组件结构提供智能补全。

[English Documentation](README_EN.md)

## 功能特性

**解决的问题**

在原版 Minecraft 中，使用 `/give`、`/summon`、`/setblock` 等命令时：
- ✅ 方括号 `[]` 内的参数有补全提示
- ❌ 大括号 `{}` 内的 NBT/数据组件**完全没有补全**

**本模组提供**

- ✨ **智能键名补全**：在 `{}` 内自动显示可用的键名（如 `custom_name:`、`enchantments:`）
- 🔄 **值类型提示**：选择键名后，自动提供对应的值类型符号（`"`、`{`、`[`）
- 📚 **递归嵌套支持**：支持多层嵌套结构的补全（如 `{enchantments:{levels:{...}}}`）
- 🎯 **动态数据源**：
  - `/give` 命令：从游戏注册表读取所有数据组件类型
  - `/summon` 命令：动态创建实体并分析其 NBT 结构
  - `/setblock` 命令：分析方块实体的 NBT 结构

## 使用示例

### `/give` 命令（数据组件）
```
/give @p diamond{
                 ^ 按 Tab 显示：minecraft:custom_name:, minecraft:enchantments:, ...

/give @p diamond{minecraft:custom_name:
                                       ^ 按 Tab 显示：" （字符串类型）

/give @p stick{minecraft:enchantments:{levels:{
                                               ^ 按 Tab 显示：minecraft:sharpness:, minecraft:protection:, ...
```

### `/summon` 命令（NBT）
```
/summon zombie ~ ~ ~ {
                     ^ 按 Tab 显示：CustomName:, NoAI:, Health:, Passengers:, ...

/summon zombie ~ ~ ~ {Passengers:[{
                                   ^ 按 Tab 显示嵌套实体的 NBT 键
```

### `/setblock` 命令（方块实体 NBT）
```
/setblock ~ ~ ~ chest{
                     ^ 按 Tab 显示：Items:, Lock:, CustomName:, ...
```

## 兼容性

- **Minecraft 版本**：1.21.4
- **模组加载器**：Fabric Loader 0.16.9+
- **运行环境**：仅客户端（服务端不需要安装）
- **Java 版本**：Java 21

## 安装方法

1. 确保已安装 [Fabric Loader](https://fabricmc.net/use/)
2. 下载本模组的 `.jar` 文件
3. 将文件放入 `.minecraft/mods` 文件夹
4. 启动游戏

## 技术实现

### 数据格式正确性

- `/give` 命令使用 1.20.5+ 的 **Data Component 系统**（如 `minecraft:custom_name`）
- `/summon` 和 `/setblock` 使用传统 **NBT 格式**（如 `CustomName`）
- 所有键名从游戏注册表动态获取，不使用硬编码

### 性能优化

- 首次查询后缓存实体/方块实体的 NBT 结构
- 使用 LRU 策略管理缓存（最多保留 100 个条目）
- 异步加载，不阻塞游戏主线程

### 实现原理

通过 Mixin 拦截 `CommandSuggestions.updateCommandInfo()` 方法，检测光标是否在大括号内，并动态生成补全列表。

## 鸣谢

特别感谢 **beizi** 为本模组提供了宝贵的灵感。

## 开源协议

本项目采用 MIT 协议开源。

## 作者

- **bentianjia** ([GitHub: bentianjia-0721](https://github.com/bentianjia-0721))

## 反馈与贡献

如遇到问题或有功能建议，欢迎在 GitHub 提交 Issue。
