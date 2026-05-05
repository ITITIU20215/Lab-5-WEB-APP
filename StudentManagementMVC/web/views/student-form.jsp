<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>
        <c:choose>
            <c:when test="${student.id > 0}">Edit Student</c:when>
            <c:otherwise>Add New Student</c:otherwise>
        </c:choose>
    </title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        .container { max-width: 500px; }
        .form-group { margin-top: 14px; }
        label { display: block; font-weight: bold; margin-bottom: 4px; }
        input[type="text"], input[type="email"] { width: 100%; padding: 8px; box-sizing: border-box; border: 1px solid #ccc; border-radius: 4px; }
        input.input-error { border-color: red; }
        .error { color: red; font-size: 14px; display: block; margin-top: 5px; }
        .btn { padding: 8px 16px; color: white; border: none; cursor: pointer; border-radius: 4px; }
        .btn-submit { background-color: #4CAF50; }
        a { color: #2196F3; }
        .actions { margin-top: 18px; }
    </style>
</head>
<body>
    <div class="container">
        <c:choose>
            <c:when test="${student.id > 0}"><h2>Edit Student</h2></c:when>
            <c:otherwise><h2>Add New Student</h2></c:otherwise>
        </c:choose>

        <form action="student" method="POST">
            <input type="hidden" name="action"
                   value="${student.id > 0 ? 'update' : 'insert'}">

            <c:if test="${student.id > 0}">
                <input type="hidden" name="id" value="${student.id}">
            </c:if>

            <div class="form-group">
                <label for="studentCode">Student Code</label>
                <input type="text" id="studentCode" name="studentCode"
                       value="${student.studentCode}"
                       class="${not empty errorCode ? 'input-error' : ''}"
                       ${student.id > 0 ? 'readonly' : 'required'}>
                <c:if test="${not empty errorCode}">
                    <span class="error">${errorCode}</span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="fullName">Full Name</label>
                <input type="text" id="fullName" name="fullName"
                       value="${student.fullName}"
                       class="${not empty errorName ? 'input-error' : ''}"
                       required>
                <c:if test="${not empty errorName}">
                    <span class="error">${errorName}</span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" name="email"
                       value="${student.email}"
                       class="${not empty errorEmail ? 'input-error' : ''}">
                <c:if test="${not empty errorEmail}">
                    <span class="error">${errorEmail}</span>
                </c:if>
            </div>

            <div class="form-group">
                <label for="major">Major</label>
                <input type="text" id="major" name="major"
                       value="${student.major}"
                       class="${not empty errorMajor ? 'input-error' : ''}"
                       required>
                <c:if test="${not empty errorMajor}">
                    <span class="error">${errorMajor}</span>
                </c:if>
            </div>

            <div class="actions">
                <button type="submit" class="btn btn-submit">
                    <c:choose>
                        <c:when test="${student.id > 0}">Update Student</c:when>
                        <c:otherwise>Add Student</c:otherwise>
                    </c:choose>
                </button>
                &nbsp;
                <a href="student?action=list">Cancel</a>
            </div>
        </form>
    </div>
</body>
</html>
