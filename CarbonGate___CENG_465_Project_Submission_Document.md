# **CENG 465 Distributed Computing – Project Submission Document** 

|Field|Details|
|---|---|
|**Project Title**|CarbonGate: A CBAM Embedded-Emissions Calculation and Reporting API|
|**Type**|RESTful Web Service|
|**Version**|0.1 (project proposal)|
|**Date**|13.12.2026|



## **1. Project Summary** 

CarbonGate is a REST API that helps Turkish producers of steel, aluminium, cement and fertilizer calculate the embedded emissions of their exports, have them checked by an accredited verifier, and pass them to their EU importers in a form that fits the importers' CBAM declarations. 

The EU's Carbon Border Adjustment Mechanism (CBAM) entered its definitive period on 1 January 2026. Importers must now buy and surrender certificates for the emissions embedded in imported goods, and that cost lands on Turkish exporters. An importer can use verified data from the producer or fall back on EU default values, which are set high on purpose and carry a mark-up of 10% in 2026, 20% in 2027 and 30% from 2028. Fastmarkets estimates the 2026 bill for Turkish goods at about €1.7 billion under default values. 

Today this data moves through Excel sheets, e-mails and consultants. Producer, importer and verifier each hold their own copy, and tracing a shipment back to its installation, batch and energy use is close to impossible. 

CarbonGate brings the whole chain into one API: 

1. **Ingestion.** Producers submit installations, fuel and electricity use and production batches, by hand or from their ERP. 

2. **Calculation.** The engine computes direct, indirect and precursor emissions per batch following the EU method. 

3. **Comparison.** Actual values are compared with EU defaults, mark-up included, to show the certificate savings. 

4. **Verification.** An accredited verifier reviews and approves the result, after which the data is locked. 

5. **Sharing and reporting.** Approved data goes to the importer shipment by shipment and exports in a format that follows the annual CBAM declaration. 

From a distributed-systems view, the project deals with duplicate ERP events (idempotent ingestion), long-running calculations (an asynchronous job queue served by several workers), and three independent organisations working on the same data (role-based access and an append-only audit log). 

**Expected outcomes:** 

- A documented REST API with 24 endpoints and four roles: ADMIN, PRODUCER, IMPORTER and VERIFIER. 

- A calculation engine for steel and aluminium, covered by unit tests. 

- A savings report comparing actual and default values. 

- A Docker Compose demo on sample data from a Turkish steel plant. 

In the longer term, the same data model can serve both EU CBAM and Türkiye's new Emissions Trading System (TR-ETS), so a producer reports once for both. 

## **2. Project Team** 

|Name|Student Number|Contribution|
|---|---|---|
|Zeynep Yamaç|23118080080|API design, registry CRUD (installations, processes,<br>products, batches), CBAM calculation engine (direct,<br>indirect and precursor emissions), default-value<br>comparison and savings, verification workflow and<br>immutable snapshots, declaration reporting and<br>statistics endpoints, unit tests. Shared: data model,<br>demo data, report writing|
|Büşra Arslan|22118080007|PostgreSQL schema and Flyway, authentication and<br>RBAC, asynchronous job queue and workers, idempotent<br>ERP ingestion, shipments and sharing permissions,<br>outbox and webhooks, audit log, Docker and CI,<br>integration and load tests, Swagger documentation.<br>Shared: data model, demo data, report writing|



## **3. Problem Definition** 

### **Why this project?** 

Under CBAM, carbon has become a direct cost of exporting to the EU. The only way to lower that cost is to provide verified actual emission data, and most Turkish producers have nothing in place to generate or share it. 

- **The obligation is live.** The definitive period started on 1 January 2026 (European Commission, Access2Markets), and importers must now surrender certificates for embedded emissions. 

- **Türkiye is heavily exposed.** Türkiye, China and India were the main origin countries in the first reporting window (SteelOrbis). Fastmarkets put the 2026 CBAM cost of Turkish goods at about €1.7 billion under default values. 

- **Defaults are deliberately costly.** Without actual data, EU defaults apply plus a mark-up of 10% (2026), 20% (2027) and 30% from 2028 (SCS Global Services). 

- **Actual data needs a verifier.** Emissions must be calculated with the prescribed methods and confirmed by an independent, EU-accredited verifier; a producer's own declaration is not 

enough (IISD). The first annual declaration and certificate surrender, for 2026 imports, is due on 30 September 2027. 

- **A domestic system is on its way.** The TR-ETS pilot covers 2026 and 2027 (ICAP) and applies to installations emitting 50,000 tCO₂e a year or more (Argus). A carbon price paid at home can reduce the CBAM bill, so the two systems need the same underlying data. 

### **Who is affected, and what challenges exist today?** 

- **Turkish producers of steel, aluminium, cement and fertilizer.** Mid-sized firms are hit hardest because they rarely have a team that monitors emissions installation by installation. 

- **EU importers (authorised CBAM declarants).** They have to collect consistent, verified data from hundreds of suppliers. 

- **Verifiers and consultants.** They assemble evidence from Excel files, e-mails and PDFs. 

### **Why existing systems fail** 

1. **Tools are built for the importer.** Most CBAM software helps an EU importer collect data from suppliers. Few help a Turkish producer enter its data once and share it with several customers. 

2. **Integration is weak.** Data is gathered through surveys and forms. A repeatable feed from the producer's ERP or energy monitoring system is rare. 

3. **The verification chain is broken.** Calculation, verification and sharing happen in separate tools, so it is hard to show which shipment rests on which verified figure. 

4. **Price and language.** Enterprise products are quoted case by case and come in English, which puts them out of reach for most Turkish SMEs. 

## **4. State of the Art & Current Situation** 

The CBAM software market is full of enterprise products from large consultancies and software vendors. They share one trait: the EU importer is the customer, and the producer is a supplier who sends data. 

|System|What it does|Gap|
|---|---|---|
|PwC Carbon<br>Border Manager<br>(SAP Store)|CBAM compliance management, cost<br>scenarios, guided data collection|SaaS with on-request pricing; tied<br>to the SAP ecosystem|
|Deloitte CBAM<br>Compliance<br>Manager|Collects supplier and import emissions,<br>automates distribution, produces audit-<br>ready XML declarations|Importer and customs focused;<br>sold together with consulting|
|Assent CBAM|Step-by-step calculator for suppliers' actual<br>emissions|Main customer is the importer;<br>locks producer data into a single<br>customer relationship|
|IntegrityNext<br>CBAM|Compares supplier and default values,<br>produces registry-ready XML|Survey-based; limited automatic<br>ERP data flow|
|Sphera CBAM|Compliance templates, automatic emission|Enterprise scale and price; heavy|



|System|What it does|Gap|
|---|---|---|
||calculation, consulting|for SME producers|
|EU free Excel<br>communication<br>template|Standard table for installation operators to<br>send emission data to importers|Filled manually; no versioning,<br>verification workflow or API|



### **Novelty of CarbonGate** 

- **Producer first: enter once, share many times.** A Turkish producer enters its data once, has it verified, and shares it with each EU customer shipment by shipment. 

- **API first, with ERP integration.** Production and energy data flow in through idempotent calls. If the same record arrives twice, it is processed once. 

- **Traceability end to end.** Every shipment points to the verified emission snapshot it relies on and to the verifier who approved it. Approved data cannot be edited. 

- **Savings made visible.** For each batch we compute how many certificates the actual figure saves compared with the default value plus mark-up. That gives the producer a concrete number for price negotiations. 

- **Built for Türkiye.** Turkish documentation, a data model that can also serve TR-ETS, and pricing that SMEs can afford. 

**Initial scope.** To stay deliverable in six weeks and stand apart from generic CBAM calculators, version 0.1 focuses on one case: an electric-arc-furnace (EAF) steel installation in Türkiye exporting CN-coded steel products to the EU. The demo uses one sample installation, a handful of CN codes from the EU defaultvalue tables, one importer tenant and one verifier tenant. Aluminium is the second product on the same engine. Cement and fertilizer exist in the data model as product categories, but their calculation rules are built only if time allows (see the cut plan in Section 9). 

## **5. Proposed Solution** 

### **System Overview** 

|Component|Choice|Rationale|
|---|---|---|
|Framework|Spring Boot 4 (Java 21)|Spring Web, Security and Data in one stack<br>for API, security and data access|
|Data store|PostgreSQL 16 + Spring Data<br>JPA + Flyway|Relational model (installation → process →<br>batch → shipment), transactional<br>consistency, versioned schema|
|Authentication|JWT (user sessions) + API Key<br>(ERP integration)|Humans log in; machines send data with`X-`<br>`API-Key`|
|Authorisation|ADMIN, PRODUCER,<br>IMPORTER, VERIFIER roles +|Each organisation sees only its own and<br>explicitly shared data|



|Component|Choice|Rationale|
|---|---|---|
||tenant (company) isolation||
|Async jobs|PostgreSQL-based job queue +<br>multiple workers|Distributed job processing without an extra<br>message broker|
|Event notification|Transactional outbox +<br>webhooks|At-least-once, de-duplicated notification of<br>the importer after verification|
|Documentation|springdoc-openapi (Swagger<br>UI)|All endpoints documented automatically|
|Deployment|Docker Compose: 2 API<br>instances + 2 workers +<br>PostgreSQL + Nginx|Single-command start; horizontal scaling can<br>be demonstrated|



### **Modular Architecture** 

The system is split into modules with one job each. 

- **identity:** users, companies (tenants), roles, JWT and API keys. 

- **registry:** installations, production processes, products (CN codes) and production batches. 

- **ingestion:** idempotent intake of energy, fuel and production data from ERP systems. 

- **calculation:** direct, indirect and precursor emissions per the EU method, with versioned defaultvalue and mark-up tables. It has no framework dependency, so it is easy to test. 

- **verification:** review, comment and approval flow. An approved calculation is stored as an immutable snapshot. 

- **sharing:** shipments, importer permissions, webhook notifications and declaration reports. 

- **audit:** an append-only log of who changed what and when. 

### **Key Features** 

- **CRUD** for installations, processes, products, production batches and shipments. 

- **Authentication and role-based access:** JWT and API key, four roles, tenant isolation. 

- **Analytics and reporting:** embedded emissions per batch and shipment, actual-versus-default comparison, estimated certificate savings and an annual declaration export. 

- **Live information:** emission intensity per installation (tCO₂e per tonne of product), verification status, and an immediate webhook to the importer. 

### **Architecture Flow** 

```
ERP / Client ──► Nginx ──► API instance 1..2 ──► PostgreSQL
                                │                    ▲   ▲
                                ▼                    │   │
                        Job queue (PostgreSQL)  ──► Worker 1..2
                                │
                                ▼
                   Outbox processor ──► Importer webhook
```

1. The producer's ERP sends energy and production data. 

2. The API stores it, queues a calculation job and immediately returns a job ID ( <mark>`202 Accepted`</mark> ). 

3. A worker picks up the job and writes the result. If a worker crashes, another one takes over. 

4. The verifier approves the calculation and a snapshot is created. 

5. The importer is notified by webhook, with retries on failure. 

## **6. API Definitions and Endpoints (≥15)** 

The API exposes **24 endpoints** , all under <mark>`/api` ,</mark> all JSON, all documented in Swagger UI. The Role column shows who may call each one; ADMIN can call all of them. 

|#|Method|Endpoint|Description|Role|
|---|---|---|---|---|
|1|POST|/api/auth/register|Register company and first user|Public|
|2|POST|/api/auth/login|Authenticate; returns JWT|Public|
|3|POST|/api/api-keys|Create API key for ERP integration|PRODUCER|
|4|POST|/api/installations|Register installation (location, activity,<br>capacity)|PRODUCER|
|5|GET|/api/installations|List the company's installations|PRODUCER|
|6|GET|/api/installations/{id}|Installation details and emission-<br>intensity summary|PRODUCER,<br>VERIFIER|
|7|PUT|/api/installations/{id}|Update installation|PRODUCER|
|8|POST|/api/installations/{id}/<br>processes|Define production process (e.g. electric<br>arc furnace)|PRODUCER|
|9|POST|/api/installations/{id}/<br>energy-readings|Submit fuel and electricity<br>consumption; Idempotency-Key<br>required|PRODUCER|
|10|POST|/api/installations/{id}/<br>carbon-prices|Record carbon price paid in country of<br>origin (e.g. TR ETS)|PRODUCER|
|11|POST|/api/production-<br>batches|Create production batch (CN code,<br>quantity, period)|PRODUCER|
|12|GET|/api/production-<br>batches/{id}|Batch details|PRODUCER,<br>VERIFIER|
|13|POST|/api/production-<br>batches/{id}/calculatio<br>ns|Start emission calculation; returns 202<br>and job ID|PRODUCER|
|14|GET|/api/jobs/{jobId}|Async job status (pending, running,<br>done, failed)|PRODUCER|



|#|Method|Endpoint|Description|Role|
|---|---|---|---|---|
|15|GET|/api/production-<br>batches/{id}/embedde<br>d-emissions|Direct, indirect and precursor emission<br>breakdown (tCO₂e/t)|PRODUCER,<br>VERIFIER,<br>IMPORTER|
|16|GET|/api/default-<br>values?cnCode=&coun<br>try=&year=|EU default value and that year's mark-<br>up|All roles|
|17|POST|/api/verifications|Request verifier approval for a<br>calculation|PRODUCER|
|18|PUT|/api/verifications/{id}|Approve, or reject with reason;<br>approval creates snapshot|VERIFIER|
|19|POST|/api/shipments|Create shipment and link verified<br>batches|PRODUCER|
|20|GET|/api/shipments/{id}/e<br>missions|Verified emission data and snapshot<br>summary|IMPORTER|
|21|POST|/api/webhooks|Register webhook for verification and<br>shipment events|IMPORTER|
|22|GET|/api/reports/cbam-<br>declaration?year=|Export aligned with annual CBAM<br>declaration (JSON/XML)|IMPORTER|
|23|GET|/api/statistics/default-<br>vs-actual-savings|Difference between actual and mark-<br>up-adjusted default values; estimated<br>certificate saving|PRODUCER,<br>IMPORTER|
|24|GET|/api/audit-logs|Change history per record|ADMIN,<br>VERIFIER|



### **Behavioural Rules** 

- **Idempotency.** A repeated POST with the same <mark>`Idempotency-Key`</mark> is not processed again; the first response is returned. 

- **Asynchronous jobs.** Calculations return <mark>`202 Accepted`</mark> and a job URL; the job status becomes <mark>`DONE`</mark> when the result is ready. 

- **Immutability.** Data tied to an approved calculation cannot be changed ( <mark>`409 Conflict`</mark> ); a new calculation version is needed. 

- **Tenant isolation.** Another company's record returns <mark>`404` ,</mark> so its existence is not revealed. 

- **Access control and limits.** <mark>`401`</mark> without credentials, <mark>`403`</mark> for the wrong role, <mark>`429`</mark> when a plan's rate limit is exceeded. List endpoints are paginated. 

## **7. Market Potential & Monetization Model** 

CarbonGate can be sold as a SaaS, priced per installation. The producer pays; importers and verifiers use it for free. That way each new producer brings its own customers and verifier onto the platform. 

### **Target Users** 

- **Primary:** Turkish steel, aluminium, cement and fertilizer exporters to the EU, especially midsized firms without an in-house emissions team. 

- **Secondary:** EU authorised CBAM declarants and customs brokers who buy from these producers. 

- **Shared:** accredited verifiers and CBAM consultants who handle several clients from one panel. 

### **Revenue Model (prices are proposals)** 

|Plan|Price|Includes|
|---|---|---|
|Starter|Free|1 installation, 10 production batches/month,<br>default-value comparison, 1,000 API calls/month|
|Professional|€149 per<br>installation/month|Unlimited batches, ERP integration, verification<br>workflow, webhooks, annual declaration export|
|Enterprise|Quote-based|Multi-installation groups, on-premises<br>deployment, SLA, custom ERP connectors (SAP,<br>Logo, Netsis), TR ETS reporting|
|Consultant / Verifier|€29 per client/month|Manage multiple producers from one panel, bulk<br>review tools|



**Additional revenue:** per-call charges above plan limits, ERP integration setup, and bulk memberships through chambers of industry and exporters' associations. 

### **Market Size** 

- **Turkish exposure.** Fastmarkets estimates the 2026 CBAM cost of Turkish goods at about €1.7 billion under default values. Every percentage point of that bill that actual data removes is a direct saving. 

- **Demand.** More than 12,000 companies applied for CBAM authorisation in the first week of the definitive period (SteelOrbis). 

- **Exports.** Türkiye's steel exports to the EU fell to 2.8 million tonnes in the first seven months of 2026, and industry representatives name CBAM as a significant factor (S&P Global). 

- **Wider market.** Green technology and sustainability software, which includes carbon accounting and ESG reporting, is expected to grow from $25.47 billion in 2025 to $73.90 billion in 2030 (MarketsandMarkets). 

**Example scenario.** A mid-sized steel plant in the Marmara region calculates the actual emissions of one batch on the free plan and sees how much it saves against the default value. It takes that figure to its EU buyer, then moves to the Professional plan to get all its batches verified. 

## **8. Sustainability & Scalability Plan** 

CarbonGate is designed to follow changes in EU rules without code changes, to run cheaply, and to scale out. 

### **Technical Sustainability** 

- **Rules are data.** Default values, mark-ups and CN-code mappings are stored with a year and a version, so EU updates need no code change and old calculations stay reproducible. 

- **Open standards.** REST, JSON, OpenAPI and JWT; declarations export as JSON or XML. 

- **Cloud-agnostic.** Docker containers that run on AWS, Azure or a national cloud such as Türk Telekom Cloud, which matters for customers who want industrial data kept in the country. 

- **Horizontal scaling.** Stateless API instances behind a load balancer, and workers that scale with queue depth. 

### **Operational Sustainability** 

- **Version control.** Git, with reviewed pull requests. 

- **Continuous integration.** GitHub Actions runs unit and integration tests on every commit. 

- **Documentation.** Swagger UI and a README with setup and demo steps. 

- **Observability.** Health and metrics endpoints, with queue depth and failed webhooks tracked. 

### **Economic Sustainability** 

- **Low running cost.** An early deployment should stay under $100 a month on two small VMs and a managed PostgreSQL instance. No separate message broker is needed. 

- **Usage-based pricing.** A request counter per API key supports plan limits and overage billing directly. 

- **Possible partners.** Chambers of industry, exporters' associations, sector associations, accredited verification bodies and SME digitalisation programmes. 

### **Social Sustainability** 

- **Open access.** The default-values endpoint ( <mark>`/api/default-values` )</mark> is free for everyone, so researchers and NGOs can study the CBAM exposure of Turkish industry. 

- **Transparency.** Every verified value can be traced through its immutable snapshot and the audit log, which makes the emission data easier to trust. 

- **Support for decarbonisation.** Emission intensity per installation and the savings reports show a producer which process would save the most if its emissions went down. 

- **Local accessibility.** Turkish documentation and SME-friendly pricing keep compliance from becoming a cost that only large firms can carry. 

## **9. Development Roadmap** 

The project runs for six weeks. By the end of week 3 an MVP should work from data ingestion through to calculation. The remaining weeks go to the verification flow, sharing, reporting and robustness testing. 

|Week|Person A (calculation &<br>business logic)|Person B<br>(infrastructure &<br>integration)|Definition of done|
|---|---|---|---|
|1. Domain &<br>skeleton|Study CBAM method and<br>default-value tables;<br>design data model|Spring Boot skeleton,<br>PostgreSQL + Flyway,<br>Docker Compose, CI|Data model frozen;`docker`<br>`compose up` starts empty API<br>and database|
|2. Identity &<br>registry|CRUD endpoints for<br>installations, processes,<br>products, batches|JWT, API Key, four<br>roles, tenant isolation|Unauthorised requests get<br>401/403; one company<br>cannot see another's data|
|3. Calculation<br>(MVP)|Direct, indirect and<br>precursor emission<br>calculation (steel,<br>aluminium); unit tests with<br>reference examples|Idempotent ingestion,<br>PostgreSQL job queue<br>and workers,<br>`/api/jobs`|Same data sent twice is<br>processed once; one batch<br>calculates correctly; mini<br>demo|
|4.<br>Verification &<br>sharing|Default value + mark-up<br>comparison, savings<br>calculation, verification<br>flow and immutable<br>snapshot|Audit log, shipments<br>and sharing<br>permissions, snapshot<br>storage and 409<br>immutability checks|Approved data cannot be<br>changed (409); importer sees<br>only shipments shared with it|
|5. Reporting<br>& events|Annual declaration export<br>(JSON/XML), statistics<br>endpoints, TR carbon price<br>deduction|Transactional outbox<br>and webhooks, retries,<br>rate limiting|When a worker crashes, the<br>job completes on another<br>worker; webhook delivered at<br>least once and processed<br>without duplicates|
|6. Test,<br>demo,<br>delivery|Finish calculation and<br>report tests, write report|Load test (2 API + 2<br>workers), Swagger and<br>README, demo data|Project starts on a clean<br>machine from README<br>commands; sample steel-<br>plant scenario runs end to<br>end|



**Cut plan.** If time runs short we drop, in this order: XML export (JSON stays), the cement and fertilizer calculations, and rate limiting. We do not cut authentication and RBAC, the steel calculation, idempotent ingestion, the job queue or the verification flow, and we never go below 15 endpoints. 

## **10. References** 

#### **Legislation and regulation** 

1. European Commission, _Start of the definitive period of the CBAM in the EU_ (Access2Markets). 

2. European Commission, _Carbon Border Adjustment Mechanism_ (Directorate-General for Taxation and Customs Union). 

3. Regulation (EU) 2023/956, Carbon Border Adjustment Mechanism. 

4. IISD, _Navigating the EU Carbon Border Adjustment Mechanism_ (2026). 

5. SCS Global Services, _What EU Importers and Non-EU Manufacturers Need to Understand About CBAM Verification_ . 

6. ICAP, _Türkiye issues implementation rules for TR-ETS pilot phase_ (2026). 

7. Argus Media, _Turkey adopts ETS pilot phase rules_ (2026). 

#### **Market and industry data** 

8. Fastmarkets, _Türkiye is well placed for CBAM despite a potential €1.7bn bill_ . 

9. SteelOrbis, _CBAM implementation begins smoothly as Turkey, China and India emerge among top exporters_ (January 2026). 

10. S&P Global, _Turkey's steelmakers face EU quota cuts as CBAM verification becomes critical_ (October 2026). 

11. MarketsandMarkets, _Green Technology & Sustainability Market_ . 

#### **Competitors** 

12. PwC, Carbon Border Manager (SAP Store). 

13. Deloitte, EU Carbon Border Adjustment Mechanism. 

14. Assent CBAM; IntegrityNext CBAM; Sphera CBAM. 

#### **Technology documentation** 

15. Spring Boot 4, Spring Security, Spring Data JPA, Flyway, springdoc-openapi, PostgreSQL 16, Testcontainers and Docker Compose documentation. 

