# 发布说明（Maven Central）

本库使用 `com.vanniktech.maven.publish` 0.37.0（借鉴 mttmcknn/sea-glass、Kyant Backdrop 的成熟做法），坐标取自根目录 `gradle.properties`：

```properties
GROUP=cn.songxukeji.glass
VERSION_NAME=0.1.0
```

产物包含：`compose-glass`（KMP 元数据）、`compose-glass-android`、`compose-glass-desktop`、`compose-glass-wasm-js`；在 macOS 上运行构建时还会包含 `compose-glass-iosarm64` 与 `compose-glass-iossimulatorarm64`（iOS 目标仅在 macOS 或 `-Pglass.ios=true` 时声明）。

## 本地产物自检

```bash
./gradlew :compose-glass:desktopTest :sample:assembleDebug :compose-glass:publishToMavenLocal
```

会把带 GPG 签名的各平台产物写入 `~/.m2/repository/cn/songxukeji/glass/`。本地机器需在 `~/.gradle/gradle.properties` 中配置 `signingInMemoryKey` / `signingInMemoryKeyPassword`（或等价环境变量）。

## GitHub Actions

- `.github/workflows/ci.yml`：push / PR 时跑桌面单测 + 离屏渲染冒烟测试、Wasm 编译检查、构建 gallery debug APK。
- `.github/workflows/publish.yml`：在 `vX.Y.Z` tag 上手动触发（`workflow_dispatch`，输入 `release_version=X.Y.Z`），脚本先校验 tag/版本/命名空间，跑测试后执行 `publishAndReleaseToMavenCentral`。

需要在仓库 Actions secrets 中配置：

| Secret | 内容 |
|---|---|
| `MAVEN_CENTRAL_USERNAME` | Central Portal 用户 token 用户名 |
| `MAVEN_CENTRAL_PASSWORD` | Central Portal 用户 token 密码 |
| `SIGNING_IN_MEMORY_KEY` | ASCII-armored GPG 私钥 |
| `SIGNING_IN_MEMORY_KEY_PASSWORD` | 私钥口令 |

## 发布前检查清单

1. `VERSION_NAME` 为目标版本（例如 `0.1.0`），声明命名空间 `cn.songxukeji.glass` 已在 Central Portal 验证。
2. `./gradlew :compose-glass:desktopTest :sample:assembleDebug` 通过。
3. 本地 `publishToMavenLocal` 产物齐全（metadata/android/desktop/wasm-js + 签名）。
4. 打 tag `vX.Y.Z` 并推送，然后手动 dispatch `Publish to Maven Central` 工作流。
5. 在 Central Portal 确认 deployment 为 Published 后，用独立项目从 Maven Central 解析一次依赖。
