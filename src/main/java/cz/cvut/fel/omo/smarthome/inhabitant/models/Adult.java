package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.device.Device;
import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.device.Documentation;
import cz.cvut.fel.omo.smarthome.device.Fridge;
import cz.cvut.fel.omo.smarthome.device.RepairAction;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;

import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * A grown-up who handles the tasks that come from events: repairs devices, refills the
 * fridge and looks after the household. Tasks are processed from the most urgent one.
 */
public class Adult extends Person {

    private static final int FRIDGE_REFILL_AMOUNT = 10;

    private final PriorityQueue<Event> taskQueue = new PriorityQueue<>();
    private Event currentTask;

    /**
     * Creates an adult.
     *
     * @param name              name of the adult
     * @param location          room where the adult starts
     * @param eventManager      manager that receives the events raised by this adult
     * @param allowedCategories categories of usables this adult is allowed to use
     * @param activityLog       log in which every use is recorded
     */
    public Adult(String name, Room location, EventManager eventManager,
                 Set<DeviceCategory> allowedCategories, ActivityLog activityLog) {
        super(name, location, eventManager, allowedCategories, activityLog);
    }

    /**
     * Adds a task to the queue. If it is more urgent than what the adult is doing now,
     * the adult stops the current activity.
     *
     * @param e the event to handle
     */
    public void addTask(Event e) {
        Objects.requireNonNull(e, "e");
        if (currentTask == null || e.getPriority().compareTo(currentTask.getPriority()) > 0) {
            stopUsing();
        }
        taskQueue.add(e);
    }

    /**
     * Tells whether the adult has a task, either running or waiting in the queue.
     *
     * @return {@code true} if the adult is not free for a new task
     */
    public boolean isBusy() {
        return currentTask != null || !taskQueue.isEmpty();
    }

    /**
     * Finishes the previous task and starts the most urgent waiting one, if there is any.
     * A started task is performed at once and marked as handled by this adult.
     */
    public void processNextTask() {
        currentTask = null;
        Event next = taskQueue.poll();
        if (next == null) {
            return;
        }
        currentTask = next;
        stopUsing();
        perform(next);
        next.markHandled(this);
    }

    /**
     * Tries to repair a broken device. The way of repair depends on its documentation:
     * a warranty claim if the device is under warranty, a self repair if the
     * documentation has repair steps, otherwise the device has to be bought anew.
     * The device is repaired unless it has to be bought anew.
     *
     * @param d the broken device
     * @return the chosen way of repair
     */
    public RepairAction repairDevice(Device d) {
        Objects.requireNonNull(d, "d");
        Documentation documentation = d.getDocumentation();
        RepairAction action;
        if (documentation.isUnderWarranty(eventManager.getCurrentTick())) {
            action = RepairAction.WARRANTY_CLAIM;
        } else if (!documentation.getRepairSteps().isEmpty()) {
            action = RepairAction.SELF_REPAIR;
        } else {
            action = RepairAction.BUY_NEW;
        }
        if (action != RepairAction.BUY_NEW) {
            d.repair();
        }
        return action;
    }

    @Override
    public void tick() {
        processNextTask();
    }

    private void perform(Event e) {
        switch (e.getType()) {
            case DEVICE_BROKEN -> {
                if (e.getTarget() != null) {
                    repairDevice(e.getTarget());
                }
            }
            case FOOD_OUT -> {
                if (e.getTarget() instanceof Fridge fridge) {
                    fridge.refillFood(FRIDGE_REFILL_AMOUNT);
                }
            }
            default -> {
            }
        }
    }
}
