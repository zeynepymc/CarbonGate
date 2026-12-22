CENG 465 Distributed Computing Project Proposal Document Format 



# **Project Submission Document** 

**Project Title:** _[Enter your API Service Name]_ **Type:** RESTful Web Service **Version:** [Enter your project version number] **Date:** _[Submission Date]_ 

## **1. Project Summary (500 words)** 

A concise abstract summarizing the purpose, domain, and expected outcomes of the API. 

## **2. Project Team**<sup>**1**</sup> 

|**Name**|**Student Number**|**Contribution**|
|---|---|---|
|[Name Surname]|[No]|API Design, Core Logic, Authentication|
|[Name Surname]|[No]|Database Design, Documentation, Testing|



## **3. Problem Definition** 

- **Why this project?** Describe the problem you are addressing and its relevance. 

- Who is affected, and what challenges exist today? 

- Why existing APIs or systems fail to solve this efficiently. 

_Example:_ “Most organizations lack accessible tools to monitor sustainability performance. Current solutions are costly and closed-source, leaving SMEs without the ability to integrate sustainability metrics into their digital workflows.” 

**_Evaluation Note:_** _The more_ **_unique_** _,_ **_industry-relevant_** _, and_ **_innovative_** _your project idea is, the_ **_higher score_** _you will receive. Projects that demonstrate_ **_real-world applicability_** _, potential for_ **_commercialization_** _, or_ **_scalable technical design_** _are evaluated more favorably._ 

## **4. State of the Art & Current Situation** 

Summarize existing competitors, frameworks, or APIs. 

- Mention at least 2–3 alternatives (e.g., OpenLCA, <u>CarbonFootprint.com, etc.).</u> 

- Identify technical and usability gaps. 

- Highlight your project’s novelty or differentiation. 

> 1 **NOTE: Max. two members are allowed, the project submission with one member will be merged randomly.** 

CENG 465 Distributed Computing Project Proposal Document Format 



_Example:_ “Existing carbon APIs provide limited customization and do not integrate directly into enterprise systems. Our RESTful approach introduces modular endpoints enabling flexible integration across ERP, CRM, and IoT ecosystems.” 

## **5. Proposed Solution**<sup>**2**</sup> 

### **System Overview:** 

- RESTful API built on [Spring Boot / .Net Core / Node.js / Django / Flask]. 

- Uses [PostgreSQL / MongoDB / etc. ] as data store. 

- Authentication via [JWT/OAuth2/API Keys]. 

- Implements modular architecture with clear separation of concerns. 

### **Key Features:** 

- CRUD operations for primary entities. 

- Authentication and role-based access control. 

- Data analytics and reporting endpoints. 

- Real-time insights (e.g., sustainability KPIs, emissions logs). 

### **Optional Diagram:** 

Include a simple architectural diagram showing the client, API gateway, and database layers. 

## **6. API Definitions and Endpoints (≥15)** 

The API structure format a list of **example API endpoints** are given below: 

|**#**|**Method**|**Endpoint**|**Description**|
|---|---|---|---|
|1|POST|/api/auth/register|Register new user|
|2|POST|/api/auth/login|User authentication|
|3|GET|/api/users|List all users|
|4|GET|/api/users/{id}|Get user details|
|5|PUT|/api/users/{id}|Update user info|
|14|GET|/api/reports|Generate sustainability report|
|15|GET|/api/statistics|View aggregated KPI statistics|



## **7. Market Potential & Monetization Model** 

> 2 **NOTE : No other framework is allowed. Select one of these for your project** 

CENG 465 Distributed Computing Project Proposal Document Format 



Explain how the project could evolve into a business: 

- **Target Users:** SMEs, NGOs, sustainability consultants, or large corporations. 

- **Revenue Model:** API subscription (freemium + premium), usage-based billing, or SaaS dashboard integration. 

- **Market Size:** Cite sustainability reporting and ESG software markets (~$20B globally by 2030). 

_Example:_ “By offering sustainability-as-a-service, the API can be commercialized under a freemium model, where up to 1,000 monthly API calls are free, and advanced analytics or integrations require a paid plan.” 

## **8. Sustainability & Scalability Plan** 

This section aligns with Eureka’s “Impact and Long-Term Viability” criteria. 

### **Technical Sustainability:** 

- Designed with modular microservice-compatible architecture. 

- Uses open standards (REST, JSON, OAuth2) ensuring long-term interoperability. 

- Cloud-agnostic deployment possible on AWS, Azure, or national clouds (e.g., Türk Telekom Cloud). 

### **Operational Sustainability:** 

- Source code maintained in version control (Git). 

- Continuous Integration and Testing pipelines for reliability. 

- Documentation with OpenAPI/Swagger for reproducibility. 

### **Economic Sustainability:** 

- Scalable API gateway enables elastic pricing per call. 

- Potential partnerships with eco-labeling agencies or government ESG programs. 

- Designed for low infrastructure cost (<$100/month for early-stage deployment). 

### **Social Sustainability:** 

- Open-access endpoints for NGOs and academic research. 

- Transparency through public sustainability score endpoints. 

CENG 465 Distributed Computing Project Proposal Document Format 



## **9. Development Roadmap** 

Detail your development roadmap with your milestones. Keep in mind your project must be completed in the semester. 

## **10. References** 

List your sources (APIs, frameworks, market data, sustainability indexes, etc.). 

