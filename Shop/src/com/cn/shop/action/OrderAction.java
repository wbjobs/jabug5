package com.cn.shop.action;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.struts2.ServletActionContext;

import com.cn.shop.common.Constants;
import com.cn.shop.model.Cart;
import com.cn.shop.model.Item;
import com.cn.shop.model.Order;
import com.cn.shop.model.User;
import com.cn.shop.service.OrderService;
import com.opensymphony.xwork2.ActionSupport;

public class OrderAction extends ActionSupport {

	private OrderService orderService;

	public OrderService getOrderService() {
		return orderService;
	}

	public void setOrderService(OrderService orderService) {
		this.orderService = orderService;
	}

	private HttpServletRequest request;

	private HttpSession session;

	// Order form entry: only reachable with a logged-in user and a non-empty cart.
	public String index() {
		this.request = ServletActionContext.getRequest();
		this.session = this.request.getSession();

		User user = (User) this.session.getAttribute(Constants.SESSION_USER);
		if (user == null) {
			return "login";
		}

		Cart cart = (Cart) this.session.getAttribute(Constants.SESSION_CART);
		if (cart == null || cart.isEmpty()) {
			return "empty";
		}

		return "order";
	}

	// Place the order. Rejects an illegitimate session and an empty cart, persists a
	// stable snapshot of the cart, clears the cart, then signals a redirect (PRG) to
	// the success page so a browser refresh cannot submit the same order again.
	public String postOrder() {
		this.request = ServletActionContext.getRequest();
		this.session = this.request.getSession();

		User user = (User) this.session.getAttribute(Constants.SESSION_USER);
		if (user == null) {
			return "login";
		}

		Cart cart = (Cart) this.session.getAttribute(Constants.SESSION_CART);
		if (cart == null || cart.isEmpty()) {
			return "empty";
		}

		Order order = new Order();
		order.setUser(user);
		order.setStatus(Constants.ORDER_STATUS_POST);

		// Copy the cart into fresh Item instances owned by this order, so the order is
		// decoupled from the live session cart and clearing the cart below cannot
		// affect the persisted order.
		Map<Long, Item> snapshot = new HashMap<Long, Item>();
		for (Map.Entry<Long, Item> entry : cart.getItems().entrySet()) {
			Item source = entry.getValue();
			Item line = new Item(source.getNumber(), source.getProduct());
			line.setOrder(order);
			snapshot.put(entry.getKey(), line);
		}
		order.setItems(snapshot);

		String orderNum = orderService.generateOrder(order);

		// Remember the number for the success page and empty the cart so the same
		// order cannot be re-submitted on refresh.
		this.session.setAttribute(Constants.SESSION_ORDER_NUMBER, orderNum);
		cart.clear();

		return "success";
	}

	// Idempotent success landing reached via redirect. Reads the order number from the
	// session and exposes it to the view; refreshing only re-runs this read.
	public String success() {
		this.request = ServletActionContext.getRequest();
		this.session = this.request.getSession();

		Object orderNum = this.session.getAttribute(Constants.SESSION_ORDER_NUMBER);
		this.request.setAttribute(Constants.REQ_ORDER_NUMBER, orderNum);

		return "show";
	}

}
