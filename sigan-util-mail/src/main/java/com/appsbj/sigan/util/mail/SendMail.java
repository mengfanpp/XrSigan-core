package com.appsbj.sigan.util.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMultipart;

/**
 * 普通文本/HTML 邮件发送实现。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public class SendMail extends SendMailBase {
	public SendMail(String smtpHost, String username, String password, String smtpPort) {
		super(smtpHost, username, password, smtpPort);
		multipart = new MimeMultipart();
	}

	public void setMailContent(String mailContent) throws MessagingException {
		messageBodyPart.setText(mailContent);
		multipart.addBodyPart(messageBodyPart);
	}

	public void setMailHtmlContent(String mailContent) throws MessagingException {
		multipart = new MimeMultipart("related");
		messageBodyPart.setContent(mailContent, "text/html;charset=UTF-8");
		multipart.addBodyPart(messageBodyPart);
	}
}
