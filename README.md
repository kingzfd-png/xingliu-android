# 星流即看 · Xingliu Watch for Android

开源安卓播放器，打开就能选：电视直播、电影、电视剧、短剧。首页内置精选，不需要注册或导入片源。

- 央视与广东卫视直播、1905 电影、央视电视剧、央视频与爱奇艺的内容均跳转到对应的官方播放页面。登录、会员和地区要求由平台决定。
- Blender 开放电影与 Caminandes 三集，可在应用内直接播放。外部视频由其提供方提供，项目不托管影片。
- 「片源管理」保留手动添加 HTTPS HLS / MP4 和导入本地 M3U 的功能。自定义条目只保存在设备上。
- 不绕过 DRM、登录、会员付费或地理限制。

## 安卓安装包

[下载 Xingliu Watch 0.2.0 APK](https://raw.githubusercontent.com/kingzfd-png/xingliu-android/main/downloads/Xingliu-Watch-0.2.0.apk)（Android 6.0+ 签名测试版）。
应用显示为「星流即看」，与旧版「星流播放器」可以同时安装。旧版自定义片源不自动迁移。

## Build and test

JDK 17+, Android SDK Platform 35, Gradle 8.9. Run `gradle --no-daemon :app:assembleDebug` or open it in Android Studio. Run `bash tests/check-playlist.sh` to test M3U parsing and catalog entries.

Code: MIT. External content is governed by its respective rights and platforms.
- [Big Buck Bunny](https://studio.blender.org/projects/big-buck-bunny/) and [Tears of Steel](https://studio.blender.org/projects/tears-of-steel/) © Blender Foundation, CC BY 3.0, via Mux public test streams.
- [Caminandes 1 and 2](https://studio.blender.org/projects/caminandes-2/) and [Caminandes 3](https://studio.blender.org/projects/caminandes-3/) © Blender Foundation and the Caminandes creators. See the original projects for credits and the Creative Commons licenses. Linked MP4 copies are hosted by Internet Archive.
