# XrSigan Core

XrSigan 公共 Java 库：用户、权限、安全、系统、工作流与工具模块。

`Xr` 取自「祥瑞广泽」，`Sigan` 取自《诗经·小雅·斯干》。

## 版本

| 制品线 | Spring Boot |
|--------|-------------|
| **2.x** | **4.x（当前 4.2.1）** |

各模块独立版本，已发布到 Maven Central。当前版本：

| 模块 | 版本 |
|------|------|
| 其余 `sigan-*` | 2.0.0 |
| `sigan-user`、`sigan-workflow`、`sigan-web`、`sigan-util-http`、`sigan-util-xml`、`sigan-util-redis` | 2.1.0 |
| `sigan-security` | 2.2.0 |

制品目录：<https://repo1.maven.org/maven2/com/appsbj/>

## 构建

需要 JDK 17+、Maven 3.8+。

```bash
mvn test
mvn install
```

产品仓 [XrSigan](https://github.com/mengfanpp/XrSigan) 依赖本库。使用已发布版本时不必先安装；修改本库后再构建 server 时，先执行 `mvn test install`。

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
