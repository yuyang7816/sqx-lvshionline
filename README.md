<div align="center">

# **省钱兄 JAVA 在线律师全套系统（JAVA+Uni-app+Vue3）**

**服务端 · 管理端 · 用户端 · 律师端**

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![JDK](https://img.shields.io/badge/JDK-1.8-orange.svg)](docs/服务端-运行教程.md)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.6.11-6DB33F.svg)](docs/服务端-运行教程.md)
[![Vue](https://img.shields.io/badge/Vue-3-42b883.svg)](docs/管理端-运行教程.md)
[![uni-app](https://img.shields.io/badge/uni--app-用户端%20%2F%20律师端-2b9939.svg)](docs/用户端-运行教程.md)

八年沉淀，分批次开源由 AI 辅助开发的系统源码。
开源为生态，服务才是根基。欢迎各位开发者一同交流。

</div>

---
⭐ 如果觉得项目不错，请点击右上角 Star 收藏支持！您的 Star 是我们持续开源迭代的最大动力！

## **1. 项目简介**

**省钱兄 JAVA 在线律师全套系统**是一套覆盖在线法律咨询日常运营的业务系统，采用前后端分离架构，**服务端、管理端、移动端（用户端 / 律师端）**全套代码开源。

服务端基于 **Spring Boot 2.6.11**（**Java 8**）构建，负责接口、数据库，以及短信、文件存储、支付、WebSocket 等外部能力。  
管理端基于 **Vue 3** 开发，供平台运营在电脑浏览器中维护用户、律师、订单、预约、会话、钱包、VIP、优惠券与系统配置。  
用户端与律师端共用同一套 **uni-app** 应用（目录 `uniapp-app-zaixianlvshi`）：普通用户浏览律师、下单咨询；认证律师可切换到律师端，使用工作台、接单与收入能力。可运行到手机网页和微信小程序。

本仓库为服务端、管理端、移动端全套源码。

- **官方网站**：[https://www.xiansqx.com](https://www.xiansqx.com)
- **开源计划**：[https://opensource.xiansqx.cn](https://opensource.xiansqx.cn)
- **官方文档**：[功能说明与运行教程](docs/服务端-运行教程.md)
- **Gitee 仓库**：[https://gitee.com/maxiaodong1996/sqx-lvshionline.git](https://gitee.com/maxiaodong1996/sqx-lvshionline.git)
- **GitHub 仓库**：[https://github.com/yuyang7816/sqx-lvshionline.git](https://github.com/yuyang7816/sqx-lvshionline.git)

## **2. 移动端界面预览**

> 用户端与律师端为同一 uni-app，底部三个 Tab：**首页、消息、我的**。律师认证后可切换身份，首页变为律师工作台。

### **2.1 用户端**

<div align="center">

| 首页 | 消息 | 我的 | 律师详情 | 搜索 |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://tu.mianyazuju.com/2026/11/09/832c7156-dd80-4187-a98d-014c55ed573e.png" width="160" alt="首页" /> | <img src="https://tu.mianyazuju.com/2026/11/09/ccd17f0f-2993-4ca5-bf43-6a3bd9841232.png" width="160" alt="消息" /> | <img src="https://tu.mianyazuju.com/2026/11/09/d82e8d9c-0259-49c4-8b05-52222583de70.png" width="160" alt="我的" /> | <img src="https://tu.mianyazuju.com/2026/11/09/ab5cedae-da95-40d3-8d9a-2799ae593960.png" width="160" alt="律师详情" /> | <img src="https://tu.mianyazuju.com/2026/11/09/5452deaf-c549-4875-bf5c-f14855e8375c.png" width="160" alt="搜索" /> |

</div>

### **2.2 律师端**

<div align="center">

| 工作台 | 消息 | 我的 | 咨询订单 | 我的粉丝 |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://tu.mianyazuju.com/2026/11/09/db2c7f0d-41aa-4586-80eb-c2a23bee7be0.png" width="160" alt="工作台" /> | <img src="https://tu.mianyazuju.com/2026/11/09/9baa6f04-6451-41e6-be02-8bb142a53145.png" width="160" alt="消息" /> | <img src="https://tu.mianyazuju.com/2026/11/09/8806ac27-95ab-4289-8250-719f3ae0420f.png" width="160" alt="我的" /> | <img src="https://tu.mianyazuju.com/2026/11/09/baaa4158-d029-4bd6-9f17-b008fb2c4af8.png" width="160" alt="咨询订单" /> | <img src="https://tu.mianyazuju.com/2026/11/09/6ddf3cb2-2cbe-4f47-806b-f3f706852249.png" width="160" alt="我的粉丝" /> |

</div>

## **3. 开源说明**

> **【省钱兄科技｜在线律师开源】**
>
> 本项目采用 **Apache 2.0** 许可协议，源码供学习、技术研究、商业使用、二次开发与参考使用。  
> **开源为生态，服务才是根基；** 欢迎各位开发者一同交流。

## **4. 快速开始**

建议顺序：**先服务端，再管理端，最后移动端。** App 要等服务端已经启动，才能登录和加载数据。

### **4.1 服务端**

安装 JDK 8、Maven、MySQL 8、Redis。新建数据库 `zxls`，导入 [`ai-sqx-server/sql/zxls.sql`](ai-sqx-server/sql/zxls.sql)，再启动服务端（端口 **9141**，路径 `/sqx_fast`）。  
详细步骤见 [服务端运行教程](docs/服务端-运行教程.md)。

### **4.2 管理端**

安装 Node.js 18 或更高版本，在 `admin` 里执行安装并启动。  
详细步骤见 [管理端运行教程](docs/管理端-运行教程.md)。

### **4.3 用户端 / 律师端**

用 HBuilderX 打开 `uniapp-app-zaixianlvshi`，运行到浏览器。底部三个 Tab：**首页、消息、我的**。  
普通用户走用户端能力；完成律师入驻并通过审核后，可在「我的」切换到律师端。  
详细步骤见 [用户端运行教程](docs/用户端-运行教程.md)、[律师端运行教程](docs/律师端-运行教程.md)。

后台演示账号：**admin** / **123456**。  
用户可自助注册登录；律师需在 App 内申请入驻，由管理端审核。短信、微信、支付、对象存储等密钥已从开源包中去掉，对应功能需要自行申请。申请入口写在 [用户端功能说明](docs/用户端-功能说明.md) 末尾。

## **5. 文档**

| 想做的事 | 打开哪一份 |
|---|---|
| 把服务端跑起来 | [服务端运行教程](docs/服务端-运行教程.md) |
| 看服务端能做什么 | [服务端功能说明](docs/服务端-功能说明.md) |
| 把管理端跑起来 | [管理端运行教程](docs/管理端-运行教程.md) |
| 看管理端能做什么 | [管理端功能说明](docs/管理端-功能说明.md) |
| 把用户端跑起来 | [用户端运行教程](docs/用户端-运行教程.md) |
| 看用户端能做什么 | [用户端功能说明](docs/用户端-功能说明.md) |
| 把律师端跑起来 | [律师端运行教程](docs/律师端-运行教程.md) |
| 看律师端能做什么 | [律师端功能说明](docs/律师端-功能说明.md) |

## **6. 目录结构**

仓库根目录放三端代码、说明和协议。编译出来的 `target`、`dist`、`unpackage`、`node_modules` 是运行时生成的，不需要改。

### **6.1 仓库根目录**

| 路径 | 是什么 |
|---|---|
| `ai-sqx-server` | **服务端**。接口、短信、文件存储、支付、WebSocket 等能力都在这里 |
| `admin` | **管理端**。运营人员在电脑浏览器里打开的后台 |
| `uniapp-app-zaixianlvshi` | **移动端**。用户端 / 律师端同一套 uni-app（角色切换） |
| `ai-sqx-server/sql/zxls.sql` | 完整库脚本（库名与配置文件一致为 `zxls`） |
| `docs` | 各端功能说明和运行教程 |
| `LICENSE` | Apache License 2.0 全文 |

### **6.2 服务端 `ai-sqx-server`**

| 路径 | 是什么 |
|---|---|
| `sqx-application` | 启动入口。主程序在 `SqxApplication.java`，数据库和 Redis 配置在 `src/main/resources` |
| `sqx-modules/sqx-app` | 在线律师业务。用户、律师、订单、预约、会话、钱包、VIP、优惠券、分销等都在这里 |
| `sqx-modules/sqx-system` | 管理端登录、管理员、角色、菜单、字典、系统配置、操作日志 |
| `sqx-modules/sqx-generator` | 按数据表生成代码的工具，日常运行用不到 |
| `sqx-common/*` | 公共组件：Web、MyBatis、Redis、Shiro、短信、文件、支付、文档、WebSocket 等 |
| `sql/zxls.sql` | 完整库脚本 |

### **6.3 管理端 `admin`**

| 路径 | 是什么 |
|---|---|
| `src/views/business` | 经营看板、用户、律师、订单、预约、会话、评价、钱包、提现、VIP、优惠券、举报、反馈、轮播、帮助、运营配置等 |
| `src/views/system` | 管理员、角色、菜单、系统配置、字典、操作日志 |
| `src/views/user` | 用户详情（订单 / 聊天 / 关注 / 粉丝 / 提现等 Tab） |
| `src/api` | 每个页面调用服务端的接口 |
| `src/router` | 页面地址和菜单对应关系 |
| `.env.development` | 开发时服务端地址 / 代理 |

### **6.4 移动端 `uniapp-app-zaixianlvshi`**

| 路径 | 是什么 |
|---|---|
| `pages` | 底部三个主入口：首页、消息、我的，以及登录、用户信息等 |
| `package` | 律师详情、搜索、分类、下单、预约、会话评价、工作台、钱包、VIP、分销、入驻等分包 |
| `my` | 帮助中心、意见反馈、联系客服等 |
| `common` | 接口地址、登录态、上传、角色切换等公共逻辑 |
| `components` | 页面里重复使用的组件 |
| `static` | 图标、默认图片 |
| `uni_modules` | 界面组件库（含 **uView Plus**） |
| `pages.json` | 有哪些页面、底部导航怎么排 |
| `manifest.json` | 应用名称「在线律师」、微信小程序 AppId |

## **7. 核心特性与技术栈**

### **7.1 核心特性**

· **同一 App 双角色：用户端 / 律师端（首页 · 消息 · 我的）**  
· **法律分类、城市筛选、搜索与律师详情**  
· **图文咨询下单、预约改约、会话聊天与评价**  
· **律师入驻认证、工作台、排班、接单与粉丝**  
· **钱包充值、收入明细、提现审核**  
· **用户 VIP / 律师 VIP、优惠券、邀请分销**  
· **管理端审核入驻、订单退款、举报申诉与运营配置**

每项怎么用，见 [用户端功能说明](docs/用户端-功能说明.md)、[律师端功能说明](docs/律师端-功能说明.md)、[管理端功能说明](docs/管理端-功能说明.md)、[服务端功能说明](docs/服务端-功能说明.md)。

版本以仓库里的配置文件为准。没写死版本号的，按运行教程安装对应大版本即可。

### **7.2 服务端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 语言 | **Java** | **1.8** | 整个服务端。不能换成 11 或 17 |
| 框架 | **Spring Boot** | **2.6.11** | 提供网页接口，端口 `9141`，路径 `/sqx_fast` |
| 构建 | **Maven** | 3.6 及以上 | 下载依赖、编译、启动 |
| 数据库 | **MySQL** | 8.0 及以上 | 业务数据。库名 `zxls`，完整脚本在 `ai-sqx-server/sql/zxls.sql` |
| 数据库访问 | **MyBatis-Plus** | 3.5.3.2 | 读写表 |
| 连接池 | **Druid** | 随项目 | 管理数据库连接 |
| 缓存 | **Redis**、**Redisson** | Redis 5.0 及以上，Redisson 3.18.0 | 登录状态、验证码 |
| 管理端登录 | **Apache Shiro** | 1.4.0 | 后台账号、角色、菜单权限 |
| App 端登录 | **JWT**（jjwt） | 0.9.1 | 用户 / 律师登录后的凭证 |
| 接口文档 | **Knife4j** | 4.x | 浏览器打开 `doc.html` 查看接口 |
| 对象存储 | 本地 / 阿里云 OSS / 腾讯云 COS | 随文件模块 | 按系统配置切换 |
| 实时消息 | **WebSocket** | 随项目 | 咨询会话推送 |

### **7.3 管理端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 运行环境 | **Node.js** | 18 及以上 | 安装依赖、启动开发网站 |
| 页面框架 | **Vue** | 3.5 | 后台每一个页面 |
| 构建 | **Vite** | 5.4 | 开发时热更新，默认端口 `5173` |
| 界面组件 | **Element Plus** | 2.11 | 表格、表单、弹窗、菜单 |
| 页面跳转 | **Vue Router** | 4.5 | 登录页、经营看板和各业务页的地址 |
| 状态 | **Pinia** | 3.0 | 记住是否已登录、当前主题 |
| 请求 | **Axios** | 1.9 | 把操作发给服务端 |
| 图表 | **ECharts** | 6.1 | 数据统计页上的图 |

### **7.4 用户端 / 律师端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 框架 | **uni-app** | 用 HBuilderX 打开 | 同一套页面可运行到浏览器、微信小程序 |
| 开发工具 | **HBuilderX** | 正式版 | 编译并运行到 Chrome 或微信开发者工具 |
| 界面组件 | **uView Plus** | 随 `uni_modules` | 按钮、输入框、轮播、弹窗 |
| 浏览器预览 | H5 | 由 HBuilderX 分配端口 | 电脑上看用户端 / 律师端 |
| 微信小程序 | 微信开发者工具 | 可选 | 要自己的小程序 AppId 才能真机预览 |

## **8. 开源协议**

<div align="center">

本仓库使用 **Apache License 2.0**

全文见 [LICENSE](LICENSE)

</div>

## **9. 社区与支持**

运行、二次开发或商务合作，可以扫码联系 **省钱兄科技**。

使用过程中如果接口起不来、页面打不开，先按本文 **4. 快速开始** 和 `docs` 里的运行教程排查。短信、微信、支付等密钥需要自行申请，申请入口在 [用户端功能说明](docs/用户端-功能说明.md) 末尾。仍解决不了时，再扫下面的码说明你的环境和报错。

当前项目正在测试中，如遇到 BUG，可自行修复或者留言反馈，我们将第一时间进行版本迭代。
欢迎一起交流学习。开源是把源码开放出来，具体落地、定制和长期维护仍由服务来承接。

<div align="center">

<img src="docs/images/community-qr.jpg" alt="省钱兄科技二维码" width="220" />

**省钱兄科技**

</div>
