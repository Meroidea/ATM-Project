# User Guide

This guide walks through using both the graphical and console terminals.

## Before you start

Make sure you have a JDK (version 17 or newer) installed:

```bash
java -version
```

From the project root, build the app:

```bash
make build        # or: find src -name '*.java' > sources.txt && javac -d out @sources.txt
```

## Demo account

The app ships with one ready-to-use account so you can explore it immediately:

| Field | Value |
|---|---|
| Account number | `123456` |
| PIN | `0000` |
| Opening balance | `$500.00` |

---

## Graphical terminal

Launch it with:

```bash
make run          # or: java -cp out com.meroidea.atm.Main
```

The window shows a full ATM: a display with a bezel, four **soft-keys** down
each side, a numeric **keypad** with coloured **CANCEL / CLEAR / ENTER** keys,
and card and cash slots.

You can operate every key with the mouse, or use your **physical keyboard**:

| Keyboard | Action |
|---|---|
| `0`–`9` | Type a digit |
| `Enter` | ENTER (confirm) |
| `Backspace` | CLEAR (erase your entry) |
| `Esc` | CANCEL |

### 1. Begin
On the welcome screen, press **ENTER** to start.

### 2. Sign in
Type your **account number** and press **ENTER**, then type your **PIN** (shown
as dots) and press **ENTER**. After three incorrect attempts the terminal locks.

### 3. Choose an option
The main menu maps options to the soft-keys beside the screen:

- **Balance** — shows your available balance.
- **Deposit** — type an amount, then **ENTER**, to add funds.
- **Withdraw** — type an amount, then **ENTER**; you're warned if funds are
  insufficient.
- **Statement** — a mini statement of recent transactions.
- **Withdraw / Exit** — on the right-hand soft-keys.

Amounts are entered in the natural way — type `12000` for `$120.00`.

### 4. Finish
Choose **Exit** (right soft-key on the menu) to end your session and return the
machine to the welcome screen for the next customer.

---

## Console terminal

Launch it with:

```bash
make run-cli      # or: java -cp out com.meroidea.atm.Main --cli
```

You'll be prompted for your account number and PIN, then shown a numbered menu:

```
Please select an option:
  1. Check balance
  2. Deposit
  3. Withdraw
  4. Transaction history
  5. Exit
```

Type the number for the action you want and follow the prompts. Amounts may be
entered plainly (`100`) or with formatting (`$1,000.50`) — both are accepted.

---

## Tips and rules

- Deposits and withdrawals must be **greater than zero**.
- You cannot withdraw more than your available balance.
- All amounts are handled to the cent using precise decimal arithmetic.
- On a machine with no display, `make run` automatically starts the console
  terminal instead of the graphical one.
