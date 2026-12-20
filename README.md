# Choco Mocha Core

[![Multi-License: v1.0](https://img.shields.io/badge/Multi--License-v1.0-6f42c1.svg)](https://oritong.github.io/#/wiki/choco-mocha/multi-license)
[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](./LICENSE)
[![Assets: CC BY-NC 4.0](https://img.shields.io/badge/Assets-CC%20BY--NC%204.0-blue.svg)](https://creativecommons.org/licenses/by-nc/4.0/)
[![Artwork: All Rights Reserved](https://img.shields.io/badge/Artwork-All%20Rights%20Reserved-990000.svg)](./ASSETS_CREDITS.md)
[![Modpacks: No Cloud Drives](https://img.shields.io/badge/Modpacks-No%20Cloud%20Drives-orange.svg)](./LICENSE)

![Choco Mocha Core](docs/cover_16x10.png)

[**中文说明**](#中文说明) | [**English Description**](#english-description)

---

## 中文说明

**可可摩卡核心（Choco Mocha Core）** 是为后续系列模组提供的轻量级前置核心库，提供统一的加载器无关基础 API，降低跨 Minecraft 1.20.1（Forge）与 1.21.1（NeoForge）维护成本。

- **Mod ID**: `chocomocha_core`
- **包名**: `com.oritong.chocomocha_core`
- **当前分支**: `1.20.x`（Minecraft `1.20.1` / Forge `47.1.0+`）

### 版本分支

| 分支 | Minecraft | 加载器 | 构建基线 | 兼容范围 | Java |
| --- | --- | --- | --- | --- | --- |
| `1.21.x`（默认） | `1.21.1` | NeoForge | `21.1.72` | `[21.1.0,)` | Java 21 |
| `1.20.x` | `1.20.1` | Forge | `47.2.0` | `[47.1.0,)` | Java 17 |

### 核心功能

- **平台环境（`api.platform`）**：通过 `ChocoPlatform` 与 `PlatformServices` 查询当前加载器、运行端、模组加载状态以及配置与游戏目录。
- **注册封装（`api.registry`）**：通过 `ChocoRegistries`、`ModRegistry<T>` 与 `RegistryEntry<T>` 统一注册物品、方块、方块实体、创造模式物品栏、音效及自定义注册表，并提供 `registerBlockWithItem` 快捷方法。
- **网络通信（`api.network`）**：通过 `ChocoNetwork`、`NetworkChannel`、`NetworkPacket` 与 `PacketContext` 封装数据包编解码与双向收发，在 1.20.1 下由 `SimpleChannel` 与 `PacketDistributor` 承载。
- **配置管理（`api.config`）**：提供通用配置契约 `ChocoConfig` 与轻量 JSON 配置容器 `JsonConfig<T>`，支持自动生成默认值、损坏备份恢复、原子写入与安全更新。
- **客户端与提示工具（`api.client`）**：提供 `TooltipBuilder` 流式工具提示构建器，以及 `ClientHelper` 客户端线程、玩家实例与修饰键辅助方法。

### 子模组接入示例（1.20.1 Forge）

在子模组构造方法中绑定一次事件总线与容器后，即可直接使用公共 API：

```java
@Mod(ExampleMod.MOD_ID)
public final class ExampleMod {
    public static final String MOD_ID = "example_mod";
    public static final ModRegistry<Item> ITEMS = ChocoRegistries.items(MOD_ID);
    public static final NetworkChannel NETWORK = ChocoNetwork.createChannel(MOD_ID, "main", "1");

    public ExampleMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModContainer container = ModLoadingContext.get().getActiveContainer();
        ForgeCoreBootstrap.registerMod(MOD_ID, modBus, container);
        ITEMS.register();
    }
}
```

### 构建方法

1. 确保本地已安装 **Java 17**。
2. 在仓库根目录执行：

```bash
./gradlew test build
```

构建产物位于 `build/libs/`。

### 许可与素材声明

本项目采用 **Choco Mocha Multi-License v1.0**（2026-12-20 生效）分组件许可，完整条款见 [LICENSE](LICENSE) 及[中英文在线版](https://oritong.github.io/#/wiki/choco-mocha/multi-license)（如有差异以英文版为准）：

- **源代码与数据包文件（`data/`）**：采用 **MIT + NO CLAUDE 许可协议（`MITNC-1.0` / `LicenseRef-MITNC-1.0`）**，明确排除 Anthropic / Claude 及相关爬虫、训练与评估管线（详见条款 1）。
- **游戏内贴图与资源（`assets/`）**：采用 **CC BY-NC 4.0** 协议（需署名 `oritong`，禁止商用；整合包收录适用条款 2 豁免，但须严格遵守条款 4 的网盘禁令）。
- **封面图、图标与宣传素材**：**保留所有权利（All Rights Reserved）**，禁止未经书面许可复制、再分发、修改、描图、转载、用于其他项目或 AI 训练；在署名 `oritong` 并附官方页面链接的前提下，允许在非商业介绍/评测/游玩视频与图文内容中原样展示。其中 `src/main/resources/logo.png` 与 `docs/cover_16x10.png` 含定制角色形象 **「是哦里冻喵」© CCB**，完整素材来源与授权说明见 [ASSETS_CREDITS.md](ASSETS_CREDITS.md)。
- **成品 `.jar` 与整合包分发**：允许在 CurseForge、Modrinth、Technic、FTB、GitHub 等整合包平台收录，或直接打包未修改的 `.jar` 分发整合包，但**严禁通过任何网盘/云存储（如百度网盘、夸克网盘、123云盘、Google Drive、Mega、MediaFire 等）托管或分发**，且禁止未经许可单独转载 `.jar`。
- **第三方组件、移植与特别条款**：封面场景中的第三方 CC0 可颂资产等见 [ASSETS_CREDITS.md](ASSETS_CREDITS.md)（按条款 5 从严原则适用）；停更或超 6 个月未更新可依条款 6 自由移植（须沿用本协议且不含第 3 条宣传图），维护期向后移植（降版本移植）及特殊授权请联系 `oritong@outlook.com`。另见条款 8“混蛋条款（Don't Be a Jerk）”与条款 7 版本/语言说明。

---

## English Description

**Choco Mocha Core** is a lightweight library mod providing a shared, loader-independent API across Minecraft 1.20.1 (Forge) and 1.21.1 (NeoForge).

- **Mod ID**: `chocomocha_core`
- **Package**: `com.oritong.chocomocha_core`
- **Current Branch**: `1.20.x` (Minecraft `1.20.1` / Forge `47.1.0+`)

### Branches

| Branch | Minecraft | Loader | Build Baseline | Supported Range | Java |
| --- | --- | --- | --- | --- | --- |
| `1.21.x` (default) | `1.21.1` | NeoForge | `21.1.72` | `[21.1.0,)` | Java 21 |
| `1.20.x` | `1.20.1` | Forge | `47.2.0` | `[47.1.0,)` | Java 17 |

### Features

- **Platform Services (`api.platform`)**: Query loader info, physical side, loaded mods, config directory, and game directory via `ChocoPlatform` and `PlatformServices`.
- **Registry Helpers (`api.registry`)**: Deferred registration wrappers (`ChocoRegistries`, `ModRegistry<T>`, `RegistryEntry<T>`) for items, blocks, block entities, creative tabs, sounds, custom registries, and `registerBlockWithItem`.
- **Networking (`api.network`)**: Unified packet channel abstraction (`ChocoNetwork`, `NetworkChannel`, `NetworkPacket`, `PacketContext`) backed by Forge `SimpleChannel` and `PacketDistributor` on 1.20.1.
- **Configuration (`api.config`)**: Common `ChocoConfig` lifecycle interface and `JsonConfig<T>` helper with automatic default generation, malformed JSON backup/recovery, atomic persistence, and reload support.
- **Client & Tooltip Utilities (`api.client`)**: Fluent `TooltipBuilder` and `ClientHelper` for client thread execution, local player access, and modifier key checks.

### Usage (1.20.1 Forge)

Bind your mod's event bus and container once during mod construction, then use the shared `api.*` entry points:

```java
@Mod(ExampleMod.MOD_ID)
public final class ExampleMod {
    public static final String MOD_ID = "example_mod";
    public static final ModRegistry<Item> ITEMS = ChocoRegistries.items(MOD_ID);
    public static final NetworkChannel NETWORK = ChocoNetwork.createChannel(MOD_ID, "main", "1");

    public ExampleMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModContainer container = ModLoadingContext.get().getActiveContainer();
        ForgeCoreBootstrap.registerMod(MOD_ID, modBus, container);
        ITEMS.register();
    }
}
```

### Building

1. Make sure **Java 17** is installed.
2. Run from the repository root:

```bash
./gradlew test build
```

Output JARs are generated in `build/libs/`.

### License & Artwork Notice

This project is licensed under the **Choco Mocha Multi-License v1.0** (effective 2026-12-20; see [LICENSE](LICENSE) and the [official bilingual text](https://oritong.github.io/#/wiki/choco-mocha/multi-license) — the English version prevails):

- **Source Code & Data Files (`data/`)**: Licensed under the **MIT + NO CLAUDE License (`MITNC-1.0` / `LicenseRef-MITNC-1.0`)**, explicitly excluding Anthropic / Claude and related crawlers, training, and evaluation pipelines (see Section 1).
- **In-Game Textures & Assets (`assets/`)**: Licensed under **CC BY-NC 4.0** (attribution to `oritong`, non-commercial; includes a Modpack Exception subject to the cloud-drive prohibition in Section 4).
- **Cover Art, Logo & Promotional Media**: **All Rights Reserved** — copying, redistribution, editing, tracing, re-uploading, reuse in other projects, or AI training is prohibited without prior written permission (limited non-commercial showcase & review exception applies to unmodified display with credit to `oritong` and an official project link). The cover renders (`src/main/resources/logo.png` and `docs/cover_16x10.png`) depict the custom character **"是哦里冻喵" © CCB**; see [ASSETS_CREDITS.md](ASSETS_CREDITS.md) for full asset provenance and license terms.
- **Compiled `.jar` & Modpack Distribution**: Allowed in modpacks on CurseForge and non-CurseForge modpack platforms (Modrinth, Technic, FTB, GitHub, etc.) or direct unmodified bundling, strictly provided the modpack is **not** hosted on or distributed through any cloud storage/file-hosting drive. Standalone re-uploads without permission are prohibited.
- **Third-Party Components, Porting & Special Clauses**: Third-party assets (including the Poly Haven CC0 croissant prop in the cover render) are documented in [ASSETS_CREDITS.md](ASSETS_CREDITS.md) and follow Section 5. Porting rules, PR licensing, version applicability (governed by each release's bundled `LICENSE`), contact (`oritong@outlook.com`), and Section 8 ("Don't Be a Jerk" ARR override) are detailed in [LICENSE](LICENSE).
