package cz.cvut.fel.omo.smarthome.simulation;

import cz.cvut.fel.omo.smarthome.inhabitant.models.Person;
import cz.cvut.fel.omo.smarthome.usable.interfaces.Usable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Records which person used which usable, so reports can count the usages.
 */
public class ActivityLog {

    private final Map<Person, Map<Usable, Integer>> usages = new HashMap<>();

    /**
     * Records one use of a usable by a person.
     *
     * @param p the person who used the usable
     * @param u the usable that was used
     */
    public void record(Person p, Usable u) {
        Objects.requireNonNull(p, "p");
        Objects.requireNonNull(u, "u");
        usages.computeIfAbsent(p, k -> new HashMap<>()).merge(u, 1, Integer::sum);
    }

    /**
     * Returns how many times a person has used a usable.
     *
     * @param p the person
     * @param u the usable
     * @return the number of recorded uses, 0 if there were none
     */
    public int getUsageCount(Person p, Usable u) {
        return usages.getOrDefault(p, Map.of()).getOrDefault(u, 0);
    }

    /**
     * Returns a snapshot of all recorded uses.
     *
     * @return for every person how many times they used each usable, unmodifiable
     */
    public Map<Person, Map<Usable, Integer>> getUsages() {
        Map<Person, Map<Usable, Integer>> snapshot = new HashMap<>();
        usages.forEach((person, counts) -> snapshot.put(person, Map.copyOf(counts)));
        return Collections.unmodifiableMap(snapshot);
    }
}
