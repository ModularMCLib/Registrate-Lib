<h1 align="center">RegistrateLib</h1>

<p align="center">
  用于创建和注册模组内容的 NeoForge 库。<br>
  A NeoForge library for creating and registering mod content.
</p>

<p align="center">
  <a href="https://github.com/ModularMCLib/Registrate-Lib/releases"><img src="https://img.shields.io/badge/GitHub-Releases-24292F?logo=github&amp;logoColor=white&amp;style=for-the-badge" alt="GitHub Releases"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MPL--2.0-blue?style=for-the-badge" alt="License"></a>
  <a href="https://discord.gg/HwnF3RTPtH"><img src="https://img.shields.io/badge/Discord-Join-5865F2?logo=discord&amp;logoColor=white&amp;style=for-the-badge" alt="Discord"></a>
</p>

<p align="center">
  <a href="#developers">Developers</a> · <a href="#简体中文">简体中文</a> · <a href="#english">English</a>
</p>

## 分支与版本 / Branches and Versions

| 分支 / Branch | Minecraft | NeoForge | Java | CI | 最新 Maven / Latest Maven | 下载 / Download |
| --- | --- | --- | --- | --- | --- | --- |
| [`26.4`](https://github.com/ModularMCLib/Registrate-Lib/tree/26.4) | `26.4.1` | `26.4.1.8-beta` | `25` | [![CI (26.4)](https://img.shields.io/github/actions/workflow/status/ModularMCLib/Registrate-Lib/auto-build.yml?branch=26.4&style=flat-square)](https://github.com/ModularMCLib/Registrate-Lib/actions/workflows/auto-build.yml?query=branch%3A26.4) | [![Latest Maven version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fnexus.jsdu.cn%2Fsnapshots%2Fcom%2Fmodularmc%2Fregistrate%2Fregistratelib-26.4.1%2Fmaven-metadata.xml&style=flat-square)](https://nexus.jsdu.cn/snapshots/com/modularmc/registrate/registratelib-26.4.1/maven-metadata.xml) | [开发快照 / Snapshot](https://github.com/ModularMCLib/Registrate-Lib/releases/tag/latest-26.4) |
| [`26.3`](https://github.com/ModularMCLib/Registrate-Lib/tree/26.3) | `26.3` | `26.3.0.119` | `25` | [![CI (26.3)](https://img.shields.io/github/actions/workflow/status/ModularMCLib/Registrate-Lib/auto-build.yml?branch=26.3&style=flat-square)](https://github.com/ModularMCLib/Registrate-Lib/actions/workflows/auto-build.yml?query=branch%3A26.3) | [![Latest Maven version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fnexus.jsdu.cn%2Fsnapshots%2Fcom%2Fmodularmc%2Fregistrate%2Fregistratelib-26.3%2Fmaven-metadata.xml&style=flat-square)](https://nexus.jsdu.cn/snapshots/com/modularmc/registrate/registratelib-26.3/maven-metadata.xml) | [开发快照 / Snapshot](https://github.com/ModularMCLib/Registrate-Lib/releases/tag/latest-26.3) |
| [`26.2`](https://github.com/ModularMCLib/Registrate-Lib/tree/26.2) | `26.2` | `26.2.0.95` | `25` | [![CI (26.2)](https://img.shields.io/github/actions/workflow/status/ModularMCLib/Registrate-Lib/auto-build.yml?branch=26.2&style=flat-square)](https://github.com/ModularMCLib/Registrate-Lib/actions/workflows/auto-build.yml?query=branch%3A26.2) | [![Latest Maven version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fnexus.jsdu.cn%2Fsnapshots%2Fcom%2Fmodularmc%2Fregistrate%2Fregistratelib-26.2%2Fmaven-metadata.xml&style=flat-square)](https://nexus.jsdu.cn/snapshots/com/modularmc/registrate/registratelib-26.2/maven-metadata.xml) | [开发快照 / Snapshot](https://github.com/ModularMCLib/Registrate-Lib/releases/tag/latest-26.2) |
| [`26.1`](https://github.com/ModularMCLib/Registrate-Lib/tree/26.1) | `26.1.2` | `26.1.2.126` | `25` | [![CI (26.1)](https://img.shields.io/github/actions/workflow/status/ModularMCLib/Registrate-Lib/auto-build.yml?branch=26.1&style=flat-square)](https://github.com/ModularMCLib/Registrate-Lib/actions/workflows/auto-build.yml?query=branch%3A26.1) | [![Latest Maven version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fnexus.jsdu.cn%2Fsnapshots%2Fcom%2Fmodularmc%2Fregistrate%2Fregistratelib-26.1.2%2Fmaven-metadata.xml&style=flat-square)](https://nexus.jsdu.cn/snapshots/com/modularmc/registrate/registratelib-26.1.2/maven-metadata.xml) | [开发快照 / Snapshot](https://github.com/ModularMCLib/Registrate-Lib/releases/tag/latest-26.1) |
| [`1.21`](https://github.com/ModularMCLib/Registrate-Lib/tree/1.21) | `1.21.1` | `21.1.265` | `21` | [![CI (1.21)](https://img.shields.io/github/actions/workflow/status/ModularMCLib/Registrate-Lib/auto-build.yml?branch=1.21&style=flat-square)](https://github.com/ModularMCLib/Registrate-Lib/actions/workflows/auto-build.yml?query=branch%3A1.21) | [![Latest Maven version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fnexus.jsdu.cn%2Fsnapshots%2Fcom%2Fmodularmc%2Fregistrate%2Fregistratelib-1.21.1%2Fmaven-metadata.xml&style=flat-square)](https://nexus.jsdu.cn/snapshots/com/modularmc/registrate/registratelib-1.21.1/maven-metadata.xml) | [开发快照 / Snapshot](https://github.com/ModularMCLib/Registrate-Lib/releases/tag/latest-1.21) |

每行的 Maven 徽章显示该分支在 [JSDU Maven 仓库](https://nexus.jsdu.cn/#/snapshots)中的最新版本。`-SNAPSHOT` 表示开发快照。Gradle 配置见[开发者说明](#developers)。

Each badge shows the latest RegistrateLib version for that Minecraft release on [JSDU Maven](https://nexus.jsdu.cn/#/snapshots). Versions ending in `-SNAPSHOT` are development builds. See [Developers](#developers) for Gradle setup.

## Developers

### Gradle

在 `gradle.properties` 中，`mc_version` 填上表 Minecraft 列的完整版本号，`registratelib_version` 填同一行的 Maven 版本号。以下以 Minecraft `26.4.1` 为例。

In `gradle.properties`, set `mc_version` to the full Minecraft version and `registratelib_version` to the Maven version from the same row. This example uses Minecraft `26.4.1`.

```properties
mc_version=26.4.1
registratelib_version=2.0.0
```

在 `build.gradle` 中添加仓库和依赖。Gradle 会自动引入 [MMCLUtils](https://github.com/ModularMCLib/ModularMCLib-Utils)。

Add the repositories and dependency to `build.gradle`. Gradle resolves [MMCLUtils](https://github.com/ModularMCLib/ModularMCLib-Utils) transitively.

```groovy
repositories {
    mavenCentral()
    maven {
        name = "JSDU"
        url = "https://nexus.jsdu.cn/snapshots/"
    }
}

dependencies {
    implementation "com.modularmc.registrate:registratelib-${mc_version}:${registratelib_version}"
}
```

### NeoForge

在 `META-INF/neoforge.mods.toml` 中把 `examplemod` 换成你的模组 ID。以下范围要求 `2.0.0` 或更高版本。若还要支持 `2.0.0-SNAPSHOT`，请使用 `[2.0.0-SNAPSHOT,)`。

In `META-INF/neoforge.mods.toml`, replace `examplemod` with your mod ID. The range below requires `2.0.0` or later. To also accept `2.0.0-SNAPSHOT`, use `[2.0.0-SNAPSHOT,)`.

```toml
[[dependencies.examplemod]]
modId="registratelib"
type="required"
versionRange="[2.0.0,)"
ordering="AFTER"
side="BOTH"
```

### 注册方块 / Register a Block (26.4.1)

在模组实例初始化时创建 `Registrate`，使它能绑定到模组事件总线。下面的示例注册了 `examplemod:slate` 和对应的方块物品，并为 DataGen 配置中英文名称。默认掉落表会让方块掉落自身。如果方块没有物品形式，请自定义掉落规则。

Create `Registrate` during mod construction so it can bind to your mod event bus. This example registers `examplemod:slate` and its block item, then supplies English and Chinese names for DataGen. The default loot table drops the block itself. Specify custom loot for blocks without an item form.

```java
import com.modularmc.registrate.Registrate;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.util.entry.BlockEntry;

import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.Mod;

@Mod(ExampleMod.MOD_ID)
public class ExampleMod {
    public static final String MOD_ID = "examplemod";

    private final Registrate registrate = Registrate.create(MOD_ID).sourceLocale(MinecraftLocale.EN_US);

    public final BlockEntry<Block> slate = registrate.block("slate", Block::new)
            .simpleItem()
            .localization(text -> text.source("Slate").translation(MinecraftLocale.ZH_CN, "板岩"))
            .register();
}
```

## 简体中文

RegistrateLib 是 ModularMCLib 维护的 [Registrate](https://github.com/tterrag1098/Registrate) 分支。模组 ID 为 `registratelib`，Java 包名为 `com.modularmc.registrate`。

### 安装与构建

从上表下载对应版本的 RegistrateLib，再下载匹配的 [MMCLUtils](https://github.com/ModularMCLib/ModularMCLib-Utils/releases) 模组 JAR。将两个文件放入客户端或专用服务端的 `mods` 目录。

从源码构建时，切换到对应分支，按上表选择 JDK。`26.4` 分支使用 JDK 25，升级前请阅读 [26.4 迁移说明](docs/localization.md#从-263-迁移到-264)。在仓库根目录运行 Gradle Wrapper，构建产物位于 `build/libs/`。

```powershell
.\gradlew.bat build
```

### 文档与示例

- [文档目录](docs/index.md) · [构建器](docs/builders.md) · [注册条目](docs/entries.md) · [数据生成](docs/providers.md)
- [本地化与迁移](docs/localization.md) · [高级用法](docs/advanced.md) · [示例模组](test/src/main/java/com/modularmc/registratetest/mod/TestMod.java)
- [项目架构](docs/architecture.md) · [贡献指南](CONTRIBUTING.md) · [MPL 2.0 许可证](LICENSE)

## English

RegistrateLib is the ModularMCLib fork of [Registrate](https://github.com/tterrag1098/Registrate). Its mod ID is `registratelib` and its Java package is `com.modularmc.registrate`.

### Installation and Build

Download the RegistrateLib mod JAR from the table above and the matching [MMCLUtils](https://github.com/ModularMCLib/ModularMCLib-Utils/releases) mod JAR. Place both in the `mods` directory of your client or dedicated server.

To build from source, check out the matching branch and use the JDK listed in the table. The `26.4` branch uses JDK 25. Before upgrading, see the [26.4 migration guide](docs/localization.md#从-263-迁移到-264). Run the Gradle Wrapper from the repository root to build the JARs in `build/libs/`.

```powershell
.\gradlew.bat build
```

### Documentation and Examples

- [Documentation](docs/index.md) · [Builders](docs/builders.md) · [Registry entries](docs/entries.md) · [Data generation](docs/providers.md)
- [Localization and migration](docs/localization.md) · [Advanced usage](docs/advanced.md) · [Sample mod](test/src/main/java/com/modularmc/registratetest/mod/TestMod.java)
- [Architecture](docs/architecture.md) · [Contributing](CONTRIBUTING.md) · [MPL 2.0 license](LICENSE)
