package com.appsbj.sigan.util.mail;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Properties;

/**
 * 邮件发送基础实现，负责组装 MimeMessage 并连接 SMTP。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public abstract class SendMailBase {

	protected final Logger logger = LoggerFactory.getLogger(getClass());

	protected BodyPart messageBodyPart = null;
	protected Multipart multipart = null;
	protected MimeMessage mailMessage = null;
	protected Session mailSession = null;
	protected Properties mailProperties = new Properties();

	protected InternetAddress mailFromAddress = null;
	protected InternetAddress mailToAddress = null;
	protected MailAuthenticator authenticator = null;

	protected String mailSubject = "";
	protected String mailBcc = "";
	protected Date mailSendDate = null;

	// private String strEncoding="";
	public SendMailBase(String smtpHost, String username, String password, String smtpPort) {
		// strEncoding=EmailProperties.getDataFile("MAILENCODING","");
		// if(strEncoding.trim().equals(""))
		// strEncoding="ISO-8859-1";
		// System.setProperty("mail.mime.charset",strEncoding);
		String port = (smtpPort == null || smtpPort.isBlank()) ? "25" : smtpPort;

		mailProperties.put("mail.smtp.host", smtpHost);
		mailProperties.put("mail.smtp.auth", Boolean.toString(EmailProperties.isMailSmtpAuthEnabled()));
		mailProperties.put("mail.smtp.port", port);
		mailProperties.put("mail.smtp.timeout", String.valueOf(EmailProperties.getMailSmtpTimeout()));
		mailProperties.put("mail.smtp.connectiontimeout", String.valueOf(EmailProperties.getMailSmtpTimeout()));

		mailProperties.setProperty("mail.transport.protocol", "smtp");
		
		// 根据端口配置 SSL/TLS
		// 465 端口使用 SSL，587 端口使用 STARTTLS，25 端口不使用加密
		if ("465".equals(port)) {
			// SSL 端口（Jakarta Mail 2.0 使用 mail.smtp.ssl.enable）
			mailProperties.setProperty("mail.smtp.ssl.enable", "true");
		} else if ("587".equals(port)) {
			// STARTTLS 端口
			mailProperties.setProperty("mail.smtp.starttls.enable", "true");
			mailProperties.setProperty("mail.smtp.starttls.required", "true");
		}
		// 25 端口默认不使用加密
		
		authenticator = new MailAuthenticator(username, password);
		mailSession = Session.getInstance(mailProperties, authenticator);
		mailMessage = new MimeMessage(mailSession);
		messageBodyPart = new MimeBodyPart();
	}

	public void sendMail() throws MessagingException, SendFailedException {
		if (mailBcc != null && !mailBcc.isBlank()) {
			try {
				setMailTo(new String[]{mailBcc}, "bcc");
			} catch (Exception e) {
				logger.warn("设置密送地址失败: {}", mailBcc, e);
			}
		}
		if (mailToAddress == null) {
			logger.error("未设置收件人地址，忽略发送");
		} else {
			logger.debug("Send To: {}", mailToAddress);
			mailMessage.setContent(multipart);
			Transport.send(mailMessage);
		}
	}

	///////////////////////////////////////////////////////
	public void setSubject(String mailSubject) throws MessagingException {
		this.mailSubject = mailSubject;
		mailMessage.setSubject(mailSubject, StandardCharsets.UTF_8.name());
	}

	public void setMailFrom(String mailFrom) throws MessagingException {
		this.mailFromAddress = new InternetAddress(mailFrom);
		try {
			String personal = mailFromAddress.getPersonal();
			if (personal != null) {
				this.mailFromAddress.setPersonal(personal, StandardCharsets.UTF_8.name());
			}
		} catch (UnsupportedEncodingException e) {
			logger.warn("设置发件人编码失败: {}", mailFrom, e);
		}
		
		mailMessage.setFrom(mailFromAddress);
	}

	public void setMailTo(String[] mailTo, String mailType) throws Exception {
		for (String address : mailTo) {
			if (address == null || !address.contains("@")) {
				logger.warn("跳过非法收件人地址: {}", address);
				continue;
			}

			mailToAddress = new InternetAddress(address);

			if (mailType.equalsIgnoreCase("to")) {
				mailMessage.addRecipient(Message.RecipientType.TO, mailToAddress);
			} else if (mailType.equalsIgnoreCase("cc")) {
				mailMessage.addRecipient(Message.RecipientType.CC, mailToAddress);
			} else if (mailType.equalsIgnoreCase("bcc")) {
				mailMessage.addRecipient(Message.RecipientType.BCC, mailToAddress);
			} else {
				throw new Exception("Unknown mail type: " + mailType + "!");
			}
		}
	}

	public void setSendDate(Date sendDate) throws MessagingException {
		this.mailSendDate = sendDate;
		mailMessage.setSentDate(sendDate);
	}

	protected abstract void setMailContent(String mailContent) throws MessagingException;

}
