package com.meroidea.atm.gui;

/**
 * The screens the ATM can display. The {@link AtmController} is a small state
 * machine that moves between these in response to the keypad and side keys.
 */
enum ScreenState {
    WELCOME,
    ACCOUNT_ENTRY,
    PIN_ENTRY,
    MENU,
    BALANCE,
    DEPOSIT_AMOUNT,
    WITHDRAW_AMOUNT,
    HISTORY,
    RECEIPT,
    LOCKED,
    GOODBYE
}
