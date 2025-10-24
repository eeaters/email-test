package io.eeaters.email.service;

import io.eeaters.email.model.EmailSchema;

import java.util.List;

public interface EmailService {

	/**
	 * 使用IMAP协议增量拉取邮件
	 * @param request 邮箱请求参数
	 * @return 邮件列表
	 */
	List<EmailSchema.EmailResp> imapPullEmails(EmailSchema.ReceiveEmailReq request);

	/**
	 * 使用POP3协议拉取邮件
	 * @param request 邮箱请求参数
	 * @return 邮件列表
	 */
	List<EmailSchema.EmailResp> pop3PullEmails(EmailSchema.ReceiveEmailReq request);

}