# AI Agent Guide for ATM Simulator

## Project overview
- Single Java source file: `ATMSimulator.java`.
- Implements a simple ATM console application with:
  - account login by account number and PIN
  - balance enquiry
  - deposit
  - withdrawal with insufficient-funds checking
  - mini-statement history
  - PIN change
- Includes support classes: `Account` and `InsufficientFundsException` in the same file.

## How to build and run
- Compile: `javac ATMSimulator.java`
- Run: `java ATMSimulator`

## Key conventions
- Keep the public entry point as `public class ATMSimulator` with `main(String[] args)`.
- Preserve existing sample accounts and console interaction flow unless a change is needed for a specific improvement.
- PIN values are stored as `String` intentionally (to preserve leading zeros).
- Transaction history is limited to the 10 most recent entries.
- Invalid deposit/withdraw amounts throw `IllegalArgumentException`.
- Insufficient withdrawals throw `InsufficientFundsException`.

## Agent guidance
- Prefer minimal, safe changes that keep the CLI behavior stable.
- Do not expose or log PIN values.
- Use the existing `Scanner`-based input loop and menu-driven UI unless the task explicitly requires refactoring.
- If adding features, keep the app runnable from the root using the existing Java command.

## Notes
- There are no test files or additional modules in this repository.
- No additional documentation files exist in this repo at the time of creation.
