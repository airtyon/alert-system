package de.ertjon.alertmanager.to;

public record AlertTO(String id,
        String user,
        ExpressionTO expression,
        boolean active) {
}
