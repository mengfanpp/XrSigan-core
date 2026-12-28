package com.appsbj.starter.util.mail;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;

/**
 *
 *  PopupAuthenticator
 *
 * @author fd.meng
 * @date: 2019/4/10 09:00
 *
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
