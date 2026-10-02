# 暂缓的 Patchouli 集成

后续变更：用户已指定以可选 Modonomicon 替代手册前置。当前主源码中的手册已改用
`integration/guidebook/` 和 `data/adorablehamsterpets/modonomicon/books/`；本目录继续保留历史源码，
不得覆盖新的实现。公告界面、旧 Patchouli 阅读追踪／讲台交互仍不属于当前手册集成。
以下内容记录最初隔离时的状态。

用户已明确允许：先产出不依赖 Patchouli 的 26.3 测试包，将指南书、相关 Mixin 和依赖它的公告界面隔离，保留源码以供恢复。

本目录不属于 Gradle source set，不会编译或打包。`src/` 中保存的是隔离前文件：专用类和书籍资源已移出主源码，共用类则保存了修改前快照。

本次测试包不提供指南书领取、制作、阅读、警告、公告界面及其配置操作。`hamster_guide_book` 注册 ID 由 `UnavailableGuideBookItem` 保留，用于已有物品的存档兼容；使用时显示暂不可用提示。指南书特效数据和玩家历史字段保留，未清空旧存档标记。

恢复时必须先核对 Patchouli 的 26.3 版本和 API，再逐项恢复入口、配方、资源、网络接收器及 Mixin。共用类快照只能用于对照，不能覆盖此后在主源码中完成的迁移修复。不要直接把旧版 Patchouli 加回依赖后发布。
