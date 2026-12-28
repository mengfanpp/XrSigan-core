package com.appsbj.starter.util.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMultipart;

/**
 *
 *  SendMail
 *
 * @author fd.meng
 * @date: 2019/4/10 09:00
 *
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
