"""Builds the QA documents; execution status is read from the real TestNG and Newman reports."""
import json, xml.etree.ElementTree as ET
from docx import Document
from openpyxl import Workbook
from openpyxl.styles import Alignment, Font, PatternFill

runs = {}
for cls in ET.parse("reports/testng/testng-results.xml").iter("class"):
    for m in cls.findall("test-method"):
        if m.get("is-config"): continue
        p = (m.findtext("params/param/value") or "").strip()
        runs[(cls.get("name").split(".")[-1], m.get("name"), p.split(" ")[0])] = m.get("status")
api = {e["item"]["name"].split(" ")[0]: ("FAIL" if any(a.get("error") for a in e.get("assertions", [])) else "PASS")
       for e in json.load(open("reports/newman-report.json"))["run"]["executions"]}
NAMES = {"PASS": "Passed", "FAIL": "Failed", "SKIP": "Skipped"}

# id | requirement | scenario | steps | test data | expected | class | method | first parameter
CASES = """
TC_REG_01|REQ-REG|Valid registration|Register, then log in|New unique email|Success message; login works|RegistrationTest|validRegistration|
TC_REG_02|REQ-REG|Invalid email|Submit registration|asha.shop.test|Email error|RegistrationTest|invalidRegistration|TC_REG_02
TC_REG_03|REQ-REG|Short password|Submit registration|abc|Password length error|RegistrationTest|invalidRegistration|TC_REG_03
TC_REG_04|REQ-REG|Duplicate email|Submit registration|demo@shop.test|Already registered error|RegistrationTest|invalidRegistration|TC_REG_04
TC_REG_05|REQ-REG|Missing name|Submit registration|Blank name|All fields required|RegistrationTest|invalidRegistration|TC_REG_05
TC_REG_06|REQ-REG|Missing email|Submit registration|Blank email|All fields required|RegistrationTest|invalidRegistration|TC_REG_06
TC_REG_07|REQ-REG|Missing password|Submit registration|Blank password|All fields required|RegistrationTest|invalidRegistration|TC_REG_07
TC_LOG_01|REQ-LOG|Valid login|Submit login|demo@shop.test / Demo@123|User shown as signed in|LoginTest|validLogin|
TC_LOG_02|REQ-LOG|Unknown user|Submit login|nobody@shop.test|Invalid credentials error|LoginTest|invalidLogin|TC_LOG_02
TC_LOG_03|REQ-LOG|Incorrect password|Submit login|Wrong@123|Invalid credentials error|LoginTest|invalidLogin|TC_LOG_03
TC_LOG_04|REQ-LOG|Empty credentials|Submit empty form|Blank|Required error|LoginTest|invalidLogin|TC_LOG_04
TC_LOG_05|REQ-LOG|Empty password|Submit login|Email only|Required error|LoginTest|invalidLogin|TC_LOG_05
TC_LOG_06|REQ-LOG|Logout|Log in, log out, open checkout|Demo user|Login page shown|LoginTest|logout|
TC_SRH_01|REQ-SRH|Search exact name|Search|Wireless Mouse|Only that product|SearchTest|search|TC_SRH_01
TC_SRH_02|REQ-SRH|Partial, lower case|Search|key|Mechanical Keyboard|SearchTest|search|TC_SRH_02
TC_SRH_03|REQ-SRH|Unavailable product|Search|Laptop|No products found|SearchTest|search|TC_SRH_03
TC_PRD_01|REQ-PRD|Product details|Open product 1|Product 1|Name, price, description, In stock|ProductDetailsTest|detailsOfAvailableProduct|
TC_PRD_02|REQ-PRD|Out of stock|Open product 4|Product 4|Out of stock; button disabled|ProductDetailsTest|outOfStockProduct|
TC_CRT_01|REQ-CRT|Add two products|Add to cart|Products 1, 2|2 lines; total 3098|CartTest|addProducts|
TC_CRT_02|REQ-CRT|Update quantity|Set quantity, Update|3|Total 1797|CartTest|updateQuantity|
TC_CRT_03|REQ-CRT|Remove product|Click Remove|Product 1|Cart empty|CartTest|removeProduct|
TC_CRT_04|REQ-CRT|Zero quantity|Update|0|Error; total unchanged|CartTest|invalidQuantity|0
TC_CRT_05|REQ-CRT|Negative quantity|Update|-2|Error; total unchanged|CartTest|invalidQuantity|-2
TC_CRT_06|REQ-CRT|Above stock|Update|999|Stock error; total unchanged|CartTest|invalidQuantity|999
TC_CHK_01|REQ-CHK|Missing name|Place order|Blank name|All fields required|CheckoutTest|invalidAddress|TC_CHK_01
TC_CHK_02|REQ-CHK|Missing address|Place order|Blank address|All fields required|CheckoutTest|invalidAddress|TC_CHK_02
TC_CHK_03|REQ-CHK|Missing city|Place order|Blank city|All fields required|CheckoutTest|invalidAddress|TC_CHK_03
TC_CHK_04|REQ-CHK|Missing PIN|Place order|Blank PIN|All fields required|CheckoutTest|invalidAddress|TC_CHK_04
TC_CHK_05|REQ-CHK|Invalid PIN|Place order|60001|PIN error|CheckoutTest|invalidAddress|TC_CHK_05
TC_CHK_06|REQ-CHK|Summary and confirmation|Check total, place order|Valid address|Total 1299; order ID|CheckoutTest|placeOrder|
TC_CHK_07|REQ-CHK|Guest checkout blocked|Open /checkout|Not logged in|Login page|CheckoutTest|guestCannotCheckout|
TC_DB_01|REQ-DB|Seed data|Run query|Seed script|4 products|DatabaseTest|seedData|
TC_DB_02|REQ-DB|Order totals|Run query|Seed script|No mismatches|DatabaseTest|orderTotals|
TC_DB_03|REQ-DB|Unique email|Insert duplicate|demo@shop.test|Constraint violation|DatabaseTest|uniqueEmail|
TC_DB_04|REQ-DB|No negative stock|Update stock|-1|Rejected|DatabaseTest|noNegativeStock|
"""
rows = []
for line in CASES.strip().splitlines():
    i, r, s, st, d, e, c, m, p = line.split("|")
    rows.append([i, r, s, st, d, e, f"{c}.{m}", NAMES.get(runs.get((c, m, p)), "Not Executed")])
for item in json.load(open("api-testing/DemoShop.postman_collection.json"))["item"]:
    i, title = item["name"].split(" ", 1)
    q = item["request"]
    rows.append([i, "REQ-API", title, q["method"] + " " + q["url"].replace("{{baseUrl}}", ""), q.get("body", {}).get("raw", "-"),
                 item["event"][0]["script"]["exec"][0].split("'")[1], "Postman/Newman", NAMES.get(api.get(i), "Not Executed")])
for i, r, s, st, d, e in [
    ("TC_MAN_01", "REQ-LOG", "Password is masked", "Type a password", "Any", "Characters hidden"),
    ("TC_MAN_02", "REQ-CHK", "Back button after order", "Order, then press Back and resubmit", "Valid", "No duplicate order"),
    ("TC_MAN_03", "REQ-CRT", "Layout on mobile width", "Open cart at 375px", "-", "No clipped controls")]:
    rows.append([i, r, s, st, d, e, "Manual", "Not Executed"])

def sheet(path, head, data, widths, extra=None):
    wb = Workbook(); ws = wb.active; ws.title = "Data"
    ws.append(head)
    for row in data: ws.append(row)
    for row in ws.iter_rows():
        for c in row: c.font = Font(name="Arial"); c.alignment = Alignment(wrap_text=True, vertical="top")
    for c in ws[1]: c.font = Font(name="Arial", bold=True); c.fill = PatternFill("solid", fgColor="DDEBF7")
    for n, w in enumerate(widths): ws.column_dimensions[chr(65 + n)].width = w
    ws.freeze_panes = "B2"; ws.auto_filter.ref = ws.dimensions
    if extra: extra(wb)
    wb.save("documentation/" + path)

def summary(wb):
    s = wb.create_sheet("Summary"); s.column_dimensions["A"].width = 18
    for n, k in enumerate(["Passed", "Failed", "Skipped", "Not Executed"], 1):
        s.append([k, f'=COUNTIF(Data!H:H,A{n})'])
    s.append(["Total", "=SUM(B1:B4)"])

sheet("Test_Cases.xlsx", ["ID", "Requirement", "Title", "Steps", "Test data", "Expected result", "Automated by", "Execution status"],
      rows, [12, 12, 28, 32, 28, 34, 36, 16], summary)
reqs = {"REQ-REG": "User registration", "REQ-LOG": "Login and logout", "REQ-SRH": "Product search", "REQ-PRD": "Product details",
        "REQ-CRT": "Shopping cart", "REQ-CHK": "Checkout", "REQ-API": "Product REST API", "REQ-DB": "Database integrity"}
sheet("Test_Scenarios.xlsx", ["Scenario ID", "Requirement", "Scenario", "Type"],
      [[r[0].replace("TC_", "TS_"), r[1], "Verify: " + r[2], "Manual" if r[6] == "Manual" else "Automated"] for r in rows], [14, 14, 50, 14])
sheet("Requirement_Traceability_Matrix.xlsx", ["Requirement", "Description", "Test cases", "Cases", "Passed", "Not executed"],
      [[k, v, ", ".join(x[0] for x in rows if x[1] == k), sum(x[1] == k for x in rows),
        sum(x[1] == k and x[7] == "Passed" for x in rows), sum(x[1] == k and x[7] == "Not Executed" for x in rows)] for k, v in reqs.items()],
      [14, 24, 80, 8, 10, 14])
BUGS = [
    ["BUG-001", "API corrupts a product name containing an escaped double quote", 'POST /api/products with JSON name 15\\" Monitor Stand, price 900',
     'Name stored as: 15" Monitor Stand', '201 Created but name stored as "15\\" (rest of name lost)', "Medium", "Open", "Exploratory curl request"],
    ["BUG-002", "API accepts price sent as a string", 'POST /api/products {"name":"Cable","price":"99"}',
     "400, price must be a JSON number", "201 Created", "Low", "Open", "Exploratory curl request"]]
sheet("Bug_Reports.xlsx", ["ID", "Summary", "Steps", "Expected", "Actual", "Severity", "Status", "Found by"], BUGS, [10, 40, 45, 30, 34, 10, 10, 22])

count = {k: sum(r[7] == k for r in rows) for k in ("Passed", "Failed", "Skipped", "Not Executed")}
def doc(path, title, sections):
    d = Document(); d.add_heading(title, 0)
    for h, body in sections:
        d.add_heading(h, 1)
        for line in body: d.add_paragraph(line, style="List Bullet")
    d.save("documentation/" + path)
doc("Test_Plan.docx", "Test Plan: Demo Shop", [
    ("Objective", ["Verify registration, login, search, product details, cart, checkout, product API and database rules."]),
    ("In scope", list(reqs.values())),
    ("Out of scope", ["Payments, performance, security testing, production data."]),
    ("Approach", ["Selenium + TestNG with Page Object Model; data-driven from CSV.", "Postman/Newman and REST Assured for the API.", "JDBC checks on a separate test schema (the demo app keeps its data in memory)."]),
    ("Environment", ["JDK 17 or later, Maven, Chrome or Firefox, MySQL 8."]),
    ("Entry criteria", ["Code compiles; app starts; test database seeded."]),
    ("Exit criteria", ["All planned cases executed; no open Critical or High defects."]),
    ("Risks", ["Demo app is small and in memory, so results do not predict behaviour of a real shop."])])
doc("Test_Summary_Report.docx", "Test Summary Report (28 December 2026)", [
    ("Results by test case", [f"{k}: {v}" for k, v in count.items()] + [f"Total: {len(rows)}"]),
    ("Executed environment", ["OpenJDK 21, Selenium 4.35.0, TestNG 7.5, headless Firefox 153 ESR, MariaDB 10.11, Newman 6.2.1.", "Built with javac, not Maven."]),
    ("Not executed", ["REST Assured tests, Cucumber scenarios, Maven test run, Chrome, MySQL server, Jenkins, GitHub Actions.", "Manual cases TC_MAN_01 to TC_MAN_03."]),
    ("Defects", [f"{b[0]} ({b[5]}, {b[6]}): {b[1]}" for b in BUGS]),
    ("Assessment", ["Executed cases passed. Two defects are open. Release readiness is not established until the unexecuted items are run."])])
print(count, len(rows))
