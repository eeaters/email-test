# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目背景

这是一个邮件服务的测试服务，测试POP3 和 IMAP 协议下拉取邮箱中的最新邮件

### 测试范围

- 网易163邮箱
- IMAP协议增量拉取邮件
- POP3邮件拉取

## Build and Development Commands

### Basic Commands

- `./mvnw clean compile` - Compile all modules
- `./mvnw clean test` - Run unit tests
- `./mvnw clean verify` - Run full build including integration tests
- `./mvnw clean install` - Install artifacts to local repository
- `./mvnw spring-boot:run` - Run sample applications (from sample directories)

### Code Quality

- Code formatting is enforced via `spring-javaformat-maven-plugin`
- Formatting validation runs during the `validate` phase
- Use Spring's Java code formatting conventions

### MANDATORY: Java Formatting Before Commits

- **ALWAYS run `./mvnw spring-javaformat:apply` before any commit**
- CI will fail if formatting violations are found
- Never commit unformatted code - this breaks the build for everyone
- Formatting violations are unacceptable and must be prevented


## Architecture Overview

### Single-Module Maven Project Structure

**Core Abstractions**

- `EmailService` - Core interface for email server

**Spring Integration**

- Uses Spring Boot auto-configuration patterns
- Micrometer metrics integration

### Dependency version

- spring-boot: 3.5.7

## JBang Directory Structure

email-test/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── io/
│   │           └── eeaters/
│   │               └── email/
│   │                   ├── EmailApplication.java     # 主启动类
│   │                   │
│   │                   ├── config/
│   │                   │   └── EmailConfig.java                   # MCP 服务配置类
│   │                   │
│   │                   ├── service/
│   │                   │   ├── Email163ServiceImpl.java        # 163邮箱服务实现
│   │                   │   └── EmailService.java               # 邮箱服务接口
│   │                   │
│   │                   └── model/
│   │                       └── EmailSchema.java               # 数据模型（record + builder）
│   │
│   └── test/
│       └── java/
│           └── io/
│               └── eeaters/
│                   └── email/
│                       └─── service/
│                           └── EmailServiceTest.java          # 邮箱服务接口测试
│
├── resources/
│   ├── application.yml                    # Spring 配置文件
│   └── test/
│       └── application-test.yml           # 测试配置文件
│
├── email-server.java            # JBang 主入口文件（用于运行 MCP Server）
├── jbang-catalog.java         # JBang 命令目录（可定义快捷命令）
└── README.md                  # 项目说明

## Schema

```java
public class EmailSchema {

	@Schema(description = "接收邮件请求")
	public record ReceiveEmailReq(
			@NotBlank(message = "163邮箱账号不能为空") @Email(message = "邮箱格式不正确") @Schema(description = "163邮箱账号",
					example = "your-email@163.com") String username,

			@NotBlank(message = "163邮箱授权码不能为空") @Schema(description = "163邮箱授权码",
					example = "your-auth-code") String password

	) {}
	
    @Schema(description = "邮箱中邮件的返回")
	public record EmailResp(
	    String messageId, 
	    String fromUser, 
	    LocalDateTime receivedDate,
	    String subject,
	    String content) {
	}
}
	
```
## EmailService
```java

	List<EmailSchema.EmailResp> imapPullEmails(EmailSchema.ReceiveEmailReq request);


    List<EmailSchema.EmailResp> pop3PullEmails(EmailSchema.ReceiveEmailReq request);
```

## test account
  username("@163.com")
  password("") 


## Git Commit Guidelines

- **NEVER add Claude Code attribution** in commit messages
- Keep commit messages clean and professional without AI attribution

## MCP 实现确认

### 依赖

- **Spring Boot 3.5.6**
- 使用 **spring-boot-starter-mail** 操作邮箱

### Commit Messages

- **Do NOT credit Claude Code in commit messages**
- Use clear, descriptive commit messages that explain the change
- Follow conventional commit format when appropriate (feat:, fix:, docs:, etc.)
- Focus on what the change accomplishes, not who created it