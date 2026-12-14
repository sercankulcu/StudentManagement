<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Add Student</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <h1>Add New Student</h1>
    <%@ include file="WEB-INF/jspf/messages.jspf" %>
    <form action="StudentManagementServlet" method="post">
        <input type="hidden" name="action" value="addStudent">

        <label for="studentNumber">Student Number:</label>
        <input type="number" id="studentNumber" name="studentNumber" min="1" required>

        <label for="name">Name:</label>
        <input type="text" id="name" name="name" required>

        <label for="surname">Surname:</label>
        <input type="text" id="surname" name="surname" required>

        <label for="score">Score (0-100):</label>
        <input type="number" id="score" name="score" min="0" max="100" step="0.1" required>

        <button type="submit">Add Student</button>
        <a href="dashboard.jsp" class="button">Back to Dashboard</a>
    </form>
</body>
</html>
