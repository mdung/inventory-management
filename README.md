# Inventory & Stock Management System

A comprehensive, production-ready inventory management system built with Spring Boot 3 (Java 17) and React 18 (TypeScript).

## 🏗️ Architecture

- **Backend**: Spring Boot 3 with modular monolith architecture
- **Frontend**: React 18 + TypeScript with modern UI components
- **Database**: PostgreSQL 15+ with Flyway migrations
- **Security**: JWT-based authentication with RBAC
- **Multitenancy**: Tenant isolation via X-Tenant-ID header

## 🚀 Features

### Core Modules
- **Master Data**: Products, Warehouses, Locations, Suppliers, Customers
- **Inventory**: Stock movements, transfers, adjustments, reservations
- **Purchasing**: PO lifecycle, GRN, supplier returns
- **Sales**: SO lifecycle, picking, packing, shipping
- **Counting**: Cycle counts, stocktakes
- **Replenishment**: Auto-reorder rules, suggestions
- **Reporting**: Dashboards, analytics, exports

### Business Capabilities
- Multi-warehouse inventory with real-time visibility
- Lot/Serial number tracking
- FIFO/Moving Average costing
- Barcode scanning support
- Comprehensive audit logging
- Role-based access control

## 🛠️ Tech Stack

### Backend
- Java 17
- Spring Boot 3.2+
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL 15+
- Flyway migrations
- Redis (caching/sessions)
- OpenAPI 3.1

### Frontend
- React 18 + TypeScript
- Vite build tool
- TailwindCSS + shadcn/ui
- React Query + Redux Toolkit
- React Hook Form + Zod
- React Router v6

## 📁 Project Structure

```
inventory-stock-management-system/
├── backend/                 # Spring Boot application
│   ├── src/main/java/
│   │   └── com/inventory/
│   │       ├── auth/       # Authentication & authorization
│   │       ├── admin/      # User/role management
│   │       ├── masterdata/ # Products, warehouses, etc.
│   │       ├── inventory/  # Stock management
│   │       ├── purchasing/ # PO & GRN
│   │       ├── sales/      # SO & fulfillment
│   │       ├── counting/   # Cycle counts & stocktakes
│   │       ├── replenishment/ # Reorder rules
│   │       ├── reporting/  # Reports & analytics
│   │       └── common/     # Shared utilities
│   ├── src/main/resources/
│   │   ├── db/migration/   # Flyway scripts
│   │   └── application.yml
│   └── pom.xml
├── frontend/               # React application
│   ├── src/
│   │   ├── components/     # Reusable UI components
│   │   ├── pages/         # Page components
│   │   ├── hooks/         # Custom React hooks
│   │   ├── store/         # Redux store
│   │   ├── services/      # API services
│   │   └── types/         # TypeScript types
│   ├── package.json
│   └── vite.config.ts
├── docker-compose.yml      # Development environment
├── .env.example           # Environment variables template
└── README.md
```

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Node.js 18+
- Docker & Docker Compose
- PostgreSQL 15+

### 1. Clone & Setup
```bash
git clone <repository-url>
cd inventory-stock-management-system
```

### 2. Environment Setup
```bash
cp .env.example .env
# Edit .env with your configuration
```

### 3. Start Development Environment
```bash
docker-compose up -d
```

### 4. Backend Setup
```bash
cd backend
./mvnw spring-boot:run
```

### 5. Frontend Setup
```bash
cd frontend
npm install
npm run dev
```

### 6. Access Applications
- **Backend API**: http://localhost:8080
- **Frontend**: http://localhost:5173
- **Database**: localhost:5432
- **Redis**: localhost:6379
- **MailHog**: http://localhost:8025

## 🔐 Default Credentials

- **Admin User**: admin@inventory.com / admin123
- **Tenant ID**: demo-tenant-001

## 📊 Demo Flow

1. **Setup**: Create tenant, admin user, warehouse, locations
2. **Products**: Add products with SKUs, barcodes, categories
3. **Purchasing**: Create PO → Receive GRN → Stock updates
4. **Inventory**: View SOH, make transfers/adjustments
5. **Sales**: Create SO → Allocate → Pick → Pack → Ship
6. **Reporting**: View dashboards, generate reports

## 🧪 Testing

### Backend Tests
```bash
cd backend
./mvnw test
```

### Frontend Tests
```bash
cd frontend
npm run test
npm run test:e2e
```

## 📚 API Documentation

- **OpenAPI Spec**: http://localhost:8080/api-docs
- **Swagger UI**: http://localhost:8080/swagger-ui.html

## 🔧 Configuration

Key configuration options in `application.yml`:
- Database connection
- JWT settings
- Redis configuration
- File upload limits
- Audit logging

## 🚀 Deployment

### Production Build
```bash
# Backend
cd backend
./mvnw clean package -DskipTests

# Frontend
cd frontend
npm run build
```

### Docker Deployment
```bash
docker-compose -f docker-compose.prod.yml up -d
```

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the documentation
- Review the demo flow

---

**Built with ❤️ using Spring Boot 3 + React 18** 