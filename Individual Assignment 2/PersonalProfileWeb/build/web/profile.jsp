<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Personal Profile</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <h1>Personal Profile Web Application</h1>
    <h2>My Personal Profile</h2>
    <p>Here is your submitted personal information.</p>

    <div class="profile-card">
        <c:if test="${not empty statusMessage}">
            <div class="alert-success">
                <c:out value="${statusMessage}"/>
            </div>
        </c:if>

        <h3>Student Profile Details</h3>

        <div class="profile-item">
            <strong>Full Name</strong>
            <p><c:out value="${profile.name}"/></p>
        </div>

        <div class="profile-item">
            <strong>Student ID</strong>
            <p><c:out value="${profile.studentId}"/></p>
        </div>

        <div class="profile-item">
            <strong>Program</strong>
            <p><c:out value="${profile.program}"/></p>
        </div>

        <div class="profile-item">
            <strong>Email Address</strong>
            <p><c:out value="${profile.email}"/></p>
        </div>

        <div class="profile-item">
            <strong>Hobbies</strong>
            <p><c:out value="${profile.hobbies}"/></p>
        </div>

        <div class="profile-item">
            <strong>Short Self-Introduction</strong>
            <p><c:out value="${profile.introduction}"/></p>
        </div>

        <div class="action-links">
            <a href="viewProfiles" class="back-btn">View All Profiles</a>
            <a href="index.html" class="secondary-btn">Add Another Profile</a>
        </div>
    </div>
</body>
</html>