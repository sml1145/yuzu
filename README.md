# 玉器（Yuzu）

「玉器」是一个原生 Android 图片分享应用，支持用户上传作品、策划审核、推荐页浏览，以及收藏、关注、私信等社区功能。

> 本仓库定格在 **v0.5** 版本，后续版本不再更新到 GitHub。

## 版本

- **当前版本：0.5**（versionCode 5）

## 功能

- 登录 / 注册（图形验证码、中文用户名、持久登录）
- 3 秒开屏动画（动态文字）
- 推荐页：随机推荐、换一张（去重）、排行榜、收藏
- 上传作品 → 策划审核 → 通过后进入推荐池
- 个人主页：头像上传、粉丝/关注数、策划解锁、退出登录
- 作者主页：查看作者全部作品、关注
- 私信（好友聊天、会话列表）
- 策划账号：审核作品、删除任意作品

## 技术栈

- **客户端**：纯原生 Android，零第三方依赖（`android.app.*` + `HttpURLConnection` + `org.json`）
- **后端**：WorkBuddy 云服务（PostgREST REST API + RPC 函数）
- **数据存储**：PostgreSQL（RLS 行级安全 + SECURITY DEFINER 函数）

## 项目结构

```
yuqi-app/
├── app/
│   ├── build.gradle          # 版本号、编译配置
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/yuqi/app/   # 全部业务代码
│       └── res/                 # 布局、图标、开屏图等资源
├── build.gradle
├── settings.gradle
├── gradle.properties
└── 玉器-v0.5.apk             # 0.5 版本成品安装包
```

## 构建

```bash
cd yuqi-app
gradle assembleDebug --no-daemon
```

构建产物：`app/build/outputs/apk/debug/app-debug.apk`

构建环境：JDK 17 + Android SDK 34 + AGP 8.2.2。

## 下载安装

直接下载仓库根目录的 `玉器-v0.5.apk`，安装到手机（需允许「未知来源」安装）。

## 安全说明

- 解锁策划代码通过服务端 MD5 比对实现，明文不进入 APK 与数据库
- 密码采用 `sha256(salt + password)` 加盐哈希存储
- 敏感操作均由服务端 SECURITY DEFINER 函数校验权限

## 说明

本仓库仅作 v0.5 版本存档，后续版本更新不再同步到 GitHub。
