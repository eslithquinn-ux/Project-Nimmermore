package dev.nimmermore;

import java.util.List;
import java.util.Set;

/** Dependency-free checks for production rules. No Minecraft bootstrap required. */
public final class DreambondRegression {
    private record Member(boolean eligible, boolean owned, int friendship, int hp) {
        boolean canAwaken() {
            return DreambondRules.canAwaken(eligible, owned, friendship, hp);
        }
    }

    private static void check(boolean passed, String scenario) {
        if (!passed) throw new AssertionError(scenario);
    }

    public static void main(String[] args) {
        var optIn = Set.of("dreambond");
        check(DreambondRules.optedIn("nimmermore", "example", optIn), "explicit opt-in");
        check(!DreambondRules.optedIn("cobblemon", "jirachi", optIn), "foreign species cannot opt in");
        check(!DreambondRules.optedIn("nimmermore", "example", Set.of("soulbond")), "Soul alone is insufficient");
        check(DreambondRules.optedIn("nimmermore", "dreambond_test", Set.of()), "legacy pack");
        check(!DreambondRules.optedIn("other", "dreambond_test", Set.of()), "legacy path in foreign namespace");
        check(DreambondRules.supportsForm(List.of("nimmermore-dreambound")), "exact aspect");
        check(!DreambondRules.supportsForm(List.of("nimmermore-dreambound", "mega")), "mixed transformation");
        check(!DreambondRules.supportsForm(List.of()), "missing aspect");
        check(DreambondRules.friendshipAfterUpdate(true, false, 255, 50) == 255, "friendship lock");
        check(DreambondRules.friendshipAfterUpdate(true, true, 255, 255) == 0, "trade overrides lock");
        check(DreambondRules.friendshipAfterUpdate(false, false, 255, 50) == 50, "ordinary friendship");
        check(DreambondRules.friendshipAfterUpdate(true, false, 254, 253) == 253, "below lock threshold");
        var lead = new Member(true, true, 255, 1);
        var partner = new Member(true, true, 255, 50);
        var ordinary = new Member(false, true, 255, 50);
        var bench = new Member(true, true, 255, 100);
        var team = List.of(lead, partner, bench);
        check(lead.canAwaken(), "one HP at maximum friendship");
        check(!ordinary.canAwaken(), "ordinary species");
        check(!new Member(true, false, 255, 50).canAwaken(), "non-owner");
        check(!new Member(true, true, 254, 50).canAwaken(), "below threshold");
        check(!new Member(true, true, 255, 0).canAwaken(), "fainted");
        check(DreambondRules.leads(team, 1).equals(List.of(lead)), "singles");
        check(DreambondRules.leads(team, 2).equals(List.of(lead, partner)), "doubles");
        check(DreambondRules.leads(List.of(ordinary, bench), 1).stream().noneMatch(Member::canAwaken),
            "ineligible lead cannot promote a bench member");
        check(DreambondRules.leads(List.of(lead), 2).equals(List.of(lead)), "short roster");
        check(DreambondRules.leads(List.of(), 1).isEmpty(), "empty roster");
        check(DreambondRules.leads(team, 0).isEmpty(), "no active slots");
        var request = new DreambondRules.Animation(206, true);
        check(request.current(request, 126), "current form callback");
        check(!request.current(null, 126), "cancelled callback");
        check(!request.current(new DreambondRules.Animation(206, true), 126), "superseded request");
        check(!request.current(request, 206), "expired callback");
        check(request.suppressesBattleEffect(125), "battle during manual awakening");
        check(!request.suppressesBattleEffect(206), "old effect has ended");
        check(!new DreambondRules.Animation(20, false).suppressesBattleEffect(10),
            "reversion cooldown must not hide a new awakening");
        System.out.println("Dreambond regression checks passed");
    }
}
