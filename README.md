# NoteCode

> 一款基于记忆曲线的知识卡片管理 Android 应用

## 功能特点

- **知识卡片管理** - 创建、编辑、删除、归档知识卡片
- **多种卡片类型** - 支持多种知识类型分类
- **标签系统** - 为卡片添加标签，方便分类管理
- **复习功能** - 基于记忆曲线的复习提醒，追踪学习进度
- **掌握程度** - 记录每张卡片的掌握等级
- **搜索功能** - 支持按标题和内容搜索卡片

## 技术栈

- **开发语言**：Java
- **架构模式**：MVVM
- **数据库**：Room
- **UI框架**：原生 XML + Material Design
- **依赖注入**：ViewModel + LiveData

## 项目结构

```
app/src/main/java/com/example/notecode/
├── main/
│   └── MainActivity.java          # 主界面
├── home/
│   └── HomeFragment.java         # 首页，展示卡片列表
├── review/
│   └── ReviewFragment.java       # 复习页面
├── profile/
│   └── ProfileFragment.java      # 个人中心
├── editor/
│   └── CardEditorActivity.java   # 卡片编辑器
├── model/                        # 数据模型
│   ├── KnowledgeCard.java
│   ├── Tag.java
│   ├── CardType.java
│   └── CardWithTags.java
├── dao/                          # Room DAO
│   ├── KnowledgeCardDao.java
│   ├── TagDao.java
│   └── CardTagDao.java
├── repository/
│   └── KnowledgeRepository.java  # 数据仓库
├── viewmodel/
│   └── KnowledgeViewModel.java   # ViewModel
└── database/
    └── AppDatabase.java          # 数据库配置
```

## 快速开始

### 环境要求

- Android Studio Hedgehog 或更高版本
- JDK 11 或更高版本
- Android SDK 21 (Android 5.0) 或更高版本

### 运行项目

1. 克隆项目到本地
2. 用 Android Studio 打开项目
3. 等待 Gradle 同步完成
4. 连接设备或启动模拟器
5. 点击运行按钮

## License

This project is for educational purposes.
