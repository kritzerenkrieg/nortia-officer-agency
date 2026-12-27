# Nortia Officer Agency

`DECISIONS.md` overrules this file. This is the planned design until the in-game checks pass.

```mermaid
flowchart LR
    Player --> Rule["rules.csv option at Nortia"] --> Dialog["Agency dialog"] --> Counter["Counter screen"]
    Counter --> Order["Order: price and validation"] --> Open[("Open order, saved")] --> Hire["Officer builder"] --> Fleet[("Player fleet and person memory")]
    Counter -. optional .-> Chatter["Combat Chatter"]
```

## A. Purpose and scope

A walk-in office on Nortia where the player buys a made-to-order officer (A1). Out of scope: C6.

## C. Components

| Component | Responsibility |
|---|---|
| Rule and rule command | Add the port option and open the dialog (A1, A2) |
| Agency dialog | Greeting, cap check, result text (B3), scene and Sigrid's portrait (C8) |
| Counter screen | Collect the order (C1 to C4) |
| Order | Price and validity, no game state (B1, B2, B4) |
| Open order | Payment, clock, contact, expiry; the only writer of the saved order (D1 to D4) |
| Timing | The 30 and 120 day rules, no game state (D1, D2) |
| Order intel | Tracks the order under "Accepted", contact message, days left (D6); taken out while saving |
| Sigrid | The agent (Sigrid, later John Nortia): comm directory entry, reputation, Sigrid joining the fleet (E1 to E4, E7); she wears a base game portrait in the save |
| Departure dialog | Popup when the independents turn hostile; waits until nothing else is going on (E9) |
| Officer builder | Create the officer and add to the fleet at sign-on (B6 to B9, D5) |
| Chatter bridge | The only code touching Combat Chatter (C4, C5) |

## E. Data

Person memory under `$noa_` keys (B9), and the open order as plain values in the sector's persistent data under `noa_openOrder` (D4). Sigrid is saved as an ordinary game person under `noa_sigridPerson`, plus `noa_sigridJoined` (E1), and John under `noa_johnPerson` (E7). No mod classes in the save.

## G. Stack

Java 17 against the 0.98.5a API (A3). No library dependencies; Combat Chatter optional (C4).
