package com.cn.shop.model;

import java.io.Serializable;

/**
 * 注册验证令牌，持有待注册的用户信息和过期时间。
 * 不可变对象，创建后不允许修改。
 */
public class RegistrationToken implements Serializable {

	private static final long serialVersionUID = 1L;

	private String token;
	private User user;
	private long createTime;
	private long expiryTime;

	public RegistrationToken(String token, User user, long ttlMillis) {
		this.token = token;
		this.user = user;
		this.createTime = System.currentTimeMillis();
		this.expiryTime = this.createTime + ttlMillis;
	}

	public String getToken() {
		return token;
	}

	public User getUser() {
		return user;
	}

	public long getCreateTime() {
		return createTime;
	}

	public long getExpiryTime() {
		return expiryTime;
	}

	public boolean isExpired() {
		return System.currentTimeMillis() > expiryTime;
	}
}
