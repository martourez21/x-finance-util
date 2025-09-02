# X-Finance-Util: A Commercial SaaS API Demonstration

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![API Status](https://img.shields.io/badge/API-Live-green)](https://api.x-finance-util.com/health)
[![Python SDK](https://img.shields.io/pypi/v/xfinance-python-sdk)](https://pypi.org/project/xfinance-python-sdk/)
[![Java SDK](https://img.shields.io/badge/Java%20SDK-v1.0.0-blue)](https://github.com/martourez21/xfinance-java-sdk/packages/2640094)

**X-Finance-Util** is a demonstration project showcasing the end-to-end development and operation of a commercial, subscription-based Software-as-a-Service (SaaS) API platform. It is designed to provide robust financial utility functions (e.g., loan amortization, compound interest, currency conversion, risk metrics) to businesses like banks, fintechs, and insurance companies.

This project highlights key SaaS concepts: **multi-tenancy, API-key authentication, tiered subscription plans, usage-based rate limiting, SDK development, and seamless external service integration.**

> **🌐 Live Demo:** The core API service is publicly available for testing and integration.
> **📦 Published SDKs:** Both Python and Java SDKs are published to their respective package repositories for easy client onboarding.

---

## 🧰 Featured Technologies & Patterns

| Layer | Technology                                                   |
| :--- |:-------------------------------------------------------------|
| **API & SDKs** | Java Spring Boot, Python, OpenAPI 3.0                        |
| **Authentication** | JWT, API Keys & Secrets, Spring Security                     |
| **Rate Limiting** | Redis, Token Bucket Algorithm                                |
| **Data Storage** | H2 database (Transactional) for demonstration purpose        |
| **Caching** | Redis                                                        |
| **External Integrations** | Adapter Pattern (Stripe, SendGrid, Plaid). Note: Implemented |
| **Deployment** | Docker, Local                                                |
| **Monitoring** | Micrometer, Slf4j                                            |

---

## 🏗️ System Architecture

The platform is built on a scalable, secure, and maintainable microservices architecture.

### High-Level Overview

```mermaid
graph TB
    subgraph "Client Applications"
        A[Web App] 
        B[Mobile App]
        C[Partner Service]
        D1[Java SDK]
        D2[Python SDK]
    end
    
    subgraph "X-Finance-Util SaaS Platform"
        E[Load Balancer]
        F[API Gateway]
        
        subgraph "Security & Access Layer"
            G[Auth Service]
            H[API Key Validation]
            I[Subscription Service]
            J[Rate Limiting Service]
        end
        
        subgraph "Core Business Services"
            K[Finance API Controller]
            L[Financial Calculations Engine]
        end
        
        subgraph "Management Services"
            M[User Management]
            N[Plan Management]
            O[Billing Service]
            P[Usage Analytics]
        end
        
        subgraph "Integration Adapters"
            Q[Payment Adapter]
            R[Email Adapter]
            S[Banking API Adapter]
        end
    end
    
    A --> E
    B --> E
    C --> E
    D1 --> E
    D2 --> E
    
    E --> F
    F --> G
    G --> H
    H --> I
    I --> J
    J --> K
    K --> L
    
    linkStyle 0,1,2,3,4 stroke:#666,stroke-width:2px;
```

### 🔑 Key Architectural Decisions

1.  **Adapter Pattern:** All integrations with external services (Payments, Email, Banking APIs) are done through dedicated adapters. This decouples our core logic from third-party SDKs, making the system resilient to change and easy to test.
2.  **Tiered Rate Limiting:** Rate limits are dynamically applied based on the customer's subscribed plan (e.g., Free: 100 req/day, Pro: 10,000 req/hour, Enterprise: 100,000 req/hour). This is enforced at the API Gateway level using Redis for low-latency checks.
3.  **Centralized Authentication:** API keys are validated for every request, ensuring that only active, subscribed tenants can access the services they have paid for.

---

## 🚀 Getting Started: For a typical production ready platform, Developers & Clients

### 1. Obtain their API Keys
1.  Sign up on the [X-Finance-Util Developer Portal] 
2.  Choose a subscription plan (Free, Pro, Enterprise).
3.  Generate your unique `API Key` and `Secret` from your dashboard.

### 2. Integrate via API or SDK
You can consume the services in three ways:

#### **Option A: Direct REST API**
Use your API key to authenticate directly against our HTTPS endpoints. For example:
```bash
curl -X GET "https://api.x-finance-util.com/v1/calculate/compound-interest?principal=1000&rate=5&years=10" \
  -H "X-API-Key: your_api_key_here" \
  -H "X-API-Secret: your_api_secret_here"
```

*   **📚 [Full Interactive API Documentation](https://api.x-finance-util.com/swagger-ui.html)** (Swagger/OpenAPI 3.0)

#### **Option B: Java SDK** (Recommended)
Our Java SDK handles authentication, retries, and serialization for you. It is published to GitHub Packages.

```xml
<!-- Add to your pom.xml -->
<dependency>
    <groupId>com.codedstreams</groupId>
    <artifactId>xfinance-java-sdk</artifactId>
    <version>1.1-SNAPSHOT</version>
</dependency>
```
```java
// Example usage
XFinanceUtilClient client = new XFinanceUtilClient("your_api_key", "your_api_secret");
CalculationResult result = client.calculations().compoundInterest(1000, 5, 10);
```

*   **📦 [Java SDK Package (GitHub Packages)](https://github.com/martourez21/xfinance-java-sdk/packages/2640094)**
*   **📖 [Java SDK Full Documentation](https://martourez21.github.io/xfinance-java-sdk/)**
*   **🐙 [Java SDK Source Code](https://github.com/martourez21/xfinance-java-sdk)**

#### **Option C: Python SDK** (Recommended)
Our Python SDK provides a simple, pythonic interface for all functions. It is published to PyPI.

```bash
pip install xfinance-python-sdk
```
```python
from xfinance_util import Client

client = Client(api_key="your_api_key", api_secret="your_api_secret")
result = client.calculate.compound_interest(principal=1000, rate=5, years=10)
print(result)
```

*   **📦 [Python SDK Package (PyPI)](https://pypi.org/project/xfinance-python-sdk/#description)**
*   **📖 [Python SDK Full Documentation](https://martourez21.github.io/xfinance-python-sdk/)**
*   **🐙 [Python SDK Source Code](https://github.com/martourez21/xfinance-python-sdk)**

---

## 💰 Subscription Plans

| Feature | Free Tier | Pro Tier | Enterprise |
| :--- | :--- | :--- | :--- |
| **Rate Limits** | 100 req/day | 10,000 req/hour | 100,000 req/hour |
| **Financial Functions** | Basic | Advanced | All + Custom |
| **Support** | Community | Email | 24/7 Slack & Phone |
| **SLA** | - | 99.5% Uptime | 99.9% Uptime |
| **Price** | $0/month | $99/month | Custom Pricing |

---

## 🛠️ For Developers: Running This Project Locally

This project is a demonstration of modern SaaS engineering practices. The full source code is available.

### Prerequisites
- Docker & Docker Compose
- Java 21+
- Maven 3.5+

### Installation & Deployment
1.  **Clone the main API repository:**
    ```bash
    git clone https://github.com/martourez21/x-finance-util.git
    cd x-finance-util
    ```

2.  **Set up environment variables:**
    ```bash
    cp .env.example .env
    # Edit .env with your Stripe, SendGrid, and other API keys.
    ```

3.  **Run with Docker Compose:**
    ```bash
    docker-compose -f docker-compose.demo.yml up --build
    ```
    This will spin up the entire stack: API, Databases, Cache, and Monitoring tools.

4.  **Access the services:**
    - **API:** `http://localhost:8080`
    - **API Docs:** `http://localhost:8080/swagger-ui.html`


### 🔍 What to Explore in the Code
- **`/src/main/java/com/xfinanceutil/auth/`**: API Key authentication and validation logic.
- **`/src/main/java/com/xfinanceutil/ratelimiting/`**: Plan-based rate limiting implementation with Redis.
- **`/src/main/java/com/xfinanceutil/adapters/`**: Example demo adapters for a payment and notification service. Note: I did not implement these
- **`/src/main/java/com/xfinanceutil/service/calculation/`**: The core financial mathematics engine.

*   **🐙 [Main API Server Source Code](https://github.com/martourez21/x-finance-util)**

---

## 📊 Monitoring & Observability

The platform is built with observability in mind:
- **Metrics:** Prometheus scrapes application metrics (request count, latency, error rate).
- **Dashboards:** Grafana dashboards visualize system health and API usage per tenant.
- **Logging:** Structured JSON logs are ingested into an ELK stack for debugging.
- **Distributed Tracing:** Track a request through all services using Jaeger.

---

## 🧪 Demonstration Purpose

This project is a **portfolio piece** designed to showcase proficiency in:
- Designing and building a production-ready, multi-tenant SaaS API.
- Implementing critical commercial features like subscriptions, billing, and usage tracking.
- Developing, publishing, and maintaining client-friendly SDKs in multiple languages (PyPI, GitHub Packages).
- Applying modern DevOps and cloud-native practices (Docker, Kubernetes, CI/CD).
- Documenting a complex system for both end-users and developers.

It is not a real financial product and should not be used for actual financial decisions.

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details. This means you are free to use the code for inspiration and learning.

---

## 🤝 Contributing & Contact

As a demonstration project, this repository is not actively accepting features. However, feedback and questions are highly welcome!

- **LinkedIn:** [Connect with Nestor Abiawuh](https://www.linkedin.com/in/nestor-abiangang) to discuss SaaS architecture, API design, or backend engineering.
- **Email:** `nestorabiawuh@gmail.com`

---

**Disclaimer:** This is a demonstration project. All financial calculations are for illustrative purposes only and should not be used for making real-world financial decisions.