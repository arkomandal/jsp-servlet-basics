<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Product Catalog</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/styles.css">
</head>
<body>
<div class="container">
    <div class="page-header">
        <div>
            <h1>JSP + Servlet + H2 CRUD Demo</h1>
            <p>Products are fetched and mutated through a servlet, rendered with JSP, and persisted in H2.</p>
        </div>
        <a class="button primary" href="${pageContext.request.contextPath}/products/new">Add Product</a>
    </div>

    <c:if test="${not empty message}">
        <div class="alert success">${message}</div>
    </c:if>

    <div class="card">
        <c:choose>
            <c:when test="${empty products}">
                <p class="empty-state">No products found. Add your first product to see the CRUD flow.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Category</th>
                        <th>Price</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${products}" var="product">
                        <tr>
                            <td>${product.id}</td>
                            <td>${product.name}</td>
                            <td>${product.category}</td>
                            <td>$${product.price}</td>
                            <td class="actions">
                                <a class="button secondary" href="${pageContext.request.contextPath}/products/edit?id=${product.id}">Edit</a>
                                <form action="${pageContext.request.contextPath}/products/delete" method="post">
                                    <input type="hidden" name="id" value="${product.id}">
                                    <button class="button danger" type="submit" onclick="return confirm('Delete this product?');">Delete</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</div>
</body>
</html>

