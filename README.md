# Star Online Banking (Java)

A console-based online banking simulation written in Java featuring star-styled menus, account sign-in with star-masked PIN entry (`*`), funds transfers, and per-account transaction ledgers.

## Features
- Account authentication with a 3-attempt PIN lock and star masking (`*`)
- Balance inquiry, deposits, and withdrawals with sufficient-funds checks
- Account-to-account transfers up to `$5000.00` per transaction with dual ledger entries
- Per-account transaction statement tracking running balances

## Demo Accounts
| Account # | PIN | Starting Balance |
| :--- | :--- | :--- |
| `1001` | `1111` | `$2500.00` |
| `1002` | `2222` | `$1800.00` |
| `1003` | `3333` | `$4200.00` |

## Prerequisites
- Java Development Kit (JDK) 11 or higher (uses `String.repeat`)

## How to Run

1. Compile the source code:
   ```bash
   javac StarOnlineBanking.java
   