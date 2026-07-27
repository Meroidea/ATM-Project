# Architecture

MeroBank ATM is a small application built to demonstrate clean, layered
object-oriented design. This document explains how the pieces fit together and
why the code is organised the way it is.

## Design goals

1. **Keep business rules in one place.** All banking logic (balances,
   validation, history) lives in the domain model. Front ends never re-implement
   a rule.
2. **Make front ends interchangeable.** A graphical terminal and a console
   terminal share the exact same core, proving the UI is a thin layer.
3. **Stay dependency free.** The project compiles with nothing more than a JDK,
   so it is easy to read, build and run anywhere.

## Layers

```
                 ┌─────────────────────────────┐
                 │            Main              │  entry point / launcher
                 └───────────────┬─────────────┘
                 ┌───────────────┴─────────────┐
        ┌────────┴────────┐          ┌──────────┴─────────┐
        │   gui (Swing)   │          │   cli (Console)    │   presentation
        └────────┬────────┘          └──────────┬─────────┘
                 └───────────────┬──────────────┘
                        ┌────────┴────────┐
                        │  service.Bank   │              application service
                        └────────┬────────┘
                        ┌────────┴────────┐
                        │      model      │              domain
                        │  Account, Transaction, ...     │
                        └─────────────────┘
```

### `model` — the domain

- **`Account`** owns a balance and a transaction journal. It exposes
  `deposit`, `withdraw`, `recordInquiry` and `history`, and enforces its own
  invariants: amounts must be positive and the balance can never go negative.
- **`Transaction`** is an immutable record of one operation: type, amount,
  resulting balance and timestamp.
- **`TransactionType`** enumerates the operations and carries display labels.
- **`PinSecurity`** hashes PINs with a random salt (SHA-256) so secrets are
  never held in clear text. `Account.verifyPin` delegates to it.
- **`InsufficientFundsException`** signals an overdraw with a descriptive
  message.

### `service` — application service

- **`Bank`** is the account directory and the single authentication entry
  point. Front ends call `Bank.authenticate(...)` and receive an `Account`.
  Because everything goes through this class, the in-memory store could later
  be swapped for a database or REST client without changing any UI code.

### `util` — shared helpers

- **`MoneyFormatter`** renders `BigDecimal` amounts as US currency so every
  screen formats money identically.
- **`InputParser`** normalises user-entered amounts (tolerating `$` and commas)
  into a two-decimal `BigDecimal`.

### `cli` — console terminal

- **`ConsoleATM`** draws the text screens and reads keyboard input. It contains
  no banking rules; it simply calls the model and reports the results.

### `gui` — graphical terminal

- **`ATMFrame`** is the window. It uses a `CardLayout` to swap between two
  cards.
- **`LoginPanel`** collects credentials and authenticates.
- **`DashboardPanel`** shows the balance, action buttons and live history.
- **`Theme`** and **`UiFactory`** centralise colours, fonts and widget styling
  so the look stays consistent.

## Key decisions

| Decision | Reasoning |
|---|---|
| `BigDecimal` for money | Avoids floating-point rounding errors on cents. |
| Salted PIN hashing | Demonstrates the principle of never storing secrets in clear text. |
| Immutable `Transaction` | History entries can't be tampered with after the fact. |
| `Bank` as a façade | Isolates storage/auth so the persistence choice can change freely. |
| Auto CLI fallback | The app still runs on headless servers where Swing has no display. |

## Extending the project

- **Persistence:** implement a disk- or database-backed variant behind the same
  `Bank` API.
- **Transfers:** add a `transfer(from, to, amount)` method on `Bank` that
  journals a matched withdrawal and deposit.
- **Tests:** the model and service layers are plain Java with no UI
  dependencies, so they are straightforward to unit test.
