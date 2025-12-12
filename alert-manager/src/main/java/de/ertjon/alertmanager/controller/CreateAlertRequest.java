package de.ertjon.alertmanager.controller;

import de.ertjon.alertmanager.model.Alert;
import de.ertjon.alertmanager.model.Expression;
import de.ertjon.alertmanager.model.ExpressionTO;

import java.util.ArrayList;
import java.util.List;

public record CreateAlertRequest(
        List<ExpressionTO> expressions
) {
    public Alert toAlert() {
        final var alert = new Alert();
        final var tmpExpressions = new ArrayList<Expression>();
        for (ExpressionTO expression : expressions) {
            final var e = new Expression();
            e.setAttribute(expression.attribute());
            e.setCondition(expression.condition());
            e.setValue(expression.value());
            tmpExpressions.add(e);
        }
        alert.setExpressions(tmpExpressions);
        return alert;
    }
}
