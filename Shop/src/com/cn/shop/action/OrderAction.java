package com.cn.shop.action;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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

	private static final String SESSION_ORDER_TOKEN = "orderToken";

	private OrderService orderService;

	public OrderService getOrderService() {
		return orderService;
	}

	public void setOrderService(OrderService orderService) {
		this.orderService = orderService;
	}

	private HttpServletRequest request;

	private HttpSession session;


	// order_index: show order confirmation page
	public String index() {
		this.request = ServletActionContext.getRequest();
		this.session = this.request.getSession();

		// 1. must be logged in
		User user = (User) this.session.getAttribute(Constants.SESSION_USER);
		if (user == null) {
			return "login";
		}

		// 2. cart must exist and not be empty
		Cart cart = (Cart) this.session.getAttribute(Constants.SESSION_CART);
		if (cart == null || cart.isEmpty()) {
			return "cart";
		}

		// 3. generate idempotency token, store in session and pass to JSP
		String token = UUID.randomUUID().toString();
		this.session.setAttribute(SESSION_ORDER_TOKEN, token);
		this.request.setAttribute(SESSION_ORDER_TOKEN, token);

		return "order";
	}

	// cart_post: submit order
	public String postOrder() {
		this.request = ServletActionContext.getRequest();
		this.session = this.request.getSession();

		// 1. must be logged in
		User user = (User) this.session.getAttribute(Constants.SESSION_USER);
		if (user == null) {
			return "login";
		}

		// 2. idempotency token check (prevents refresh/duplicate submissions)
		String submittedToken = this.request.getParameter(SESSION_ORDER_TOKEN);
		String sessionToken = (String) this.session.getAttribute(SESSION_ORDER_TOKEN);
		if (submittedToken == null || sessionToken == null
				|| !sessionToken.equals(submittedToken)) {
			return "error";
		}
		// invalidate token immediately so a second POST with the same token is rejected
		this.session.removeAttribute(SESSION_ORDER_TOKEN);

		// 3. cart must exist and not be empty
		Cart cart = (Cart) this.session.getAttribute(Constants.SESSION_CART);
		if (cart == null || cart.isEmpty()) {
			return "cart";
		}

		// 4. build order with item snapshots (deep copy, freeze current price)
		Order order = new Order();
		order.setUser(user);

		Map<Long, Item> snapshotItems = new HashMap<Long, Item>();
		for (Map.Entry<Long, Item> entry : cart.getItems().entrySet()) {
			Item cartItem = entry.getValue();
			Item snapshotItem = new Item(cartItem.getNumber(), cartItem.getProduct());
			// freeze the price at order time; Item.getCost() returns stored cost when set
			snapshotItem.setCost(cartItem.getCost());
			snapshotItems.put(entry.getKey(), snapshotItem);
		}
		order.setItems(snapshotItems);
		order.setStatus(Constants.ORDER_STATUS_POST);

		// 5. persist order
		String orderNum = orderService.generateOrder(order);

		// 6. clear cart from session so old items cannot be re-submitted
		this.session.removeAttribute(Constants.SESSION_CART);

		this.request.setAttribute(Constants.REQ_ORDER_NUMBER, orderNum);

		return "success";
	}

}
