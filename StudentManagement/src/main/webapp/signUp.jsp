<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Sign Up</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <h1>Welcome to Student Management</h1>
    <h2>New User? Sign Up</h2>
    <%@ include file="WEB-INF/jspf/messages.jspf" %>
    <form action="StudentManagementServlet" method="post">
        <input type="hidden" name="action" value="signUp">
        <label for="username">Username:</label>
        <input type="text" id="username" name="username" required autofocus>
        <label for="password">Password (at least 6 characters):</label>
        <input type="password" id="password" name="password" minlength="6" required>
        <button type="submit">Sign Up</button>
        <a href="index.jsp" class="button">Back to Sign In</a>
    </form>
</body>
</html>
