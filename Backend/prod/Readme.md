# Vertex One

An enterprise-grade, multi-tenant procurement, vendor management, inventory, and finance platform built with Java, Spring Boot, PostgreSQL, and React.

Vertex One is designed to help organizations manage their procurement lifecycle, vendors, products, inventory, purchase orders, goods receiving, and financial operations through a centralized platform.

---

## Project Architecture

Vertex One follows a **Modular Monolith Architecture** designed for maintainability, scalability, and future expansion.

Each business domain is organized into independent modules while sharing common infrastructure, authentication, authorization, and database resources.

### Technology Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot |
| Frontend | React, TypeScript |
| Database | PostgreSQL (Supabase) |
| ORM | Spring Data JPA, Hibernate |
| Database Migrations | Flyway |
| Security | Spring Security, JWT |
| API Documentation | OpenAPI / Swagger |
| Build Tool | Maven |
| Version Control | Git, GitHub |
| Containerization | Docker |
| Development Environment | IntelliJ IDEA |

---

## Backend Architecture

Base package:

`com.vertexone.prod`

The backend is organized around business domains.

```text
com.vertexone.prod
├── common
│   └── exception
│
├── identity
│   ├── entity
│   ├── repository
│   ├── dto
│   ├── service
│   └── config
│
├── organization
│   ├── entity
│   ├── repository
│   ├── dto
│   └── service
│
├── membership
│   ├── entity
│   ├── enums
│   ├── repository
│   ├── dto
│   └── service
│
├── vendor
│   ├── entity
│   ├── repository
│   ├── dto
│   ├── service
│   └── controller
│
├── product
│   ├── entity
│   ├── repository
│   ├── dto
│   ├── service
│   └── controller
│
├── inventory
│   ├── warehouse
│   ├── balance
│   ├── movement
│   └── service
│
├── procurement
│   ├── requisition
│   ├── purchaseorder
│   └── service
│
├── receiving
│   ├── entity
│   ├── repository
│   ├── dto
│   ├── service
│   └── controller
│
├── finance
│   ├── invoice
│   │   ├── entity
│   │   ├── repository
│   │   ├── dto
│   │   ├── enums
│   │   ├── service
│   │   └── controller
│   └── service
│
└── ProdApplication.java
```

*The structure represents the logical module organization; individual modules may contain additional packages and supporting classes.*

---

## Implemented Modules

### 1. Identity and Organization Management

- User and organization foundations.
- Multi-organization membership model.
- Organization-specific membership roles.
- Membership status management.
- Organization-level authorization.
- Active membership validation.

### 2. Vendor Management

- Organization-scoped vendor management.
- Vendor categories.
- Vendor contact management.
- Vendor status management.
- Vendor search and retrieval.
- Tenant-isolated vendor operations.

### 3. Product Catalog Management

- Organization-specific product catalog.
- Product categories.
- Product creation and management.
- Product status management.
- SKU and product information.
- Product search and retrieval.

### 4. Inventory Management

- Warehouse management.
- Inventory balances.
- Stock receiving.
- Stock issuing.
- Stock adjustments.
- Stock transfers.
- Inventory movement records.
- Low-stock management.

### 5. Procurement Management

- Purchase requisitions.
- Requisition approval workflow.
- Purchase order creation.
- Purchase order items.
- Purchase order status lifecycle.
- Vendor and product association.
- Procurement authorization.

### 6. Goods Receiving Management

- Goods receipt creation.
- Purchase order-based receiving.
- Received quantity validation.
- Partial receiving support.
- Purchase order item reconciliation.
- Automatic inventory integration.
- Immutable receipt history.

### 7. Finance Management

Current implementation: Vendor Invoice Management.

- Vendor invoice creation.
- Invoice line items.
- Purchase order association.
- Invoice submission.
- Invoice approval and rejection.
- Invoice cancellation.
- Invoice quantity and price validation.
- Invoice totals and tax calculations.

Upcoming finance functionality:

- Three-way invoice matching.
- Invoice discrepancy reporting.
- Partial and full payment tracking.
- Outstanding balance management.
- Payment history.
- Financial reconciliation.

---

## Multi-Tenant Architecture

Vertex One uses an organization-based multi-tenant architecture.

The system is designed around three core entities:

- **User:** A globally registered platform user.
- **Organization:** A tenant or business workspace.
- **Membership:** Connects a user to an organization and defines their organization-specific role and access status.

### Core Relationship

```text
User
  |
  | One-to-Many
  |
Membership
  |
  | Many-to-One
  |
Organization
```

### Tenant Isolation Principles

- A user can belong to multiple organizations.
- Membership connects users with organizations.
- Each membership has an organization-specific role.
- Membership status controls organizational access.
- Organization-owned resources must be tenant-isolated.
- Services validate organization ownership before accessing protected resources.

### Membership Roles

The current role model includes:

- OWNER
- ADMIN
- PROCUREMENT_MANAGER
- INVENTORY_MANAGER
- FINANCE_MANAGER
- MEMBER
- VIEWER

### Membership Statuses

- INVITED
- ACTIVE
- SUSPENDED
- REMOVED

---

## Database Architecture

Vertex One uses PostgreSQL hosted through Supabase.

Database schema:

`app`

Flyway manages database versioning and schema evolution.

### Migration History

| Migration | Description |
|---|---|
| V1 | Initial schema |
| V2 | Organizations |
| V3 | Users |
| V4 | Memberships |
| V5 | Membership removal audit |
| V6 | Vendors |
| V7 | Vendor categories |
| V8 | Vendor contacts and categories |
| V9 | Product catalog |
| V10 | Inventory management |
| V11 | Procurement management |
| V12 | Goods receiving |
| V13 | Finance management (vendor invoices and payment table preparation) |
| V14 | Expense management |
**Important:** Applied migrations must remain immutable. Future database changes should be introduced through new versioned migrations.

---

## API Structure

APIs follow a versioned REST architecture.

Base path:

`/api/v1`

Organization-scoped resources generally follow this pattern:

`/api/v1/organizations/{organizationId}/{resource}`

### Current API Domains

| Domain | Resource |
|---|---|
| Vendor Management | `/organizations/{organizationId}/vendors` |
| Product Categories | `/organizations/{organizationId}/product-categories` |
| Product Catalog | `/organizations/{organizationId}/products` |
| Inventory | `/organizations/{organizationId}/...` |
| Procurement | `/organizations/{organizationId}/...` |
| Goods Receiving | `/organizations/{organizationId}/...` |
| Finance | `/organizations/{organizationId}/invoices` |

Individual controllers define the supported operations and request/response structures.

API documentation is provided through OpenAPI / Swagger configuration.

---

## Security and Authorization

Security is a core architectural requirement.

Current security foundations include:

- Spring Security.
- JWT-based authentication infrastructure.
- Organization-level authorization.
- Active membership validation.
- Role-based access control.
- Tenant-isolated resource access.
- Secure password hashing.

Authorization is enforced at the service layer rather than relying solely on frontend restrictions.

---

## Development Roadmap

Development follows a dependency-first approach.

| Phase | Module / Milestone | Status |
|---|---|---|
| 1 | Identity and Organization Foundation | Completed |
| 2 | Membership and Authorization | Completed |
| 3 | Vendor Management | Completed |
| 4 | Product Catalog Management | Completed |
| 5 | Inventory Management | Completed |
| 6 | Procurement Management | Completed |
| 7 | Goods Receiving Management | Completed |
| 8 | Finance – Vendor Invoices | In Progress |
| 9 | Finance – Payments and Reconciliation | Planned |
| 10 | Audit Logging and Reporting | Planned |
| 11 | Advanced Security and Validation | Planned |
| 12 | Frontend Development and Integration | Planned |
| 13 | Automated Testing and Security Testing | Planned |
| 14 | Docker Deployment and Production Readiness | Planned |

*Status reflects the development milestones reached so far. Individual modules may still receive hardening, validation, and security improvements.*

---

## Development Setup

### Prerequisites

- Java 21
- Git
- IntelliJ IDEA
- Maven Wrapper
- Supabase PostgreSQL database

### Environment Configuration

Create a `.env` file in the project root.

```properties
SUPABASE_DB_URL=your_database_url
SUPABASE_DB_USERNAME=your_database_username
SUPABASE_DB_PASSWORD=your_database_password

JWT_SECRET=your_base64_encoded_secret
JWT_ISSUER=vertex-one
JWT_ACCESS_TOKEN_TTL_SECONDS=3600
```

Never commit `.env` or expose database credentials and JWT secrets.

### Build the Project

Windows PowerShell:

```powershell
.\mvnw.cmd clean compile
```

### Run the Application

```powershell
.\mvnw.cmd spring-boot:run
```

Flyway manages database migrations during application startup according to the configured application settings.

---

## Git Workflow

Git is used to track development progress and maintain a clean project history.

### Development Cycle

1. Implement a development layer.
2. Review the architecture and source code.
3. Compile and verify application startup.
4. Resolve compilation or startup issues.
5. Update the README when appropriate.
6. Commit the completed changes.
7. Push the changes to GitHub.

### Conventional Commit Convention

Vertex One follows Conventional Commits.

| Prefix | Purpose |
|---|---|
| `feat` | New functionality |
| `fix` | Bug fixes |
| `refactor` | Code restructuring |
| `test` | Adding or updating tests |
| `chore` | Configuration and maintenance |
| `docs` | Documentation updates |

### Example Commit Messages

```bash
feat: implement vendor management
feat: implement product catalog
feat: implement inventory management
feat: implement procurement workflows
feat: implement goods receiving
feat(finance): implement vendor invoice management
fix: resolve organization authorization issue
refactor: improve inventory service architecture
test: add integration and security tests
docs: update project architecture and roadmap
```

---

## Development Principles

- Modular monolith before microservices.
- Separation of concerns.
- Domain-oriented module organization.
- DTO-based API communication.
- Database migrations managed through Flyway.
- Secure authentication and authorization.
- Organization-level tenant isolation.
- Transactional business operations.
- Reusable service and repository components.
- Maintainable and testable code.
- Consistent Conventional Commits.
- Security testing before production deployment.

---

## Future Expansion

The long-term objective is to evolve Vertex One into a comprehensive enterprise procurement and operations platform.

Potential future capabilities include:

- Advanced procurement analytics.
- Automated approval workflows.
- Vendor performance analytics.
- Advanced inventory forecasting.
- Financial dashboards.
- Audit trails and activity monitoring.
- Notifications and workflow automation.
- Multi-organization reporting.
- Responsive React and TypeScript frontend.
- Production deployment and monitoring.

---

## Project Status

Vertex One is currently in its **backend development phase**.

The core organization, vendor, product, inventory, procurement, and receiving modules have been implemented. Finance Management is currently being developed, beginning with vendor invoice management.

The next milestones focus on completing finance workflows, implementing audit and reporting capabilities, strengthening application security, and integrating the frontend.

---

**Built as a long-term enterprise software engineering project.**