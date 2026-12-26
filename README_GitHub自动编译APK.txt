遗失的王国 TV 版：GitHub Actions 自动编译
=========================================

项目已补齐 Android WebView 主程序，并加入 GitHub Actions 自动编译配置。
本环境不能直接登录/推送到你的 GitHub 账号，因此需要你把项目 ZIP 上传到自己的仓库一次；之后每次更新 main 分支都会自动编译 APK。

一、创建仓库
1. 登录 https://github.com/new
2. Repository name 填 LostKingdomTV
3. 选择 Private 或 Public 均可
4. 不要勾选 README、.gitignore、License（保持空仓库）
5. 点击 Create repository

二、上传项目
1. 解压本 ZIP。
2. 打开新建的 LostKingdomTV 仓库网页。
3. 点击 Add file -> Upload files。
4. 将解压后 KingdomTV 文件夹里的全部内容（包括 .github 隐藏目录）拖入上传区；注意上传的是文件夹内部内容，不要再套一层 KingdomTV。
5. 点击 Commit changes。

三、下载 APK
1. 打开仓库顶部 Actions。
2. 选择 Build Android TV APK。
3. 等待工作流完成，绿色勾表示构建成功。
4. 点击该次运行记录，在 Artifacts 区域下载 LostKingdomTV-debug-apk.zip。
5. 解压得到 app-debug.apk，即可复制到电视安装。

电视安装
1. APK 复制到 U 盘，电视端允许该文件管理器安装未知来源应用。
2. 安装 app-debug.apk 并启动“遗失的王国 TV版”。
3. 用蓝牙或 USB 接收器连接北通阿波罗2。

手柄默认映射（Android 标准 Gamepad API）
左摇杆/十字键：移动；A：跳跃；B：取消；X：攻击；Y：格挡；LB：药水；RB：互动；View/Select：背包；Menu/Start：暂停。
LT/RT暂未绑定，因为游戏当前没有对应独立动作。

注意事项
- 本构建为 debug APK，可侧载安装，不是 Play 商店发布包。
- 首次安装和手柄识别仍需在小米 E75 实机验证；北通手柄不同连接模式/固件可能报告不同按钮布局。
- 游戏 HTML 位于 app/src/main/assets/index.html，离线内置。
- 应用 ID：com.kingdom.tv；版本：1.0-TV。
