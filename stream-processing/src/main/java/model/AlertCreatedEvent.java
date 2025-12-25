package model;

public class AlertCreatedEvent {
    private String user;
    private Expression expression;

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public Expression getExpression() {
        return expression;
    }

    public void setExpression(Expression expression) {
        this.expression = expression;
    }

    @Override
    public String toString() {
        return "AlertCreatedEvent{" +
                "user='" + user + '\'' +
                ", expression=" + expression +
                '}';
    }
}
