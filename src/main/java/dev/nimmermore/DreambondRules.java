package dev.nimmermore;

import java.util.List;

/** Rules shared by battle startup and the isolated regression checks. */
final class DreambondRules {
    private DreambondRules() {}

    record Animation(long until, boolean awakening) {
        // Requests can share a deadline. Only the exact scheduled instance may complete.
        boolean current(Animation active, long now) {
            return this == active && now < until;
        }

        boolean suppressesBattleEffect(long now) {
            return awakening && now < until;
        }
    }

    static <T> List<T> leads(List<T> roster, int slots) {
        // Showdown opens in team order. Filtering first would promote eligible bench members.
        return roster.subList(0, Math.min(roster.size(), Math.max(0, slots)));
    }

    static boolean canAwaken(boolean eligible, boolean owned, int friendship, int health) {
        return eligible && owned && friendship >= 255 && health > 0;
    }
}
