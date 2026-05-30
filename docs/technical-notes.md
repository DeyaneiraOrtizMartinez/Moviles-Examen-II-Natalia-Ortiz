# Panini Support - Technical Notes

## Architecture

The app uses a small MVVM structure prepared for future backend integration:

- `data/remote`: Retrofit API contracts used by the mobile client.
- `data/remote/model`: DTOs that match the YAML contract.
- `data/repository`: repositories, `ApiResult`, mock data and feature flags.
- `domain`: business models and DTO mapping.
- `ui`: Compose screens, ViewModels and UI state.
- `navigation`: Navigation Compose routes.
- `core`: constants and user-facing messages.

The current MVP intentionally keeps dependency injection manual through `AppContainer`. That is enough for this proof of concept and avoids unnecessary framework setup during the exam scope.

## Event-Based Communication

`TicketRepository` owns a `MutableStateFlow<List<TicketDto>>`. The `TicketViewModel` observes it through `observeTickets()` and exposes one read-only `StateFlow<TicketUiState>` to the UI.

When a ticket is created or its priority changes, the repository updates the internal flow. The list screen collects the ViewModel state, so Compose recomposes automatically. No screen manually reloads the list.

Priority ordering is handled in the repository:

1. DTOs are mapped to domain models.
2. Tickets are sorted by `TicketPriority.weight`.
3. The sorted list is emitted through Flow.
4. `LazyColumn` receives the updated list and displays high priority tickets first.

## Feature Flags

`FeatureFlagRepository` exposes `FeatureFlags` through `StateFlow`. The UI includes two switches:

- `canCreateTickets`: enables or disables ticket creation.
- `canUpdatePriority`: enables or disables priority changes.

The ViewModel checks these flags before executing the action. This keeps the rule centralized and allows testers to modify app behavior from the UI without changing code.

## Mock Integration

Mock tickets use business scenarios related to Panini's World Cup 2026 album operation:

- missing sticker pack inventory,
- duplicated delivery guides,
- damaged supplier shipments,
- promotional kit distribution mistakes.

These records are stored in the repository because there is no backend in this phase. The Retrofit layer and YAML contracts are already present so a future backend can replace the mock source without reorganizing the UI.

## Evolution Path

Next iterations can replace `TicketRepository` mock writes with real `ApiService` calls, add persistent authentication, and move manual dependency creation to Hilt if the app grows. The current boundaries keep those changes localized.

## Screenshots

The `docs/img` folder includes screenshots for the main app flow:

- `Tickets.jpeg`: ticket list and feature flags.
- `Tickets2.jpeg`: ticket detail.
- `Tickets3.jpeg`: create ticket form.
- `Tickets4.jpeg`: status and priority controls.
- `Tickets5.jpeg`: updated ticket flow.
- `tickets7.jpeg`: additional app flow evidence.
- `tickets8.jpeg`: additional app flow evidence.
- `tickets9.jpeg`: additional app flow evidence.
- `tickets10.jpeg`: additional app flow evidence.
