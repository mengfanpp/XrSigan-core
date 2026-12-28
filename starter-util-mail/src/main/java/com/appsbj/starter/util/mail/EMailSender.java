package com.appsbj.starter.util.mail;

import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.MessagingException;
import jakarta.mail.SendFailedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *
 *  EMailSender
 *
 * @author fd.meng
 * @date: 2019/4/10 09:00
 *
 */
public class EMailSender {

	private static final Logger log = LoggerFactory.getLogger(EMailSender.class);

	public void send(String touserlist, String from, String subject, String content) throws SendEMailException {
		log.debug(" ------------ Start Send Email ------------ ");

		if (touserlist == null || touserlist.isBlank()) {
			log.warn("未提供收件人，忽略发送请求");
			return;
		}

		String[] toAddr = java.util.Arrays.stream(touserlist.split(";"))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toArray(String[]::new);
		if (toAddr.length == 0) {
			log.warn("解析不到有效的收件人地址，原始输入: {}", touserlist);
			return;
		}

		String username = EmailProperties.getMailUserName();
		String password = EmailProperties.getMailUserPassword();
		String smtp = EmailProperties.getMailServer();
		String smtpPort = EmailProperties.getMailSmtpPort();

		// //for test sms
		// if (emailTemplate != null && emailTemplate.isSupportsms()) {
		// smtp = "smtp.emailsrvr.com";
		// }

		if (smtp == null || smtp.isBlank()) {
			throw new SendEMailException("未配置 mail.host，无法发送邮件");
		}
		SendMail mail = new SendMail(smtp, username, password, smtpPort);

		try {
			mail.setMailTo(toAddr, "To");
			if (from == null || from.isBlank()) {
				mail.setMailFrom(EmailProperties.getMailFromAddress());
			} else {
				mail.setMailFrom(from);
			}
			mail.setSubject(subject);
			mail.setMailHtmlContent(content);

			if (smtp != null && smtp.startsWith("test")) {
				log.debug("Send '{}' email from {} to {}, content is : {} success.", subject,
						EmailProperties.getMailFromAddress(), touserlist, content);
				return;
			}

			mail.sendMail();
			log.info("Send '{}' email from {} to {} success.", subject,
					EmailProperties.getMailFromAddress(), touserlist);
			log.debug(" ------------ End Send Email ------------ ");
		} catch (AuthenticationFailedException e) {
			log.error(" AuthenticationFailedException, while send '{}' email from {} to {}.", subject,
					EmailProperties.getMailFromAddress(), touserlist, e);
			throw new SendEMailException(e);
		} catch (SendFailedException e) {
			log.error(" SendFailedException, while send '{}' email from {} to {}.", subject,
					EmailProperties.getMailFromAddress(), touserlist, e);
			throw new SendEMailException(e);
		} catch (MessagingException e) {
			log.error(" MessagingException, while send '{}' email from {} to {}.", subject,
					EmailProperties.getMailFromAddress(), touserlist, e);
			throw new SendEMailException(e);
		} catch (Exception e) {
			log.error(" Exception, while send '{}' email from {} to {}.", subject,
					EmailProperties.getMailFromAddress(), touserlist, e);
			throw new SendEMailException(e);
		}
	}
}
