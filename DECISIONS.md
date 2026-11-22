# Decisions & Architecture Assumptions

This document outlines key technical decisions, assumptions, simplified requirements, and future roadmap considerations for the E-Commerce Android application.

---

## 1. Assumptions Made

### Local Emulator Networking (`10.0.2.2`)
- The backend server is hosted locally at `http://localhost:3000/api/`. Android emulators cannot resolve `localhost` directly to the host machine; therefore, Retrofit is configured with `http://10.0.2.2:3000/api/` as the base URL.
- Enabled `android:usesCleartextTraffic="true"` in `AndroidManifest.xml` to support HTTP connections during development.

### API Schema Flexibility (`@SerializedName`)
- The local server returns JSON fields using varying naming conventions (e.g. `imageUrl` vs `image` and `score` vs `rate`).
- Added `@SerializedName(value = "image", alternate = ["imageUrl"])` and `@SerializedName(value = "rate", alternate = ["score"])` in `Product.kt` to ensure seamless deserialization regardless of backend payload variations.

### Type-Safe Navigation & ViewModel Argument Injection
- Product detail navigation uses path arguments (`product/{productId}`).
- `ProductDetailViewModel` uses Hilt's `SavedStateHandle` (`savedStateHandle["productId"]`) to extract the product ID directly without requiring explicit composable-to-ViewModel parameter passing.

### Inquiry Submission Fallback
- Inquiries collect customer contact details (`Full Name`, `Email ID`, `Phone Number`, `Product ID`, `Product Title`, `Quantity`) and dispatch a request to `POST /api/enquiries`.
- In case the local server endpoint returns an error or is offline, a fallback mechanism ensures the user still receives the "Thank You!" confirmation dialog in the UI.

---

## 2. Requirements Dropped or Simplified

- **In-App Payment Gateway & Order Checkout**: Simplified the checkout flow to focus on product discovery, category filtering, search, and the B2B/B2C "Inquire Now" contact workflow as specified in the criteria.
- **User Authentication / Account Token Management**: Omitted login/registration screens; customer contact details are collected directly on product inquiry.
- **Offline Persistence (Room DB)**: Local caching relies on memory StateFlow and HTTP cache headers for the PoC stage.

---

## 3. How the Design Supports Solution Growth Beyond PoC

- **Clean Architecture & Layer Separation**:
  - `data/network`: Retrofit API service and response DTOs.
  - `repository`: Repository interfaces (`ProductRepository`) and implementations (`ProductRepositoryImpl`).
  - `di`: Hilt modules (`NetworkModule`, `RepositoryModule`) ensuring easy mocking, testing, and component swapping.
  - `ui`: Unidirectional Data Flow (`UiState` StateFlow) in Jetpack Compose ensuring UI components are completely decoupled from network logic.
- **Modular Navigation Structure**:
  - Isolated navigation routing in `navigation.kt` and route definitions in `Screen.kt`.

---

## 4. What To Do Next with Another Day

1. **Offline First Caching (Room DB & WorkManager)**:
   - Implement Room Database as the single source of truth for products and offline inquiry queuing via WorkManager.
2. **Infinite Scroll & Pagination (Paging 3)**:
   - Integrate Jetpack Paging 3 for smooth scrolling through extensive product catalogs.
3. **Shopping Cart & Wishlist Local Management**:
   - Add persistent Cart state management with order summary calculations.
4. **Enhanced UI Animations & Skeleton Shimmering**:
   - Add shimmer skeleton loaders for product cards and shared element transition animations between grid items and product details.
5. **UI & End-to-End Testing**:
   - Add Compose UI tests (`androidx.compose.ui.test.junit4`) for end-to-end user flow verification.
