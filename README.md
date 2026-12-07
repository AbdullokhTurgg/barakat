# Barakat

Bookkeeping app for small businesses in Osh, Kyrgyzstan: stock, recipe-based production, sales
(including sales on credit), expenses, salaries and **net profit for the day** — right in the
owner's phone. It replaces the paper notebook and the evening calculator.

One core, three business types:

- **Production** — raw materials turn into products by recipe (bakeries, workshops).
- **Service** — a service consumes materials (car service, tailoring).
- **Trade** — buy and sell (bazaar sellers).

Two roles: the **owner** sees everything; a **worker** records operations but never sees cost
prices, expenses or profit. Languages: Uzbek (Cyrillic and Latin) and Russian.

## Screens

Design mockups of the main screens.

| Business type | Home | New sale |
|:---:|:---:|:---:|
| <img src="screenshots/business-type.png" width="240"> | <img src="screenshots/home.png" width="240"> | <img src="screenshots/sale.png" width="240"> |

| Not enough stock | Stock | Debtors |
|:---:|:---:|:---:|
| <img src="screenshots/not-enough.png" width="240"> | <img src="screenshots/stock.png" width="240"> | <img src="screenshots/debtors.png" width="240"> |

## Tech stack

| Layer | Choice |
|---|---|
| Client | Kotlin Multiplatform, Compose Multiplatform (Android first, iOS from the same code) |
| Architecture | Clean Architecture: presentation (ViewModel + UiState) → domain → data |
| DI | Koin with annotations and the Koin Compiler Plugin (graph checked at compile time) |
| Navigation | Jetpack Navigation 3, separate back stack per tab |
| Backend | Supabase: Postgres, Row Level Security, RPC functions in PL/pgSQL |
| Network | supabase-kt (Auth, Postgrest) over Ktor |
| Auth | Owner: Google (Credential Manager). Worker: anonymous session + personal code + PIN |
| Data | kotlinx.serialization, kotlinx-datetime, multiplatform-settings |

## How it works

- **Stock is the sum of stock moves.** There is no "quantity" column: every operation writes
  `+/−` moves, and the balance is computed from them.
- **All operations go through RPC.** Recipe write-off, cost calculation and the stock check run on
  the server in one transaction. Direct writes to operation tables are closed.
- **Moving average cost.** A product gets the cost of the materials written off for it.
- **Permissions live in the database.** RLS policies hide costs, expenses and reports from workers;
  the UI only mirrors them.
- **Nothing disappears.** Edits and deletions are recorded in a change log.
- **No floating point for money.** Amounts and quantities are fixed-point (`Money`, `Qty`) and travel
  to the server as decimal strings.

## Project structure

```
androidApp/             Android entry point
iosApp/                 Xcode project
composeApp/             App shell: DI start, navigation host, locale
core/
  model/                Domain models
  common/               Number formatting and parsing, business time zone
  data/                 Repositories over Supabase
  auth/                 Session, Google sign-in, worker login, PIN lock
  designsystem/         Theme, tokens and UI components
  navigation/           Routes and navigator
  ui/                   Shared feature UI
feature/
  onboarding/           Language, sign-in, business setup, first items, invite worker
  home/                 Owner home with day profit
  operations/           Sale, receipt
  stock/                Stock list, item editing
  debts/ reports/ settings/
build-logic/            Gradle convention plugins
supabase/
  migrations/           Schema, RLS, RPC functions
  tests/                SQL scenarios run against local Postgres
```

## Build

1. Create a Supabase project and apply `supabase/migrations`.
2. Add to `local.properties`:

   ```properties
   supabase.url=https://<project>.supabase.co
   supabase.publishableKey=<publishable key>
   google.webClientId=<Google OAuth web client id>
   ```

3. Android: run `androidApp` from Android Studio. iOS: open `iosApp` in Xcode.

Database checks: `supabase/tests/run_local.sh` runs the scenarios on a local Postgres.

## Status

In active development. Done: sign-in and onboarding, owner home, stock, new item, sale, receipt.
Next: production, write-off, debts, reports, worker home.

## License

© Abdullokh Azimov. All rights reserved. The code is published for viewing only.
