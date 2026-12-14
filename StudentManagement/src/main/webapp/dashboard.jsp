<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Dashboard</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <h1>Dashboard</h1>
    <h2>Signed in as <c:out value="${sessionScope.username}"/></h2>
    <%@ include file="WEB-INF/jspf/messages.jspf" %>
    <form action="StudentManagementServlet" method="post">
        <a href="StudentManagementServlet?action=listStudents" class="button">List All Students</a>
        <a href="StudentManagementServlet?action=listTop10Students" class="button">Top 10 Students</a>
        <a href="addStudent.jsp" class="button">Add New Student</a>
        <input type="hidden" name="action" value="logout">
        <button type="submit">Sign Out</button>
    </form>
</body>
</html>
