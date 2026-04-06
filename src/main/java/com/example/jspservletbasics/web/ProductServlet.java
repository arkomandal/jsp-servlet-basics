package com.example.jspservletbasics.web;

import com.example.jspservletbasics.dao.ProductDao;
import com.example.jspservletbasics.db.Database;
import com.example.jspservletbasics.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class ProductServlet extends HttpServlet {
    private ProductDao productDao;

    @Override
    public void init() {
        Database.initialize();
        productDao = new ProductDao();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = normalizePath(request.getPathInfo());
        switch (path) {
            case "/new" -> showCreateForm(request, response);
            case "/edit" -> showEditForm(request, response);
            case "/" -> listProducts(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String path = normalizePath(request.getPathInfo());
        switch (path) {
            case "/create" -> createProduct(request, response);
            case "/update" -> updateProduct(request, response);
            case "/delete" -> deleteProduct(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listProducts(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("products", productDao.findAll());
        request.setAttribute("message", request.getParameter("message"));
        request.getRequestDispatcher("/WEB-INF/views/products.jsp").forward(request, response);
    }

    private void showCreateForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("product", new Product());
        request.setAttribute("formAction", request.getContextPath() + "/products/create");
        request.setAttribute("pageTitle", "Add Product");
        request.getRequestDispatcher("/WEB-INF/views/product-form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Optional<Long> id = parseId(request.getParameter("id"));
        if (id.isEmpty()) {
            redirectWithMessage(request, response, "Invalid product id.");
            return;
        }

        Optional<Product> product = productDao.findById(id.get());
        if (product.isEmpty()) {
            redirectWithMessage(request, response, "Product not found.");
            return;
        }

        request.setAttribute("product", product.get());
        request.setAttribute("formAction", request.getContextPath() + "/products/update");
        request.setAttribute("pageTitle", "Edit Product");
        request.getRequestDispatcher("/WEB-INF/views/product-form.jsp").forward(request, response);
    }

    private void createProduct(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ProductFormResult formResult = buildProductFromRequest(request, false);
        if (!formResult.valid()) {
            request.setAttribute("errorMessage", formResult.errorMessage());
            request.setAttribute("product", formResult.product());
            request.setAttribute("formAction", request.getContextPath() + "/products/create");
            request.setAttribute("pageTitle", "Add Product");
            request.getRequestDispatcher("/WEB-INF/views/product-form.jsp").forward(request, response);
            return;
        }

        productDao.create(formResult.product());
        redirectWithMessage(request, response, "Product created successfully.");
    }

    private void updateProduct(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ProductFormResult formResult = buildProductFromRequest(request, true);
        if (!formResult.valid()) {
            request.setAttribute("errorMessage", formResult.errorMessage());
            request.setAttribute("product", formResult.product());
            request.setAttribute("formAction", request.getContextPath() + "/products/update");
            request.setAttribute("pageTitle", "Edit Product");
            request.getRequestDispatcher("/WEB-INF/views/product-form.jsp").forward(request, response);
            return;
        }

        boolean updated = productDao.update(formResult.product());
        if (!updated) {
            redirectWithMessage(request, response, "Product not found for update.");
            return;
        }

        redirectWithMessage(request, response, "Product updated successfully.");
    }

    private void deleteProduct(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Optional<Long> id = parseId(request.getParameter("id"));
        if (id.isEmpty()) {
            redirectWithMessage(request, response, "Invalid product id.");
            return;
        }

        boolean deleted = productDao.deleteById(id.get());
        redirectWithMessage(request, response, deleted ? "Product deleted successfully." : "Product not found for deletion.");
    }

    private ProductFormResult buildProductFromRequest(HttpServletRequest request, boolean requireId) {
        Product product = new Product();
        product.setName(trimToEmpty(request.getParameter("name")));
        product.setCategory(trimToEmpty(request.getParameter("category")));

        if (requireId) {
            Optional<Long> id = parseId(request.getParameter("id"));
            if (id.isEmpty()) {
                return new ProductFormResult(false, "A valid product id is required.", product);
            }
            product.setId(id.get());
        }

        if (product.getName().isBlank()) {
            return new ProductFormResult(false, "Product name is required.", product);
        }

        String priceValue = trimToEmpty(request.getParameter("price"));
        if (priceValue.isBlank()) {
            return new ProductFormResult(false, "Price is required.", product);
        }

        try {
            BigDecimal price = new BigDecimal(priceValue);
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                return new ProductFormResult(false, "Price must be zero or greater.", product);
            }
            product.setPrice(price);
        } catch (NumberFormatException exception) {
            return new ProductFormResult(false, "Price must be a valid number.", product);
        }

        return new ProductFormResult(true, null, product);
    }

    private Optional<Long> parseId(String rawId) {
        if (rawId == null || rawId.isBlank()) {
            return Optional.empty();
        }

        try {
            return Optional.of(Long.parseLong(rawId));
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + "/products?message=" + encodedMessage);
    }

    private String normalizePath(String pathInfo) {
        if (pathInfo == null || pathInfo.isBlank()) {
            return "/";
        }
        return pathInfo;
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private record ProductFormResult(boolean valid, String errorMessage, Product product) {
    }
}

