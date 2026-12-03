# Repository Guidelines

**`CLAUDE.md` is the full, authoritative guide for this repository** (package layout, API/validation/paging/Excel patterns, frontend standards). Read it before changing code. This file is only a short summary; when the two differ, `CLAUDE.md` wins.

## Language

Replies to the user, code comments and UI texts are in Korean (한글). Code identifiers, paths, commands and error texts stay as they are.

## Project Structure

Operation Hub is a Java 17, Spring Boot 4.1.2 application packaged as a WAR (JSP views), with MyBatis on MySQL.

- `src/main/java/com/operation/hub/`: shared building blocks (`annotation`, `enums`, `exception`, `interfaces`, `model`, `util`, `validation`, `validator`), `common` (shared `service` / `mapper` / `web`), `config`, one top-level package per domain (`admin` = HR Table and PM/TS), and `sample` (static publishing screens).
- `src/main/resources/`: MyBatis mapper XML (`mybatis/mapper/<group>/`), static assets (`static/assets/`), Excel upload forms (`excel/guide/`), sample JSON data, `table.sql` (DDL).
- `src/main/resources-local|dev|prod/application.yml`: one complete config per environment, selected by Maven profile (`-Pdev`, `-Pprod`; default `local`). A shared setting must be changed in all three.
- `src/main/webapp/WEB-INF/views/`: JSP pages (`include/` shared pieces, `admin/` real screens, `sample/` publishing pages).
- `src/test/java/com/operation/hub/`: tests, mirroring the production packages.

New screens copy the HR Table pattern (`admin/HrTableController` → `HrTableService` → `HrTableMapper` + XML, `views/admin/hr-table.jsp`).

## Build, Test, and Development Commands

Use the Maven wrapper with JDK 17 (`./mvnw` in Bash, `.\mvnw.cmd` in PowerShell):

- `./mvnw spring-boot:run`: run locally on http://localhost:8090.
- `./mvnw test`: run all tests; `./mvnw test -Dtest=HrTableControllerTest` for one class.
- `./mvnw clean package [-Pdev | -Pprod]`: build the WAR in `target/`.

## Coding Style

- Java: four-space indentation, explicit imports, Lombok. One-line comments are `//`. `@Transactional` per service method. Method names follow showcle (`findAll`, `countAll`, `findByIdx`, `insert`, `update`, `delete`).
- JavaScript: four-space indentation, each script one strict-mode IIFE, no `var`, `async` / `await`, `//` comments only, shared helpers on `window.siemens` (`siemens.fetch`, `siemens.alert`, `siemens.modal`, `siemens.dataTable`, `siemens.grid`). No jQuery, no native `fetch` / `alert` / `confirm` in screens.
- Element ids are kebab-case (`search-form`); `name` attributes are the model's camelCase field names.
- No linter or formatter is configured.

## Testing

JUnit Jupiter with Spring Boot test support. Each real screen has a controller test (`@SpringBootTest` + `@AutoConfigureMockMvc`, the mapper replaced with `@MockitoBean`, requests sent `with(csrf())`). Test classes are named `*Test`. Run `./mvnw test` before committing.

## Commits

Commit subjects are short Korean descriptions of the change (`PM/TS 관리 적용`). Keep changes focused.

## Security & Configuration

Never commit plain-text passwords: use `ENC(...)` (Jasypt) or environment variables. Request values are XSS-escaped on input, so stored values are already escaped. `config/SecurityConfig` currently permits every URL; CSRF stays on.
