<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Top 10 Students</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <h1>Top 10 Students</h1>
    <table>
        <tr>
            <th>Rank</th>
            <th>Student Number</th>
            <th>Name</th>
            <th>Surname</th>
            <th>Score</th>
        </tr>
        <c:forEach var="student" items="${topStudents}" varStatus="row">
            <tr>
                <td>${row.count}</td>
                <td><c:out value="${student.studentNumber}"/></td>
                <td><c:out value="${student.name}"/></td>
                <td><c:out value="${student.surname}"/></td>
                <td><c:out value="${student.score}"/></td>
            </tr>
        </c:forEach>
    </table>
    <c:if test="${empty topStudents}"><p class="message">No students yet.</p></c:if>
    <p class="center"><a href="dashboard.jsp" class="button">Back to Dashboard</a></p>
</body>
</html>
