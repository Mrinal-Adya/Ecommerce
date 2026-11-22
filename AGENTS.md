# Project Agent Guidelines & Coding Standards

This repository follows modern Android Development Practices with Jetpack Compose, Dagger Hilt, and Clean Architecture.

## General Principles
1. **Buffer-Safe File Modifications**: Always use IDE built-in tools (`write_file`, `replace_file_content`, `multi_replace_file_content`) to modify code files instead of shell commands like `sed` or `awk` to preserve undo history and IDE tab buffers.
2. **Version Catalog Usage**: Declare dependencies in `gradle/libs.versions.toml` and reference them using `libs.*` accessors inside build scripts.
3. **Clean Architecture & MVVM**:
   - UI (`Compose`) -> ViewModel (`HiltViewModel`) -> Repository (`Interface + Impl`) -> Network (`Retrofit ApiService`).
   - Expose UI state via `StateFlow` and unidirectional data flow (`UiState`).
4. **Dependency Injection**: Use Dagger Hilt for all ViewModels, Repositories, and Network modules.
5. **UI & Material 3**: Follow Material 3 guidelines using Compose components (`Scaffold`, `TopAppBar`, `ElevatedCard`, `FilterChip`, `AsyncImage`).
6. **Testing**: Write local unit tests in `src/test` using JUnit 4, Kotlin Coroutines Test, and Fake/Mock data sources.
