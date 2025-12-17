package de.ertjon.alertmanager.to;

public record AlertCreatedEvent(
        String user,
        ExpressionTO expression
) { }