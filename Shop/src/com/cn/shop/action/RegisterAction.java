package com.cn.shop.action;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.struts2.ServletActionContext;

import com.cn.shop.dto.UserDTO;
import com.cn.shop.model.User;
import com.cn.shop.service.UserService;
import com.cn.shop.util.EmailAttachmentSender;
import com.cn.shop.util.PendingRegistration;
import com.cn.shop.util.ProductCode;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.ModelDriven;

public class RegisterAction extends ActionSupport implements ModelDriven {

	// how long the email confirmation link stays valid
	private static final long TOKEN_TTL_MILLIS = 30 * 60 * 1000L;

	private UserDTO userDTO = new UserDTO();

	private UserService userService;

	private EmailAttachmentSender emailSender = new EmailAttachmentSender();

	/*
	 * Step 1: the visitor submits the registration form.
	 *
	 * We validate the captcha, the passwords and the required fields, then make
	 * sure the account does not already exist. Nothing is written to the user
	 * table yet: the pending user is held under a one time token and a
	 * confirmation link carrying that token is emailed. The token lives in
	 * application scope (not the HTTP session), so the link can be completed
	 * later from any browser even after this session has expired.
	 */
	public String userRegister() {

		HttpServletRequest request = ServletActionContext.getRequest();
		HttpSession httpSession = request.getSession();

		String rand = (String) httpSession.getAttribute("rand");

		// captcha must match the value generated for this session
		if (rand == null || userDTO.getRand() == null || !rand.equals(userDTO.getRand())) {
			addActionError("Verification code is incorrect or has expired. Please try again.");
			return "reset";
		}

		// password must be entered and the two fields must match
		if (userDTO.getPassword1() == 0) {
			addActionError("Please enter a password.");
			return "reset";
		}
		if (userDTO.getPassword1() != userDTO.getPassword2()) {
			addActionError("The two passwords do not match.");
			return "reset";
		}

		// username and email are required
		String name = userDTO.getName();
		String email = userDTO.getEmail();
		if (name == null || name.trim().length() == 0 || email == null || email.trim().length() == 0) {
			addActionError("Please fill in both the username and the email address.");
			return "reset";
		}

		// reject duplicates up front; only confirmed users are ever persisted
		if (userService.findByName(name) != null) {
			addActionError("This username is already registered.");
			return "reset";
		}
		if (userService.findByEmail(email) != null) {
			addActionError("This email address is already registered.");
			return "reset";
		}

		// hold the pending user under a one time token (not in the session)
		User pending = new User();
		pending.set(userDTO);

		String token = PendingRegistration.put(pending, TOKEN_TTL_MILLIS);

		// email the confirmation link; it works from any browser or session
		emailSender.send(pending.getEmail(), token);

		return "verify";
	}

	/*
	 * Step 2: the visitor clicks the link in the confirmation email.
	 *
	 * The token comes straight from the request parameter, so this works in a
	 * brand new session. If the token is unknown, already used or expired we
	 * return the visitor to the registration page with a message instead of
	 * failing. The duplicate check is repeated right before the real insert so
	 * that this is the only point at which a row is written to the user table.
	 */
	public String usersave() {

		String code = ServletActionContext.getRequest().getParameter("code");

		User pending = PendingRegistration.take(code);

		if (pending == null) {
			addActionError("This confirmation link is invalid or has expired. Please register again.");
			return "reset";
		}

		// guard against a duplicate slipping in during the confirmation window
		if (userService.findByName(pending.getName()) != null
				|| userService.findByEmail(pending.getEmail()) != null) {
			addActionError("This account has already been registered. Please log in.");
			return "reset";
		}

		userService.add(pending);

		return "save";
	}

	public void code() {
		HttpServletRequest request = ServletActionContext.getRequest();

		HttpServletResponse response = ServletActionContext.getResponse();

		ProductCode.productCode(request, response);
	}

	@Override
	public Object getModel() {
		return userDTO;
	}

	public UserService getUserService() {
		return userService;
	}

	public void setUserService(UserService userService) {
		this.userService = userService;
	}

}
