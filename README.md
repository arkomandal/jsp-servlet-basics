# JSP Servlet Basics CRUD Demo

This project has been converted into a small CRUD web application that shows how **JSP**, **Servlets**, and an **H2 database** work together.

## What it demonstrates

- **Servlets** handle routing, form submission, validation, and redirects
- **JSP pages** render the product list and the create/edit form
- **H2** stores product data using plain JDBC
- **Embedded Tomcat** makes the project easy to run locally without installing a separate servlet container

## Tech stack

- Java 17
- Maven
- Jakarta Servlet / JSP
- Embedded Tomcat 10
- H2 Database
- JSTL

## Project structure

```text
src/main/java/com/example/jspservletbasics/
├── Main.java                 # Starts embedded Tomcat
├── dao/ProductDao.java       # JDBC CRUD operations
├── db/Database.java          # H2 connection + schema/data initialization
├── model/Product.java        # Product model
└── web/
    ├── HomeServlet.java      # Redirects / to /products
    └── ProductServlet.java   # Handles list/create/edit/update/delete

src/main/resources/
└── schema.sql                # Product table schema

src/main/webapp/
├── assets/styles.css         # Basic styling
└── WEB-INF/
    ├── web.xml               # Servlet mappings
    └── views/
        ├── product-form.jsp  # Create/update form
        └── products.jsp      # List page
```

## Run the project

Compile and start the app:

```bash
cd /Users/arkomandal/Projects/JspServletBasics
mvn compile exec:java
```

Then open:

```text
http://localhost:8080
```

## Optional: use a custom port

```bash
cd /Users/arkomandal/Projects/JspServletBasics
mvn compile exec:java -Dapp.port=9090
```

## CRUD routes

- `GET /products` - list all products
- `GET /products/new` - show create form
- `POST /products/create` - create a product
- `GET /products/edit?id=1` - show edit form
- `POST /products/update` - update a product
- `POST /products/delete` - delete a product

## Database notes

- The H2 database is file-backed and stored under the project's `data/` directory.
- A few sample products are inserted automatically on first startup.

## Build only

```bash
cd /Users/arkomandal/Projects/JspServletBasics
mvn package
```

