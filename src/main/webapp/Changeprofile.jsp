<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Update Profile Picture</title>

<style>
body {
    font-family: Arial, sans-serif;
    background: #f4f6f9;
    padding: 30px;
}
.container {
    max-width: 450px;
    margin: 50px auto;
    background: white;
    padding: 30px;
    border-radius: 12px;
    text-align: center;
    box-shadow: 0 4px 20px rgba(0,0,0,.1);
}
.avatar {
    width: 120px;
    height: 120px;
    border-radius: 50%;
    object-fit: cover;
}
input[type=file] {
    max-width: 100%;
    margin: 20px 0;
}
button {
    background: #198754;
    color: white;
    border: none;
    padding: 12px 24px;
    border-radius: 6px;
    cursor: pointer;
}
a {
    display: block;
    margin-top: 20px;
    color: #2563eb;
}
</style>
</head>

<body>

<div class="container">

    <h2>Update Profile Picture</h2>

    <img class="avatar"
         src="ProfileImageServlet"
         alt="Profile Picture">

    <form action="ProfileUpdateServlet"
          method="post"
          enctype="multipart/form-data">

        <input type="hidden" name="csrfToken"
               value="<%=session.getAttribute("CSRF_TOKEN")%>">

        <input type="file"
               name="image"
               accept="image/jpeg,image/png"
               required>

        <p>JPEG or PNG - Maximum 2 MB</p>

        <button type="submit">Upload Image</button>

    </form>

    <a href="Profile.jsp">Back to Profile</a>

</div>

</body>
</html>
