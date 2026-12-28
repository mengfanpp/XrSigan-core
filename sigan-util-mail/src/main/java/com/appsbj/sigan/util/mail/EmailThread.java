package com.appsbj.sigan.util.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 异步发送邮件的线程。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public class EmailThread extends Thread {

	private static final Logger log = LoggerFactory.getLogger(EmailThread.class);

	private final String touserlist;
	private final String subject;
	private final String content;

	public EmailThread(String argTouserlist, String argSubject, String argContent) {
		super("email-sender-thread");

		this.touserlist = argTouserlist;
		this.subject = argSubject;
		this.content = argContent;
	}

	@Override
	public void run() {
		EMailSender sender = new EMailSender();
		try {
			sender.send(touserlist, null, subject, content);
		} catch (SendEMailException e) {
			log.error("异步发送邮件失败: to={}, subject={}", touserlist, subject, e);
		}
	}
}
