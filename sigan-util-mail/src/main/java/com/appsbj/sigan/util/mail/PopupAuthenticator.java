package com.appsbj.sigan.util.mail;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;

/**
 * 邮件认证器，提供用户名与密码。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public class PopupAuthenticator extends Authenticator {
	protected String username;
	protected String password;

	public PopupAuthenticator() {
	}

	public PopupAuthenticator(String user, String pwd) {
		this.username = user;
		this.password = pwd;
	}

	/** Creates a new instance of PopupAuthenticator */
	public PasswordAuthentication getPasswordAuthentication() {
		return new PasswordAuthentication(username, password);
	}

}
