# Email Test Service

一个用于测试邮件服务的Spring Boot项目，支持通过IMAP和POP3协议从网易163邮箱拉取邮件。

## 功能特性

- ✅ IMAP协议增量拉取邮件
- ✅ POP3协议邮件拉取
- ✅ 支持163邮箱
- ✅ Spring Boot 3.5.7
- ✅ 完整的单元测试
- ✅ Spring Java Format代码格式化
- ✅ JBang支持

## 技术栈

- Java 17
- Spring Boot 3.5.7
- Spring Boot Mail
- SpringDoc OpenAPI
- Lombok
- JUnit 5

## 快速开始

### 使用Maven

```bash
# 编译项目
./mvnw clean compile

# 运行应用
./mvnw spring-boot:run

# 运行测试
./mvnw test
```

### 使用JBang

```bash
# 安装JBang
curl -sL https://www.jbang.dev | bash -s -- app-setup

# 运行服务
jbang email-server.java

# 或者使用别名
jbang email-server
```

## 项目结构

```
email-test/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── io/
│   │           └── eeaters/
│   │               └── email/
│   │                   ├── EmailApplication.java     # 主启动类
│   │                   ├── config/
│   │                   │   └── EmailConfig.java     # 配置类
│   │                   ├── service/
│   │                   │   ├── Email163ServiceImpl.java  # 163邮箱服务实现
│   │                   │   └── EmailService.java         # 邮箱服务接口
│   │                   └── model/
│   │                       └── EmailSchema.java     # 数据模型
│   └── test/
│       └── java/
│           └── io/
│               └── eeaters/
│                   └── email/
│                       └── service/
│                           └── EmailServiceTest.java  # 测试类
├── resources/
│   ├── application.yml              # 主配置文件
│   └── test/
│       └── application-test.yml     # 测试配置文件
├── email-server.java                # JBang入口文件
├── jbang-catalog.java              # JBang命令目录
└── pom.xml                         # Maven配置文件
```

## 使用说明

### 163邮箱设置

1. 登录163邮箱网页版
2. 设置 → POP3/SMTP/IMAP
3. 开启IMAP/POP3服务
4. 获取授权码（不是登录密码）

### 代码示例

```java
@Autowired
private EmailService emailService;

// 创建请求参数
EmailSchema.ReceiveEmailReq request = new EmailSchema.ReceiveEmailReq(
    "your-email@163.com",
    "your-auth-code"
);

// 使用IMAP拉取邮件
List<EmailSchema.EmailResp> imapEmails = emailService.imapPullEmails(request);

// 使用POP3拉取邮件
List<EmailSchema.EmailResp> pop3Emails = emailService.pop3PullEmails(request);
```

## API说明

### EmailService

#### `imapPullEmails(ReceiveEmailReq request)`

使用IMAP协议增量拉取邮件（最近1天的邮件）

**参数：**
- `username`: 163邮箱账号
- `password`: 163邮箱授权码

**返回：** 邮件列表，包含邮件ID、发件人、接收时间、主题、内容

#### `pop3PullEmails(ReceiveEmailReq request)`

使用POP3协议拉取邮箱中的所有邮件

**参数：**
- `username`: 163邮箱账号
- `password`: 163邮箱授权码

**返回：** 邮件列表，包含邮件ID、发件人、接收时间、主题、内容

## 配置文件

### application.yml

```yaml
spring:
  mail:
    default-encoding: UTF-8
    protocol: smtp

logging:
  level:
    io.eeaters.email: DEBUG
    jakarta.mail: DEBUG
```

## 测试账号

项目中已配置测试账号（仅用于测试）：
- 邮箱：@163.com
- 授权码：

## 注意事项

1. **安全设置**：163邮箱需要开启IMAP/POP3服务
2. **授权码**：必须使用授权码，不是登录密码
3. **网络连接**：确保网络可以访问163邮箱服务器
4. **代码格式**：提交前必须运行 `./mvnw spring-javaformat:apply`

## 构建命令

```bash
# 完整构建
./mvnw clean install

# 跳过测试构建
./mvnw clean install -DskipTests

# 代码格式化
./mvnw spring-javaformat:apply

# 验证代码格式
./mvnw spring-javaformat:validate
```

## 许可证

MIT License