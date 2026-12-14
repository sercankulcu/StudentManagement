<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Students</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
    <h1>All Students</h1>
    <table>
        <tr>
            <th>Student Number</th>
            <th>Name</th>
            <th>Surname</th>
            <th>Score</th>
            <th>Actions</th>
        </tr>
        <c:forEach var="student" items="${students}">
            <tr>
                <td><c:out value="${student.studentNumber}"/></td>
                <td><c:out value="${student.name}"/></td>
                <td><c:out value="${student.surname}"/></td>
                <td><c:out value="${student.score}"/></td>
                <td>
                    <form action="StudentManagementServlet" method="post"
                          onsubmit="return confirm('Delete this student?');">
                        <input type="hidden" name="action" value="deleteStudent">
                        <input type="hidden" name="studentNumber" value="${fn:escapeXml(student.studentNumber)}">
                        <button type="submit">Delete</button>
                    </form>
                    <form action="updateStudent.jsp" method="get">
                        <input type="hidden" name="studentNumber" value="${fn:escapeXml(student.studentNumber)}">
                        <input type="hidden" name="name" value="${fn:escapeXml(student.name)}">
                        <input type="hidden" name="surname" value="${fn:escapeXml(student.surname)}">
                        <input type="hidden" name="score" value="${student.score}">
                        <button type="submit">Update</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>
    <c:if test="${empty students}"><p class="message">No students yet.</p></c:if>
    <p class="center"><a href="dashboard.jsp" class="button">Back to Dashboard</a></p>
</body>
</html>
