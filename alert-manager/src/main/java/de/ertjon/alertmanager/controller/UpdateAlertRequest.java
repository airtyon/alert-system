package de.ertjon.alertmanager.controller;

import de.ertjon.alertmanager.to.ExpressionTO;

public record UpdateAlertRequest(ExpressionTO expression) {
}
