package com.cn.shop.service;

import com.cn.shop.dao.UserDAO;
import com.cn.shop.model.User;

public class UserServiceImpl implements UserService {

	private UserDAO userDAO;

	public UserDAO getUserDAO() {
		return userDAO;
	}

	public void setUserDAO(UserDAO userDAO) {
		this.userDAO = userDAO;
	}

	@Override
	public User login(String name, String password) {
		return userDAO.loginCheck(name, password);
	}

	@Override
	public void add(User user) {

		this.userDAO.save(user);

	}

	@Override
	public User findByName(String name) {
		return this.userDAO.findByName(name);
	}

	@Override
	public User findByEmail(String email) {
		return this.userDAO.findByEmail(email);
	}

}
