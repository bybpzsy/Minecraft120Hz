# 大肥鱼 · Minecraft 120Hz

一个 Android LSPosed 模块，为 Minecraft 基岩版游戏窗口请求约 120 Hz 的显示模式。不修改 Minecraft 或 LeviLauncher 的安装包，不改系统分区、温控或 CPU/GPU 频率。

An Android LSPosed module that requests a display mode around 120 Hz for Minecraft Bedrock. It does not patch the game or launcher binaries or change system partitions, thermal protections, or CPU/GPU clocks.

## 支持范围 / Supported apps

- 原版 Minecraft / Official Minecraft Bedrock (`com.mojang.minecraftpe`)
- LeviLauncher (`org.levimc.launcher`)
- 不包含网易版或其他包名 / NetEase Edition and other package IDs are not included

已在一台 OPPO ColorOS 手机验证高刷生效：LeviLauncher（v1.0），原版 Minecraft（v1.1.0）。其他机型和系统未验证。屏幕须支持约 120 Hz，LSPosed 须能正常加载模块。**120 Hz 是屏幕刷新率，不保证实际渲染 120 FPS。**

High refresh rate was reported working on one OPPO ColorOS device with LeviLauncher (module v1.0) and standalone Minecraft (v1.1.0). Other devices and OS builds are untested. A compatible display and working LSPosed are required. **120 Hz is not a guarantee of 120 rendered FPS.**

## 实测对比 / Before and after

**系统设置 / System setting** — ColorOS 已为 Minecraft 选择「120 Hz（默认）」，但未启用模块时，游戏主菜单的刷新率指示仍显示 60。  
ColorOS was already set to “120 Hz (default)” for Minecraft, but the display refresh-rate indicator still read 60 on the game menu before enabling the module.

<img src="docs/screenshots/coloros-120hz-setting.jpg" alt="ColorOS：Minecraft 的应用刷新率已设为 120 Hz / Minecraft set to 120 Hz in ColorOS" width="260">

| 开启前 / Before enabling | 开启后 / After enabling |
| --- | --- |
| ![主菜单刷新率指示为 60 / Menu refresh-rate indicator reads 60](docs/screenshots/minecraft-before-60.jpg) | ![主菜单刷新率指示为 120 / Menu refresh-rate indicator reads 120](docs/screenshots/minecraft-after-120.jpg) |

以上是同一台手机上 Minecraft v26.70 主菜单的刷新率对比，不是进世界后的渲染帧率测试。  
These screenshots compare display refresh rates on the Minecraft v26.70 main menu on one device, not rendered FPS in a world.

## 安装 / Installation

1. 从 [Releases](../../releases) 下载并安装 APK / Download and install the APK from Releases.
2. 在 LSPosed 启用本模块，作用域只勾实际使用的 Minecraft 或 LeviLauncher；不要勾选系统框架 / Enable the module in LSPosed and scope it only to Minecraft or LeviLauncher. Do not select System Framework.
3. 彻底退出并重开目标应用，进游戏界面分别查看刷新率和游戏 FPS / Fully restart the target app and check display refresh rate and in-game FPS separately.
4. 回退：停用或卸载模块，再重启目标应用 / To revert, disable or uninstall the module and restart the target app.

模块没有桌面图标。系统仍可能不接受高刷请求，绕过 Java 层的原生刷新率请求也不一定能处理；高刷会增加耗电，可能加重发热。

The module has no launcher icon. The OS may override refresh-rate requests, and native calls bypassing Java are not covered. Higher refresh rates may increase battery use and heat.

## 源码 / Source

See `src/`, `assets/xposed_init`, and `manifest.py`. Build notes are in [BUILD.md](BUILD.md). This is an independent project, not affiliated with Mojang, Microsoft, or LeviMC. It includes neither the game nor a Freecam mod.
