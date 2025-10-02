package com.murex.mks.interfaces.export.bosmxmlexport.core.exchange;

public enum ObjectType {
    Contract, Deliverable, Event;

    public static boolean contains(String objectType) {
        for (ObjectType c : ObjectType.values()) {
            if (c.name().equals(objectType)) {
                return true;
            }
        }
        return false;
    }
}
