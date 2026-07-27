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

### 1. Sign in
Enter the account number and PIN, then click **Sign in** (or press Enter). After
three incorrect attempts the terminal locks for safety.

### 2. The dashboard
Once signed in you'll see:

- **Available balance** — your current balance, updated after every action.
- **Deposit** — enter an amount to add funds.
- **Withdraw** — enter an amount to take out; you'll be warned if funds are
  insufficient.
- **Refresh balance** — records a balance inquiry and confirms your balance.
- **Transaction history** — a live, newest-first feed of everything you've done.

### 3. Sign out
Click **Sign out** (or **New session**) to return to the login screen for the
next customer.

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
