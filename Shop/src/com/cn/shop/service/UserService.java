package com.cn.shop.service;

import com.cn.shop.model.User;

public interface UserService {

	public User login(String name, String password);

	public void add(User user);

	// Returns the user with the given name, or null if none exists.
	public User findByName(String name);

	// Returns the user with the given email, or null if none exists.
	public User findByEmail(String email);

}
