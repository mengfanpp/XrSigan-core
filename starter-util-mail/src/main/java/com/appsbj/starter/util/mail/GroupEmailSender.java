package com.appsbj.starter.util.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;

/**
 *
 *  GroupEmailSender
 *
 * @author fd.meng
 * @date: 2019/4/10 09:00
 *
 */
public class GroupEmailSender {
	private static final Logger log = LoggerFactory.getLogger(GroupEmailSender.class);

	private final EMailSender emailSender = new EMailSender();
	private String from;

	public String getFrom() {
		return from;
	}

	public void setFrom(String from) {
		this.from = from;
	}

	public void sendEmail(List<EMail> emailList) throws SendEMailException {
		sendEmail(emailList, null, null);
	}

	public void sendEmail(List<EMail> emailList, String defaultSubject, String defaultContent)
			throws SendEMailException {

		if (emailList == null || emailList.isEmpty()) {
			log.debug("邮件列表为空，忽略群发请求");
			return;
		}

		for (EMail email : emailList) {
			if (email == null || email.getTouser() == null) {
				log.warn("跳过无效邮件配置: {}", email);
				continue;
			}

			String subject = Objects.requireNonNullElse(email.getSubject(), defaultSubject);
			String content = Objects.requireNonNullElse(email.getContent(), defaultContent);

			emailSender.send(email.getTouser(), from, subject, content);
		}
	}
}
