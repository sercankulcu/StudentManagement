<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Update Student</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <h1>Update Student <c:out value="${param.studentNumber}"/></h1>
    <%@ include file="WEB-INF/jspf/messages.jspf" %>
    <form action="StudentManagementServlet" method="post">
        <input type="hidden" name="action" value="updateStudent">
        <input type="hidden" name="studentNumber" value="${fn:escapeXml(param.studentNumber)}">
        <label for="name">Name:</label>
        <input type="text" id="name" name="name" value="${fn:escapeXml(param.name)}" required>
        <label for="surname">Surname:</label>
        <input type="text" id="surname" name="surname" value="${fn:escapeXml(param.surname)}" required>
        <label for="score">Score (0-100):</label>
        <input type="number" id="score" name="score" min="0" max="100" step="0.1" value="${fn:escapeXml(param.score)}" required>
        <button type="submit">Update</button>
        <a href="StudentManagementServlet?action=listStudents" class="button">Back to Students</a>
    </form>
</body>
</html>
