<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<% String context = request.getContextPath(); %>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<title>订单提交成功</title>
</head>
<body>

	<H1 align=center>
		订单生成成功！
	</H1>

	<TABLE cellSpacing=0 cellPadding=0 width=500 align=center border=0>
		<TBODY>
			<TR>
				<TD height=30 align=center>
					订单号：<b>${orderNum}</b>
				</TD>
			</TR>
			<TR>
				<TD height=30 align=center>
					购物车已自动清空，您可以继续购物。
				</TD>
			</TR>
			<TR>
				<TD height=40 align=center>
					<INPUT onclick="javascript:location.href='<%=context %>/from/listaction?method=list'"
						type=button value="继续购物">
				</TD>
			</TR>
		</TBODY>
	</TABLE>

</body>
</html>
