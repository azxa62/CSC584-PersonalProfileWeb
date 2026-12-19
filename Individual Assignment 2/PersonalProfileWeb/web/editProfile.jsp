<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Student Profile</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <h1>Profile Management System</h1>
    <h2>Edit Student Profile</h2>
    <p>Update the student details below and click Save Changes.</p>

    <form action="ProfileServlet" method="post">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="id" value="<c:out value='${profile.id}'/>">

        <label for="name">Full Name:</label><br>
        <input type="text" id="name" name="name" value="<c:out value='${profile.name}'/>" required><br><br>

        <label for="studentId">Student ID:</label><br>
        <input type="text" id="studentId" name="studentId" value="<c:out value='${profile.studentId}'/>" required><br><br>

        <label for="program">Program:</label><br>
        <input type="text" id="program" name="program" value="<c:out value='${profile.program}'/>" required><br><br>

        <label for="email">Email Address:</label><br>
        <input type="email" id="email" name="email" value="<c:out value='${profile.email}'/>" required><br><br>

        <label for="hobbies">Hobbies:</label><br>
        <textarea id="hobbies" name="hobbies" rows="3" cols="40" required><c:out value="${profile.hobbies}"/></textarea><br><br>

        <label for="introduction">Short Self-Introduction:</label><br>
        <textarea id="introduction" name="introduction" rows="5" cols="40" required><c:out value="${profile.introduction}"/></textarea><br><br>

        <button type="submit">Save Changes</button>
        <a href="viewProfiles" class="secondary-btn">Cancel</a>
    </form>
</body>
</html>