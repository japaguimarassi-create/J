package com.japaguimarassi.chronicle.campaign;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ObserverMission {
    public enum State { LOCKED, AVAILABLE, ACTIVE, COMPLETED }

    private final String id;
    private final Map<String, Integer> objectiveProgress = new LinkedHashMap<>();
    private State state = State.LOCKED;

    public ObserverMission(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public State state() {
        return state;
    }

    public void unlock() {
        if (state == State.LOCKED) state = State.AVAILABLE;
    }

    public void start() {
        if (state == State.AVAILABLE) state = State.ACTIVE;
    }

    public void setObjectiveProgress(String objectiveId, int value, int required) {
        if (state != State.ACTIVE) return;
        objectiveProgress.put(objectiveId, Math.max(0, Math.min(value, required)));
    }

    public boolean isObjectiveComplete(String objectiveId, int required) {
        return objectiveProgress.getOrDefault(objectiveId, 0) >= required;
    }

    public boolean completeIfAll(Map<String, Integer> requirements) {
        if (state != State.ACTIVE) return false;
        boolean complete = requirements.entrySet().stream()
                .allMatch(entry -> isObjectiveComplete(entry.getKey(), entry.getValue()));
        if (complete) state = State.COMPLETED;
        return complete;
    }
}