package com.cn.shop.dao;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.springframework.orm.hibernate3.HibernateTemplate;

public class BaseDAOImpl implements BaseDAO  {

	private HibernateTemplate hibernateTemplate;

	protected Logger logger = Logger.getLogger(this.getClass());



	public HibernateTemplate getHibernateTemplate() {
		return hibernateTemplate;
	}

	public void setHibernateTemplate(HibernateTemplate hibernateTemplate) {
		this.hibernateTemplate = hibernateTemplate;
	}

	@Override
	public <T> void saveEntity(T entity) {
		this.hibernateTemplate.saveOrUpdate(entity);
	}

	@Override
	public <T> void deleteEntity(T entity) {
		this.hibernateTemplate.delete(entity);
	}



	@Override
	public <T> void updateEntity(T entity) {
		this.hibernateTemplate.saveOrUpdate(entity);
	}

	@Override
	public <T> List<T> getAllEntity( String  entityName) {
		return (List<T>)this.hibernateTemplate.find("from" +  " "+ entityName );
	}

	@Override
	public <T> T getEntityById(Class<T> entityClass, Serializable id) {
		return (T) this.hibernateTemplate.get(entityClass, id);
	}

	@Override
	public <T> void deleteEntityById(Class<T> entityClass, Serializable id) {
		this.hibernateTemplate.delete( this.getEntityById(entityClass, id) );
	}

	// 2014.8.29 分页查询
	@Override
	public <T> List<T> getbyPage(String hql, int pageNo, int pageSize ,int real ) {

		List<T> list = new ArrayList<T>();

		// 无数据直接返回空列表，避免后续 subList 越界
		if (real <= 0) {
			return list;
		}

		int begin = (pageNo - 1) * pageSize;
		int end   = pageNo * pageSize;

		// 页码过小（pageNo <= 0 导致 begin < 0），回退到第一页
		if (begin < 0) {
			begin = 0;
		}

		// 页码过大（begin 已超出数据范围），回退到最后一页的起始位置
		if (begin >= real) {
			begin = ((real - 1) / pageSize) * pageSize;
		}

		// 结束位置不能超过总记录数
		if (end > real) {
			end = real;
		}

		// 最终安全检查，正常情况下不会走到这里
		if (begin >= end) {
			return list;
		}

		list = this.hibernateTemplate.find(hql).subList(begin, end);

		return list;

	}

	// 实际页数
	@Override
	public <T> int realPage(String hql) {

		int count = 0;

		count = this.hibernateTemplate.find(hql).size();

		return count;
	}

}
