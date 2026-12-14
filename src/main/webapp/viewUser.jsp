<%!
    private String escapeHtml(Object value) {
        if (value == null) return "";
        return value.toString()
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
%>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>
<div align="center">
             <h1 style="color:red">User Record</h1>
             <h2> User Name     : <%=escapeHtml(request.getAttribute("name"))%></h2>
             <h2> User Email    : <%=escapeHtml(request.getAttribute("email"))%></h2>
             <h2> User Phone    : <%=escapeHtml(request.getAttribute("phone"))%></h2>
             <h2> User Address  : <%=escapeHtml(request.getAttribute("address"))%></h2>

             </div>
</body>
</html>
