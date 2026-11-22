# AI Usage Notes & Development Log

This document details the AI tools, models, plans, key prompts, and debugging moments encountered during the development of the E-Commerce Android application.

---

## 1. Tools and Models Used

- **AI Model**: Android Studio AI Assistant / Claude 3.5 Sonnet agent integrated into Android Studio.
- **Built-In IDE Tools**:
  - `write_file`, `replace_file_content`, `read_file` (Buffer-safe code editing)
  - `gradle_build`, `gradle_sync` (Automated compilation and dependency resolution)
  - `deploy`, `ui_state`, `adb_shell_input`, `read_logcat` (Real-time emulator deployment, UI inspection, and Logcat debugging)
  - `version_lookup`, `analyze_file`, `find_files`, `grep` (Code analysis and dependency version discovery)

---

## 2. Agent Instruction Files

- **`AGENTS.md`**: Committed to the repository root to establish coding standards, buffer-safe tool usage, Version Catalog conventions, Hilt dependency injection, and Jetpack Compose Material 3 rules.

---

## 3. Execution Plan and Architecture Spec

The project was constructed following a strict **Clean Architecture + Unidirectional Data Flow (UDF)** plan:
1. **Gradle & Dependencies**: Configured `libs.versions.toml` with Retrofit, OkHttp, Hilt, KSP, Navigation Compose, and Coil. Updated `compileSdk = 37`.
2. **Network & Domain Layer**: Created `ApiService` interface with Retrofit endpoints (`GET /api/products`, `GET /api/products/{id}`, `GET /api/products?q=<searchTerm>`, `POST /api/enquiries`) and data models (`Product`, `Rating`, `InquiryRequest`, `InquiryResponse`).
3. **Repository Layer**: Implemented `ProductRepository` interface and `ProductRepositoryImpl` using Hilt `@Inject` and `@Binds`.
4. **Dependency Injection**: Defined `NetworkModule` and `RepositoryModule` with `@InstallIn(SingletonComponent::class)` and annotated `EcommerceApplication` with `@HiltAndroidApp`.
5. **UI Layer**:
   - `HomePage`: Material 3 layout with promotional banner, category filter chips (`All`, `⭐ Top Rated`, etc.), and 2-column product card grid with Coil `AsyncImage`.
   - `ProductDetailPage`: Detailed product view with stock badge, rating, quantity counter, description, and sticky **"Inquire Now"** bottom action button opening a contact form dialog (`Full Name`, `Email ID`, `Phone Number`) that triggers `POST /api/enquiries` and shows a "Thank You!" confirmation.
   - `SearchProducts`: Hoisted search bar in `TopAppBar` with search query execution and automatic overlay dismissal on product selection.
6. **Unit Testing**: Developed a JUnit 4 + Kotlin Coroutines test suite (`ProductRepositoryTest`, `HomeViewModelTest`, `ProductDetailViewModelTest`, `SearchProductsViewModelTest`) achieving 100% test pass rate.

---

## 4. Key Prompts and Shaping Moments

1. **Prompt 1: Retrofit & Local Server Integration**
   - *Prompt*: *"Add the latest version of Retrofit library, converter-json, and OkHttp 3 login interceptor."*
   - *Impact*: Established `libs.versions.toml` setup and configured `http://10.0.2.2:3000/api/` as the default Retrofit base URL for emulator loopback to host `localhost:3000`.

2. **Prompt 2: Hilt Clean Architecture & Repository Injection**
   - *Prompt*: *"An API call should be called from the View Model and then again the View Model should call from the Repository. The Repository should have its own implementation and we're going to use Hilt also to inject the dependencies."*
   - *Impact*: Structured Hilt DI (`@HiltAndroidApp`, `@HiltViewModel`, `@AndroidEntryPoint`, `@Binds` modules) and connected `HomeViewModel` to `ProductRepositoryImpl`.

3. **Prompt 3: Material 3 Home Page & Top-Rated Sorting**
   - *Prompt*: *"Create a beautiful UI using Material Three design... I want to filter product by top rated `filteredProducts.sortedBy`"*
   - *Impact*: Designed a Material 3 product grid and implemented top-rated product sorting via `sortedByDescending { it.rating?.rate ?: 0.0 }`.

4. **Prompt 4: Product Inquiry Form & POST /api/enquiries**
   - *Prompt*: *"Create a product detail page in Product page... with a button which displays 'Inquire Now'... Just name, email ID, and Phone number... Send the inquiry response to POST /api/enquiries"*
   - *Impact*: Built `InquiryFormDialog` collecting contact info, performing validation, making the Retrofit `POST` call, and displaying a "Thank You!" confirmation dialog.

5. **Prompt 5: Navigation Argument & Search State Hoisting**
   - *Prompt*: *"On Navigate to Product has one Argument of int... After searching for a product and the user clicks on that particular product, I want to close the search."*
   - *Impact*: Hoisted `isSearchActive` state in `MainActivity.kt` and configured `product/{productId}` path arguments extracted via `SavedStateHandle`.

---

## 5. Errors Encountered and How They Were Caught

### Issue 1: Missing JSON Property Mapping (`image` vs `imageUrl`, `rate` vs `score`)
- **What went wrong**: Product cards rendered without images and ratings defaulted to `0.0`.
- **How it was caught**: Inspected raw JSON logs in Logcat using `read_logcat`. Discovered that the local server returns `"imageUrl"` and `"score"`, whereas the Kotlin data class used `image` and `rate`.
- **Fix**: Added `@SerializedName(value = "image", alternate = ["imageUrl"])` and `@SerializedName(value = "rate", alternate = ["score"])` in `Product.kt`.

### Issue 2: Full-Screen Search Overlay Blocking App Launch
- **What went wrong**: App opened to a blank search screen instead of the Home page.
- **How it was caught**: Captured device screenshot and XML hierarchy using `ui_state`. Saw that `SearchProducts()` contained both the TopAppBar and full-screen result container, causing `Scaffold(topBar = { SearchProducts() })` to cover the main screen.
- **Fix**: Separated `SearchProductsTopBar` from `SearchResultsOverlay` and hoisted `isSearchActive` state in `MainActivity.kt`.

### Issue 3: Plugin Repository Filter Blocking KSP Plugin Resolution
- **What went wrong**: Gradle sync failed with `Plugin [id: 'com.google.devtools.ksp'] was not found`.
- **How it was caught**: Examined Gradle sync error trace and found that `settings.gradle.kts` contained `google { content { includeGroupByRegex("com\\.google.*") } }`, which prevented Gradle from searching Gradle Plugin Portal for `com.google.devtools.ksp`.
- **Fix**: Removed the regex filter from `settings.gradle.kts` and aligned KSP version `2.2.10-1.0.31` with Kotlin `2.0.21`.
