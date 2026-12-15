"use strict";

// The simulator receives a synthetic species bridge. This does not start Minecraft.
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const simDir = path.join(process.argv[2], "sim");
const { Battle, Dex } = require(simDir);
const { extractChannelMessages } = require(path.join(simDir, "battle"));
const { registries } = require(path.join(simDir, "cobblemon/cobblemon")).Cobblemon;
const entry = path.join(process.argv[2], "index.js");
// Graal normally exposes these functions as globals. Load only trusted mod JARs.
const bridge = Function("require", fs.readFileSync(entry, "utf8") +
    "\nreturn {receiveData, chart: typeof receiveTypeChartData === 'function' && receiveTypeChartData," +
    " item: typeof receiveHeldItemData === 'function' && receiveHeldItemData};"
)(require("node:module").createRequire(entry));

function load(name) {
    return fs.readFileSync(path.join(process.argv[3], name), "utf8");
}

const draft = process.argv[4];
let stone;
if (draft) {
    const registry = path.join(draft, "mega_showdown/mega");
    const entry = require(path.join(registry, fs.readdirSync(registry)[0]));
    assert.deepEqual(entry.pokemons, ["Flygon"]);
    stone = entry.showdown_id;
    bridge.item(stone, fs.readFileSync(path.join(draft, "mega_showdown/showdown/held_items", stone + ".js"), "utf8"));
}

for (const id of ["soul", "glitch"]) {
    const text = load(`mega_showdown/showdown/typecharts/${id}.js`);
    if (bridge.chart) bridge.chart(id, text);
    else Dex.mod("cobblemon").data.TypeChart[id] = Function('"use strict"; return (' + text + '\n)')();
}
bridge.receiveData(`{dreambound: ${load("abilities/dreambound.js")}}`, "ability");
const dex = Dex.mod("cobblemon");
const move = dex.moves.get("flashcannon");
const ability = registries.ability.get("dreambound");

function species(name, form, number, thirdType) {
    const s = form.baseStats;
    return registries.species.register({
        name, num: number, baseSpecies: name.split("-")[0], forme: form.name,
        types: [form.primaryType, form.secondaryType, thirdType].filter(Boolean).map(t => t[0].toUpperCase() + t.slice(1)),
        baseStats: { hp: s.hp, atk: s.attack, def: s.defence, spa: s.special_attack, spd: s.special_defence, spe: s.speed },
        abilities: { 0: form.abilities[0] },
    });
}

const astral = JSON.parse(load("species_additions/astral_jirachi.json")).forms.find(f => f.aspects.includes("astral"));
const dream = JSON.parse(load("species/dreambond_test.json"));
const form = dream.forms.find(f => f.aspects.includes("nimmermore-dreambound"));
assert(dream.labels.includes("soulbond"));
assert.deepEqual(form.abilities, [ability.id]);
const mascot = species("Jirachi-Astral", astral, 385,
    astral.labels.find(s => s.startsWith("astral_third_type_")).slice("astral_third_type_".length));
const awakened = species("nimmermore:Dreambond Test-Dreambound", { ...dream, ...form }, dream.nationalPokedexNumber, "soul");

function battle(firstAbility = "serenegrace") {
    const b = new Battle({ format: { name: "Nimmermore", mod: "cobblemon", ruleset: [] }, seed: [2026, 1, 1, 1] });
    function player(side, species, ability, moves) {
        const movesInfo = moves.map(id => {
            const pp = dex.moves.get(id).pp;
            return { pp, maxPp: pp };
        });
        b.setPlayer(side, { name: side, team: [{ species: species.name, ability, moves, movesInfo, level: 100 }] });
    }
    player("p1", mascot, firstAbility, [move.id, "tackle"]);
    player("p2", awakened, ability.id, ["tackle"]);
    return [b, b.p1.active[0], b.p2.active[0]];
}

assert.equal(ability.id, "dreambound");
assert.deepEqual(astral.abilities, ["serenegrace", "magicguard", "h:adaptability"]);

for (const [id, chance, damage] of [["serenegrace", 20, 300], ["magicguard", 10, 300], ["adaptability", 10, 400]]) {
    const [b, attacker, target] = battle(id);
    const active = b.dex.getActiveMove(move.id);
    b.runEvent("ModifyMove", attacker, target, active, active);
    assert.equal(active.secondaries[0].chance, chance, id);
    // Remove only random variance. Showdown adds 2 before STAB and type effectiveness.
    b.randomizer = x => x;
    assert.equal(b.actions.modifyDamage(98, attacker, target, active), damage, id);
}

const [b, attacker, target] = battle();
assert.deepEqual(attacker.getTypes(), ["Steel", "Fairy", "Glitch"]);
assert.deepEqual(target.getTypes(), ["Normal", "Fairy", "Soul"]);
assert.equal(dex.getEffectiveness("Fighting", attacker), 0); // Steel weakness offset by Fairy
assert.equal(dex.getEffectiveness("Fire", attacker), 1);
assert.equal(dex.getEffectiveness("Bug", attacker), -2);
assert.equal(dex.getImmunity("Dragon", attacker), false);
assert.equal(dex.getImmunity("Ghost", target), false);
for (const type of ["Soul", "Glitch"]) {
    assert(dex.types.get(type).exists);
    for (const { name } of dex.types.all()) {
        for (const [source, defender] of [[type, name], [name, type]]) {
            assert(dex.getImmunity(source, defender), `${source} against ${defender}`);
            assert.equal(dex.getEffectiveness(source, defender), 0, `${source} against ${defender}`);
        }
    }
}

assert.equal(target.setStatus("brn", attacker, move), false);
assert.equal(target.status, "");
for (const status of ["confusion", "flinch", "yawn"]) {
    assert(!target.addVolatile(status, attacker, move));
    assert(!target.volatiles[status]);
}
assert(!b.runEvent("DragOut", target, attacker, move));
b.boost({ atk: -1 }, target, attacker, move);
assert.equal(target.boosts.atk, 0);
b.boost({ atk: -1 }, target, target, move);
assert.equal(target.boosts.atk, -1);

// Damage has separate private and public HP lines. Survival uses one shared ability event.
function checkSurvivals(duel, count) {
    const channels = extractChannelMessages(duel.log.join("\n"), [1, 2]);
    for (const lines of [duel.log, channels[1], channels[2]]) {
        const events = lines.filter(line => line.includes("[nimmersurvival]") ||
            line.startsWith("|-ability|") && line.split("|")[3] === "Dreambound");
        assert.equal(events.length, count);
        for (const line of events) assert.match(line, /^\|-ability\|p2a: [^|]*\|Dreambound\|\[nimmersurvival\]$/);
    }
}

checkSurvivals(b, 0);
b.makeChoices("move 1", "move 1");
assert.equal(attacker.moveSlots[0].pp, move.pp - 1);
assert.equal(target.hp, 1, "Dreambound must survive lethal damage from full HP");
checkSurvivals(b, 1);
b.makeChoices("move 1", "move 1");
assert(target.fainted, "Dreambound must allow subsequent damage to KO");
checkSurvivals(b, 1);

{
    const [duel, source, defender] = battle();
    const hp = defender.maxhp;
    // Both hits leave 1 HP without activating Dreambound.
    for (const [amount, effect] of [[hp - 1, move], [hp, dex.moves.get("falseswipe")]]) {
        duel.damage(amount, defender, source, effect);
        assert.equal(defender.hp, 1);
        checkSurvivals(duel, 0);
        duel.heal(hp, defender, defender, dex.moves.get("recover"));
    }
    for (const count of [1, 2]) {
        assert.equal(defender.hp, hp);
        duel.damage(hp, defender, source, move);
        assert.equal(defender.hp, 1);
        checkSurvivals(duel, count);
        duel.heal(hp, defender, defender, dex.moves.get("recover"));
    }
}
{
    const [duel, source, defender] = battle();
    assert.equal(duel.runEvent("TryHit", defender, source, dex.getActiveMove("fissure")), null);
    duel.damage(defender.hp, defender, source, "recoil");
    assert.equal(defender.hp, 0);
    checkSurvivals(duel, 0);
}
console.log("Showdown simulation passed — triple typing, neutral charts, Flash Cannon, STAB, Serene Grace, Adaptability and Dreambound.");

if (draft) {
    // Check the standard Steel and Normal slots. TypeRegression covers absent slots.
    const request = battle()[1].getDynamaxRequest(true);
    assert.deepEqual(request.maxMoves.map(m => m.move), ["maxsteelspike", "maxstrike"]);
    const mega = require(path.join(draft, "species_additions/mega_flygon.json")).forms[0];
    species("Flygon-" + mega.name, mega, dex.species.get("Flygon").num);
    const duel = new Battle({ format: { name: "Mega test", mod: "cobblemon", ruleset: [] }, seed: [2026, 1, 1, 1] });
    for (const side of ["p1", "p2"]) {
        duel.setPlayer(side, { name: side, team: [{
            species: "Flygon", ability: "levitate", item: side === "p1" ? stone : "",
            moves: ["tackle"], movesInfo: [{ pp: 35, maxPp: 35 }], level: 100,
        }] });
    }
    assert.equal(duel.actions.canMegaEvo(duel.p1.active[0]), "Flygon-Mega");
    assert(!duel.actions.canMegaEvo(duel.p2.active[0]));
    duel.makeChoices("move 1 mega", "move 1");
    assert.equal(duel.p1.active[0].species.name, "Flygon-Mega");
    assert.equal(duel.p2.active[0].species.name, "Flygon");
    console.log("Generated Mega draft passed simulated held-item activation and no-stone control.");
}
