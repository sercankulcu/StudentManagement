<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Sign In</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <h1>Welcome to Student Management</h1>
    <%@ include file="WEB-INF/jspf/messages.jspf" %>
    <form action="StudentManagementServlet" method="post">
        <input type="hidden" name="action" value="signIn">
        <label for="username">Username:</label>
        <input type="text" id="username" name="username" required autofocus>
        <label for="password">Password:</label>
        <input type="password" id="password" name="password" required>
        <button type="submit">Sign In</button>
        <a href="signUp.jsp" class="button">Sign Up</a>
    </form>
</body>
</html>
