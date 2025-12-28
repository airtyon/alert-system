package model;

public class AlertCreatedEvent {
    private String user;
    private String id;
    private Expression expression;
    private boolean active;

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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "AlertCreatedEvent{" +
                "user='" + user + '\'' +
                ", id='" + id + '\'' +
                ", expression=" + expression +
                ", active=" + active +
                '}';
    }
}
