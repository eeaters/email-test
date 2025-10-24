///usr/bin/env jbang "$0" "$@" ; exit $?
//DEPS io.eeaters:email-test:1.0.0

import io.eeaters.email.EmailApplication;

/**
 * JBang 主入口文件
 * 用于运行邮件服务 MCP Server
 *
 * 使用方法:
 * jbang email-server.java
 */
public class email_server {
    public static void main(String[] args) {
        EmailApplication.main(args);
    }
}