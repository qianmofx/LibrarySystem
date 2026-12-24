# 图书管理系统

第 14 组 Java 程序设计课程项目。使用 Swing 构建桌面界面，以 ArrayList 保存运行时数据，通过 UTF-8 文本文件保存书目和借阅历史。

## 运行

使用 JDK 17 或更高版本。下载并解压项目，进入 LibrarySystem 目录。Windows 用户可双击 run.bat，也可以运行以下命令。

```shell
javac -encoding UTF-8 --release 17 -d out *.java
java -cp out Main
```

首次运行显示 10 册示例书。管理员可以维护图书、代办借还和查看全部记录。读者可以检索、借还及查看自己的记录。

| 演示角色 | 账号 | 演示密码 |
| --- | --- | --- |
| 管理员 | admin | admin123 |
| 读者 | reader 或 reader2 | 123456 |

仅用于本机课程演示。请使用虚构的借阅信息，不要提交个人数据。更多操作见[使用说明](LibrarySystem/README.txt)。

## 小组协作

每位成员从最新的 main 分支创建自己的分支，修改并测试后提交 Pull Request。请说明改动内容、测试步骤与实际结果。合并后再统一打包提交。
