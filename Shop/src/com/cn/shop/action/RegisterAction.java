package com.cn.shop.action;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.struts2.ServletActionContext;

import com.cn.shop.common.Constants;
import com.cn.shop.dto.UserDTO;
import com.cn.shop.model.RegistrationToken;
import com.cn.shop.model.User;
import com.cn.shop.service.UserService;
import com.cn.shop.util.EmailAttachmentSender;
import com.cn.shop.util.ProductCode;
import com.cn.shop.util.RegistrationTokenStore;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.ModelDriven;

public class RegisterAction extends ActionSupport implements ModelDriven  {

	private UserDTO userDTO = new UserDTO( );

	private User user = new User( );

	private UserService userService;

	private Map<String, Object> session;

	// 邮件发送器（Spring 注入）
	private EmailAttachmentSender emailSender;

	// 注册令牌存储（Spring 注入）
	private RegistrationTokenStore tokenStore;

	// 从邮件验证链接接收的 token 参数
	private String token;

	// 错误信息，显示在 JSP 上
	private String errorMessage;

	// 验证码相关
	private HttpServletRequest request;
	private HttpServletResponse response;


	// 用户注册
	public String userRegister( )
	{
		String rand = (String) request.getSession().getAttribute("rand");

		System.out.println("验证码: " + rand);

		// 密码校验：不一致或为零
		if ( userDTO.getPassword1() != userDTO.getPassword2()
				|| userDTO.getPassword1() == 0 )
		{
			errorMessage = "密码不一致或为空";
			return "reset";
		}

		// 验证码校验
		if ( userDTO.getRand() == null || !rand.equals(userDTO.getRand()) )
		{
			errorMessage = "验证码错误";
			return "reset";
		}

		// 必填字段校验
		if ( userDTO.getName() == null || userDTO.getName().trim().isEmpty() ||
			 userDTO.getEmail() == null || userDTO.getEmail().trim().isEmpty() )
		{
			errorMessage = "用户名和邮箱不能为空";
			return "reset";
		}

		// 数据库查重：用户名是否已存在
		User existingUser = userService.findByName(userDTO.getName().trim());
		if ( existingUser != null )
		{
			errorMessage = "用户名已存在，请选择其他用户名";
			return "reset";
		}

		// 构建 User 实体
		user.set(userDTO);

		// 生成令牌，存入 TokenStore（不再依赖 session）
		RegistrationToken regToken = tokenStore.generateToken(user);

		// 发送验证邮件
		try {
			emailSender.send(user.getEmail(), regToken.getToken());
		} catch (Exception e) {
			errorMessage = "验证邮件发送失败，请稍后重试";
			tokenStore.removeToken(regToken.getToken());
			return "reset";
		}

		return "verify";
	}

	// 邮件验证确认（用户点击邮件中的链接）
	public String usersave( )
	{
		// 原子消费令牌（一次性使用）
		RegistrationToken regToken = tokenStore.consumeToken(token);

		// 令牌不存在（无效、已消费、或参数缺失）
		if ( regToken == null )
		{
			errorMessage = "验证链接无效或已过期，请重新注册";
			return "error";
		}

		// 令牌已过期
		if ( regToken.isExpired() )
		{
			errorMessage = "验证链接已过期，请重新注册";
			return "error";
		}

		User pendingUser = regToken.getUser();

		// 二次查重：防止注册到验证之间的竞态条件
		User existingUser = userService.findByName(pendingUser.getName());
		if ( existingUser != null )
		{
			errorMessage = "用户名已被注册";
			return "error";
		}

		// 落库
		try {
			userService.add(pendingUser);
		} catch (Exception e) {
			e.printStackTrace();
			errorMessage = "注册失败，请稍后重试";
			return "error";
		}

		return "save";
	}

	public void  code( )
	{
		request = ServletActionContext.getRequest();

		response = ServletActionContext.getResponse();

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

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public RegistrationTokenStore getTokenStore() {
		return tokenStore;
	}

	public void setTokenStore(RegistrationTokenStore tokenStore) {
		this.tokenStore = tokenStore;
	}

	public EmailAttachmentSender getEmailSender() {
		return emailSender;
	}

	public void setEmailSender(EmailAttachmentSender emailSender) {
		this.emailSender = emailSender;
	}

}
