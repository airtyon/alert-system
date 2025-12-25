package model;

import enums.Attribute;
import enums.Condition;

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

    @Override
    public String toString() {
        return "Expression{" +
                "attribute=" + attribute +
                ", condition=" + condition +
                ", value=" + value +
                '}';
    }
}
