# Roadmap

Planned work, in order. `DECISIONS.md` overrules this file wherever they disagree. A phase starts only when its decisions are Decided.

```mermaid
flowchart LR
    A["Phase A<br/>Decisions and spikes"] --> B["Phase B<br/>Hiring core"] --> C["Phase C<br/>The counter"] --> D["Phase D<br/>Waiting period"] --> E["Phase E<br/>Sigrid Krieger"] --> F["Phase F<br/>Sigrid's voice"] --> G["Phase G<br/>Publishing"] --> H["Phase H<br/>LunaLib settings"] --> I["Phase I<br/>Unique skills"] --> J["Phase J<br/>Sunder (Obst)"] --> K["Phase K<br/>Sigrid asks for the Oberst"] --> R["Cycle<br/>Feature and maintenance"]
```

## Phase A: Decisions and spikes

**Exit:** every A, B and C row is Decided.

- [x] Find how Combat Chatter stores an officer's character (C5). Done when: recorded in C5
- [x] Find the vanilla cap and skill pool rules (B3, B4). Done when: recorded in the rows
- [x] Settle the open rows (A2, B5, B7, C2). Done when: the user has answered each one

## Phase B: Hiring core

**Goal:** an order can be priced, validated and turned into an officer.

- [x] Order, pricing and validation (B1, B2, B4, B5). Done when: `./build.sh test` passes
- [ ] Create and hire the officer (B3, B6, B7, B8, B9). Done when: an in-game hire has the chosen level and skills
- [ ] Update `ARCHITECTURE.md` (B codes). Done when: it matches the code

## Phase C: The counter

**Goal:** the player can place an order at Nortia.

- [ ] Port option and agency dialog (A1, A2). Done when: the option appears at Nortia only
- [ ] Counter screen (C1, C2, C3, B1, B2, B4). Done when: every field can be set and the price updates
- [ ] Combat Chatter step (C4, C5). Done when: it shows with Combat Chatter and is absent without it
- [ ] Save and reload (B9). Done when: a hired officer is unchanged after a reload
- [ ] Update `ARCHITECTURE.md` (C codes). Done when: it matches the code

## Phase D: Waiting period

**Goal:** an order is paid up front and the officer is collected later.

- [x] Timing rules and saved order data (D1, D2, D4). Done when: `./build.sh test` passes
- [ ] Order, contact and sign-on (D1 to D6). Done when: checklist items 5, 6 and 11 to 15 pass in the game
- [ ] Set `noa_contactAfterDays` back to 30 (D1). Done when: `./build.sh test` prints no reminder
- [ ] Update `ARCHITECTURE.md` (D codes). Done when: it matches the code

## Phase E: Sigrid Krieger

**Goal:** the agency's owner is a person the player can call, impress and recruit.

- [ ] Comm directory entry and reputation (E1, E2). Done when: checklist items 16 and 17 pass in the game
- [ ] Joining the fleet and John Nortia (E3, E4, E7, E8). Done when: checklist items 18 and 19 pass in the game
- [x] Settle the open rows (E5, E6). Done when: the user has answered each one
- [ ] Return after dismissal or hostility (E6, E9). Done when: checklist items 20 and 21 pass in the game

## Phase F: Sigrid's voice

**Goal:** Sigrid has her own lines in battle when Combat Chatter is enabled.

- [ ] Combat Chatter character (F1). Done when: checklist item 22 passes in the game

## Phase G: Publishing

**Goal:** players can download the mod and are told about updates.

- [ ] Icon (G1). Done when: TriOS shows it
- [ ] GitHub repo and version files (G2, G3). Done when: TriOS checks the mod without an error
- [ ] First release (G4, G5). Done when: `./release.sh` has run and TriOS can install the zip

## Phase H: LunaLib settings

**Goal:** players can change the mod's values from LunaLib's menu.

- [ ] Settings menu (H1, H2, H3). Done when: checklist item 23 passes in the game

## Phase I: Sigrid's unique skills

**Goal:** Sigrid leads a pack of small ships, or hunts alone.

- [x] Settle the open rows (I5, I6, I7). Done when: each one is Decided
- [x] Spike: raise and lower CR in battle without farming it or carrying it over (I1), and load a save without the mod (I5). Done when: the results are recorded in the rows
- [x] Both skills and their switching (I1, I2, I3, I7). Done when: `./build.sh test` passes and checklist item 24 passes in the game
- [x] Her new skill set, also in older saves, and kept out of the order form (I4, E4). Done when: checklist item 25 passes in the game
- [x] Update `ARCHITECTURE.md` (I codes). Done when: it matches the code

## Phase J: Sunder (Obst)

**Goal:** A ballistic Sunder waits in the debris of Opis.

- [x] Settle the open rows (J3 to J8). Done when: each one is Decided
- [x] The ship: hull, loadout and description (J1, J3, J4, J8). Done when: `./build.sh test` passes and checklist item 26 passes in the game
- [x] The wreck, and swapping the hull while saving (J2, J5 to J7). Done when: checklist items 27 and 28 pass in the game
- [x] Update `ARCHITECTURE.md` (J codes). Done when: it matches the code

## Phase K: Sigrid asks for the Oberst

**Goal:** Sigrid asks to command the SDS Oberst.

- [x] Settle the open rows (K2 to K6). Done when: each one is Decided
- [x] The popup (K1 to K7). Done when: checklist item 29 passes in the game
- [x] Update `ARCHITECTURE.md` (K codes). Done when: it matches the code

## In-game checklist

The code for phases B to E is written; the open tasks above are waiting for this check.

1. Nortia shows "Visit the Nortia Officer Agency"; another port does not
2. The form lays out cleanly; clicking a portrait selects it (yellow border), pages, random buttons and name field work, random portraits match the gender, changing the gender picks a new one, no AI portraits appear (C2), and skill tooltips show icon and full description (C7)
3. Prices: level 1, 2, 3 = 10,000 / 25,000 / 60,000; any explicit personality adds 10,000
4. Skills stop at the level's number of picks; with picks left over, the agency says the rest are random and the officer still gets the full number (B10)
5. On sign-on the officer joins with the chosen level, skills, name and portrait
6. An unspecified personality is revealed only after signing
7. The voice list appears with Combat Chatter and is absent without it
8. At the officer cap, ordering warns you and signing on is disabled
9. Save, reload: the officer is unchanged
10. Entering shows the office scene, choosing an option shows Sigrid's portrait (C8), and "Leave" returns to the normal port menu and picture
11. Placing the order takes the credits; no officer joins, and no second order can be placed
12. The order appears under "Accepted" in the intel screen once paid; after 30 days a message appears and the entry changes to "Officer Ready"
13. Save and reload while waiting, and again once ready: the order and the intel entry are still there
14. 120 days after contact the offer expires, the entry goes away and nothing is refunded
15. Agent check: a save made while an offer is ready contains no `noa.` class names (needed for removing the mod safely)
16. Sigrid is in Nortia's comm directory; calling her gives the order's status and, with or without an open order, asks you to come to the agency in person, without order, sign-on or story point options (E1), and cutting the link returns to the port menu
17. Signing an officer on raises her relationship by 10; an expired offer lowers it by 10; with Sigrid at 50 or above, signing on no longer raises it (E2)
18. At 50, asking about her scar opens three questions at the office; the story point option appears only after all three, also if they are asked over several visits (E8); she joins at level 7, aggressive, with the E4 skills, and John Nortia replaces her at the agency and in the comm directory, introducing himself once; recruiting her closes the port menu (E7)
19. Save and reload before and after she joins: her portrait, reputation and skills are unchanged
20. Dismiss Sigrid: she is the agent again at the office and in the comm directory, John is gone, and she can be convinced again
21. Become hostile to the independents with Sigrid captaining a ship: the popup opens after a quiet moment, never over a battle, dialog or customs scan; she leaves, her ship has no captain, and recruiting is disabled until they are no longer hostile (E9)
22. With Combat Chatter, Sigrid speaks her own lines in battle, the order form doesn't offer her voice, and the game still starts without Combat Chatter (F1)
23. LunaLib's menu lists the mod with its icon; changed prices show in the order form, changed days in the intel entry; with Sigrid's Dignity off she stays when the independents are hostile; without LunaLib the game starts and uses the defaults (H1 to H3)
24. Near a friendly ship only Wolfstaffel is active, beyond 1500 units only Die Vernichterin, in between neither; crossing the edge doesn't farm CR, and none is carried over after the battle (I1 to I3)
25. A new Sigrid and one from an older save both have the I1 and I2 skills instead of Impact Mitigation and Field Modulation; the order form and random picks never offer them (I4)
26. The Sunder (Obst) has its own sprite with engines and weapons in the right places, 90 ordnance points, 12 deployment points, a large ballistic slot, two medium hybrid slots, Maneuvering Jets and the three built-in hullmods; large ballistic weapons cost 10 less (J1, J3, J4)
27. In a new and an existing save, one wreck named SDS Oberst lies in the Opis Debris Cloud and can be recovered without a story point; after recovery no second one appears (J2, J6, J7, J9)
28. Save and reload with the ship as a wreck, in the fleet and in storage: sprite, hull, D-mods, weapons and hullmods are unchanged, without Energy Bolt Coherer. Agent check: the save doesn't contain the hull id. A copy of the save loads with the mod off (J5)
29. With Sigrid in the fleet, recovering the SDS Oberst opens her comm after a quiet moment. "She's yours, Sigrid" makes her its captain, raises her relationship by 20 and gives its former captain her old ship; "I have other plans for her" changes nothing; she doesn't ask again, also after a reload. She waits while the player flies it (K1 to K7)

## Cycle: feature and maintenance

New ideas start as Question rows. After each game or Combat Chatter update: rebuild, run the tests, repeat the in-game checks.
