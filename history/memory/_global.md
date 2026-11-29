# Global Architecture Decisions

- **Stack**: Spring Boot 3.5.14, Java 21, Spring Security 6, Spring Data JPA (MySQL), Thymeleaf + Tailwind CSS (CDN), JasperReports.
- **Database Schema Policy**: `application-local.properties` runs with `spring.jpa.hibernate.ddl-auto=validate`. Never rely on Hibernate auto-DDL; every schema change must be accompanied by an explicit SQL migration script in `src/main/resources/db/`.
- **Legacy Coexistence**: Legacy Servlet/JSP/DAO classes under `src/main/java/{controller,dao,model,service}` and `src/main/webapp/` remain untouched; active Spring Boot code lives exclusively under `com.construplan.*`.
- **Language & Code Policy**: New Java classes, methods, DTOs, variables, and internal symbols in English; comments (explaining *why*), UI copy, API user messages, and walkthroughs in Spanish.
- **Security Architecture**: Dual `SecurityFilterChain` — stateless JWT (`HS256`) for `/api/v1/**` (mobile/iOS) and stateful session + CSRF for web views.
