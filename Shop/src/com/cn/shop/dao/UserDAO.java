package com.cn.shop.dao;

import com.cn.shop.model.User;

public interface UserDAO extends BaseDAO {

	// Login check. Returns null when authentication fails.
	public User loginCheck(String name, String password);

	public void save(User user);

	// Returns the user with the given name, or null if none exists.
	public User findByName(String name);

	// Returns the user with the given email, or null if none exists.
	public User findByEmail(String email);

}
