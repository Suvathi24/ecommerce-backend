# E-Commerce Backend Application

## Project Overview

The E-Commerce Backend Application is a RESTful web service developed using Java and Spring Boot. It provides APIs to manage products, categories, and users.

The application supports product and category management, user registration and login, and role-based access control using Spring Security and JWT authentication.

It uses MySQL as the database and Spring Data JPA for database operations.

This project demonstrates backend development concepts such as REST API development, CRUD operations, exception handling, validation, authentication, authorization, and unit testing.


## Technology Stack

The following technologies and tools were used to develop this project:

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming language |
| Spring Boot 3.5.5 | Application development framework |
| Spring Web | REST API development |
| Spring Data JPA | Database interaction and ORM |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| MySQL 5.7 | Relational database |
| Hibernate | ORM implementation |
| Maven | Dependency management and build tool |
| JUnit 5 | Unit testing |
| Mockito | Mocking dependencies during unit testing |
| Postman | Manual API testing |
| Swagger / OpenAPI | API documentation |
| IntelliJ IDEA | Development environment |
| Git | Version control |


## Key Features

### 1. Product Management
- Create new products.
- Retrieve all products.
- Retrieve product details by ID.
- Update existing products.
- Delete products.
- Search products by name.
- Filter products based on minimum and maximum price.
- Retrieve products using pagination and sorting.
- Filter products by category.

### 2. Category Management
- Create new categories.
- Retrieve all categories.
- Retrieve category details by ID.
- Update existing categories.
- Delete categories.
- Validate category input data.

### 3. User Management
- Register new users.
- Authenticate users using email and password.
- Securely hash passwords using BCrypt before storing them in the database.

### 4. Authentication and Authorization
- Implement JWT-based authentication.
- Generate JWT tokens after successful login.
- Validate JWT tokens for protected endpoints.
- Implement role-based access control.
- Restrict selected operations to ADMIN users.

### 5. Exception Handling and Validation
- Implement centralized exception handling.
- Handle resource-not-found exceptions.
- Handle duplicate email registration.
- Handle invalid login credentials.
- Validate incoming request data.

### 6. Testing
- Perform unit testing using JUnit 5 and Mockito.
- Test service-layer business logic.
- Perform manual API testing using Postman.


## Project Structure

```text
src
 ├── main
 │    ├── java
 │    │    └── com.ecommerce
 │    │         ├── config
 │    │         ├── controller
 │    │         ├── dto
 │    │         ├── entity
 │    │         ├── exception
 │    │         ├── repository
 │    │         ├── security
 │    │         ├── service
 │    │         └── EcommerceApplication.java
 │    │
 │    └── resources
 │         └── application.properties
 │
 └── test
      └── java
           └── com.ecommerce
                └── service
```


## API Documentation

### 1. Product APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/products` | Retrieve all products |
| GET | `/products/{id}` | Retrieve product by ID |
| POST | `/products` | Create a new product |
| PUT | `/products/{id}` | Update an existing product |
| DELETE | `/products/{id}` | Delete a product |
| GET | `/products/search?name={name}` | Search products by name |
| GET | `/products/filter?minPrice={min}&maxPrice={max}` | Filter products by price range |
| GET | `/products/list` | Retrieve products with pagination, sorting and optional filters |
| GET | `/products/category/{categoryId}` | Retrieve products by category |

**Pagination Parameters:**
- `page` – Page number (default: 0).
- `size` – Number of records per page (default: 2).
- `sortBy` – Field used for sorting (default: id).
- `name` – Optional product name.
- `minPrice` – Optional minimum price.
- `maxPrice` – Optional maximum price.

### 2. Category APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/categories` | Retrieve all categories |
| GET | `/categories/{id}` | Retrieve category by ID |
| POST | `/categories` | Create a new category |
| PUT | `/categories/{id}` | Update an existing category |
| DELETE | `/categories/{id}` | Delete a category |


### 3. Authentication APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register a new user |
| POST | `/auth/login` | Authenticate an existing user and generate a JWT token |

### API Security

- JWT authentication is implemented using Spring Security.
- Protected endpoints require a valid JWT token.
- Role-based authorization restricts selected operations to ADMIN users.
- Passwords are hashed using BCrypt before storing them in the database.


## Database Design

The application uses MySQL as its relational database and Spring Data JPA for database operations.

The database consists of three main entities:

### 1. Product

Stores product information.

| Column | Description |
|---|---|
| id | Unique product identifier |
| name | Product name |
| price | Product price |
| quantity | Available product quantity |
| category_id | Foreign key referencing Category |

### 2. Category

Stores product category information.

| Column | Description |
|---|---|
| id | Unique category identifier |
| name | Category name |

### 3. User

Stores registered user information.

| Column | Description |
|---|---|
| id | Unique user identifier |
| name | User name |
| email | User email address |
| password | BCrypt encoded password |
| role | User role (ROLE_USER / ROLE_ADMIN) |

## Entity Relationships

- One Category can have multiple Products.
- Each Product belongs to one Category.
- The Product entity maintains a Many-to-One relationship with the Category entity.

The relationship is implemented using `@ManyToOne` and `@JoinColumn` annotations in the Product entity.


## Security Implementation

The application implements authentication and authorization using Spring Security and JSON Web Tokens (JWT).

### 1. User Registration
- Users can register using their name, email and password.
- Duplicate email registration is prevented.
- Passwords are encoded using BCrypt before storing them in the database.
- Newly registered users are assigned the default role `ROLE_USER`.

### 2. User Login
- Users authenticate using their registered email and password.
- The application verifies the submitted credentials.
- Upon successful authentication, a JWT token is generated.
- Invalid login credentials return an appropriate error response.

### 3. JWT Authentication
- JWT is used for stateless authentication.
- The generated token contains user-related information and role details.
- A custom JWT authentication filter validates incoming tokens.
- Protected API requests require a valid JWT token.
- Invalid or expired tokens are rejected.

### 4. Role-Based Authorization
- The application supports `ROLE_USER` and `ROLE_ADMIN`.
- Selected operations are restricted to ADMIN users.
- Method-level security is implemented using `@PreAuthorize`.
- For example, creating a product is restricted to users with the ADMIN role.

### 5. Password Security
- BCrypt password encoding is implemented using Spring Security's `PasswordEncoder`.
- Plain-text passwords are never stored in the database.


## Exception Handling and Validation

### 1. Global Exception Handling

The application implements centralized exception handling to manage application errors and return meaningful HTTP responses.

### 2. Custom Exceptions

The following custom exceptions are implemented:

| Exception | Description | HTTP Status |
|---|---|---|
| ProductNotFoundException | Product does not exist | 404 Not Found |
| CategoryNotFoundException | Category does not exist | 404 Not Found |
| DuplicateEmailException | Email is already registered | 409 Conflict |
| InvalidCredentialsException | Invalid login credentials | 401 Unauthorized |

### 3. Request Validation

- Jakarta Bean Validation is used to validate incoming request data.
- `@Valid` is used in controller methods to trigger validation.
- Invalid request data is rejected with appropriate error responses.

### 4. HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 500 | Internal Server Error |


## Testing

The application uses JUnit 5 and Mockito for unit testing and Postman for manual API testing.

### 1. Unit Testing

Unit tests are implemented for the following components:

**CategoryService**
- Test retrieval of all categories.
- Test retrieval of a category by ID.
- Test category creation.
- Test category update.
- Test category deletion.
- Test exception scenarios.

**ProductService**
- Test retrieval of all products.
- Test retrieval by ID (success and not found).
- Test product creation.
- Test category-not-found scenario.
- Test product update.
- Test product deletion.
- Test exception scenarios.

**UserService**
- Test successful user registration.
- Test duplicate email registration.
- Test successful login.
- Test login with an unregistered email.
- Test login with an incorrect password.

**Controller Testing**
- CategoryController
- ProductController
- UserController (Registration and Login)

### 2. Testing Tools

| Tool | Purpose |
|---|---|
| JUnit 5 | Writing and executing unit tests |
| Mockito | Mocking dependencies |
| Postman | Manual REST API testing |
| Maven | Building the project and executing tests |

### 3. Manual API Testing

Manual API testing is performed using Postman.

**Product APIs**
- GET all products.
- GET product by ID.
- POST a new product.
- PUT to update an existing product.
- DELETE a product.
- Test pagination and sorting.
- Test product search and price filtering.
- Test combinations of pagination, filtering and search.

**Category APIs**
- GET all categories.
- GET category by ID.
- POST a new category.
- PUT to update a category.
- DELETE a category.

### 4. Test Execution

Run the following Maven command to execute the automated tests:

```bash
mvn clean test
```

## How to Run the Project

Follow these steps to run the E-Commerce Backend Application locally.

### Prerequisites

Make sure the following software is installed:

- Java 17
- Maven
- MySQL 5.7
- IntelliJ IDEA (or any Java IDE)
- Postman (for API testing)

### 1. Clone the Repository

```bash
git clone https://github.com/Suvathi24/ecommerce-backend.git
```

### 2. Navigate to the Project Directory

```bash
cd ecommerce
```

### 3. Create the MySQL Database

Open MySQL and execute:

```sql
CREATE DATABASE ecommerce;
```

### 4. Configure Database Connection

Update the database configuration in `src/main/resources/application.properties`.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Replace `YOUR_USERNAME` and `YOUR_PASSWORD` with your local MySQL credentials.

### 5. Build the Project

Run the following command:

```bash
mvn clean install
```

### 6. Run the Application

```bash
mvn spring-boot:run
```

The application will start on:

```text
http://localhost:8080
```

### 7. Access API Documentation

Open Swagger UI in your browser:

```text
http://localhost:8080/swagger-ui/index.html
```

Use Swagger UI or Postman to explore and test the available APIs.


## API Examples

### 1. User Registration

**Endpoint:** `POST /auth/register`

**Request Body:**

```json
{
  "name": "John",
  "email": "john@example.com",
  "password": "password123"
}
```

### 2. User Login

**Endpoint:** `POST /auth/login`

**Request Body:**

```json
{
  "email": "john@example.com",
  "password": "password123"
}
```

**Response:**

```json
{
  "token": "<JWT_TOKEN>"
}
```

### 3. Create Product

**Endpoint:** `POST /products`

**Authorization:** ADMIN role required.

**Request Body:**

```json
{
  "name": "Laptop",
  "price": 55000,
  "quantity": 10,
  "categoryId": 1
}
```

*Note: Request and response examples should match your actual DTOs and API responses. Adjust field names and response formats if necessary.*


## Future Enhancements

The following features can be considered for future development:

- Shopping cart management.
- Order management and order tracking.
- Payment gateway integration.
- Product image upload and management.
- Email notifications for order updates.
- Deployment to a cloud platform.
- Docker containerization.

## Conclusion

The E-Commerce Backend Application demonstrates the development of RESTful APIs using Java and Spring Boot.

It covers product and category management, user authentication, JWT-based security, role-based authorization, database integration, exception handling, validation, and unit testing.

This project helped strengthen practical knowledge of Java backend development, Spring Boot, Spring Security, REST APIs, MySQL, and software testing.

