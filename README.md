# XrSigan Core

XrSigan 公共 Java 库：用户、权限、安全、系统、工作流与工具模块。

`Xr` 取自「祥瑞广泽」，`Sigan` 取自《诗经·小雅·斯干》。

## 版本

| 制品线 | Spring Boot |
|--------|-------------|
| **2.x** | **4.x（当前 4.2.1）** |

当前版本 **2.0.0**。

## 构建

需要 JDK 17+、Maven 3.8+。

```bash
mvn -DskipTests install
```

产品仓 [XrSigan](https://github.com/mengfanpp/XrSigan) 依赖本库。请先安装本库，再构建 `XrSigan-server`。

## 模块

```
sigan-base
sigan-security-api
sigan-security
sigan-user-api
sigan-user
sigan-workflow
sigan-system
sigan-web
sigan-util-*
```

社区版 `sigan-security` 通过 `RequestGate` 做请求门禁，默认放行。

## 许可证

Apache License 2.0
