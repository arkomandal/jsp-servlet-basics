<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${pageTitle}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/styles.css">
</head>
<body>
<div class="container form-page">
    <div class="page-header">
        <div>
            <h1>${pageTitle}</h1>
            <p>Use this form to create or update a product record through the servlet.</p>
        </div>
        <a class="button secondary" href="${pageContext.request.contextPath}/products">Back to List</a>
    </div>

    <div class="card form-card">
        <c:if test="${not empty errorMessage}">
            <div class="alert error">${errorMessage}</div>
        </c:if>

        <form action="${formAction}" method="post" class="product-form">
            <c:if test="${not empty product.id}">
                <input type="hidden" name="id" value="${product.id}">
            </c:if>

            <label for="name">Product Name</label>
            <input id="name" name="name" type="text" value="${product.name}" required>

            <label for="category">Category</label>
            <input id="category" name="category" type="text" value="${product.category}" placeholder="Optional">

            <label for="price">Price</label>
            <input id="price" name="price" type="number" value="${product.price}" min="0" step="0.01" required>

            <div class="form-actions">
                <button class="button primary" type="submit">Save Product</button>
                <a class="button secondary" href="${pageContext.request.contextPath}/products">Cancel</a>
            </div>
        </form>
    </div>
</div>
</body>
</html>

