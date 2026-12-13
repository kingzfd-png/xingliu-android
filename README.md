# 星流播放器 · Xingliu Android Player

面向 Android 手机和平板的开源播放器。用「直播」「电影」「电视剧」管理你有权观看的片源，不内置商业频道或收费影视目录。

- 粘贴可直接播放的 HTTPS HLS (.m3u8) 或 MP4 地址。
- 从手机文件导入 M3U / M3U8 频道表，归入当前栏目；HLS 播放清单本身应通过「添加链接」加入。
- 长按删除片源。所有自定义条目只保存在本机，不需要注册；播放时设备会访问对应提供商。
- 内置 NASA Live、Blender 开源短片和 NASA+ 系列作为官方网页入口，通过浏览器打开。
- 仅支持设备自身解码能力范围内的内容；不处理付费登录、DRM、破解或地理限制绕过。只添加公开授权或你有播放许可的内容。

## 下载测试版

[下载 Xingliu Android 0.1.0 APK](https://github.com/kingzfd-png/xingliu-android/raw/refs/heads/main/downloads/Xingliu-Android-0.1.0.apk)（Android 6.0+，已签名测试版）。

## Build

Requirements: JDK 17+, Android SDK Platform 35, Gradle 8.9, Internet access to Google Maven for initial setup.
Open this directory in Android Studio, or run `gradle --no-daemon :app:assembleDebug`.
APK: `app/build/outputs/apk/debug/app-debug.apk`. Requires Android 6.0 or later.
The debug APK is for sideload testing, not Play Store publishing. If Android blocks the install, allow installs only for the trusted file-opening app for this installation, then turn the permission back off. If sideload is blocked by device policy, do not bypass it.
GitHub Actions can build and provide the APK under the workflow run's Artifacts.

Run the dependency-free M3U parser tests: `bash tests/check-playlist.sh`.

Code: MIT (see LICENSE). External content remains subject to its providers' terms. Big Buck Bunny © 2008 Blender Foundation / www.bigbuckbunny.org, CC BY 3.0.
