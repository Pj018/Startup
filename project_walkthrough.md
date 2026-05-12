# StartupHub: End-to-End Operational Guide

StartupHub is a comprehensive ecosystem designed to bridge the gap between education, execution, and expert services. The platform operates on a **Role-Based Access Control (RBAC)** model with four distinct user journeys.

---

## 1. The User Journeys

### 📚 The Learner Path (Preparation)
*   **Goal**: Acquire knowledge and prepare for a startup launch.
*   **Workflow**:
    1.  **Browse Resources**: Access curated videos, articles, and templates on entrepreneurship.
    2.  **Engage**: Participate in community forums to discuss ideas and find potential co-founders.
    3.  **Use Tools**: Access basic startup tools (calculators, templates).
    4.  **The Leap**: Once ready, the Learner clicks "Upgrade to Founder," transitioning their account to the Business suite.

### 🚀 The Founder Path (Execution)
*   **Goal**: Build and scale a business.
*   **Workflow**:
    1.  **Setup Profile**: Enter startup details (industry, stage, mission).
    2.  **AI-Generated Roadmap**: Receive a step-by-step guide based on their industry (e.g., MSME reg -> Product MVP -> Series A).
    3.  **Operations**: 
        *   **Billing**: Generate professional invoices and track expenses.
        *   **Legal**: Request assistance with contracts and compliance.
    4.  **Expansion**: Hire verified Experts (Vendors) for specialized tasks like branding or development.

### 🛠️ The Vendor Path (Support)
*   **Goal**: Provide professional services to startups.
*   **Workflow**:
    1.  **Verification**: Submit business credentials for Admin approval.
    2.  **List Services**: Create offerings (e.g., "Full-stack MVP Development" or "GST Registration").
    3.  **Manage Orders**: Receive service requests from Founders and track progress.
    4.  **Reputation**: Earn ratings and reviews from clients to gain visibility.

### ⚙️ The Admin Path (Orchestration)
*   **Goal**: Platform integrity and governance.
*   **Workflow**:
    1.  **Vendor Vetting**: Review and approve/reject Vendor applications.
    2.  **Moderation**: Oversee community discussions and report inappropriate content.
    3.  **Analytics**: Monitor ecosystem health (total revenue, active startups, resource growth).
    4.  **Support**: Resolve support tickets from all user types.

---

## 2. Technical Ecosystem

### Backend Architecture (Spring Boot)
*   **Security**: Spring Security manages session handling and role-based URL protection.
*   **Persistence**: Spring Data JPA interacts with a MySQL database to maintain consistent states across entities (Users, Invoices, Orders, etc.).
*   **Logic**: A service-oriented architecture ensures that business rules (like auto-roadmap logic) are separated from the UI.

### Frontend Architecture (Thymeleaf & Glassmorphism)
*   **Templates**: Thymeleaf fragments ensure a unified Navbar and Footer across all pages.
*   **Design**: A premium "Glassmorphic" CSS system provides a modern, dark-themed aesthetic that feels like a state-of-the-art SaaS product.
*   **Responsiveness**: Mobile-first CSS ensures the platform works on desktops, tablets, and phones.

---

## 3. Data Flow Example: Hiring an Expert
1.  **Founder** searches for "Legal Service" in the Expert Network.
2.  **Founder** selects a **Vendor's** service and submits an order.
3.  The **Database** creates an `Order` entity with status `PENDING`.
4.  **Vendor** receives a notification on their dashboard and accepts the order.
5.  Status updates to `IN_PROGRESS`.
6.  Upon completion, the **Founder** pays (simulated), status becomes `COMPLETED`, and a review is submitted to the **Vendor's** profile.

---

## 4. How to Test End-to-End
1.  **Start the App**: `mvnw spring-boot:run`
2.  **Landing Page**: Visit `http://localhost:8081` to see the entry point.
3.  **Login**: Use the pre-seeded accounts:
    *   **Admin**: `admin@startup.com` / `admin123`
    *   **Founder**: `founder@startup.com` / `founder123`
    *   **Learner**: `learner@startup.com` / `learner123`
    *   **Vendor**: `vendor@startup.com` / `vendor123`
4.  **Register**: Create a new account to experience the automatic role-based dashboard redirection.
