package com.appsbj.sigan.util.mail;

/**
 * 邮件发送失败异常。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public class SendEMailException extends Exception {
	public SendEMailException() {
		super();
	}

	public SendEMailException(String s) {
		super(s);
	}

	public SendEMailException(Exception e) {
		super(e);
	}
}
