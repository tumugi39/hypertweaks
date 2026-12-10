package com.tumugi.tweak;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;

public final class PlayerTweakData {

    private final EnumSet<TweakId> enabled = EnumSet.noneOf(TweakId.class);
    private final EnumMap<TweakId, Double> values = new EnumMap<>(TweakId.class);

    public PlayerTweakData() {
        for (TweakId id : TweakId.values()) {
            if (id.hasParameter()) {
                this.values.put(id, id.defaultValue());
            }
        }
    }

    public boolean isEnabled(TweakId id) {
        return this.enabled.contains(id);
    }

    public void setEnabled(TweakId id, boolean state) {
        if (state) {
            this.enabled.add(id);
        } else {
            this.enabled.remove(id);
        }
    }

    public double getValue(TweakId id) {
        if (!id.hasParameter()) {
            return 0.0;
        }
        return this.values.getOrDefault(id, id.defaultValue());
    }

    public void setValue(TweakId id, double value) {
        if (id.hasParameter()) {
            this.values.put(id, id.clampAndSnap(value));
        }
    }

    public long toMask() {
        long mask = 0L;
        for (TweakId id : this.enabled) {
            mask |= id.bit();
        }
        return mask;
    }

    public void applyMask(long mask) {
        this.enabled.clear();
        for (TweakId id : TweakId.values()) {
            if ((mask & id.bit()) != 0L) {
                this.enabled.add(id);
            }
        }
    }

    public void filterByAllowedMask(long allowedMask) {
        this.enabled.removeIf(id -> (allowedMask & id.bit()) == 0L);
    }

    public Map<String, Double> toValueMap() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (TweakId id : TweakId.values()) {
            if (id.hasParameter()) {
                map.put(id.id(), getValue(id));
            }
        }
        return map;
    }

    public void applyValueMap(Map<String, Double> map) {
        for (Map.Entry<String, Double> entry : map.entrySet()) {
            TweakId id = TweakId.byId(entry.getKey());
            if (id != null && id.hasParameter() && entry.getValue() != null) {
                setValue(id, entry.getValue());
            }
        }
    }

    public void clearEnabled() {
        this.enabled.clear();
    }
}
