# Decisions

Working list for deciding features, approach and technical details. This file overrules `ARCHITECTURE.md` and `ROADMAP.md` wherever they disagree.

Each item has a code: the letter is the `ROADMAP.md` phase, the number is its sequence within that phase. Codes are stable and never reused. A new feature takes the next unused letter. After `Z`, letters continue as `AA`, `AB` ... `AZ`, then `BA` and onward, like spreadsheet columns. So the code after `Z3` in a new phase is `AA1`: the letters are the phase and the trailing number is the sequence.

Status:
- **Decided**: settled and binding. State the choice and the reason in a few words.
- **Inspect**: needs a look first (spike, library, benchmark, test). Research only.
- **TBD**: read, but not discussed yet. Ask, don't guess.
- **Question**: an open point written as a row in this table (usually by the agent) and not yet read by the human. Asking in chat does not raise it: the row comes first, with the next unused code in its phase. Triage it by moving it to TBD, Inspect or Decided. Treat it like TBD until then.

A phase starts only when its rows are Decided.

Rows never hold secrets or infrastructure details (passwords, tokens, usernames, IP addresses, hostnames, internal domains). Name the setting or environment variable that holds the value instead.

| Letter | Roadmap phase |
|---|---|
| A | Phase A: Decisions and spikes |
| B | Phase B: Hiring core |
| C | Phase C: The counter |
| D | Phase D: Waiting period |
| E | Phase E: Sigrid Krieger |
| F | Phase F: Sigrid's voice |
| G | Phase G: Publishing |
| H | Phase H: LunaLib settings |
| I | Phase I: Sigrid's unique skills |
| J | Phase J: Sunder (Obst) |
| K | Phase K: Sigrid asks for the Oberst |

Rows marked (pitch) come from the user's pitch of 2026-12-27.

| Code | Topic | Status | Decision / Question |
|---|---|---|---|
| A1 | Location | Decided | (pitch) Port option on Nortia: "Visit the Nortia Officer Agency" (user, 2026-12-27: renamed from "Visit the officer hiring agency") |
| A2 | Who may use it | Decided | Same rule as the dockside bar: hidden when docking is refused |
| A3 | Game version | Decided | (pitch) 0.98.5a |
| B1 | Levels | Decided | (pitch) 1 to 3; level = number of skill picks |
| B2 | Prices | Decided | (pitch) 10,000 / 25,000 / 60,000 cr; explicit personality +10,000 cr, Steady included; portrait, name and chatter free |
| B3 | Officer cap | Decided | (pitch) Hiring stops at the vanilla cap. Finding: vanilla compares non-mercenary officers with the commander's officer number. Since D1 this applies when signing the officer on; ordering at the cap is allowed with a warning |
| B4 | Skills | Decided | (pitch) Basic officer skills only, no elites, no duplicates. Finding: `getSkillPicks()` returns 5 random skills, so the pool is read from the skill specs using vanilla's filter |
| B5 | Tier 5 skills | Decided | Not sold. Vanilla only offers them from level 3 onwards; officers can still learn them by levelling |
| B6 | Unspecified personality | Decided | (pitch) Rolled at the counter, free |
| B7 | When the roll is shown | Decided | Only after hiring, otherwise free re-rolls would undercut the 10,000 cr price. Since D1: rolled and shown when signing on |
| B8 | After hire | Decided | (pitch) Joins at the bought level with exactly the chosen skills; levels normally afterwards |
| B10 | Unspecified skills | Decided | (user, 2026-12-27) Allowed: unspent picks are filled at random, and the agency says so. Same price. Rolled at sign-on, like B7 |
| B9 | Persistence | Decided | (pitch) Portrait, gender, personality, chatter and bought level stored in person memory |
| C1 | Portraits | Decided | (pitch) Paged grid of officer-legal portraits from vanilla and enabled mods, plus random |
| C2 | Portrait pool and gender | Decided | Show all portraits whatever the gender, so they can be mixed freely. (user, 2026-12-27) The random button picks one matching the gender, changing the gender also picks a new random one, and AI portraits are left out, including those from mods |
| C3 | Name | Decided | (pitch) Free text, or a random name matching the gender |
| C4 | Chatter step | Decided | (pitch) Only when Combat Chatter is enabled; lists its live registry plus none/random |
| C5 | Chatter assignment | Decided | (pitch: use a public call if there is one) Finding: installed 1.15.2 has `ChatterDataManager.saveCharacter(PersonAPI, String)`; its own code uses it. The pitch names 1.15.3, not inspected |
| C6 | Out of scope | Decided | (pitch) Retraining, portrait files from disk, changes to officers already hired |
| D1 | No instant hire | Decided | (user, 2026-12-27) The agency contacts the player 30 days after the order. Replaces hiring straight from the counter. Set by `noa_contactAfterDays` in `data/config/settings.json` |
| D2 | Offer window | Decided | (user, 2026-12-27) The officer can be hired for 120 days after that contact |
| D3 | When to pay | Decided | Full price when ordering. An expired offer is not refunded |
| D4 | Orders at once | Decided | One at a time |
| D5 | Where to hire | Decided | Only at Nortia |
| D6 | How the agency makes contact | Decided | A message plus an intel entry. (user, 2026-12-27) The entry is tracked under "Accepted" from payment until sign-on or expiry |
| C7 | Skill tooltips | Decided | (user, 2026-12-27) Hovering a skill shows its full description with its icon |
| C8 | Agency art | Decided | (user, 2026-12-27) The user's own scene and portrait of Sigrid, who runs the agency. (user, 2026-12-28) New version of the scene |
| E1 | Sigrid Krieger | Decided | (user, 2026-12-27) Runs the agency; can be called from Nortia's comm directory. (user, 2026-12-27) On a call the agent asks the player to come in person: ordering, signing on and convincing Sigrid are only done at the office |
| E2 | Reputation | Decided | (user, 2026-12-27) Personal: +10 for each officer signed on, -10 for each offer that expires. (user, 2027-01-02) At 50 and above, signing officers on no longer raises Sigrid's; John's has no such limit |
| E3 | Joining the fleet | Decided | (user, 2026-12-27) At 50 and above, story points convince her to join as a level 7 aggressive officer; skills are the agent's choice |
| E4 | Her skills | Decided | (agent's choice under E3; user, 2026-12-27: Combat Endurance elite instead of Ballistic Mastery) Elite: Systems Expertise, Helmsmanship, Target Analysis, Combat Endurance, Impact Mitigation. Basic: Ballistic Mastery, Field Modulation. 5 elites matches the best sleeper pod officers. (user, 2026-12-28) Impact Mitigation and Field Modulation are replaced by I1 and I2, which leaves 4 elites; she stays at level 7 |
| E5 | Story point cost | Decided | (user, 2026-12-27) 3 (`noa_sigridStoryPoints` in `data/config/settings.json`) |
| E6 | Officer slot and dismissal | Decided | (user, 2026-12-27) If dismissed, Sigrid returns to Nortia as the agent, as before. She keeps her reputation and skills, and can be convinced again at the same cost. She needs a free officer slot, like any officer |
| E7 | John Nortia | Decided | (user, 2026-12-27) Takes Sigrid's place at the agency and in the comm directory if she is recruited; base game portrait43. The E2 reputation then applies to John, starting at 0. On first meeting he says he took her place and not to ask about his name. (user, 2026-12-27) Recruiting Sigrid closes the port menu, so he is met on the next visit |
| E8 | Her story | Decided | (user, 2026-12-27) Before she can be recruited, the player asks about her scar and military composure, then all three questions: her background (the Ghost of Askonia, a half-mythical Diktat captain, decommissioned, who wants nothing to do with them), why the agency (still loves being an officer, meeting comrades and new bloods), and the battle behind the scar (user, revised 2026-12-27: Dolos Macario betrayed her battlegroup; it was destroyed or captured, she was decommissioned and lost her cause). Starts at 50 reputation, at the office; remembered in the save. (user, 2026-12-29) Rewritten: she was the Wolf of Askonia, not the Ghost, and "someone in the Diktat" betrayed the battlegroup; Dolos Macario is no longer named |
| E9 | Hostile independents | Decided | (user, 2026-12-27) If the independents become hostile while Sigrid is in the fleet, a popup opens and she returns to Nortia. She can be recruited again once they are no longer hostile. The popup waits for 3 quiet seconds: no dialog, menu, battle, jump or timed wait |
| E10 | Her way of speaking | Decided | (user, 2026-12-27) A light German touch at the agency, not too masculine: only ja, ah, danke, verstanden and auf Wiedersehen. John speaks plain English |
| E11 | First meeting with Sigrid | Decided | (user, 2026-12-29) She has a line of her own the first time. (user, 2027-01-01) Accepted as drafted after testing: she gives her name, says she runs the agency and greets the player by name. Players she already knows do not get it |
| F1 | Sigrid's Combat Chatter voice | Decided | (user, 2026-12-27) A Combat Chatter character for Sigrid, inside this mod, so it is optional like C4. Only she gets it: no random officers, and not offered in the order form. (user, 2026-12-27) Her lines mix German into English |
| G1 | Icon | Decided | (user, 2026-12-27) The user's emblem, cropped to the ring, as `icon.png` in the mod folder, where TriOS looks for it |
| G2 | GitHub repo and update checks | Decided | (user, 2026-12-27) A GitHub repo and Version Checker support, which TriOS and LunaLib also read. (user, 2026-12-27) The mod folder is named `NortiaOfficerAgency`, like other Starsector mods |
| G3 | Account and visibility | Decided | (user, 2026-12-27) Public, because update checks can't read a private repo, under kritzerenkrieg |
| G4 | First release | Decided | (user, 2026-12-27) 0.8.0, with the 30-day wait restored (D1) |
| G5 | License | Decided | (user, 2026-12-28) MIT for everything: code, art and story |
| H1 | LunaLib settings | Decided | (user, 2026-12-28) LunaLib integration in 0.8.1. The first 0.8.1 was withdrawn for it |
| H2 | Which settings | Decided | (user, 2026-12-28) Waiting times, prices, and "Sigrid's Dignity": whether she leaves on her own when the independents turn hostile (E9), on by default |
| H3 | LunaLib required or optional | Decided | (user, 2026-12-28) Optional; `data/config/settings.json` is used without it |
| I1 | Wolfstaffel | Decided | (user, 2026-12-28) Only Sigrid has it. Active while at least one friendly ship of any size, not counting fighters, is within 1200 units of her ship. Frigates and destroyers in that range, including her own ship, get +50% maneuverability, +10% CR (up to 100%), and peak time that runs down 25% slower. Spelled with one s |
| I2 | Die Vernichterin | Decided | (user, 2026-12-28) Only Sigrid has it. Active while no friendly ship, not counting fighters, is within 1500 units. Her own ship, of any size, gets +20% flux vent speed and +20% top speed, but peak time runs down 25% faster |
| I3 | Between the ranges | Decided | (user, 2026-12-28) With the nearest friendly ship between 1200 and 1500 units, neither skill is active, so staying in between can't be abused. Effects fade over 5 seconds |
| I4 | When she has them | Decided | (user, 2026-12-28) From the moment she joins. A Sigrid recruited in an older version gets the same change |
| I5 | Removing the mod | Decided | (user, 2026-12-28) Test it first, and find a way around it if it fails. Finding: the game stops loading a save with an unknown skill. So in the save she has Impact Mitigation and Field Modulation in place of I1 and I2, swapped before and after saving like her portrait |
| I6 | Skill icons | Decided | (user, 2026-12-28) The user's own two images |
| I7 | Allied fleets | Decided | (user, 2026-12-28) Their ships count as friendly, both for switching the skills and for getting the Wolfstaffel bonus |
| J1 | Sunder (Obst) | Decided | (user, 2027-01-02) A ballistic version of the Sunder with the user's own sprite: large slot ballistic, both medium slots hybrid, Maneuvering Jets as ship system, Heavy Ballistics Integration built in |
| J2 | Where to find it | Decided | (user, 2027-01-02) A recoverable ship in the Opis Debris Cloud in Askonia |
| J3 | Its points | Decided | (user, 2027-01-02) 90 ordnance points like the Sunder (LG), and 12 deployment points: its 11 plus 10%, rounded |
| J4 | LG hullmods | Decided | (user, 2027-01-02) Keeps Solar Shielding and Special Modifications; no Energy Bolt Coherer |
| J5 | Removing the mod | Decided | (user, 2027-01-02) Finding: the game stops loading a save with an unknown hull. So in the save every copy is a Sunder (LG), swapped before and after saving like I5. Covers wrecks, all fleets, storage and ships on sale, which is more than first proposed. Finding (2027-01-02): loadouts the player saves for the ship are out of reach of mods and would still stop the save from loading, so the README says to delete them first |
| J6 | Condition | Decided | (user, 2027-01-02) Always recoverable without a story point, with 2 to 3 D-mods and part of its weapons |
| J7 | Existing saves and number | Decided | (user, 2027-01-02) Also appears in existing saves, one per campaign, never sold or used by factions |
| J8 | Description | Decided | (user, 2027-01-02) The user's own text: a retrofit made under a special request, never put into production, its only prototype lost. It replaces the agent's draft and doesn't mention Sigrid's battlegroup |
| J9 | Ship name | Decided | (user, 2027-01-02) The wreck is always named SDS Oberst, also before it is recovered |
| K1 | Sigrid asks for the SDS Oberst | Decided | (user, 2027-01-02) When the Sunder (Obst) is added to the fleet, a popup opens in which Sigrid asks to command it |
| K2 | If she isn't in the fleet yet | Decided | (user, 2027-01-02, not objected to) The popup opens once both she and the ship are in the fleet, whichever comes second, also in existing saves; not if she already commands it. It waits for a quiet moment like E9. If she comes second, the opening line doesn't mention a recovery |
| K3 | If the ship already has a captain | Decided | (user, 2027-01-02, not objected to) On yes they swap, and the other officer gets her old ship, or none if she had none. While the player flies it, or it is mothballed, she waits to ask |
| K4 | Answers | Decided | (user, 2027-01-02) Yes or no, asked once per campaign. No costs nothing, and the player can still assign her by hand |
| K5 | Her history with the ship | Decided | (user, 2027-01-02) She designed it, and thought it was lost with the rest of her battlegroup |
| K6 | Text | Decided | (user, 2027-01-02) The user's own text, as an incoming comm, with small language fixes |
| K7 | Reward | Decided | (user, 2027-01-02) Giving her the ship raises her reputation by 20 |
