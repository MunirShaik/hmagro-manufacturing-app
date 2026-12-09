# HM Agro – Plough Manufacturing Management

Spring Boot 3.5 / Java 21 / PostgreSQL / Thymeleaf application.

## Included in this starter
- Dashboard for parts, raw materials, active production orders and low-stock alerts.
- Parts Master seeded from the supplied `Plough_Parts_Filled.xlsx` (178 records).
- Raw Material register with grade, specification, unit, stock, reorder level, rate and storage location.
- Production order creation and tracking.
- Stage update log with operator, quantity, status and remarks.
- Standard workflow: Material Planning → Cutting → Drilling → Bending/Forming → Machining → Fabrication → Welding → Sub-Assembly → Final Assembly → Quality Inspection → Painting → Tagging → Finished Goods.

## Requirements
- Java 21
- Maven 3.9+
- PostgreSQL 14+

## Database setup
```sql
CREATE DATABASE hmagro_plough;
```

Default local connection is `jdbc:postgresql://localhost:5432/hmagro_plough`, username `postgres`, password `postgres`.

Set environment variables to override:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `PORT`

## Run
```bash
mvn spring-boot:run
```
Open http://localhost:8080

On first startup, the application imports the 178 parts from `src/main/resources/data/plough-parts.csv`. It only seeds when the parts table is empty. Hibernate creates/updates the tables automatically (`ddl-auto=update`).

## Important scope notes
This is a working first version / foundation. It provides editable master data, material stock balances, production orders and stage history. It does **not yet** automatically deduct material consumption, manage supplier purchase orders or invoices, calculate a bill of materials, or generate finished-goods serial labels. Those should be implemented as the next phase after confirming your actual plough BOM and shop-floor process. Stage names are starter defaults and can be customized in code.
