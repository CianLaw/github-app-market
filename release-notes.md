# GitHub App Market 1.9.13

- 新增「我的 → 主题」页面，移植 AppMarket 的主题设置结构：深色模式（跟随系统/浅色/深色）、AMOLED 纯黑、Monet 取色、模糊、悬浮底栏、液态玻璃、导航栏角标。
- 新增导航栏项目开关：首页、GitHub 可独立开关，「我的」固定保留，避免设置入口被关掉后无法进入主题页。
- 新增界面缩放：80%–110%，调整后立即全局生效并持久保存。
- 新增预测性返回开关，仅 Android 14+ 显示；切换后重建 Activity 生效。
- 桌面端保持统一的 880dp 内容宽度和字号；主题页只显示桌面可用项，Android 专属项自动隐藏。
- 修复主题页缩放百分比显示成 `100%%` 的问题。

完整源码：https://github.com/CianLaw/github-app-market
UI 参考：https://github.com/HSSkyBoy/AppMarket
