package com.cn.shop.util;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.cn.shop.model.User;

/*
 * Application scoped, thread safe holder for users that have submitted the
 * registration form but have not yet confirmed through the email link.
 *
 * The pending user is kept here keyed by a one time token (NOT in the HTTP
 * session and NOT in the database), so the confirmation link works from any
 * browser or after the original session has expired. Nothing is written to the
 * user table until the token is confirmed. Entries expire after a TTL and are
 * removed on the first use of the token, which prevents stale / duplicate data.
 */
public final class PendingRegistration {

	private static final class Entry {
		final User user;
		final long expireAt;

		Entry(User user, long expireAt) {
			this.user = user;
			this.expireAt = expireAt;
		}
	}

	private static final Map<String, Entry> STORE = new ConcurrentHashMap<String, Entry>();

	private PendingRegistration() {
	}

	/*
	 * Store a pending user and return the token to embed in the email link.
	 * ttlMillis is how long the token stays valid.
	 */
	public static String put(User user, long ttlMillis) {
		purgeExpired();
		String token = UUID.randomUUID().toString().replace("-", "");
		STORE.put(token, new Entry(user, System.currentTimeMillis() + ttlMillis));
		return token;
	}

	/*
	 * Look up and remove the pending user for the given token. Returns null when
	 * the token is unknown, already used or expired. Callers must treat null as
	 * "send the visitor back to the registration page" rather than crashing.
	 */
	public static User take(String token) {
		if (token == null || token.length() == 0) {
			return null;
		}
		purgeExpired();
		Entry entry = STORE.remove(token);
		if (entry == null) {
			return null;
		}
		if (entry.expireAt < System.currentTimeMillis()) {
			return null;
		}
		return entry.user;
	}

	private static void purgeExpired() {
		long now = System.currentTimeMillis();
		Iterator<Map.Entry<String, Entry>> it = STORE.entrySet().iterator();
		while (it.hasNext()) {
			if (it.next().getValue().expireAt < now) {
				it.remove();
			}
		}
	}
}
