<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>All Student Profiles</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <h1>Profile Management System</h1>
    <h2>All Registered Student Profiles</h2>
    <p>Search by name or student ID, filter by program, or manage saved records.</p>

    <div class="table-card">
        <c:if test="${param.status eq 'updated'}">
            <div class="alert-success">Profile successfully updated!</div>
        </c:if>

        <form action="viewProfiles" method="get" class="search-form">
            <input type="text" name="keyword"
                   value="<c:out value='${keyword}'/>"
                   placeholder="Search by Name or Student ID...">

            <select name="programFilter">
                <option value="">All Programs</option>
                <c:forEach var="prog" items="${programList}">
                    <c:choose>
                        <c:when test="${prog eq programFilter}">
                            <option value="<c:out value='${prog}'/>" selected>
                                <c:out value="${prog}"/>
                            </option>
                        </c:when>
                        <c:otherwise>
                            <option value="<c:out value='${prog}'/>">
                                <c:out value="${prog}"/>
                            </option>
                        </c:otherwise>
                    </c:choose>
                </c:forEach>
            </select>

            <button type="submit">Search</button>
            <a href="viewProfiles" class="reset-link">Reset</a>
            <a href="index.html" class="add-link">+ Add New Profile</a>
        </form>

        <c:choose>
            <c:when test="${empty profileList}">
                <p class="empty-msg">No student profiles found.</p>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="profile-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Student ID</th>
                                <th>Full Name</th>
                                <th>Program</th>
                                <th>Email</th>
                                <th>Hobbies</th>
                                <th>Self-Introduction</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="p" items="${profileList}" varStatus="loop">
                                <tr>
                                    <td>${loop.count}</td>
                                    <td><c:out value="${p.studentId}"/></td>
                                    <td><c:out value="${p.name}"/></td>
                                    <td><c:out value="${p.program}"/></td>
                                    <td><c:out value="${p.email}"/></td>
                                    <td><c:out value="${p.hobbies}"/></td>
                                    <td><c:out value="${p.introduction}"/></td>
                                    <td>
                                        <div class="action-buttons">
                                            <a href="viewProfiles?action=edit&amp;id=${p.id}"
                                               class="edit-btn">
                                                Edit
                                            </a>
                                            <a href="viewProfiles?action=delete&amp;id=${p.id}"
                                               class="delete-btn"
                                               onclick="return confirm('Are you sure you want to delete this profile?');">
                                                Delete
                                            </a>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</body>
</html>