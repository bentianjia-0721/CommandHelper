# CommandHelper Mod - 项目规范

## 项目概述

这是一个 Minecraft 1.21.4 Fabric 客户端模组，为命令中的 NBT 和数据组件结构提供智能补全。

## 需求理解规范

**重要**：本项目的使用者是非技术背景用户，需求描述可能不使用专业术语。作为开发者，需要：

1. **以产品经理思维理解需求**
   - 用户的描述可能模糊或不精确
   - 需要主动询问澄清细节
   - 将用户语言转换为技术实现

2. **友好的交互方式**
   - 避免使用过多技术术语
   - 用简单的例子说明技术方案
   - 遇到歧义时提供多个选项供用户选择

3. **需求确认流程**
   - 理解用户意图后，用用户能理解的语言复述需求
   - 明确功能边界和限制
   - 在实现前确认技术方案

## 技术栈

- **Minecraft 版本**: 1.21.4
- **Mod 加载器**: Fabric Loader 0.16.9
- **Java 版本**: 21
- **构建工具**: Gradle 8.10.2
- **映射表**: Official Mojang Mappings

## 已知技术问题

### Minecraft 1.21.4 API 变更

1. **类名变更**
   - `CommandSuggestor` → `CommandSuggestions`（注意是复数形式）

2. **注册表返回类型变更**
   - `BuiltInRegistries.ENTITY_TYPE.get()` 返回 `Optional<Reference<EntityType<?>>>`
   - `BuiltInRegistries.BLOCK.get()` 返回 `Optional<Reference<Block>>`
   - 需要通过 `.get().value()` 获取实际对象

3. **实体创建 API 变更**
   - `EntityType.create(Level)` 不再存在
   - 新 API: `EntityType.create(Level, EntitySpawnReason)`

4. **方块实体保存 API 变更**
   - `BlockEntity.saveWithoutMetadata()` 签名变更
   - 需要传入 `HolderLookup.Provider` 参数（通过 `level.registryAccess()` 获取）

5. **附魔注册表访问**
   - `BuiltInRegistries.ENCHANTMENT` 在 1.21.4 中不可用
   - 附魔现在通过数据包注册表管理

## 构建说明

```bash
# 确保使用 Java 21
export JAVA_HOME="C:\Program Files\Java\jdk-21"

# 生成 Minecraft 源码
gradlew genSources

# 构建项目
gradlew build

# 运行测试客户端
gradlew runClient
```

## Git 提交规范

- 作者名统一使用：bentianjia
- 提交信息、代码注释、文档中**严禁出现** AI 助手相关字样
- 提交信息使用英文，简洁描述改动内容
- 不添加 Co-Authored-By 标签

## 项目状态

✅ 已完成初始版本开发
✅ 已适配 Minecraft 1.21.4 API
✅ 已上传至 GitHub: https://github.com/bentianjia-0721/CommandHelper
