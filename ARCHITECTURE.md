# Nortia Officer Agency

`DECISIONS.md` overrules this file. This is the planned design until the in-game checks pass.

```mermaid
flowchart LR
    Player --> Rule["rules.csv option at Nortia"] --> Dialog["Agency dialog"] --> Counter["Counter screen"]
    Counter --> Order["Order: price and validation"] --> Open[("Open order, saved")] --> Hire["Officer builder"] --> Fleet[("Player fleet and person memory")]
    Counter -. optional .-> Chatter["Combat Chatter"]
    Luna["LunaLib settings"] -. optional .-> Order
    Fleet --> Skills["Sigrid's skills"] --> Battle["Pack script, in battle"]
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
| Oberst dialog | Sigrid asks once to command the Sunder (Obst), and swaps the captains on yes (K1 to K7) |
| Officer builder | Create the officer and add to the fleet at sign-on (B6 to B9, D5) |
| Chatter bridge | The only code touching Combat Chatter (C4, C5); Sigrid's own lines are data files (F1) |
| Settings | Waiting times, prices and Sigrid's Dignity, from LunaLib or `settings.json` (H1 to H3) |
| Wolfstaffel, Die Vernichterin | Sigrid's two skills: description, and a marker on her ship in battle (I1, I2, I4) |
| Pack script | One per marked ship and battle: finds friendly ships, fades the effects in and out, adjusts CR and peak time (I1 to I3, I7) |
| Pack math | The skills' numbers and rules, no game state (I1 to I3) |
| Sunder (Obst) | The ship is data files (J1, J3, J4, J8); its code places the one wreck in the Opis Debris Cloud (J2, J6, J7, J9) and swaps the hull while saving (J5) |
| Hidden losses | After a battle, deducts CR loss that the bonus was covering (I1) |

## E. Data

Person memory under `$noa_` keys (B9), and the open order as plain values in the sector's persistent data under `noa_openOrder` (D4). Sigrid is saved as an ordinary game person under `noa_sigridPerson`, plus `noa_sigridJoined` (E1), and John under `noa_johnPerson` (E7). No mod classes in the save, and no mod skills: while saving, Sigrid has Impact Mitigation and Field Modulation in place of her own two (I5). No mod hull either: while saving, every Sunder (Obst) is a Sunder (LG) with the tag `noa_sunder_obst` (J5). `noa_sunderObstPlaced` marks that the wreck was placed (J7), and `noa_oberstAnswered` that Sigrid has asked for the ship (K4).

## G. Stack

Java 17 against the 0.98.5a API (A3). No library dependencies; Combat Chatter (C4) and LunaLib (H3) optional.
