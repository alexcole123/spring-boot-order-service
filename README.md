# Order Handling Service

A comprehensive Order Handling Service built with **Java 17** and **Spring Boot** that manages customer orders with robust business logic, pagination, and proper validation.

## 🎯 Features

-  **Create orders** with automatic total calculation
-  **Retrieve orders** by ID with complete details
-  **List orders** with pagination, sorting, and status filtering
-  **Mark orders as paid** (NEW → PAID transition only)
-  **Cancel orders** (NEW → CANCELLED transition only)  
-  **Product catalog validation** (validates product IDs exist)
-  **Comprehensive error handling** (400/404 responses)
-  **Unit & integration tests** (8 tests covering all requirements)

## 🏗️ Tech Stack

- **Java 17**
- **Spring Boot 3.5.4**
- **Spring Data JPA** (with H2 in-memory database)
- **Maven** (build tool)
- **JUnit 5** (testing)
- **Docker** (containerization)

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+

### Run Locally
```bash
# Clone the repository
git clone https://github.com/yourusername/order-handling-service.git
cd order-handling-service

# Build and run
mvn clean install
mvn spring-boot:run
```

### Run with Docker
```bash
# Build the application
mvn clean package

# Build and run Docker container
docker build -t order-service .
docker run -p 8080:8080 order-service
```

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create a new order |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders` | List all orders (paginated) |
| GET | `/api/orders/status/{status}` | Filter orders by status |
| PUT | `/api/orders/{id}/pay` | Mark order as paid |
| PUT | `/api/orders/{id}/cancel` | Cancel order |

### Example Usage

**Create Order:**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "items": [
      {
        "productId": "LAPTOP001",
        "productName": "Gaming Laptop",
        "quantity": 1,
        "price": 1999.99
      }
    ]
  }'
```

**Get All Orders:**
```bash
curl "http://localhost:8080/api/orders?page=0&size=10&sortBy=orderDate&sortDir=desc"
```

**Filter by Status:**
```bash
curl http://localhost:8080/api/orders/status/PAID
```

## 📊 Database

- **H2 Console:** `http://localhost:8080/h2-console`
- **JDBC URL:** `jdbc:h2:mem:orderdb`
- **Username:** `sa`
- **Password:** (empty)

### Sample Data
The application automatically initializes with sample products:
- `LAPTOP001` - Gaming Laptop
- `MOUSE001` - Wireless Mouse  
- `KEYBOARD001` - Mechanical Keyboard
- `MONITOR001` - 4K Monitor
- `HEADSET001` - Gaming Headset

## 🎯 Business Rules

- Orders must have ≥1 item with positive quantity and price
- Total amount = sum of (item quantity × item price)
- Order status: `NEW` → `PAID` or `NEW` → `CANCELLED` only
- Product IDs must exist in catalog
- Timestamps recorded on order creation

## 🧪 Testing

```bash
# Run all tests
mvn test

# Tests cover:
# - Order creation and validation
# - Status transitions (pay/cancel)
# - Product catalog validation  
# - Business rule enforcement
# - Edge cases and error handling
```

**Test Results:**  8 tests passing, 0 failures

## 📁 Project Structure

```
src/main/java/com/alex/orderservice/
├── controller/          # REST API endpoints
├── service/            # Business logic layer
├── repository/         # Data access layer
├── model/              # Entity classes (Order, Item, Product)
├── DTOs/               # Data transfer objects
└── config/             # Configuration classes
```

## 🔧 Configuration

Key application properties:
```properties
spring.datasource.url=jdbc:h2:mem:orderdb
spring.jpa.hibernate.ddl-auto=create-drop
spring.h2.console.enabled=true
```

## 🎓 Assignment Requirements Met

This project fulfills all requirements:
1.  **Create orders** with customer name and items
2.  **Retrieve orders** by ID  
3.  **List orders** with pagination and status filtering
4.  **Mark as paid** (NEW → PAID only)
5.  **Cancel orders** (NEW → CANCELLED only)
6.  **Product catalog validation**
7.  **Unit/integration tests**
8.  **Docker containerization**

## 👨‍💻 Author

**Alex Cole** - [GitHub Profile](https://github.com/alexcole123)

## 📄 License

This project is for educational purposes.