package de.ertjon.alertmanager.to;

public record AlertCreatedEvent(
        String user,
        String id,
        ExpressionTO expression,
        boolean active
) { }