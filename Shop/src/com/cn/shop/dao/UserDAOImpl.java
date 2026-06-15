package com.cn.shop.dao;

import java.util.List;

import com.cn.shop.model.User;

public class UserDAOImpl extends BaseDAOImpl implements UserDAO {

	@Override
	public User loginCheck(String name, String password) {

		String hql = "from com.cn.shop.model.User u where u.name = " + "'" + name + "'" + " " + "and u.password =" + " " + "'" + password + "'";

		List<User> list = this.getHibernateTemplate().find(hql);

		if (list != null && list.size() > 0) {
			super.logger.info("login check succ, user.name=" + list.get(0).getName());

			return list.get(0);
		} else {

			return null;
		}

	}

	@Override
	public void save(User user) {

		super.saveEntity(user);

	}

	@Override
	public User findByName(String name) {
		if (name == null) {
			return null;
		}
		String hql = "from com.cn.shop.model.User u where u.name = ?";
		List<User> list = this.getHibernateTemplate().find(hql, name);
		if (list != null && list.size() > 0) {
			return list.get(0);
		}
		return null;
	}

	@Override
	public User findByEmail(String email) {
		if (email == null) {
			return null;
		}
		String hql = "from com.cn.shop.model.User u where u.email = ?";
		List<User> list = this.getHibernateTemplate().find(hql, email);
		if (list != null && list.size() > 0) {
			return list.get(0);
		}
		return null;
	}

}
