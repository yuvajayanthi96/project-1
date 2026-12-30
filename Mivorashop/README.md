# Mivorashop — Pure Java & Hibernate ORM 6.x Backend

A clean, modular Maven backend project built exclusively with **Java 17, Hibernate ORM 6.6.15.Final, HQL, Entity Mapping, JDBC, and MySQL 8** (no Spring Boot, no Spring Framework, no HTML/CSS/JavaScript).

## Project Structure
```text
Mivorashop/
├── pom.xml
├── run-mivora.ps1
├── sql/
│   └── mivorashop_schema.sql          # Full MySQL 8 DDL, constraints, seed data & SELECT checks
└── src/main/
    ├── resources/
    │   └── hibernate.cfg.xml          # MySQL dialect, credentials, SQL logging, entity mappings
    └── java/com/mivorashop/
        ├── config/
        │   └── HibernateConfig.java   # Builds Configuration (MySQL default, optional H2 override)
        ├── util/
        │   ├── HibernateUtil.java     # Singleton SessionFactory lifecycle & tx helpers
        │   └── PasswordUtil.java      # PBKDF2-HMAC-SHA256 password hashing
        ├── entity/
        │   ├── UserRole.java          # Enum (@Enumerated STRING)
        │   ├── OrderStatus.java       # Enum (@Enumerated STRING)
        │   ├── User.java              # @OneToOne -> UserProfile, @OneToMany -> Order, @Transient, @Temporal, @NamedQueries
        │   ├── UserProfile.java       # @OneToOne inverse side
        │   ├── Category.java          # @OneToMany -> Product
        │   ├── Tag.java               # @ManyToMany <-> Product
        │   ├── Product.java           # @ManyToOne Category/Seller, @ManyToMany @JoinTable, @Transient, @NamedQueries
        │   ├── Order.java             # @ManyToOne User, @OneToMany(EAGER, orphanRemoval) OrderItem
        │   └── OrderItem.java         # @ManyToOne Order/Product
        ├── dto/
        │   └── CategoryStatsDTO.java  # HQL constructor projection DTO
        ├── dao/
        │   ├── UserDAO.java
        │   ├── CategoryDAO.java
        │   ├── TagDAO.java
        │   ├── ProductDAO.java
        │   ├── OrderDAO.java
        │   └── HqlReportDAO.java      # All HQL features + Native SQL comparison
        ├── service/
        │   ├── UserService.java
        │   ├── CatalogService.java
        │   └── OrderService.java
        └── main/
            └── MivorashopApplication.java  # Interactive 20-option console application
```

## Run in MySQL Mode (Default)
1. Create the database with `sql/mivorashop_fresh_db.sql` if needed.
2. Update `hibernate.connection.username` and `hibernate.connection.password` in `src/main/resources/hibernate.cfg.xml` (or set `MIVORA_DB_USER` / `MIVORA_DB_PASSWORD`).
3. Run:
   ```powershell
   .\run-mivora.ps1 -Mode mysql
   ```

## Run in VS Code
Open `MivorashopApplication.java`, use **Run and Debug**, and select **Mivorashop (MySQL)**.
The launch configuration is in `.vscode/launch.json`.

## Run Verification Without MySQL (Embedded H2 in MySQL Mode)
```powershell
.\run-mivora.ps1 -Mode h2
```

## Run in Eclipse / IntelliJ IDEA
- **Eclipse:** File → Import → Existing Maven Projects → select `Mivorashop/` → Right-click `MivorashopApplication.java` → Run As → Java Application.
- **IntelliJ IDEA:** File → Open → select `Mivorashop/pom.xml` → Open as Project → Run `MivorashopApplication.main()`.
