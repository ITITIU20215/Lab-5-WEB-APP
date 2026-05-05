<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Student List</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        table { border-collapse: collapse; width: 100%; }
        th, td { border: 1px solid #ccc; padding: 8px 12px; text-align: left; }
        th { background-color: #4CAF50; color: white; }
        tr:nth-child(even) { background-color: #f2f2f2; }
        .btn { padding: 6px 12px; text-decoration: none; border-radius: 4px; color: white; }
        .btn-edit { background-color: #2196F3; }
        .btn-delete { background-color: #f44336; }
        .btn-add { background-color: #4CAF50; display: inline-block; margin-bottom: 12px; }
        .success { background-color: #dff0d8; color: #3c763d; padding: 8px; margin-bottom: 10px; border-radius: 4px; }
        .error   { background-color: #f2dede; color: #a94442; padding: 8px; margin-bottom: 10px; border-radius: 4px; }
        .search-box { display: flex; align-items: center; gap: 8px; margin-bottom: 14px; padding: 10px; background: #f5f5f5; border-radius: 6px; border: 1px solid #ddd; }
        .search-box input[type="text"] { padding: 7px 10px; width: 260px; border: 1px solid #ccc; border-radius: 4px; }
        .btn-search { background-color: #607D8B; padding: 7px 14px; }
        .btn-clear  { background-color: #9E9E9E; padding: 7px 14px; }
        .search-info { color: #555; margin-bottom: 10px; font-style: italic; }
        .filter-box { display: flex; align-items: center; gap: 8px; margin-bottom: 14px; padding: 10px; background: #e8f4f8; border-radius: 6px; border: 1px solid #b0d0e0; }
        .filter-box select { padding: 7px 10px; border: 1px solid #ccc; border-radius: 4px; }
        .btn-filter { background-color: #1976D2; padding: 7px 14px; }
        .btn-clear-filter { background-color: #9E9E9E; padding: 7px 14px; }
        th a { color: white; text-decoration: none; display: block; }
        th a:hover { text-decoration: underline; }
        .sort-indicator { font-size: 11px; }
        .pagination { margin: 16px 0; text-align: center; }
        .pagination a, .pagination strong {
            display: inline-block; padding: 6px 12px; margin: 0 3px;
            border: 1px solid #ddd; border-radius: 4px; text-decoration: none; color: #333;
        }
        .pagination strong { background-color: #4CAF50; color: white; border-color: #4CAF50; }
        .pagination a:hover { background-color: #eee; }
        .pagination .disabled { color: #aaa; border-color: #eee; pointer-events: none; }
        .page-info { text-align: center; color: #555; font-size: 13px; margin-bottom: 6px; }
    </style>
</head>
<body>
    <h1>My Student Management (MVC)</h1>

    <c:if test="${not empty param.message}">
        <div class="success">${param.message}</div>
    </c:if>

    <c:if test="${not empty param.error}">
        <div class="error">${param.error}</div>
    </c:if>

    <div class="search-box">
        <form action="student" method="get">
            <input type="hidden" name="action" value="search">
            <input type="text" name="keyword" value="${keyword}"
                   placeholder="Search by name, code or email...">
            <button type="submit" class="btn btn-search">&#128269; Search</button>
            <c:if test="${not empty keyword}">
                <a href="student?action=list" class="btn btn-clear">Show All</a>
            </c:if>
        </form>
    </div>

    <c:if test="${not empty keyword}">
        <div class="search-info">Search results for: <strong>${keyword}</strong></div>
    </c:if>

    <div class="filter-box">
        <form action="student" method="get">
            <input type="hidden" name="action" value="filter">
            <input type="hidden" name="sortBy" value="${sortBy}">
            <input type="hidden" name="order"  value="${order}">
            <label>Filter by Major:</label>
            <select name="major">
                <option value="">All Majors</option>
                <option value="Computer Science"      ${selectedMajor == 'Computer Science'      ? 'selected' : ''}>Computer Science</option>
                <option value="Information Technology"${selectedMajor == 'Information Technology'? 'selected' : ''}>Information Technology</option>
                <option value="Software Engineering"  ${selectedMajor == 'Software Engineering'  ? 'selected' : ''}>Software Engineering</option>
                <option value="Business Administration"${selectedMajor == 'Business Administration'? 'selected' : ''}>Business Administration</option>
            </select>
            <button type="submit" class="btn btn-filter">Apply Filter</button>
            <c:if test="${not empty selectedMajor}">
                <a href="student?action=list" class="btn btn-clear-filter">Clear Filter</a>
            </c:if>
        </form>
    </div>

    <a href="student?action=new" class="btn btn-add">+ Add New Student</a>

    <table>
        <thead>
            <tr>
                <th><a href="student?action=sort&sortBy=id&order=${sortBy == 'id' && order == 'asc' ? 'desc' : 'asc'}&selectedMajor=${selectedMajor}">
                    ID <c:if test="${sortBy == 'id'}"><span class="sort-indicator">${order == 'asc' ? '▲' : '▼'}</span></c:if></a></th>
                <th><a href="student?action=sort&sortBy=student_code&order=${sortBy == 'student_code' && order == 'asc' ? 'desc' : 'asc'}&selectedMajor=${selectedMajor}">
                    Code <c:if test="${sortBy == 'student_code'}"><span class="sort-indicator">${order == 'asc' ? '▲' : '▼'}</span></c:if></a></th>
                <th><a href="student?action=sort&sortBy=full_name&order=${sortBy == 'full_name' && order == 'asc' ? 'desc' : 'asc'}&selectedMajor=${selectedMajor}">
                    Name <c:if test="${sortBy == 'full_name'}"><span class="sort-indicator">${order == 'asc' ? '▲' : '▼'}</span></c:if></a></th>
                <th><a href="student?action=sort&sortBy=email&order=${sortBy == 'email' && order == 'asc' ? 'desc' : 'asc'}&selectedMajor=${selectedMajor}">
                    Email <c:if test="${sortBy == 'email'}"><span class="sort-indicator">${order == 'asc' ? '▲' : '▼'}</span></c:if></a></th>
                <th><a href="student?action=sort&sortBy=major&order=${sortBy == 'major' && order == 'asc' ? 'desc' : 'asc'}&selectedMajor=${selectedMajor}">
                    Major <c:if test="${sortBy == 'major'}"><span class="sort-indicator">${order == 'asc' ? '▲' : '▼'}</span></c:if></a></th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="student" items="${studentList}">
                <tr>
                    <td>${student.id}</td>
                    <td>${student.studentCode}</td>
                    <td>${student.fullName}</td>
                    <td>${student.email}</td>
                    <td>${student.major}</td>
                    <td>
                        <a href="student?action=edit&id=${student.id}" class="btn btn-edit">Edit</a>
                        <a href="student?action=delete&id=${student.id}" class="btn btn-delete"
                           onclick="return confirm('Delete this student?')">Delete</a>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty studentList}">
                <tr>
                    <td colspan="6">No students found</td>
                </tr>
            </c:if>
        </tbody>
    </table>

    <c:if test="${totalPages > 0}">
        <div class="page-info">
            Showing ${recordStart}-${recordEnd} of ${totalRecords} records
        </div>

        <div class="pagination">
            <%-- First button --%>
            <c:choose>
                <c:when test="${currentPage > 1}">
                    <a href="student?action=list&page=1">&laquo; First</a>
                </c:when>
                <c:otherwise><span class="disabled">&laquo; First</span></c:otherwise>
            </c:choose>

            <%-- Previous button --%>
            <c:choose>
                <c:when test="${currentPage > 1}">
                    <a href="student?action=list&page=${currentPage - 1}">&lsaquo; Previous</a>
                </c:when>
                <c:otherwise><span class="disabled">&lsaquo; Previous</span></c:otherwise>
            </c:choose>

            <%-- Page number window --%>
            <c:forEach begin="${startPage}" end="${endPage}" var="i">
                <c:choose>
                    <c:when test="${i == currentPage}">
                        <strong>${i}</strong>
                    </c:when>
                    <c:otherwise>
                        <a href="student?action=list&page=${i}">${i}</a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>

            <%-- Next button --%>
            <c:choose>
                <c:when test="${currentPage < totalPages}">
                    <a href="student?action=list&page=${currentPage + 1}">Next &rsaquo;</a>
                </c:when>
                <c:otherwise><span class="disabled">Next &rsaquo;</span></c:otherwise>
            </c:choose>

            <%-- Last button --%>
            <c:choose>
                <c:when test="${currentPage < totalPages}">
                    <a href="student?action=list&page=${totalPages}">Last &raquo;</a>
                </c:when>
                <c:otherwise><span class="disabled">Last &raquo;</span></c:otherwise>
            </c:choose>
        </div>

        <p style="text-align:center; color:#555; font-size:13px;">
            Page ${currentPage} of ${totalPages}
        </p>
    </c:if>
</body>
</html>
