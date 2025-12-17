package de.ertjon.alertmanager.model;

import de.ertjon.alertmanager.to.ExpressionTO;

public class Expression {
    private Attribute attribute;
    private Condition condition;
    private Object value;

    public Attribute getAttribute() {
        return attribute;
    }

    public void setAttribute(Attribute attribute) {
        this.attribute = attribute;
    }

    public Condition getCondition() {
        return condition;
    }

    public void setCondition(Condition condition) {
        this.condition = condition;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public ExpressionTO toTO() {
        return new ExpressionTO(attribute, condition, value);
    }
}
