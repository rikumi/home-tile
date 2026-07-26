# 家居磁贴 · Home Tile

一个无界面的 Android 磁贴应用，专为国产 ROM 设计，在快捷设置面板中一键打开智能家居控制。

## 功能

- 在系统快捷设置面板中手动添加家居磁贴
- 点击磁贴优先打开 Google Home，次优先打开米家

## 构建

```bash
./gradlew assembleDebug
```

APK 输出路径：`app/build/outputs/apk/debug/app-debug.apk`

## 技术栈

- Kotlin
- Android TileService（Quick Settings API）
- minSdk 24 · targetSdk 35
- 无 Activity · 无桌面图标
