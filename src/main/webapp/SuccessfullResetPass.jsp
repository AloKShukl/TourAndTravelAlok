<%@ page contentType="text/html;charset=UTF-8" %>
<%
    response.setHeader("Cache-Control", "no-store");

    if (!Boolean.TRUE.equals(
            request.getAttribute("RESET_SUCCESS"))) {

        response.sendRedirect(
            request.getContextPath() + "/Forget.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title>Password Reset Successful</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f5f5f5;
            text-align: center;
            padding: 80px 20px;
        }
        .container {
            background: white;
            max-width: 500px;
            margin: auto;
            padding: 40px;
            border-radius: 12px;
            box-shadow: 0 4px 20px #0002;
        }
        h1 { color: #e67e22; }
        a {
            display: inline-block;
            background: #e67e22;
            color: white;
            padding: 12px 24px;
            text-decoration: none;
            border-radius: 6px;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>Password Changed Successfully</h1>
        <p>You can now login with your new password.</p>
        <a href="Index.jsp">Go to Login</a>
    </div>
</body>
</html>
