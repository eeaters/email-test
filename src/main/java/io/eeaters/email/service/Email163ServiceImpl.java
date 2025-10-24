package io.eeaters.email.service;

import io.eeaters.email.model.EmailSchema;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.search.ReceivedDateTerm;
import jakarta.mail.search.ComparisonTerm;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.angus.mail.imap.IMAPStore;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
@Slf4j
public class Email163ServiceImpl implements EmailService {

	private static final String IMAP_HOST = "imap.163.com";

	private static final String POP3_HOST = "pop.163.com";

	private static final int IMAP_PORT = 993;

	private static final int POP3_PORT = 995;

	@Override
	public List<EmailSchema.EmailResp> imapPullEmails(EmailSchema.ReceiveEmailReq request) {
		List<EmailSchema.EmailResp> emails = new ArrayList<>();

		Properties props = new Properties();
		props.put("mail.imap.ssl.enable", "true");
		props.put("mail.imap.host", IMAP_HOST);
		props.put("mail.imap.port", IMAP_PORT);

		Session session = Session.getInstance(props);

		session.setDebug(false);
		Store store = null;
		Folder inbox = null;

		try {
			store = session.getStore("imap");
			store.connect(request.username(), request.password());

			// 设置IMAP ID信息，帮助163邮箱识别客户端
			if (store instanceof IMAPStore imapStore) {
				Map<String, String> imapId = new HashMap<>();
				imapId.put("name", "email-test-client");
				imapId.put("version", "1.0.0");
				imapId.put("vendor", "eeaters");
				imapId.put("support-email", "support@eeaters.io");

				try {
					imapStore.id(imapId);
					log.info("IMAP ID设置成功: {}", imapId);
				}
				catch (Exception e) {
					log.warn("IMAP ID设置失败，但连接可能仍然有效: {}", e.getMessage());
				}
			}

			inbox = store.getFolder("INBOX");
			inbox.open(Folder.READ_ONLY);

			Message[] messages = inbox.search(new ReceivedDateTerm(ComparisonTerm.GE,
					Date.from(LocalDateTime.now().minusDays(1).atZone(ZoneId.systemDefault()).toInstant())));

			log.info("IMAP found {} messages", messages.length);

			for (Message message : messages) {
				EmailSchema.EmailResp email = convertMessageToEmailResp(message);
				if (email != null) {
					emails.add(email);
				}
			}

		}
		catch (Exception e) {
			log.error("IMAP邮件拉取失败", e);
			throw new RuntimeException("IMAP邮件拉取失败: " + e.getMessage(), e);
		}
		finally {
			closeResources(inbox, store);
		}

		return emails;
	}

	@Override
	public List<EmailSchema.EmailResp> pop3PullEmails(EmailSchema.ReceiveEmailReq request) {
		List<EmailSchema.EmailResp> emails = new ArrayList<>();

		Properties props = new Properties();
		props.put("mail.pop3.ssl.enable", "true");
		props.put("mail.pop3.host", POP3_HOST);
		props.put("mail.pop3.port", POP3_PORT);
		props.put("mail.pop3.starttls.enable", "true");
		props.put("mail.pop3.ssl.protocols", "TLSv1.2");
		props.put("mail.pop3.auth", "true");
		props.put("mail.pop3.connectiontimeout", "10000");
		props.put("mail.pop3.timeout", "15000");

		Session session = Session.getInstance(props);
		session.setDebug(false);
		Store store = null;
		Folder inbox = null;

		try {
			store = session.getStore("pop3");
			store.connect(request.username(), request.password());

			inbox = store.getFolder("INBOX");
			inbox.open(Folder.READ_ONLY);

			Message[] messages = inbox.getMessages();
			log.info("POP3 found {} messages", messages.length);

			for (Message message : messages) {
				EmailSchema.EmailResp email = convertMessageToEmailResp(message);
				if (email != null) {
					emails.add(email);
				}
			}

		}
		catch (Exception e) {
			log.error("POP3邮件拉取失败", e);
			throw new RuntimeException("POP3邮件拉取失败: " + e.getMessage(), e);
		}
		finally {
			closeResources(inbox, store);
		}

		return emails;
	}

	private EmailSchema.EmailResp convertMessageToEmailResp(Message message) {
		try {
			String messageId = message.getHeader("Message-ID") != null ? message.getHeader("Message-ID")[0]
					: String.valueOf(message.getMessageNumber());

			String fromUser = "";
			if (message.getFrom() != null && message.getFrom().length > 0) {
				Address from = message.getFrom()[0];
				if (from instanceof InternetAddress) {
					fromUser = ((InternetAddress) from).getAddress();
				}
				else {
					fromUser = from.toString();
				}
			}

			LocalDateTime receivedDate = message.getReceivedDate() != null
					? message.getReceivedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
					: LocalDateTime.now();

			String subject = message.getSubject() != null ? message.getSubject() : "";

			String content;
			if (message.getContent() instanceof String) {
				content = (String) message.getContent();
			}
			else {
				content = message.getContent().toString();
			}

			return new EmailSchema.EmailResp(messageId, fromUser, receivedDate, subject, content);

		}
		catch (Exception e) {
			log.error("邮件转换失败", e);
			return null;
		}
	}

	private void closeResources(Folder folder, Store store) {
		try {
			if (folder != null && folder.isOpen()) {
				folder.close(false);
			}
		}
		catch (MessagingException e) {
			log.error("关闭Folder失败", e);
		}

		try {
			if (store != null && store.isConnected()) {
				store.close();
			}
		}
		catch (MessagingException e) {
			log.error("关闭Store失败", e);
		}
	}

}