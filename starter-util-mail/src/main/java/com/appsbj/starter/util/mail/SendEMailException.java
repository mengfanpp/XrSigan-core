package com.appsbj.starter.util.mail;

/**
 *
 *  SendEMailException
 *
 * @author fd.meng
 * @date: 2019/4/10 09:00
 *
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
