
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>OTP-authentication.....</title>
</head>
<body>




    <table width="100%" height="500px" border="2" style="Background-color:yellow">
    <form name=form1 action="ResetPasswordServlet" method="post">
    <tr>
    <td>
    <p>
    <div align="center"><em> Enter OTP :</em>
    <input type="text" name="myotp" inputmode="numeric" pattern="[0-9]{6}" maxlength="6" autocomplete="one-time-code" required>
    <h3>If your account exists, an OTP has been sent.</h3>
    </div>
    </p>
    <p><div align="center">&nbsp;&nbsp;&nbsp;&nbsp;
    <input style="FONT-WEIGHT: bold" type="submit" value="verify">
    &nbsp;&nbsp;&nbsp;<input style="FONT-WEIGHT:bold" type=reset value=Reset>
    </p>
    </div>
    </td>
    </tr>
    </form>
    </table>
</body>
</html>
