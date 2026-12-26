遗失的王国 TV版（Android TV / Google TV）
====================================

适配目标：小米 Android TV / Google TV 电视（用户提供型号：E75）
游戏内容：基于“区域专属宝箱奖励版”HTML 游戏。
运行方式：Android WebView 全屏封装；游戏文件放在 APK 内，不需要网络。

北通阿波罗2手柄建议映射
----------------------
左摇杆 / 十字键：移动
A：跳跃 / 二段跳
B：取消 / 闪避（当前游戏没有独立闪避动作时作为取消键）
X：攻击
Y：格挡 / 反弹
LB：治疗药水
RB：互动、开宝箱、启动机关
LT：预留武器切换键（游戏当前版本尚未实现切换武器功能）
RT：预留特殊攻击键（游戏当前版本尚未实现独立特殊攻击功能）
START：暂停（映射到游戏 P 键）
SELECT / BACK：背包（映射到 B 键）

构建 APK
---------
1. 在电脑安装 Android Studio（建议稳定版）及 Android SDK Platform 35。
2. 解压本项目 ZIP。
3. Android Studio -> Open，选择解压后的 KingdomTV 文件夹。
4. 等待 Gradle Sync 完成。
5. Build -> Build Bundle(s) / APK(s) -> Build APK(s)。
6. APK 通常生成于 app/build/outputs/apk/debug/app-debug.apk。

安装到电视
----------
方法一：把 APK 复制到 U 盘，电视文件管理器中打开并允许安装未知来源应用。
方法二：开启电视开发者选项与网络调试，在同一局域网电脑执行 adb install -r app-debug.apk。

首次测试
--------
1. 先用 USB 接收器或蓝牙将北通阿波罗2连接到电视。
2. 打开 TV 版，按 A 开始游戏。
3. 左摇杆移动、A 跳跃、X 攻击、Y 格挡、RB 互动、SELECT 打开背包。
4. 如果按键识别与本说明不一致，请在电视上用手柄测试后记录实际按键；不同连接模式/固件可能呈现不同 Android KeyEvent 映射。

重要说明
--------
当前交付为 Android Studio 项目源文件及内置游戏资源，不是已经签名/编译好的 APK。
本运行环境没有 Android SDK、aapt、adb 或 Gradle，因此无法在此处编译 APK 或在小米 E75 实机验证。
需要 Android Studio 构建后才能安装。项目使用 Android WebView 游戏容器，不是原生重写的游戏引擎。
