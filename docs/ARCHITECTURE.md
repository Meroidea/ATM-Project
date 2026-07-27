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

The graphical ATM is modelled as real hardware and follows a small
model-view-controller split:

- **`AtmController`** is the state machine (the "logic board"). It holds the
  current `ScreenState`, the digit input buffer and the signed-in account, and
  exposes intent methods — `pressDigit`, `pressEnter`, `pressClear`,
  `pressCancel`, `pressLeft`/`pressRight` — that the keys call. It owns no
  banking rules; it delegates to `Bank` and `Account`.
- **`ScreenState`** enumerates the screens (welcome, account entry, PIN, menu,
  balance, deposit, withdraw, statement, receipt, locked, goodbye).
- **`AtmScreen`** is the display. It paints the current state with Java 2D and
  draws the context-sensitive soft-key labels flush with the physical keys.
- **`AtmMachinePanel`** is the chassis. It paints the moulded body, screen
  bezel and card/cash slots, lays out the eight soft-keys and the keypad with
  absolute positioning so they align like hardware, and wires both the keys and
  the physical keyboard to the controller.
- **`ATMFrame`** simply centres the machine in a window.
- **`Theme`** and **`UiFactory`** centralise colours, fonts and the custom
  rounded-key rendering so the look stays consistent.

The view reads state from the controller and repaints whenever the controller
signals a change, so the two never drift out of sync.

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
