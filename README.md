# 🧾 SwiftBill POS — Smart Shopping Cart & Billing System

A complete, full-stack **Point of Sale** web application built with **Java Spring Boot 3** (backend) and **Vanilla HTML/CSS/JavaScript** (frontend). No React, no Angular, no Node.js build step — just run with Maven and open your browser.

---

## ✨ Features

### 🛒 POS Billing (Cashier & Admin)
- **Instant Product Search** — search by name, SKU, or barcode with debounced input
- **Category Filters** — Electronics, Groceries, Beverages, Snacks, Stationery, Personal Care, Dairy, Home Care
- **Stock Badges** — In Stock / Low Stock (≤5) / Out of Stock with color coding
- **Smart Cart** — add, remove, quantity steppers (+/−), clear cart
- **Hold / Park Cart** — park one customer's cart, serve another, resume later
- **Coupon Engine** — `SAVE10` (10% off), `FLAT100` (₹100 off ≥₹1,000), `FLAT200`, `WELCOME15`, `SUPER20`, `VIP500`
- **Loyalty Discount** — automatic 5% off orders ≥ ₹2,000
- **GST Engine** — 18% GST split into CGST (9%) + SGST (9%) with round-off
- **Multi-Mode Payments** — Cash (with change due), UPI (with reference ID), Card, Split Payment

### 🧾 Invoice & Bill History
- Sequential invoice numbers: `INV-2026-1001`, `INV-2026-1002`, …
- Receipt modal with **Print**, **Download .txt**, and **Copy to Clipboard**
- Bill History tab — searchable by invoice number, cashier, or date
- **Admin Void/Refund** — restores stock automatically

### 👑 Admin Dashboard
- **Product CRUD** — add, edit, delete (soft-delete), restock products
- **Sales Analytics** — Today's Revenue, Total Orders, Avg Order Value, Low Stock Alerts
- **Top 5 Best-Selling Products** with visual bar charts
- **Payment Method Breakdown** (Cash / UPI / Card split)
- **Low Stock Restock Alerts**

### 🎨 UI / UX
- Responsive design — works on desktop and tablet
- **Light / Dark mode** toggle
- Toast notifications, loading spinners, inline error messages
- **Keyboard shortcuts**: `/` to focus search, `F2` to open checkout, `Esc` to close modals
- `@media print` receipt styling

---

## 🗂️ Project Structure

```
Swift Bill POS/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    └── main/
        ├── java/com/swiftbill/pos/
        │   ├── SwiftBillPosApplication.java
        │   ├── config/
        │   │   ├── DataSeeder.java          # 50 products, 6 coupons, 4 users
        │   │   └── WebConfig.java
        │   ├── controller/
        │   │   ├── AuthController.java
        │   │   ├── ProductController.java
        │   │   ├── CouponController.java
        │   │   ├── OrderController.java
        │   │   └── AnalyticsController.java
        │   ├── service/
        │   │   ├── AuthService.java
        │   │   ├── ProductService.java
        │   │   ├── CouponService.java
        │   │   ├── OrderService.java
        │   │   └── AnalyticsService.java
        │   ├── repository/
        │   │   ├── ProductRepository.java
        │   │   ├── OrderRepository.java
        │   │   ├── OrderItemRepository.java
        │   │   ├── PaymentRepository.java
        │   │   ├── CouponRepository.java
        │   │   └── UserRepository.java
        │   ├── model/
        │   │   ├── Product.java
        │   │   ├── Order.java
        │   │   ├── OrderItem.java
        │   │   ├── Payment.java
        │   │   ├── Coupon.java
        │   │   └── User.java
        │   ├── dto/
        │   │   ├── CheckoutRequest.java
        │   │   ├── OrderResponse.java
        │   │   ├── AnalyticsSummaryDto.java
        │   │   ├── CouponValidationResponse.java
        │   │   ├── LoginRequest.java
        │   │   ├── LoginResponse.java
        │   │   └── ProductRequest.java
        │   └── exception/
        │       ├── AppException.java
        │       └── GlobalExceptionHandler.java
        └── resources/
            ├── application.properties
            └── static/
                ├── index.html
                ├── css/
                │   └── styles.css
                └── js/
                    └── app.js
```

---

## 🚀 Running the Application

### Prerequisites
- **Java 17+** (OpenJDK or Oracle JDK)
- **Apache Maven 3.6+**

### Steps

```bash
# Clone the repository
git clone https://github.com/<your-username>/swift-bill-pos.git
cd "swift-bill-pos"

# Run with Maven
mvn spring-boot:run

# App starts at:
# http://localhost:8080
```

> **Windows users:** If Maven is not in PATH, use the full path:
> ```powershell
> & "C:\path\to\apache-maven-3.x.x\bin\mvn.cmd" "spring-boot:run"
> ```

### IDEs

| IDE | Steps |
|-----|-------|
| **IntelliJ IDEA** | Open → `pom.xml` as project → Run `SwiftBillPosApplication` |
| **Eclipse** | Import → Existing Maven Project → Run As → Spring Boot App |
| **VS Code** | Open folder → Install "Extension Pack for Java" → Click ▶ Run |

---

## 🔐 Demo Accounts

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| Admin | `manager` | `manager123` |
| Cashier | `cashier1` | `cashier123` |
| Cashier | `cashier2` | `cashier123` |

---

## 🎟️ Demo Coupons

| Code | Type | Value | Min Order |
|------|------|-------|-----------|
| `SAVE10` | Percentage | 10% off | ₹0 |
| `FLAT100` | Flat | ₹100 off | ₹1,000 |
| `FLAT200` | Flat | ₹200 off | ₹2,000 |
| `WELCOME15` | Percentage | 15% off | ₹500 |
| `SUPER20` | Percentage | 20% off | ₹3,000 |
| `VIP500` | Flat | ₹500 off | ₹5,000 |

---

## 🛒 Product Catalog

**50 products across 8 categories:**

| Category | Examples |
|----------|---------|
| Electronics | Samsung Galaxy Buds, JBL Speaker, USB-C Hub, Power Bank, Webcam |
| Groceries | Basmati Rice, Toor Dal, Refined Oil, Sugar, Wheat Flour |
| Beverages | Coca-Cola, Mineral Water, Orange Juice, Green Tea, Energy Drink |
| Snacks | Lays Chips, Oreo Cookies, KitKat, Pringles, Cashew Nuts |
| Stationery | Ballpoint Pen Pack, A4 Paper, Sticky Notes, Whiteboard Markers |
| Personal Care | Dove Soap, Pantene Shampoo, Colgate Toothpaste, Dettol Handwash |
| Dairy | Amul Milk, Paneer, Curd, Butter, Cheese Slices |
| Home Care | Ariel Detergent, Harpic, Vim Dish Wash, Colin Glass Cleaner |

---

## 🌐 REST API

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| `POST` | `/api/auth/login` | Role-based login | Public |
| `GET` | `/api/products` | List/search products | All |
| `GET` | `/api/products/categories` | Product categories | All |
| `GET` | `/api/products/{id}` | Get single product | All |
| `POST` | `/api/products` | Create product | Admin |
| `PUT` | `/api/products/{id}` | Update product | Admin |
| `DELETE` | `/api/products/{id}` | Soft-delete product | Admin |
| `POST` | `/api/products/{id}/restock` | Restock product | Admin |
| `POST` | `/api/coupons/validate` | Validate coupon | All |
| `POST` | `/api/orders/checkout` | Process checkout | All |
| `GET` | `/api/orders` | Bill history | All |
| `GET` | `/api/orders/{id}` | Get order details | All |
| `POST` | `/api/orders/{id}/refund` | Void/refund order | Admin |
| `GET` | `/api/analytics/summary` | Analytics KPIs | Admin |

---

## 🧰 Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2, Spring Data JPA, Hibernate 6 |
| Database | H2 (embedded, disk-persisted) — switchable to MySQL |
| Validation | Jakarta Bean Validation, Hibernate Validator |
| Frontend | HTML5, CSS3 (Flexbox/Grid), Vanilla ES6+ JavaScript |
| Build | Apache Maven 3.6+ |
| ORM | Spring Data JPA / Hibernate |

---

## ⚙️ Configuration

`src/main/resources/application.properties`:

```properties
# Switch to MySQL by changing these lines:
# spring.datasource.url=jdbc:mysql://localhost:3306/swiftbill
# spring.datasource.username=root
# spring.datasource.password=yourpassword
# spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
# spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect

# H2 Console available at: http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:file:./data/swiftbill
```

---

## 📸 Screenshots

> Login as `admin` / `admin123` to see all tabs.

- **POS Billing** — product catalog + cart + payment
- **Bill History** — searchable, with receipt viewer and refund (admin)
- **Products** — full CRUD + restock (admin)
- **Analytics** — KPI cards + charts (admin)

---

## 📄 License

MIT License — feel free to use, modify, and distribute.

---

*Built with ❤️ using Spring Boot 3 + Vanilla JS — no build tools required.*
