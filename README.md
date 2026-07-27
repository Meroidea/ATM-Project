<h1 align="center">💳 MeroBank ATM</h1>

<p align="center">
  A clean, object-oriented ATM simulator in Java — with both a modern <b>graphical terminal</b> and a classic <b>console terminal</b>.
</p>

<p align="center">
  <img alt="Java" src="https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white">
  <img alt="UI" src="https://img.shields.io/badge/UI-Swing%20%2B%20CLI-4F8CFF">
  <img alt="Build" src="https://img.shields.io/badge/build-javac%20%7C%20Makefile-3DDC97">
  <img alt="License" src="https://img.shields.io/badge/license-MIT-blue">
</p>

---

## ✨ Overview

MeroBank ATM began life as a single-file console program and has been rebuilt
into a small but properly layered application. The banking rules live in a
domain model, front ends are kept thin, and the same core powers both a
point-and-click graphical terminal and a keyboard-driven console.

## 🚀 Features

| | Feature | Details |
|---|---|---|
| 🖥️ | **Graphical terminal** | A themed Swing UI with a login screen, balance card, action buttons and a live transaction feed. |
| ⌨️ | **Console terminal** | The familiar text ATM, now backed by the shared domain model. |
| 🔐 | **PIN protection** | PINs are stored as salted SHA-256 hashes, never in clear text. Three failed attempts lock the session. |
| 💰 | **Accurate money** | All amounts use `BigDecimal`, so no floating-point cent errors. |
| 🧾 | **Transaction history** | Every deposit, withdrawal and balance inquiry is journalled and shown newest-first. |
| 🛡️ | **Guarded invariants** | Balances never go negative; deposits and withdrawals must be positive. |
| 🧩 | **Layered design** | Clear separation between `model`, `service`, `cli`, `gui` and `util`. |

## 📸 The graphical terminal

```
┌───────────────────────────────────────────────────────────┐
│  MeroBank                                        [ Sign out ]│
│  Hello, Meroidea                                             │
│                                                              │
│  ┌── Available balance ──┐   ┌── Transaction history ─────┐  │
│  │                       │   │ 27 Jul 00:07  Withdrawal    │  │
│  │      $550.00          │   │           $50.00            │  │
│  └───────────────────────┘   │           balance $550.00   │  │
│  [ Deposit         ]         │ 27 Jul 00:07  Deposit       │  │
│  [ Withdraw        ]         │           $100.00           │  │
│  [ Refresh balance ]         │           balance $600.00   │  │
│  [ New session     ]         └─────────────────────────────┘  │
└───────────────────────────────────────────────────────────┘
```

## 🏁 Quick start

**Requirements:** JDK 17 or newer (`java -version` to check).

### Using the Makefile

```bash
make run        # compile, then launch the graphical terminal
make run-cli    # compile, then launch the console terminal
make build      # compile only, into ./out
make clean      # remove build output
```

### Using javac directly

```bash
# Compile
find src -name '*.java' > sources.txt
javac -d out @sources.txt

# Run the graphical terminal
java -cp out com.meroidea.atm.Main

# Run the console terminal
java -cp out com.meroidea.atm.Main --cli
```

> On a headless machine (no display) the app automatically falls back to the
> console terminal.

## 🔑 Demo credentials

| Field | Value |
|---|---|
| Account number | `123456` |
| PIN | `0000` |
| Opening balance | `$500.00` |

## 🗂️ Project layout

```
ATM-Project/
├── README.md
├── LICENSE
├── Makefile
├── docs/
│   ├── ARCHITECTURE.md      # how the pieces fit together
│   └── USER_GUIDE.md        # step-by-step usage
└── src/main/java/com/meroidea/atm/
    ├── Main.java            # entry point, chooses GUI or CLI
    ├── model/               # Account, Transaction, PIN security, exceptions
    ├── service/             # Bank (account directory + authentication)
    ├── cli/                 # ConsoleATM text terminal
    ├── gui/                 # Swing terminal (frame, panels, theme)
    └── util/                # money formatting, input parsing
```

## 📚 Documentation

- [Architecture](docs/ARCHITECTURE.md) — the design and the reasoning behind it.
- [User guide](docs/USER_GUIDE.md) — how to log in and use each feature.

## 🧭 Roadmap

- Multiple accounts and fund transfers between them.
- Persisting accounts and history to disk or a database.
- A configurable daily withdrawal limit.
- Unit test suite for the model and service layers.

## 📄 License

Released under the [MIT License](LICENSE).
