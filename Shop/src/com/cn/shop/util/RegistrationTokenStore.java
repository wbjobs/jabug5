package com.cn.shop.util;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import com.cn.shop.model.RegistrationToken;
import com.cn.shop.model.User;

/**
 * 注册令牌存储（Spring 单例）。
 * 使用 ConcurrentHashMap 保存待注册数据，token 为 UUID。
 * 定时清理过期令牌，防止内存泄漏。
 */
public class RegistrationTokenStore {

	private static final long TOKEN_TTL_MILLIS = 24L * 60 * 60 * 1000; // 24小时
	private static final long CLEANUP_INTERVAL_MINUTES = 60;

	private ConcurrentHashMap<String, RegistrationToken> tokenMap;
	private ScheduledExecutorService scheduler;

	@PostConstruct
	public void init() {
		tokenMap = new ConcurrentHashMap<String, RegistrationToken>();
		scheduler = Executors.newSingleThreadScheduledExecutor();
		scheduler.scheduleAtFixedRate(new Runnable() {
			public void run() {
				cleanExpiredTokens();
			}
		}, CLEANUP_INTERVAL_MINUTES, CLEANUP_INTERVAL_MINUTES, TimeUnit.MINUTES);
	}

	@PreDestroy
	public void destroy() {
		if (scheduler != null) {
			scheduler.shutdownNow();
		}
	}

	/**
	 * 生成 UUID 令牌，包装 User 对象并存入，返回令牌。
	 */
	public RegistrationToken generateToken(User user) {
		String tokenStr = UUID.randomUUID().toString();
		RegistrationToken regToken = new RegistrationToken(tokenStr, user, TOKEN_TTL_MILLIS);
		tokenMap.put(tokenStr, regToken);
		return regToken;
	}

	/**
	 * 原子地移除并返回令牌（一次性使用）。
	 * 如果令牌不存在或已被消费，返回 null。
	 * 调用方需自行检查 isExpired()。
	 */
	public RegistrationToken consumeToken(String token) {
		if (token == null) {
			return null;
		}
		return tokenMap.remove(token);
	}

	/**
	 * 检查令牌是否有效（不消费）。
	 */
	public boolean isValid(String token) {
		if (token == null) {
			return false;
		}
		RegistrationToken regToken = tokenMap.get(token);
		return regToken != null && !regToken.isExpired();
	}

	/**
	 * 显式移除令牌（邮件发送失败时使用）。
	 */
	public void removeToken(String token) {
		if (token != null) {
			tokenMap.remove(token);
		}
	}

	private void cleanExpiredTokens() {
		Iterator<Map.Entry<String, RegistrationToken>> it = tokenMap.entrySet().iterator();
		while (it.hasNext()) {
			if (it.next().getValue().isExpired()) {
				it.remove();
			}
		}
	}
}
