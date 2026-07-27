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
| 🏧 | **Realistic ATM terminal** | A hand-drawn Swing machine: display with bezel, four soft-keys down each side, a numeric keypad with coloured CANCEL / CLEAR / ENTER keys, plus card and cash slots. |
| ⌨️ | **Keypad & keyboard input** | Drive it with the on-screen keypad or your physical keyboard (digits, Enter, Backspace = clear, Esc = cancel). |
| 🧭 | **State-driven flow** | Welcome → account → PIN → menu → balance / deposit / withdraw / statement → receipt, just like a real machine. |
| 🖥️ | **Console terminal** | The familiar text ATM, backed by the same domain model. |
| 🔐 | **PIN protection** | PINs are stored as salted SHA-256 hashes, never in clear text. Three failed attempts lock the terminal. |
| 💰 | **Accurate money** | All amounts use `BigDecimal`, so no floating-point cent errors. |
| 🧾 | **Mini statement** | Every deposit, withdrawal and balance inquiry is journalled and shown newest-first. |
| 🛡️ | **Guarded invariants** | Balances never go negative; deposits and withdrawals must be positive. |
| 🧩 | **Layered design** | Clear separation between `model`, `service`, `cli`, `gui` and `util`. |

## 📸 The ATM in action

<p align="center">
  <img src="docs/images/atm-welcome.png" alt="Welcome screen" width="32%">
  <img src="docs/images/atm-menu.png" alt="Main menu" width="32%">
  <img src="docs/images/atm-receipt.png" alt="Cash dispensed receipt" width="32%">
</p>

<p align="center"><i>Welcome · Main menu · Withdrawal receipt</i></p>

The labels beside the screen line up with the physical soft-keys, exactly as
they do on a real cash machine. Everything is drawn with Java 2D — no images or
third-party UI libraries.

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
    ├── gui/                 # Swing ATM: machine chassis, screen, keypad, controller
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
