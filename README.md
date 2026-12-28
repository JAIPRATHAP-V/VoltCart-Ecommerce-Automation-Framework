# E-Commerce Test Automation Framework

UI, API and database test automation for a small demo shop that ships with the project, so no third-party website is needed.

## Technology stack
Java 17+, Selenium 4, TestNG, Maven, Page Object Model, Cucumber, Postman/Newman, REST Assured, MySQL, Jenkins, GitHub Actions.

## Storefront design (VoltCart)
Navy and purple theme, header search and cart count, home page with hero, offers and categories, product cards, and responsive layouts (breakpoints 850px and 600px).

- Styles and product illustrations are local files in `src/main/resources/static`, served at `/assets/`. No internet or front-end build is needed.
- Edit the CSS or SVG files, rebuild (`mvn compile exec:java`) and reload.
- Ratings, list prices and discount badges are sample display values; cart and checkout charge the actual product price.
- Keep element IDs, field names and the `item` row class unchanged, because the tests use them. The header is deliberately not sticky so it cannot cover click targets.

## Architecture
| Path | Contents |
|---|---|
| src/main/java/com/shop/app | Demo shop (web pages and /api/products), in-memory data |
| src/main/java/com/shop/pages | Page objects with explicit waits |
| src/main/java/com/shop/utilities | Driver factory, config, CSV reader |
| src/test/java/com/shop/{tests,api,bdd} | TestNG, REST Assured, Cucumber |
| src/test/resources/features | Gherkin |
| test-data/ | DataProvider CSV files |
| api-testing/ | Postman collection |
| sql/ | Schema, seed and validation queries |
| documentation/ | Plan, scenarios, cases, defects, traceability, summary |

Each UI test uses a new browser. A failed test saves a screenshot to `screenshots/`.

## Installation
Install JDK 17+, Maven 3.8+, Chrome or Firefox, and optionally MySQL 8 and Node.js (for Newman). Selenium Manager fetches the browser driver (internet needed on first run).

## Running (from the project root)
```bash
mvn clean test -Dsuite=testng.xml            # UI + database (database skips without db.url)
mvn clean test                               # everything, incl. REST Assured and Cucumber
mvn clean test -Dbrowser=firefox -Dheadless=false
mvn compile exec:java                        # start the demo shop on http://127.0.0.1:8080
newman run api-testing/DemoShop.postman_collection.json   # with the shop running
```
Demo login: `demo@shop.test` / `Demo@123`

### Database tests
`sql/01_schema.sql` drops and recreates the database `ecommerce_test`.
```bash
mysql -u root -p < sql/01_schema.sql
mysql -u root -p < sql/02_seed.sql
mvn test -Ddb.url=jdbc:mysql://localhost:3306/ecommerce_test -Ddb.user=root -Ddb.password=YOUR_PASSWORD
```
The demo shop does not write to this database; the tests check schema rules and seed data.

### Without Maven
See `scripts/run-local.sh` (UI and database tests only).

## Test results (28 December 2026)
| What | Result |
|---|---|
| TestNG UI + database | 46 passed, 0 failed, 0 skipped (OpenJDK 21, TestNG 7.5, headless Firefox, MariaDB) |
| Postman collection (Newman) | 11 requests, 39 assertions, 0 failed |
| Failure screenshot | Checked with a temporary failing test |
| REST Assured, Cucumber, Maven build, Chrome, MySQL, Jenkins, GitHub Actions | **Not run** |

Reports: `reports/testng/emailable-report.html`, `reports/newman-cli.txt`. Open defects: `documentation/Bug_Reports.xlsx`.
The documents are regenerated with `python3 scripts/generate_docs.py` (needs python-docx, openpyxl, and fresh reports in `reports/`).

## Screenshots
### Home
![Home](documentation/screenshots/home.png)
### Products
![Products](documentation/screenshots/products.png)
### Product details
![Product details](documentation/screenshots/product.png)
### Login
![Login](documentation/screenshots/login.png)
### Register
![Register](documentation/screenshots/register.png)
### Cart
![Cart](documentation/screenshots/cart.png)
### Checkout
![Checkout](documentation/screenshots/checkout.png)
### Tablet
![Tablet](documentation/screenshots/home-tablet.png)
### Mobile
![Mobile](documentation/screenshots/home-mobile.png)
### Mobile cart
![Mobile cart](documentation/screenshots/cart-mobile.png)

## Jenkins
Create a Pipeline job from this repository; the `Jenkinsfile` needs a Linux agent with JDK, Maven and Chrome.

## Future improvements
Persist the shop to MySQL, run browsers in parallel, add more BDD features, fix the open defects.
