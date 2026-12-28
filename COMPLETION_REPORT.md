# Project completion report

**Implemented:** demo shop; registration, login, search, product details, cart and checkout automation; Page Object Model; CSV data providers; failure screenshots; Postman collection; REST Assured and Cucumber code; SQL scripts; six QA documents; Jenkinsfile; GitHub Actions workflow.

**Executed:** 35 TestNG tests passed, 0 failed; 11 Newman requests (39 assertions) passed.

**Not verified:** Maven dependency resolution and `mvn test`; compilation and execution of REST Assured and Cucumber code; Chrome; MySQL server (MariaDB was used); Jenkins; GitHub Actions. Maven Central was not reachable from the build environment.

**Limitations:** the demo shop keeps data in memory and is not connected to the database; no payments; passwords are stored in plain text in the demo app; no CSRF protection. Do not expose it publicly.

**Open defects:** BUG-001 and BUG-002 (see Bug_Reports.xlsx).

## Publish to GitHub
1. Create an empty repository on github.com (no README).
2. In the project folder:
```bash
git init
git add .
git commit -m "E-commerce test automation framework"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
git push -u origin main
```
3. Open the Actions tab. This is the first real Maven, Chrome, REST Assured and Cucumber run; fix any failure before quoting those in a resume.
