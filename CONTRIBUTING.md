# 贡献指南

感谢关注 XrSigan Core。

## 开发环境

- JDK 17+
- Maven 3.8+

```bash
git clone https://github.com/mengfanpp/XrSigan-core.git
cd XrSigan-core
mvn test
mvn install
```

产品仓 [XrSigan](https://github.com/mengfanpp/XrSigan) 依赖本库。`2.0.0` 已发布到 Maven Central，使用已发布版本时不必先安装；修改核心模块后请先跑测试并 `mvn install`，再构建 `XrSigan-server`。

## 提交

1. 从 `main` 拉出分支。
2. 保持改动聚焦，提交说明写清原因。
3. 不要提交密钥或本机配置。

## Java 文件注释

每个类型使用统一的类级 Javadoc：

```java
/**
 * 一句话说明这个类型做什么。
 *
 * @author XrSigan
 * @version 2.0.0
 */
```

补充说明写在首句之后。不要使用个人作者名或 `@date`。

## 安全问题

请按 [SECURITY.md](SECURITY.md) 私下报告，不要开公开 Issue。
