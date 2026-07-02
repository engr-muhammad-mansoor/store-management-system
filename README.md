# Store Management System (Account Management System)

A comprehensive **Store Management System** built with Spring Boot 3.1.4, featuring JWT-based authentication and authorization. This system provides complete management capabilities for accounts, products, transactions, sales, and user management for retail/jewelry store operations.

## 🚀 Features

### Authentication & Authorization
- **JWT-based authentication** with access and refresh tokens
- **Role-based access control (RBAC)** with five user roles:
  - `ADMIN` - Full system access
  - `SYSTEM_USER` - Administrative operations
  - `SIMPLE_EMPLOYEE` - Employee-level access
  - `WORKER` - Worker-level access
  - `CUSTOMER` - Customer access
- **Secure password encryption** using BCrypt
- **Token refresh mechanism** for seamless user sessions
- **Logout functionality** with token invalidation

### Account Management
- Complete CRUD operations for accounts
- Account association with users and customers
- Account balance tracking
- Transaction history per account

### Product Management
- **Product catalog management** with full CRUD operations
- **Product items** tracking (individual items with unique IDs)
- Product filtering by multiple criteria (brand, model, category, type, description, material)
- Product search functionality
- Product history tracking
- Daily price history management
- Stock management and tracking

### Transaction Management
- **Deposit operations** - Add funds to customer accounts
- **Withdrawal operations** - Remove funds from accounts
- **Purchase transactions** - Complete purchase workflow
- **Reservation system** - Reserve products for customers
- **Shopping cart functionality** - Add to cart, clear cart
- Transaction history tracking
- Purchase history management

### Sales & Reporting
- **Sales history** tracking and analytics
- **Deposit history** management
- **Movement history** tracking
- **Daily price history** for products
- **JasperReports integration** for receipt generation
- **PDF report generation** using iText
- **Excel export** capabilities using Apache POI

### User Management
- User registration and authentication
- User profile management (with profile picture uploads)
- Customer management
- Password change functionality
- User-account associations
- Salary calculation based on weight/wage per gram
- Employee weight assignment for payroll calculations

### API Documentation
- **Swagger/OpenAPI 3** documentation
- Interactive API testing interface
- Complete endpoint documentation

## 🛠️ Technologies Used

- **Java 17**
- **Spring Boot 3.1.4**
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **MySQL** - Relational database
- **JWT (JSON Web Tokens)** - Token-based authentication
- **BCrypt** - Password encryption
- **JasperReports 6.17.0** - Report generation
- **iText PDF 5.5.13.3** - PDF document generation
- **Apache POI 4.1.2** - Excel file processing
- **Lombok** - Boilerplate code reduction
- **SpringDoc OpenAPI 2.1.0** - API documentation
- **Maven** - Dependency management
- **Docker Compose** - Container orchestration (optional)

## 📋 Prerequisites

Before running this application, ensure you have the following installed:

- **JDK 17** or higher
- **Maven 3.6+**
- **MySQL 8.0+** (or use Docker Compose)
- **Git** (for cloning the repository)

## 🔧 Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/engr-muhammad-mansoor/store-management-system.git
cd store-management-system
```

### 2. Database Setup

Create a MySQL database named `account_management`:

```sql
CREATE DATABASE account_management;
```

### 3. Configuration

Copy the example configuration files and update them with your database credentials:

```bash
# For application.properties
cp src/main/resources/application.properties.example src/main/resources/application.properties

# For application.yml (if preferred)
cp src/main/resources/application.yml.example src/main/resources/application.yml
```

Update the following in `application.properties` or `application.yml`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/account_management
spring.datasource.username=your_username
spring.datasource.password=your_password

# JWT Configuration (IMPORTANT: Change in production!)
spring.security.jwt.secret-key=your-secret-key-here-must-be-at-least-256-bits
spring.security.jwt.expiration=86400000  # 24 hours in milliseconds
spring.security.jwt.refresh-token.expiration=604800000  # 7 days in milliseconds
```

**⚠️ Important**: 
- Change the JWT secret key to a secure random string (at least 256 bits)
- Never commit `application.properties` or `application.yml` with real credentials to version control

### 4. Build the Project

```bash
mvn clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

Or using the packaged JAR:

```bash
java -jar target/security-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## 📚 API Endpoints

### Authentication Endpoints

- `POST /api/v1/auth/register` - Register a new user (Admin only)
- `POST /api/v1/auth/authenticate` - User login
- `POST /api/v1/auth/refresh-token` - Refresh access token
- `POST /api/v1/auth/logout` - User logout

### User Management Endpoints

- `GET /api/admin/get-all-users/` - Get all users (Admin only)
- `GET /api/admin/get-all-customers/` - Get all customers (Admin only)
- `GET /api/system-users/find-user/{id}` - Get user by ID
- `GET /api/system-users/find-customer/{id}` - Get customer by ID
- `POST /api/system-users/add-customer/` - Create a new customer
- `PUT /api/admin/update-user/{id}` - Update user (Admin only)
- `PUT /api/system-users/update-customer/{id}` - Update customer
- `DELETE /api/admin/delete-user/{id}` - Delete user (Admin only)
- `PATCH /api/system-users/change-password` - Change password

### Account Management Endpoints

- `GET /api/admin/get-all-accounts/` - Get all accounts (Admin only)
- `GET /api/system-users/find-account/{id}` - Get account by ID
- `POST /api/system-users/add-account/` - Create a new account
- `PUT /api/system-users/update-account/{id}` - Update account
- `DELETE /api/system-users/delete-account/{id}` - Delete account

### Product Management Endpoints

- `GET /api/employee/product/all` - Get all products
- `GET /api/employee/product/{productId}` - Get product by ID
- `GET /api/employee/product/material/{material}` - Get products by material
- `GET /api/employee/product/description/{description}` - Get products by description
- `GET /api/employee/filter` - Filter products (brand, model, category, type, description, material)
- `POST /api/employee/product/add-product` - Create a new product
- `PUT /api/employee/product/update/{productId}` - Update product
- `DELETE /api/employee/product/delete/{productId}` - Delete product

### Transaction Endpoints

- `POST /api/system-user/deposit` - Deposit funds
- `POST /api/system-user/withdraw` - Withdraw funds
- `POST /api/employee/purchase` - Process purchase
- `POST /api/employee/reserve` - Reserve products
- `POST /api/employee/add-to-cart` - Add item to cart
- `POST /api/employee/clear-cart` - Clear shopping cart

### Reporting Endpoints

- Various endpoints for generating reports, receipts, and exports

## 🔐 Security Configuration

The application uses JWT tokens for stateless authentication. Endpoints are protected based on user roles:

- **Public Endpoints**: Authentication endpoints and Swagger UI
- **Admin Only** (`/api/admin/**`): Require `ADMIN` role
- **System Users** (`/api/system-users/**`): Require `ADMIN` or `SYSTEM_USER` role
- **Employee** (`/api/employee/**`): Require `ADMIN`, `SYSTEM_USER`, or `SIMPLE_EMPLOYEE` role

## 📖 API Documentation

Once the application is running, access the Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

Or the OpenAPI JSON specification at:

```
http://localhost:8080/v3/api-docs
```

## 🗄️ Database Schema

The application uses JPA/Hibernate with automatic schema generation (`ddl-auto=update`). The main entities include:

- **User** - System users and customers
- **Account** - Customer accounts
- **Product** - Product catalog
- **ProductItem** - Individual product items
- **Transaction** - Financial transactions
- **PurchaseHistory** - Purchase records
- **ReserveHistory** - Reservation records
- **SalesHistory** - Sales records
- **DepositHistory** - Deposit records
- **MovementHistory** - Inventory movements
- **DailyPriceHistory** - Daily pricing records
- **Token** - JWT token management

## 🐳 Docker Support (Optional)

A `docker-compose.yml` file is included for PostgreSQL (optional). The application is configured to use MySQL by default. To use Docker:

```bash
docker-compose up -d
```

Then update your database configuration accordingly.

## 📝 HTTP Test Files

The project includes HTTP test files in the `http/` directory for testing endpoints:

- `http-test.http` - General API tests
- `change-password.http` - Password change tests
- `jpa-auditing.http` - JPA auditing tests

You can use these with IntelliJ IDEA, VS Code REST Client, or similar tools.

## 🔄 Project Structure

```
src/
├── main/
│   ├── java/com/example/ams/
│   │   ├── auth/              # Authentication & registration
│   │   ├── config/            # Security & JWT configuration
│   │   ├── data/              # Business logic & entities
│   │   │   ├── accounts_data/
│   │   │   ├── products_data/
│   │   │   ├── transaction_data/
│   │   │   ├── sales_data/
│   │   │   ├── deposit_history_data/
│   │   │   ├── movement_history/
│   │   │   └── daily_price/
│   │   ├── user/              # User management
│   │   ├── token/             # JWT token management
│   │   └── auditing/          # JPA auditing
│   └── resources/
│       ├── application.properties.example
│       ├── application.yml.example
│       └── Reports/           # JasperReports templates
└── test/                      # Test files
```

## ⚠️ Important Notes

1. **Security**: Always change default JWT secret keys and database credentials before deploying to production
2. **Database**: Ensure MySQL is running and the database is created before starting the application
3. **Configuration**: Use environment variables or externalized configuration for sensitive data in production
4. **HTTPS**: Use HTTPS in production environments
5. **Token Expiration**: Adjust JWT expiration times based on your security requirements

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📄 License

This project is available for use as per your license terms.

## 👨‍💻 Author

**Muhammad Mansoor**
- Email: muhammadmansoor417@gmail.com

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- All open-source contributors whose libraries made this project possible

---

**Note**: This is a portfolio project demonstrating Spring Boot security, RESTful API development, and enterprise application architecture patterns.
