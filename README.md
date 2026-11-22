# E-Commerce Android Application

A modern E-Commerce Android application built using **Jetpack Compose**, **Material 3 Design**, **Dagger Hilt**, **Retrofit**, **Coroutines Flow**, and **Clean Architecture**.

---

## 🚀 Tech Stack & Libraries

- **Language**: Kotlin 2.0.21
- **UI Framework**: Jetpack Compose with Material 3 Design
- **Dependency Injection**: Dagger Hilt 2.60.1 + Hilt Navigation Compose
- **Networking**: Retrofit 3.0.0 + Gson Converter + OkHttp 3 Logging Interceptor
- **Image Loading**: Coil 2.7.0 (`AsyncImage`)
- **Navigation**: Jetpack Navigation Compose with `SavedStateHandle` route argument passing
- **Architecture**: MVVM + Repository Pattern + Unidirectional Data Flow (StateFlow)
- **Unit Testing**: JUnit 4 + Kotlinx Coroutines Test

---

## 🛠️ How to Run the Project

### Prerequisites
- **Android Studio**: Android Studio Ladybug or newer
- **JDK**: Java 11 or higher
- **Android SDK**: `compileSdk = 37`, `minSdk = 24`

### 1. Local Server Setup (Optional for Live API Data)
Ensure your local backend server is running on port `3000`:
- Base URL: `http://localhost:3000/api/`
- Products Endpoint: `GET /api/products`
- Single Product Endpoint: `GET /api/products/{id}`
- Search Endpoint: `GET /api/products?q=<searchTerm>`
- Inquiry Endpoint: `POST /api/enquiries`

*(Note: The app uses `http://10.0.2.2:3000/api/` as the default Retrofit base URL to connect to `localhost` on the development host from the Android Emulator).*

### 2. Build and Launch
1. Open the project in Android Studio.
2. Allow Gradle sync to complete.
3. Select an Android Emulator or connected physical device.
4. Click **Run** or execute via terminal:
   ```bash
   ./gradlew assembleDebug
   ```

### 3. Run Unit Tests
To execute all local unit tests (Repository & ViewModels):
```bash
./gradlew testDebugUnitTest
```

---

## 📱 App Features & Architecture Overview

1. **Home Page**:
   - Promotional banner and category filter chips (`All`, `⭐ Top Rated`, `Men's clothing`, `Jewelery`, `Electronics`, etc.).
   - Product Grid displaying product photo, title, category, price, rating, and add-to-cart action.
   - Automatically fetches products via Hilt-injected ViewModel and Repository on launch.

2. **Search Products**:
   - Integrated search bar in the TopAppBar (`GET /api/products?q=<searchTerm>`).
   - Displays real-time search results overlay and resets automatically upon selecting a product.

3. **Product Detail Page**:
   - Route argument passing (`product/{productId}`) extracted in `ProductDetailViewModel` via `SavedStateHandle`.
   - Full product description, stock status, ratings, quantity selector, and shipping feature badges.
   - **"Inquire Now"** form modal collecting customer contact details (`Full Name`, `Email ID`, `Phone Number`) and submitting inquiries to `POST /api/enquiries`.
   - **"Thank You!"** confirmation popup upon form submission.
