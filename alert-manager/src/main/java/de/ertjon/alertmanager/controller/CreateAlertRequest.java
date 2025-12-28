package de.ertjon.alertmanager.controller;

import de.ertjon.alertmanager.model.Alert;
import de.ertjon.alertmanager.model.Expression;
import de.ertjon.alertmanager.to.ExpressionTO;

public record CreateAlertRequest(
        ExpressionTO expression
) {
    public Alert toAlert() {
        final var alert = new Alert();
        final var e = new Expression();
        e.setAttribute(expression.attribute());
        e.setCondition(expression.condition());
        e.setValue(expression.value());
        alert.setExpression(e);
        alert.setActive(true);
        return alert;
    }
}
