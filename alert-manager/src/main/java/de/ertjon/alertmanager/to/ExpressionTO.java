package de.ertjon.alertmanager.to;

import de.ertjon.alertmanager.model.Attribute;
import de.ertjon.alertmanager.model.Condition;

public record ExpressionTO(Attribute attribute, Condition condition, Object value) {
}
