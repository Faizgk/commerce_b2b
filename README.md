Amber
A multi-tenant B2B e-commerce backend that connects vendors with affiliate resellers. Vendors list products, affiliates sell to their networks, and the platform handles order flow, commission splits, and analytics.
The Business Model
┌─────────────┐      uploads      ┌─────────────┐      browses/orders      ┌─────────────┐
│   VENDOR    │  ──────────────►  │    ADMIN    │  ◄────────────────────   │  AFFILIATE  │
│             │                   │  (platform) │                          │             │
│ • Products  │                   │             │                          │ • Resells   │
│ • Stock     │                   │ • Approves  │                          │ • To their  │
│ • Fulfills  │                   │ • Analytics │                          │   network   │
└─────────────┘                   │ • Margins   │                          └─────────────┘
                                  └─────────────┘
                                        │
                                        ▼
                              Commission split per order:
                              Vendor % | Admin % | Affiliate %
How it works:

Vendors upload products with pricing and stock
Admin sets commission margins (admin cut % + affiliate cut %)
Affiliates browse the catalog, order products at vendor price
Affiliates resell to their contacts outside the app at markup
Vendor fulfills → ships to affiliate → affiliate delivers to end customer
Everyone gets their cut

Tech Stack
LayerTechnologyFrameworkSpring Boot 3.3.2, Java 17SecuritySpring Security + JWT (jjwt 0.12.5)DatabaseMySQL 8.4, Spring Data JPACloudGCP Cloud SQL, GCP Cloud StorageNotificationsFirebase Cloud Messaging (FCM)API DocsOpenAPI 3 / Swagger UI. OtherSpring AOP (logging), Lombok
Features
Authentication & Authorization

JWT-based stateless auth with refresh tokens
Role-based access control (Admin, Vendor, Affiliate)
Multi-device session management (FCM tokens per device)
BCrypt password hashing

Vendor Capabilities

Product upload with multi-image support (GCS)
Stock management (add/subtract inventory)
Category management
Order fulfillment workflow (pending → shipped)
View incoming orders filtered by status

Affiliate Capabilities

Browse product catalog (paginated)
Place orders with idempotency keys (prevents duplicates)
Track order status
Mark orders as complete after delivery

Admin Dashboard

View all vendors and affiliates
Analytics API with date range filtering:

Orders by status (pending/shipped/completed)
Revenue and profit calculations
Top vendors, affiliates, products, categories
Profit margins breakdown


Commission margin configuration per product

Platform

SaaS licensing system with expiry enforcement
Push notifications (FCM) for order events
Request/response logging via AOP
Global exception handling
Soft deletes across all entities

Project Structure
src/main/java/com/amber/gkamber/
├── config/           # Security, GCS, Firebase, Swagger config
├── controllers/      # REST endpoints by role
│   ├── AdminController
│   ├── VendorController
│   ├── AffiliateController
│   └── AuthenticationController
├── services/
│   ├── directServices/    # Role-specific business logic
│   └── indirectServices/  # Shared services (orders, products, notifications)
├── models/           # JPA entities
├── repository/       # Spring Data JPA repos with custom JPQL
├── dto/              # Request/response objects
├── filters/          # JWT auth filter, license check filter
├── aspect/           # AOP logging
└── utils/            # JWT utils, image handling, null checks
API Endpoints
Auth (/auth)
MethodEndpointDescriptionPOST/loginReturns JWT + refresh tokenPOST/registerCreate user accountPOST/refreshRefresh access tokenPOST/logoutAllInvalidate all sessions
Vendor (/rest/vendor)
MethodEndpointDescriptionPOST/uploadProductUpload product with imagesPOST/addStockAdd to inventoryPOST/subtractCountReduce inventoryPOST/categoryCreate product categoryGET/fetchVendorProductsList vendor's productsGET/ordersView incoming ordersPOST/orders/ship/{id}Mark order shipped
Affiliate (/rest/affiliates)
MethodEndpointDescriptionGET/productsBrowse catalogGET/products/details/{id}Product detailsPOST/orderPlace orderGET/ordersView my ordersPOST/orders/{id}/completeMark delivered
Admin (/rest/admin)
MethodEndpointDescriptionGET/vendorsList all vendorsGET/affiliatesList all affiliatesGET/productsAll productsGET/orders/marginOrders with margin detailsGET/analyticsDashboard metrics
Configuration
Environment variables required:
bash# Database
DB_PATH=jdbc:mysql://localhost:3306/amber
DB_USER=root
DB_PASS=password

# JWT
JWT_SECRET=your-256-bit-secret
EXPIRATION_MS=3600000
REFRESH_EXPIRATION_MS=604800000

# GCP
GCP_CREDENTIALS=/path/to/service-account.json
GCP_ID=your-project-id
GCP_BUCKET=your-bucket-name

# Commission defaults
ADMIN_CUT_PERCENTAGE=10
AFFILIATE_CUT_PERCENTAGE=15

# Licensing
LICENSE_SECRET=your-license-secret
LICENSE_PATH=/path/to/license.json
Running Locally
bash# Prerequisites: Java 17, Maven, MySQL

# 1. Set up MySQL database
mysql -u root -p -e "CREATE DATABASE amber;"

# 2. Configure environment variables (see above)

# 3. Build and run
mvn clean install
mvn spring-boot:run

# 4. Access Swagger UI
open http://localhost:8080/swagger-ui.html
Architecture Decisions
Why product-vendor mapping?
Same product can be listed by multiple vendors at different prices. The ProductVendorMapModel allows vendors to set their own pricing, descriptions, and stock while referencing a shared product catalog.
Why idempotency keys on orders?
Prevents duplicate orders from network retries or double-clicks. The affiliate app generates a UUID per order attempt.
Why license checking as a filter?
The platform was built as a white-label SaaS. License validation happens on every authenticated request (except license endpoints) to enforce subscription status.
Why separate directServices and indirectServices?

directServices: Role-specific orchestration (VendorService, AffiliateService, AdminService)
indirectServices: Reusable domain logic (OrderService, ProductService, NotificationService)

What's Not Here

Frontend (React.js app — separate repo)
Payment gateway integration
Email notifications
Caching layer


Built as a solo project for real affiliate commerce use. Previously deployed on GCP App Engine + Cloud SQL.
