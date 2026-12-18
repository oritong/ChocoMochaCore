# Choco Mocha Core

![Choco Mocha Core](docs/cover_16x10.png)

[**中文说明**](#中文说明) | [**English Description**](#english-description)

---

## 中文说明

**可可摩卡核心（Choco Mocha Core）** 是为后续系列模组提供的轻量级前置核心库，提供统一的加载器无关基础 API，降低跨 Minecraft 1.20.1（Forge）与 1.21.1（NeoForge）维护成本。

- **Mod ID**: `chocomocha_core`
- **包名**: `com.oritong.chocomocha_core`
- **当前分支**: `1.21.x`（Minecraft `1.21.1` / NeoForge `21.1.0+`）

### 版本分支

| 分支 | Minecraft | 加载器 | 构建基线 | 兼容范围 | Java |
| --- | --- | --- | --- | --- | --- |
| `1.21.x`（默认） | `1.21.1` | NeoForge | `21.1.72` | `[21.1.0,)` | Java 21 |
| `1.20.x` | `1.20.1` | Forge | `47.2.0` | `[47.1.0,)` | Java 17 |

### 核心功能

- **平台环境（`api.platform`）**：通过 `ChocoPlatform` 与 `PlatformServices` 查询当前加载器、运行端、模组加载状态以及配置与游戏目录。
- **注册封装（`api.registry`）**：通过 `ChocoRegistries`、`ModRegistry<T>` 与 `RegistryEntry<T>` 统一注册物品、方块、方块实体、创造模式物品栏、音效及自定义注册表，并提供 `registerBlockWithItem` 快捷方法。
- **网络通信（`api.network`）**：通过 `ChocoNetwork`、`NetworkChannel`、`NetworkPacket` 与 `PacketContext` 封装数据包编解码与双向收发，在 1.21.1 下由 `CustomPacketPayload` 与 `PacketDistributor` 承载。
- **配置管理（`api.config`）**：提供通用配置契约 `ChocoConfig` 与轻量 JSON 配置容器 `JsonConfig<T>`，支持自动生成默认值、安全更新与重载。
- **客户端与提示工具（`api.client`）**：提供 `TooltipBuilder` 流式工具提示构建器，以及 `ClientHelper` 客户端线程、玩家实例与修饰键辅助方法。

### 子模组接入示例（1.21.1 NeoForge）

在子模组构造方法中绑定一次事件总线与容器后，即可直接使用公共 API：

```java
@Mod(ExampleMod.MOD_ID)
public final class ExampleMod {
    public static final String MOD_ID = "example_mod";
    public static final ModRegistry<Item> ITEMS = ChocoRegistries.items(MOD_ID);
    public static final NetworkChannel NETWORK = ChocoNetwork.createChannel(MOD_ID, "main", "1");

    public ExampleMod(IEventBus modBus, ModContainer container) {
        NeoForgeCoreBootstrap.registerMod(MOD_ID, modBus, container);
        ITEMS.register();
    }
}
```

### 构建方法

1. 确保本地已安装 **Java 21**。
2. 在仓库根目录执行：

```bash
./gradlew test build
```

构建产物位于 `build/libs/`。

### 许可与素材声明

- 源代码采用 **MIT License** 开源，详见 [LICENSE](LICENSE)。
- 模组封面图 `src/main/resources/logo.png` 与 `docs/cover_16x10.png` 含定制角色形象 **「是哦里冻喵」© CCB**，保留相关权利，不适用代码的 MIT 许可。完整素材来源与授权说明见 [ASSETS_CREDITS.md](ASSETS_CREDITS.md)。

---

## English Description

**Choco Mocha Core** is a lightweight library mod providing a shared, loader-independent API across Minecraft 1.20.1 (Forge) and 1.21.1 (NeoForge).

- **Mod ID**: `chocomocha_core`
- **Package**: `com.oritong.chocomocha_core`
- **Current Branch**: `1.21.x` (Minecraft `1.21.1` / NeoForge `21.1.0+`)

### Branches

| Branch | Minecraft | Loader | Build Baseline | Supported Range | Java |
| --- | --- | --- | --- | --- | --- |
| `1.21.x` (default) | `1.21.1` | NeoForge | `21.1.72` | `[21.1.0,)` | Java 21 |
| `1.20.x` | `1.20.1` | Forge | `47.2.0` | `[47.1.0,)` | Java 17 |

### Features

- **Platform Services (`api.platform`)**: Query loader info, physical side, loaded mods, config directory, and game directory via `ChocoPlatform` and `PlatformServices`.
- **Registry Helpers (`api.registry`)**: Deferred registration wrappers (`ChocoRegistries`, `ModRegistry<T>`, `RegistryEntry<T>`) for items, blocks, block entities, creative tabs, sounds, custom registries, and `registerBlockWithItem`.
- **Networking (`api.network`)**: Unified packet channel abstraction (`ChocoNetwork`, `NetworkChannel`, `NetworkPacket`, `PacketContext`) backed by NeoForge `CustomPacketPayload` and `PacketDistributor` on 1.21.1.
- **Configuration (`api.config`)**: Common `ChocoConfig` lifecycle interface and `JsonConfig<T>` helper with automatic default generation, persistence, and reload support.
- **Client & Tooltip Utilities (`api.client`)**: Fluent `TooltipBuilder` and `ClientHelper` for client thread execution, local player access, and modifier key checks.

### Usage (1.21.1 NeoForge)

Bind your mod's event bus and container once during mod construction, then use the shared `api.*` entry points:

```java
@Mod(ExampleMod.MOD_ID)
public final class ExampleMod {
    public static final String MOD_ID = "example_mod";
    public static final ModRegistry<Item> ITEMS = ChocoRegistries.items(MOD_ID);
    public static final NetworkChannel NETWORK = ChocoNetwork.createChannel(MOD_ID, "main", "1");

    public ExampleMod(IEventBus modBus, ModContainer container) {
        NeoForgeCoreBootstrap.registerMod(MOD_ID, modBus, container);
        ITEMS.register();
    }
}
```

### Building

1. Make sure **Java 21** is installed.
2. Run from the repository root:

```bash
./gradlew test build
```

Output JARs are generated in `build/libs/`.

### License & Artwork Notice

- Source code is licensed under the **MIT License** (see [LICENSE](LICENSE)).
- The cover renders (`src/main/resources/logo.png` and `docs/cover_16x10.png`) depict the custom character **"是哦里冻喵" © CCB** and are **not** covered by the MIT License. See [ASSETS_CREDITS.md](ASSETS_CREDITS.md) for full asset provenance and license terms.
