package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.inhabitant.models.common.Inhabitant;

import java.util.Objects;
import java.util.Random;

/**
 * A pet that moves around the house and sometimes causes trouble.
 */
public class Pet extends Inhabitant {

    private static final double MISCHIEF_CHANCE = 0.1;

    private final Random random;

    /**
     * Creates a pet.
     *
     * @param name         name of the pet
     * @param location     room where the pet starts
     * @param eventManager manager that receives the {@code PET_MISCHIEF} events
     */
    public Pet(String name, Room location, EventManager eventManager) {
        this(name, location, eventManager, new Random());
    }

    /**
     * Creates a pet with a given source of randomness, so its behaviour can be reproduced.
     *
     * @param name         name of the pet
     * @param location     room where the pet starts
     * @param eventManager manager that receives the {@code PET_MISCHIEF} events
     * @param random       source of randomness that decides when the pet misbehaves
     */
    public Pet(String name, Room location, EventManager eventManager, Random random) {
        super(name, location, eventManager);
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Causes trouble: publishes a {@code PET_MISCHIEF} event so that an adult takes care
     * of it.
     */
    public void makeMischief() {
        eventManager.publish(new Event(EventType.PET_MISCHIEF, EventPriority.NORMAL, this, location,
                null, eventManager.getCurrentTick()));
    }

    @Override
    public void tick() {
        if (random.nextDouble() < MISCHIEF_CHANCE) {
            makeMischief();
        }
    }
}
