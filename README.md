# 🧭 mst2-cluster-nav — CN P0478T / VW 791C/D 适配版

### 让 Apple CarPlay 导航地图出现在大众原厂液晶仪表中

基于 [perkthefox/mst2-cluster-nav](https://github.com/perkthefox/mst2-cluster-nav) 开源项目，为中国版大众 MST2 P0478T 固件及 `3G0 920 791 C/D` 液晶仪表提供的适配版本。

> **兼容性限制**
>
> **仅适用于 TechniSat/Preh 制造的 MST2 车机，不支持 Delphi MST2。** 请勿仅凭车机属于 MIB2/MST2 系列就判断兼容；安装前必须核对制造商、固件及硬件版本。
> 
> **原始项目：** [perkthefox/mst2-cluster-nav](https://github.com/perkthefox/mst2-cluster-nav)  
> **原作者：** Anton Perk ([@perkthefox](https://github.com/perkthefox))  
> **固件适配及实车验证：** [@FrendaQwQ](https://github.com/FrendaQwQ)  
> **开发辅助：** OpenAI Codex；Doubao Work
> 
> **上游基线：** v1.1.2（发布提交 `731e0f8f491577cd7fa69634514ffaff0800d957`，2026-12-24）    
> **当前分支版本：** `1.1.2-Addon`集成 mini OPS 可选补丁  
> **mini OPS 补丁来源：** [xPaiiN/mst2-carplay-vc](https://github.com/xPaiiN/mst2-carplay-vc) v3.0（MIT）  
> **许可证：** CC BY-NC-SA 4.0（mini OPS 补丁的衍生部分适用 MIT，见 `LICENSE-xPaiiN`）

---

## 本 Fork 说明

### 项目定位

感谢 **Anton Perk** 开源 [mst2-cluster-nav](https://github.com/perkthefox/mst2-cluster-nav)：让原本不支持 CarPlay 辅助屏幕的 MST2 车机，把 iPhone 原生生成的导航地图投到液晶仪表，并提供原厂风格转向引导。上游主要针对欧洲版斯柯达 P0480T 固件开发，无法直接用于中国版大众 P0478T。

**本 Fork 在尽量保留上游核心架构的前提下，完成 CN 固件与 791C/D 仪表的兼容适配**，不重新设计原作者的实现。

<img width="586" height="227" alt="image" src="https://github.com/user-attachments/assets/b278bc26-d130-45db-b451-6841aa9ec7cb" />


### 已测试配置

| 项目       | 配置                                        |
| -------- | ----------------------------------------- |
| 测试车辆     | Volkswagen Passat B8 Variant              |
| 车机       | TechniSat/Preh `3Q0 035 866 C`，硬件 H41     |
| 固件 / HMI | `MST2_CN_VW_ZR_P0478T` / `H29.319.93`     |
| 液晶仪表     | `3G0 920 791 D`（主验证）；`3G0 920 791 C` 协助测试 |

仅上述组合完成实车验证，其他固件、车机和仪表型号尚未验证。**感谢河北小磊车灯协助测试 791C 仪表。** 本 Fork 不支持 Delphi MST2，也不应直接用于其他 TechniSat/Preh 固件版本。

### 实现功能

- **CarPlay 原生仪表地图**：iPhone 独立生成仪表导航画面，经原厂 MOST 视频通路显示在仪表导航区域（真 AltScreen，非中控镜像、非第三方重绘）。
- **原厂转向引导**：通过上游 iAP2 / HMI / BAP 集成，箭头、距离等由原厂仪表界面绘制。
- **断连恢复**：CarPlay 断开后仪表恢复原厂显示；全程复用原厂显示与 MOST 传输，无需更换硬件。
- **音乐信息**：曲名可传递到仪表；**封面不显示**（见已知问题）。
- **Front PDC + CarPlay（mini OPS）可选增强**：前雷达 mini OPS 小窗弹出时，CarPlay 画面不黑屏且仍可操作。**默认关闭**，需在原有菜单内显式开启，详见下文。
- **Android Auto**：仅同步上游代码与功能，中国大陆几乎无设备搭载，未验证。
- **上游 v1.1.2 修复**：短时唤醒 / 冷启动时钟回退导致的误停用、掉安装修复已重放到 CN 固件；该修复在 CN 区实际体验帮助有限。

### 本 Fork 的改动

1. **DisplayManager**：针对 P0478T 原厂二进制重定位 ARM 调用点，安装器校验的 12 条固件指纹更新。
2. **HMI**：适配 `H29.319.93`，保留上游 HMI 集成与导航功能。
3. **791D 仪表几何**：参考 [OneB1t/VcMOSTRenderMqb](https://github.com/OneB1t/VcMOSTRenderMqb) 的公开研究适配辅助屏显示。
4. **v1.1.2 迁移**：同步上游启动守卫、崩溃计数与冷启动时钟判定修复。
5. **mini OPS 补丁集成（`1.1.2-Addon`）**：在原有 Cluster_Navigation 菜单内新增 Front PDC 启停开关，并以独立补丁 jar 承载；主投屏 jar 与三枚 native 库相对 `1.1.2-cn0478T-791D` **逐字节未变**。

上游核心实现（CarPlay 辅助视频接收、DisplayManager 处理、MOST 传输、iAP2 导航处理、Toolbox 集成）均保留。

### mini OPS 补丁（Front PDC + CarPlay）

**解决的问题**：原车前雷达 mini OPS 小窗弹出时，CarPlay 投屏会黑屏；开启本补丁后，小窗与 CarPlay 画面同屏，CarPlay 保持显示且可操作。

<img width="610" height="378" alt="image" src="https://github.com/user-attachments/assets/855ab4ef-b04c-4cbe-ae6a-341f1865e8ad" />


**来源与边界**：功能思路与 ASM 补丁器来自 [xPaiiN/mst2-carplay-vc](https://github.com/xPaiiN/mst2-carplay-vc) v3.0 的 [Front PDC view](https://github.com/xPaiiN/mst2-carplay-vc/wiki/Main-Display#front-pdc-view)（MIT）。本 Fork **仅移植这一项**。
**默认关闭**：安装或更新后补丁不生效，原车行为完全不变；主投屏链路也不受它影响。

#### 如何开启

1. 先按常规流程完成安装，并在单次 Trial 中确认基础投屏正常，然后 **Enable permanently**（主模块必须处于 `ENABLED PERMANENTLY`，否则菜单拒绝开启补丁）。
2. 进入 **GEM → MIB STD2 Toolbox → Customization → Cluster_Navigation**，在 `Front PDC + CarPlay` 分组下选择 **Front PDC + CarPlay: ENABLE (verify payload, then reboot)**。菜单会先校验补丁载荷，成功后状态为 `ARMED`。
3. **重启主机**。重启后查看 **Status**：`ACTIVE` 表示补丁已在本次 HMI 中生效；`FAULT / OFF` 表示校验或守卫已回退，此时主 CarPlay 模块仍按自身状态正常工作。
4. 在车辆停稳、环境安全的前提下验证 mini OPS 小窗与 CarPlay 同屏，以及小窗关闭后的恢复。

#### 如何关闭

- 选择 **Front PDC + CarPlay: DISABLE (stock popup behavior)**：立即恢复原车弹窗行为，下次 HMI 启动不再加载补丁，**无需卸载 cluster-nav**。
- 补丁载荷校验失败时，启动守卫会自动跳过补丁、撤销其开关并记录原因，不影响已验证的主模块。
- 应急 SD 卡根目录的空文件 `mst2-cluster-nav-disable` 会同时停用主模块与本补丁。

#### 限制

- **不得与 xPaiiN `cpvc-bridge` 同时安装**：两者争用同一个原车弹窗类。安装器发现活动 bridge 会拒绝安装；运行前发现后加 bridge 会停用主模块和补丁。
- **安装 / 更新会同时复位「永久启用」和本补丁开关**，重新进入一次 Trial，需要重新按上面步骤开启。
- 补丁与主模块共用安装流程、安全恢复和 HMI JVM，**并非完全隔离的独立插件**。
- 只作用于可见 CarPlay 主视图上的完整 mini OPS 视图；非 CarPlay、视图不可见、退出动画或查询异常时一律返回原车行为。全屏 OPS、倒车影像 / VPS 与 native 投屏钩子均未改动。

完整分步说明见 [docs/CN0478T.md](docs/CN0478T.md)。

### 版本与升级指引

| 场景        | 建议                                                                                                                                                                                   |
| --------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 新用户       | **仍推荐 v1.0.0-Patch1**（[Release v1.0.0-cn0478t](https://github.com/FrendaQwQ/mst2-cluster-nav-cn-p0478t/releases/tag/v1.0.0-cn0478t)，资产 `mst2-cluster-nav-v1.0.0-cn0478t-patch1.zip`） |
| 已装 v1.1.1 | 推荐升级 [v1.1.2-cn0478t](https://github.com/FrendaQwQ/mst2-cluster-nav-cn-p0478t/releases/tag/v1.1.2-cn0478t)（资产 `mst2-cluster-nav-1.1.2-cn0478T-791D.zip`）                             |
| 已装 v1.0.0 | 可选升级；上游本次修复在 CN 区帮助不大                                                                                                                                                                |
| 已装 v1.1.2，且需要 mini OPS 小窗不黑屏 | 可选升级 `1.1.2-Addon`（资产 `mst2-cluster-nav-1.1.2-Addon.zip`）。主投屏产物与 v1.1.2 逐字节一致，补丁默认关闭；不需要该功能可继续留在 v1.1.2 |

升级：导入本版 Toolbox 自定义菜单 → **Install / update** → 确认无误 → **ENABLE PERMANENTLY**。完整安装、设置与回退见 [docs/CN0478T.md](docs/CN0478T.md)。

### 实车状态与已知问题

`1.1.2-cn0478T-791D` 已在测试车辆上完成实车试用，核心功能可用，长期稳定性仍在观察；其他车型及固件未验证、尚无计划。

`1.1.2-Addon` 的 mini OPS 增强已在同一测试组合上实车测试通过。该结论仅覆盖上述测试组合，长期稳定性同样仍在观察。

已知问题两项（本补丁不修复它们）：

1. **仪表不显示 CarPlay 音乐封面**（曲名正常）。疑似 VAG CN 固件与原作者 Škoda 固件对 `PictureServerController` / CoverArt 处理不一致；不影响基本使用，暂无明确修复计划。
2. **偶发投屏失败**：CarPlay 连接成功、BAP 信息正常，但原厂地图卡住不动。临时恢复：插拔线缆，或在 MST2 上手动断开 / 重连 CarPlay或在NAV界面中切换一次地图投屏（地图中控/液晶仪表切换）。原因尚未定位。

### 安装

沿用原作者的 **MIB STD2 Toolbox** 安装方式（感谢 [olli991/mib-std2-pq-zr-toolbox](https://github.com/olli991/mib-std2-pq-zr-toolbox)）。

**前提**：① TechniSat/Preh 平台（非 Delphi）；② 5F 已启用开发者模式、可进 Green Engineering Menu（启用方法自理，本项目不提供教程）；③ 固件严格匹配 `MST2_CN_VW_ZR_P0478T` + `H29.319.93`（**本 Fork 不提供、不分发原厂固件**，勿改版本检测、强制安装或刷其他地区固件绕过校验）；④ 已按官方说明装好 Toolbox；⑤ 已保存并核验备份。

**步骤**：下载对应 Release 资产 → 将包内 `custom/` 合并到 SD 卡 `custom/` → GEM → MIB STD2 Toolbox → Customization → GreenMenu → **Copy custom Green Engineering Menu screens and scripts to unit** → 重进菜单 → **Cluster_Navigation → Install / update** → 重启进入单次 Trial → 车辆停稳后验证地图、转向与断连恢复 → 确认无误再 **ENABLE PERMANENTLY**。详见 [docs/CN0478T.md](docs/CN0478T.md)。

**勿用上游 P0480T 二进制安装到 P0478T，勿安装到 Delphi MST2。**

> **风险提示**：非官方实验性适配，仅在上述测试车辆验证。不同车机 / 固件 / 硬件 / 车辆配置结果可能不同；修改车机存在软件异常、功能失效或需专业设备恢复的风险，请自行评估并承担。

### 致谢

**特别感谢 [Anton Perk (@perkthefox)](https://github.com/perkthefox)** 开放源代码与研究成果——CarPlay AltScreen 协商、H.264 处理、MOST 通路复用、iAP2 导航处理、HMI/BAP 集成与 Toolbox 机制均建立在其工作之上，没有原作者的开放成果就没有本 Fork。

**感谢 [xPaiiN (@xPaiiN)](https://github.com/xPaiiN)** 开源 [mst2-carplay-vc](https://github.com/xPaiiN/mst2-carplay-vc)（MIT）并公开 [Front PDC view](https://github.com/xPaiiN/mst2-carplay-vc/wiki/Main-Display#front-pdc-view) 的实现思路与 `PatchPopupStack` 补丁器。`1.1.2-Addon` 的 mini OPS 增强直接建立在这项成果之上：本 Fork 复用其 ASM 补丁方法，并把弹窗策略改写为只依赖 cluster-nav 开关的自包含 CN 版本。相关 MIT 许可与署名见 `LICENSE-xPaiiN` 与 `NOTICE`。

同时感谢：[OneB1t/VcMOSTRenderMqb](https://github.com/OneB1t/VcMOSTRenderMqb)、[olli991/mib-std2-pq-zr-toolbox](https://github.com/olli991/mib-std2-pq-zr-toolbox)、河北小磊车灯（791C 测试）、mQbEMU 及上游致谢的研究者、长期分享 MIB2/CarPlay/MQB 技术的社区。

当一项功能已建立在社区公开研究之上，最值得增加的应是新的代码与贡献，而不只是更高的报价。如果本项目对你有帮助，请优先为上游仓库点 Star：⭐ **[perkthefox/mst2-cluster-nav](https://github.com/perkthefox/mst2-cluster-nav)**，也欢迎为 **[xPaiiN/mst2-carplay-vc](https://github.com/xPaiiN/mst2-carplay-vc)** 点 Star。

### 许可证与免责声明

继承原项目 **CC BY-NC-SA 4.0**，保留原作者署名、LICENSE、NOTICE 与 Git 历史。**本 Fork 对上游做了修改**：CN P0478T / 791C/D 适配，以及默认关闭的 mini OPS 可选补丁；上游英文原文见[原仓库 v1.1.2](https://github.com/perkthefox/mst2-cluster-nav/blob/v1.1.2/README.md)。

`hmi-pdc/` 下源自 xPaiiN/mst2-carplay-vc 的补丁器与弹窗策略衍生代码适用 **MIT**（Copyright (c) 2025 xPaiiN），完整许可见 `LICENSE-xPaiiN`；其余部分仍为 CC BY-NC-SA 4.0。原车 Volkswagen/MIB 类的相关权利仍归各自所有者，本仓库不包含、不分发原厂 JXE 或完整转换后的 HMI jar。

仅用于非商业技术研究与交流；与 Volkswagen、Apple 及相关供应商无官方关联，不提供原厂专有固件或授权文件。
