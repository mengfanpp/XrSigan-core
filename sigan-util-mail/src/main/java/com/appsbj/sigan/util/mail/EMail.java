package com.appsbj.sigan.util.mail;

/**
 * 邮件内容对象，保存收件人、主题与正文。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public class EMail {
	private String touser = "";
	private String subject = "";
	private String content = "";

	public EMail() {
	}

	public EMail(String touserlist) {
		this.touser = touserlist;
	}

	public EMail(String touserlist, String subject, String content) {
		this.touser = touserlist;
		this.subject = subject;
		this.content = content;
	}

	public String getContent() {
		if (content != null && content.trim().length() > 0) {
			return content;
		} else {
			return null;
		}
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getSubject() {
		if (subject != null && subject.trim().length() > 0) {
			return subject;
		} else {
			return null;
		}
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getTouser() {
		return touser;
	}

	public void setTouser(String touserlist) {
		this.touser = touserlist;
	}
}
