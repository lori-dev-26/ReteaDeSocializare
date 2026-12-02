package util.events;

import domain.Entity;

public record EntityChangeEvent(ChangeEventType type, Entity<?> data) {
}
