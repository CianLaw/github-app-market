<div align="center">

# GitHub App Market

**Android 应用商店，聚合在 GitHub Releases 发布的应用，并支持商店自身 OTA 更新。**

</div>

本仓库是 [TheNovaHub/GitHubAppMarket](https://github.com/TheNovaHub/GitHubAppMarket) 的定制分支，上游基于 **Komi Store**（Apache License 2.0）。

## 本分支新增

- 商店自身接入 GitHub Releases OTA：启动后节流检查（6 小时一次），新版本出现在「应用 → 更新」，应用内直接下载安装，无需浏览器。
- Release 签名构建：密钥与 `keystore.properties` 不入库，保证跨版本签名一致才能覆盖安装。
- 版本 `1.9.3`（versionCode 190201）。

## 状态

- Debug 与 Release 构建均已在 JDK 17 + Android SDK 36 上验证通过。
- 完整源码与首个 Release 将在授权推送后补齐。

## License

Apache License 2.0，保留上游版权与 NOTICE；详见后续提交的 `LICENSE` 与 `NOTICE.md`。
