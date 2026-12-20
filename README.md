<div align="center">

# 📦 Shipment Service

**A Spring Boot REST API to create, track, update and delete shipments — with delivery addresses, line items and request validation.**

[![CI](https://github.com/Overzord/shipment-service/actions/workflows/ci.yml/badge.svg)](https://github.com/Overzord/shipment-service/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)

</div>

---

## ✨ Features

- **Full CRUD** on shipments, addressed by an 8-digit shipment number
- **Nested data**: each shipment has a delivery address and any number of product lines
- **Validation** with clear error messages (`400 Bad Request` with an `errors` list)
- **Proper HTTP semantics**: `201 Created`, `204 No Content`, `404 Not Found`
- **Docker Compose** setup that starts the API and MySQL with one command
- **Integration tests** on an in-memory H2 database, run by GitHub Actions on every push

## 🧱 Architecture

```
controller/   → REST endpoints (ShipmentController)
service/      → business interface (ShipmentService)
serviceImpl/  → transactional business logic
dao/          → Spring Data JPA repositories
model/        → JPA entities: Shipment, ShipmentLine, DeliveryAddress
enums/        → PackageShipment (AUTOMATIC | MANUAL), TypeShipment (B2B | B2C)
exceptions/   → global validation handler, ShipmentNotFoundException
```

```mermaid
erDiagram
    SHIPMENT ||--o{ SHIPMENT_LINE : contains
    SHIPMENT ||--|| DELIVERY_ADDRESS : "ships to"
    SHIPMENT {
        string shipmentNumber "8 digits, unique"
        enum packaging "AUTOMATIC | MANUAL"
        enum type "B2B | B2C"
        string edd "estimated delivery date"
    }
    SHIPMENT_LINE {
        string product
        string qty
    }
    DELIVERY_ADDRESS {
        string street
        string postCode
        string country
    }
```

## 🚀 Getting started

### Option 1 — Docker (recommended)

```bash
docker compose up --build
```

The API is then available at `http://localhost:8080`.

### Option 2 — Run locally

Requirements: Java 17+ and a MySQL server on `localhost:3306`.

```bash
./mvnw spring-boot:run
```

Configuration is read from environment variables:

| Variable      | Default                                         |
|---------------|-------------------------------------------------|
| `DB_URL`      | `jdbc:mysql://localhost:3306/shipmentdb?...`    |
| `DB_USERNAME` | `root`                                          |
| `DB_PASSWORD` | *(empty)*                                       |
| `PORT`        | `8080`                                          |

### Run the tests

```bash
./mvnw test
```

## 📡 API

| Method   | Endpoint                     | Description               | Success |
|----------|------------------------------|---------------------------|---------|
| `POST`   | `/shipment`                  | Create a shipment         | `201`   |
| `GET`    | `/shipment/{shipmentNumber}` | Get a shipment            | `200`   |
| `PUT`    | `/shipment/{shipmentNumber}` | Update a shipment         | `200`   |
| `DELETE` | `/shipment/{shipmentNumber}` | Delete a shipment         | `204`   |

### Example

```bash
curl -X POST http://localhost:8080/shipment \
  -H "Content-Type: application/json" \
  -d '{
    "shipmentNumber": "12345678",
    "packaging": "AUTOMATIC",
    "type": "B2B",
    "edd": "2026-12-24",
    "deliveryAddress": { "street": "12 Rue Hassan II", "postCode": "20000", "country": "Morocco" },
    "shipmentLines": [ { "product": "Laptop", "qty": "2" } ]
  }'
```

Validation error response:

```json
{
  "errors": [
    "shipmentNumber must be a number and must be equals to 8",
    "qty is required"
  ]
}
```

## 🛠️ Tech stack

Java 17 · Spring Boot 2.7 (Web, Data JPA, Validation) · Hibernate · MySQL 8 · Lombok · JUnit 5 + MockMvc · H2 · Docker · GitHub Actions
