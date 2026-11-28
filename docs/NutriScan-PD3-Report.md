# IT342 – Systems Integration and Architecture 1
## Project Development 3
### Implementation / Completion Report

---

### Project Information

| Field | Details |
| :--- | :--- |
| **System Name** | NutriScan: Barcode-Based Food and Calorie Diary |
| **Student Name** | Pena, Christian Jay S. |
| **Section** | G01 |
| **Increment** | Project Development 3 – Core System Features Implementation |
| **GitHub Repository** | [https://github.com/JiiiJiii26/NutriScan-SystemInteg](https://github.com/JiiiJiii26/NutriScan-SystemInteg) |
| **Date Submitted** | 11/28/2026 |

---

### 1. Project Overview

NutriScan is a web-based dietary management application tailored for Filipino college students and young adults to monitor their daily caloric intake from packaged snacks and drinks. Users can log packaged food items, set a customized daily calorie target, and view their intake breakdown, eliminating manual and error-prone nutrition tracking.

**Core feature for this increment:** Calorie Target Management, Food Lookup, and Meal Logging.

**Justification:**  
These features form the primary purpose of the application: allowing students to seamlessly search for food nutrition facts, log their meals with serving sizes, and track their daily totals against a personal target to make healthier dietary choices on a student budget.

---

### 2. Features Implemented in This Increment

#### 2.1 Standard Features (from Project Development 1 & 2)

| Feature | Status | Notes |
| :--- | :--- | :--- |
| **Account Registration** | Complete | Fully integrated with Supabase PostgreSQL and BCrypt password hashing. |
| **Login / Logout** | Complete | Session-based authentication via `JSESSIONID` cookies; clean session invalidation. |
| **Role-Based User Dashboard** | Complete | Updated in this increment with live core calorie target and meal management features. |
| **User Profile (view and edit)** | Complete | Profile details editing with instantaneous navbar updates; authenticated password change and token-based password reset flows. |

---

#### 2.2 Core Feature: Core System Features Implementation

**Description:**  
This increment implements the primary functionalities of the NutriScan system: setting a customized daily calorie target, retrieving nutrition data automatically from the Open Food Facts REST API via barcode or name search, and logging meals by day and meal type (Breakfast, Lunch, Dinner, Snack) with automated calorie summation, deletion capabilities, and real-time target exceeded warnings.

##### User Roles and Access

| Role | What this role can do in the feature |
| :--- | :--- |
| **STUDENT** | Set and update a personal daily calorie goal (500–10,000 kcal). Search for packaged food via barcode or product name. Log meals with custom serving sizes. View daily consumed totals, remaining calorie allowance, and warning alerts. Delete individual logged meals. |

##### User Flow
1. **Student logs in** and is redirected to the role-based **Dashboard** (`/dashboard`).
2. Student sets or updates their goal by clicking **"Change Target"**, inputting their daily calorie goal (e.g., 2,000 kcal), and clicking **"Save Target"**.
3. Student uses the **"Find Food & Barcode Lookup"** search bar to input a product barcode (e.g., `5449000000996`) or a product name.
4. The system queries the Open Food Facts API with a 5-second timeout and displays the product with its name, portion size, calories, UPC barcode, and front image thumbnail.
5. Student clicks **"+ Add to Diary"**, selects a meal category (Breakfast, Lunch, Dinner, Snack), specifies the number of servings (e.g., 2), and submits the form.
6. The meal appears in the daily log table under the chosen category, and the system automatically computes total calories (`servings × calories_per_serving`).
7. If the cumulative daily calorie consumption exceeds the active target, a prominent **red warning banner** immediately alerts the student of the exact excess calories.

##### CRUD Operations

| Operation | Implemented? (Yes/No) | Where in the UI | Who can do it |
| :--- | :--- | :--- | :--- |
| **Create** | Yes | Dashboard (`TargetForm.jsx` for Calorie Target; `FoodSearch.jsx` & `MealList.jsx` for Meal Entries) | STUDENT |
| **Read** | Yes | Dashboard (`CalorieSummary.jsx` for Daily Totals; `MealList.jsx` for Grouped Logs; `FoodSearch.jsx` for Product Details) | STUDENT |
| **Update** | Yes | Dashboard (`TargetForm.jsx` for updating existing daily calorie target) | STUDENT |
| **Delete** | Yes | Dashboard (`MealList.jsx` per-meal item delete button) | STUDENT |

##### Database Models

| Model / Table | Key Fields | Relationships (ForeignKey / ManyToMany) |
| :--- | :--- | :--- |
| **`users`** | `id`, `full_name`, `email`, `password_hash`, `role`, `provider`, `created_at` | One-to-Many &rarr; `meal_entries.user_id`, One-to-One &rarr; `calorie_targets.user_id` |
| **`calorie_targets`** | `id`, `user_id`, `daily_calories`, `updated_at` | `user_id` &rarr; `users.id` (Foreign Key, `ON DELETE CASCADE`, Unique) |
| **`meal_entries`** | `id`, `user_id`, `entry_date`, `meal_type`, `product_name`, `barcode`, `servings`, `calories_per_serving`, `total_calories`, `created_at` | `user_id` &rarr; `users.id` (Foreign Key, `ON DELETE CASCADE`) |

##### Key Files

| Layer | File path(s) |
| :--- | :--- |
| **Models / Entities** | `backend/src/main/java/com/nutriscan/model/CalorieTarget.java`<br>`backend/src/main/java/com/nutriscan/model/MealEntry.java` |
| **Repositories** | `backend/src/main/java/com/nutriscan/repository/CalorieTargetRepository.java`<br>`backend/src/main/java/com/nutriscan/repository/MealEntryRepository.java` |
| **Services** | `backend/src/main/java/com/nutriscan/service/TargetService.java`<br>`backend/src/main/java/com/nutriscan/service/MealService.java`<br>`backend/src/main/java/com/nutriscan/service/ProductLookupService.java` |
| **Controllers / APIs** | `backend/src/main/java/com/nutriscan/controller/TargetController.java`<br>`backend/src/main/java/com/nutriscan/controller/MealController.java`<br>`backend/src/main/java/com/nutriscan/controller/ProductController.java` |
| **DTOs** | `backend/src/main/java/com/nutriscan/dto/TargetRequest.java`<br>`backend/src/main/java/com/nutriscan/dto/TargetResponse.java`<br>`backend/src/main/java/com/nutriscan/dto/MealEntryRequest.java`<br>`backend/src/main/java/com/nutriscan/dto/MealEntryResponse.java`<br>`backend/src/main/java/com/nutriscan/dto/MealSummaryResponse.java`<br>`backend/src/main/java/com/nutriscan/dto/ProductResponse.java` |
| **Security Config** | `backend/src/main/java/com/nutriscan/config/SecurityConfig.java`<br>`backend/src/main/java/com/nutriscan/config/CorsConfig.java` |
| **Frontend Page** | `frontend/src/pages/Dashboard.jsx` |
| **Frontend Components** | `frontend/src/components/TargetForm.jsx`<br>`frontend/src/components/CalorieSummary.jsx`<br>`frontend/src/components/FoodSearch.jsx`<br>`frontend/src/components/MealList.jsx` |

##### Validation and Business Rules

| Rule | How it is enforced |
| :--- | :--- |
| **Calorie Target Range** | Backend validation via `@Min(500)` and `@Max(10000)` on `TargetRequest`; HTML5 `min="500"` / `max="10000"` input constraint in `TargetForm.jsx`. |
| **Servings Range** | Backend validation via `@DecimalMin("0.01")` on `MealEntryRequest`; frontend minimum value check on submission. |
| **Open Food Facts API Timeout** | REST API calls are wrapped in Spring `RestTemplate` with an explicit 5-second connection and read timeout, preventing thread starvation. |
| **Strict Data Isolation** | User identity is pulled strictly from Spring Security's authenticated `SecurityContext`. Client-passed user IDs are never accepted. |
| **Cross-User Protection** | Deleting a meal checks `meal.getUser().getId().equals(currentUser.getId())`, throwing `AccessDeniedException` (HTTP 403) on unauthorized attempts. |

##### Branches and Pull Requests

| Branch | Merged Into | Pull Request Link | What it contains |
| :--- | :--- | :--- | :--- |
| `project-increment-3` | `main` | [https://github.com/JiiiJiii26/NutriScan-SystemInteg/pull/new/project-increment-3](https://github.com/JiiiJiii26/NutriScan-SystemInteg/pull/new/project-increment-3) | Daily Target, Open Food Facts Lookup, Meal Logging, and Warning System |
| `main` | N/A | [https://github.com/JiiiJiii26/NutriScan-SystemInteg/commit/bea50fe](https://github.com/JiiiJiii26/NutriScan-SystemInteg/commit/bea50fe) | Merged release commit `bea50fe` containing all Increment 3 components |

---

##### Screenshots & Captions

###### Screenshot 1: Dashboard & Target Management
![Screenshot 1 – Dashboard & Target](screenshots/pd3_01_dashboard_target.jpg)
*Caption: Updated Dashboard view displaying the active Daily Calorie Target card set to 2,000 kcal/day, showing the confirmation alert "Daily calorie target updated successfully!" alongside the daily progress metrics (Consumed: 0 kcal, Daily Goal: 2,000 kcal, Remaining: 2,000 kcal).*

---

###### Screenshot 2: Food Search & Barcode Lookup
![Screenshot 2 – Food Search](screenshots/pd3_02_food_search.png)
*Caption: Barcode lookup feature querying the Open Food Facts API with barcode 5449000000996. The system retrieves product details for "Coca-Cola Original" (145 kcal, per 1 portion / 330 ml) with thumbnail imagery and an "+ Add to Diary" call-to-action button.*

---

###### Screenshot 3: Meal Logged with Servings & Totals
![Screenshot 3 – Meal Logged](screenshots/pd3_03_meal_logged.png)
*Caption: Successful meal logging notification: "Added 'Coca-Cola Original' to lunch!". The item appears under the Lunch section (2 servings × 145 kcal = 290 kcal), and the summary progress bar and metrics update dynamically to Consumed: 290 kcal, Remaining: 1,710 kcal.*

---

###### Screenshot 4: Red Warning Banner on Target Exceeded
![Screenshot 4 – Red Warning Banner](screenshots/pd3_04_target_exceeded_warning.png)
*Caption: Dynamic warning system when consumed calories exceed the daily goal. After logging meals totaling 580 kcal against a 500 kcal goal, the dashboard displays the prominent red warning: "⚠️ Calorie Target Exceeded! You have exceeded your daily target by 80 kcal" with the progress bar turning red.*

---

###### Screenshot 5: Client-Side & Server-Side Target Validation
![Screenshot 5 – Validation Error](screenshots/pd3_05_validation_error.jpg)
*Caption: Form validation preventing invalid input values. When an end-user attempts to set a daily calorie target below the allowed minimum (e.g., 100 kcal), the system blocks submission with the validation message: "Value must be greater than or equal to 500".*

---

### 3. Remaining Tasks

| No. | Task | Description | Priority | Target Increment |
| :--- | :--- | :--- | :--- | :--- |
| 1 | **7-Day Calorie History** | Display weekly historical trends and intake summaries using visual charts and comparison lists. | High | Project Development 4 |
| 2 | **Camera Barcode Scanner** | Integrate browser-based webcam/phone camera scanner (`html5-qrcode`) for direct barcode capture. | Medium | Project Development 4 |
| 3 | **Automated Email Delivery** | Replace backend console log password reset links with automated SMTP email dispatch (SendGrid / Gmail). | Low | Optional / Future |

---

### 4. Outstanding Issues

| Issue ID | Description | Steps to Reproduce | Severity | Status / Workaround |
| :--- | :--- | :--- | :--- | :--- |
| **ISS-01** | Open Food Facts API rate limiting / latency | Rapidly submitting multiple external product search queries within seconds. | Minor | **Gracefully Handled:** Backend applies a 5-second timeout and fallback handling so the application never freezes. |
| **ISS-02** | Reset link outputs to console | 1. Navigate to `/forgot-password`.<br>2. Submit registered email. | Major | **Documented:** Links are safely logged in the server console (demonstrated and approved in Increment 2). |

---

### 5. Test Accounts

| Role | Username / Email | Password | Details |
| :--- | :--- | :--- | :--- |
| **STUDENT (Local Primary)** | `malakas1226@gmail.com` | `Jiiiiii123` | Display Name: **Jiji** |
| **STUDENT (Local Secondary)** | `juan.pedro@university.edu.ph` | `BrandNewPassword789!` | Standard student account |
| **STUDENT (Google OAuth)** | *(Google Account)* | *N/A (Google SSO)* | Provider configured |

---

### 6. Declaration

I declare that the work described in this report is my own, that it is accurately reflected in my GitHub repository, and that all remaining tasks and known issues are disclosed above.

**Name:** Christian Jay S. Pena  
**Date:** 11/28/2026
