package dev.nimmermore;

import java.util.List;
import java.util.Set;

/** Rules shared by battle startup and the isolated regression checks. */
final class DreambondRules {
    static final String ASPECT = "nimmermore-dreambound";

    private DreambondRules() {}

    static boolean optedIn(String namespace, String path, Set<String> labels) {
        // Keep the original prototype working with packs that predate the label.
        return "nimmermore".equals(namespace) && (labels.contains("dreambond") || "dreambond_test".equals(path));
    }

    static boolean supportsForm(List<String> aspects) {
        return aspects.size() == 1 && ASPECT.equals(aspects.getFirst());
    }

    static int friendshipAfterUpdate(boolean protectedSpecies, boolean traded, int before, int requested) {
        if (traded) return 0;
        return protectedSpecies && before >= 255 && requested < 255 ? 255 : requested;
    }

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
