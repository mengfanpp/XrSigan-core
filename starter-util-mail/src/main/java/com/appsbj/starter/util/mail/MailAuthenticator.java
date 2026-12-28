package com.appsbj.starter.util.mail;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;

/**
 *
 *  MailAuthenticator
 *
 * @author fd.meng
 * @date: 2019/4/10 09:00
 *
 */
public class MailAuthenticator extends Authenticator {
	private String username = null;
	private String userpasswd = null;

	public MailAuthenticator() {
	}

	public MailAuthenticator(String username, String userpasswd) {
		this.username = username;
		this.userpasswd = userpasswd;
	}

	public void setUserName(String username) {
		this.username = username;
	}

	public void setPassword(String password) {
		this.userpasswd = password;
	}

	public PasswordAuthentication getPasswordAuthentication() {
		return new PasswordAuthentication(username, userpasswd);
	}
}
