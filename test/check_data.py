"""Checks the data files against the built jar and the game's own rules.csv."""
import csv, json, pathlib, re, zipfile

mod = pathlib.Path(__file__).resolve().parent.parent
game = mod.parent.parent
info = json.loads((mod / "mod_info.json").read_text())
classes = set()
for jar in info["jars"]:
    classes |= set(zipfile.ZipFile(mod / jar).namelist())

assert info["modPlugin"].replace(".", "/") + ".class" in classes, "mod plugin not found in jar"

def rules(path):
    with open(path, encoding="utf-8", errors="replace", newline="") as f:
        return [{k: v.replace("\r\n", "\n") if isinstance(v, str) else v for k, v in r.items()} for r in csv.DictReader(f)]

mine = rules(mod / "data/campaign/rules.csv")
vanilla = rules(game / "data/campaign/rules.csv")
assert list(mine[0]) == list(vanilla[0]), "rules.csv columns differ from the game's"
taken = {r["id"] for r in vanilla}
for r in mine:
    assert None not in r and r["id"] not in taken, f"bad row {r['id']}"

settings = (mod / "data/config/settings.json").read_text()
packages = re.findall(r'"([\w.]+)"', settings.split('"ruleCommandPackages":[')[1].split("]")[0])
assert any(f"{p.replace('.', '/')}/NOAOpenAgency.class" in classes for p in packages), "rule command not found in jar"

bar = next(r for r in vanilla if r["id"] == "marketOptBar")
port = next(r for r in mine if r["id"] == "noa_portOption")
access = {c for c in bar["conditions"].split("\n") if c != "!$market.noBar"}
assert access | {"$market.id == nortia"} == set(port["conditions"].split("\n")), "access rule differs from the bar's (A2)"
assert '"nortia"' in (game / "data/campaign/econ/askonia.json").read_text(), "Nortia is missing from Askonia"
for path in re.findall(r'"(graphics/[^"]+)"', settings):
    assert (mod / path).is_file(), f"missing image {path}"
sigrid = (mod / "src/noa/Sigrid.java").read_text()
assert (game / re.search(r'SAVED_PORTRAIT = "([^"]+)"', sigrid).group(1)).is_file(), "Sigrid's saved portrait is not in the base game"
assert (game / re.search(r'JOHN_PORTRAIT = "([^"]+)"', sigrid).group(1)).is_file(), "John's portrait is not in the base game"
people = set(re.findall(r'ID = "([^"]+)"', sigrid))
ruled = {re.search(r"\$id == (\w+)", r["conditions"]).group(1) for r in mine if r["trigger"] == "OpenCommLink"}
assert len(people) == 2 and people == ruled, "comm rules don't match the ids of Sigrid and John"
used = set(re.findall(r"\bSkills\.([A-Z_]+)", sigrid))
assert len(used) == 7, "Sigrid should have 5 base game skills, and 2 that stand in for her own in the save"
skills = rules(mod / "data/characters/skills/skill_data.csv")
vanilla_skills = rules(game / "data/characters/skills/skill_data.csv")
assert list(skills[0]) == list(vanilla_skills[0]), "skill_data.csv columns differ from the game's"
assert len(skills) == 2 and not {r["id"] for r in skills} & {r["id"] for r in vanilla_skills}, "skill ids"
for r in skills:
    assert r["tags"] == "npc_only", f"{r['id']} could be offered to others (I4)"
    assert (mod / r["icon"]).is_file(), f"missing icon {r['icon']}"
    spec = (mod / f"data/characters/skills/{r['id']}.skill").read_text()
    script = re.search(r'"script":"([^"]+)"', spec).group(1)
    assert f'"id":"{r["id"]}"' in spec and script.replace(".", "/") + ".class" in classes, f"bad skill file for {r['id']}"
    assert f'ID = "{r["id"]}"' in (mod / f"src/{script.replace('.', '/')}.java").read_text(), f"{r['id']} differs in the code"
for name in used:
    spec = (game / f"data/characters/skills/{name.lower()}.skill").read_text()
    assert '"elite":true' in spec, f"{name} has no elite version"
voice_id = (mod / "data/config/chatter/characters.csv").read_text().split()[1]
assert voice_id == re.search(r'\bID = "([^"]+)"', sigrid).group(1), "Sigrid's voice id differs from her person id"
voice = json.loads((mod / f"data/config/chatter/characters/{voice_id}.json").read_text())
assert voice["name"] == "Sigrid Krieger", "Combat Chatter matches her by full name"
assert set(voice["lines"]) == {"start", "start_boss", "retreat", "victory", "victory_boss", "pursuing", "running", "need_help",
    "out_of_missiles", "engaged", "hull_90", "hull_50", "hull_30", "overload", "death"}, "unknown or missing line types"
assert all(l["text"] for ls in voice["lines"].values() for l in ls) and all(voice["lines"].values()), "empty voice line"
luna = {r["fieldID"]: r for r in rules(mod / "data/config/LunaSettings.csv")}
for r in luna.values():
    assert None not in r and None not in r.values(), f"bad LunaLib row {r['fieldID']}"
    if r["fieldType"] == "Header": continue
    value = re.search(rf'"{r["fieldID"]}":(\w+)', settings).group(1)
    assert value == r["defaultValue"], f"{r['fieldID']} has different defaults in settings.json and LunaSettings.csv"
    if r["fieldType"] == "Int": assert int(r["minValue"]) <= int(value) <= int(r["maxValue"]), f"{r['fieldID']} is out of range"
used_settings = set(re.findall(r'get(?:Int|Boolean)\("(noa_\w+?)"', (mod / "src/noa/Settings.java").read_text())) - {"noa_priceLevel"}
assert used_settings | {f"noa_priceLevel{l}" for l in (1, 2, 3)} == {k for k, r in luna.items() if r["fieldType"] != "Header"}, "LunaLib's menu and Settings.java differ"
assert list(json.loads((mod / "data/config/LunaSettingsConfig.json").read_text())) == [info["id"]] and f'"{info["id"]}"' in (mod / "src/noa/Settings.java").read_text(), "wrong mod id for LunaLib"
luna_icon = json.loads((mod / "data/config/LunaSettingsConfig.json").read_text())[info["id"]]["iconPath"]
assert "noa_" in luna_icon and (mod / luna_icon).is_file(), "LunaLib's icon needs a file name no other mod uses"
skin = json.loads((mod / "data/hulls/skins/noa_sunder_obst.skin").read_text())
variant = json.loads((mod / "data/variants/noa_sunder_obst_Standard.variant").read_text())
hull = json.loads((game / "data/hulls/sunder.ship").read_text())
png = (mod / skin["spriteName"]).read_bytes()
assert [int.from_bytes(png[i:i + 4], "big") for i in (16, 20)] == [hull["width"], hull["height"]], "the Sunder (Obst) sprite must have the Sunder's size"
slots = {s["id"]: dict(s, **skin["weaponSlotChanges"].get(s["id"], {})) for s in hull["weaponSlots"]}
assert set(skin["weaponSlotChanges"]) <= set(slots) and [slots[f"WS 00{i}"]["type"] for i in (2, 3, 4)] == ["HYBRID", "BALLISTIC", "HYBRID"], "Sunder (Obst) slots (J1)"
assert (skin["ordnancePoints"], skin["suppliesToRecover"]) == (90, 12), "Sunder (Obst) points (J3)"
mods = {r["id"]: r for r in rules(game / "data/hullmods/hull_mods.csv")}
assert set(skin["builtInMods"]) == {"hbi", "solar_shielding", "andrada_mods"} <= set(mods), "Sunder (Obst) hullmods (J1, J4)"
weapons = {r["id"]: r for r in rules(game / "data/weapons/weapon_data.csv")}
fitted = {slot: w for g in variant["weaponGroups"] for slot, w in g["weapons"].items()}
points = variant["fluxVents"] + variant["fluxCapacitors"] + sum(int(mods[m]["cost_dest"]) for m in variant["hullMods"])
for slot, w in fitted.items():
    spec = (game / f"data/weapons/{w}.wpn").read_text()
    kind, size = (re.search(rf'"{k}":\s*"(\w+)"', spec).group(1) for k in ("type", "size"))
    assert size == slots[slot]["size"] and kind in {slots[slot]["type"], "BALLISTIC" if slots[slot]["type"] == "HYBRID" else ""}, f"{w} doesn't fit {slot}"
    points += int(weapons[w]["OPs"]) - (10 if (kind, size) == ("BALLISTIC", "LARGE") else 0)
assert variant["hullId"] == skin["skinHullId"] and points <= skin["ordnancePoints"], f"the Sunder (Obst) loadout costs {points}"
obst = (mod / "src/noa/SunderObst.java").read_text()
assert f'HULL = "{skin["skinHullId"]}"' in obst and f'VARIANT = "{variant["variantId"]}"' in obst, "Sunder (Obst) ids differ in the code"
lg = (game / "data/hulls/skins/sunder_LG.skin").read_text()
lg_mods = set(re.findall(r'"(\w+)"', re.search(r'^\s*"builtInMods":\[(.*?)\]', lg, re.M).group(1)))
assert lg_mods - set(skin["builtInMods"]) == {re.search(r'ONLY_MOD = "(\w+)"', obst).group(1)}, "hullmods to take off after saving (J5)"
assert '"Opis Debris Cloud"' in (game / "data/scripts/world/systems/Askonia.java").read_text(), "the debris cloud has another name (J2)"
version_file = (mod / "data/config/version/version_files.csv").read_text().split("\n")[1]
version = json.loads((mod / version_file).read_text())
info = json.loads((mod / "mod_info.json").read_text())
assert ".".join(str(version["modVersion"][k]) for k in ("major", "minor", "patch")) == info["version"], "mod_info.json and the .version file differ"
assert version["masterVersionFile"].endswith("/" + version_file), "the online version file has another name"
wait = int(re.search(r'"noa_contactAfterDays":(\d+)', settings).group(1))
print("Data checks passed")
if wait != 30:
    print(f"REMINDER: the wait is {wait} days for testing; set noa_contactAfterDays to 30 before release (D1)")
