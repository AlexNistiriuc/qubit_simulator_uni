package org.example.qubit.controller;

import javafx.fxml.FXML;
import org.example.qubit.ui.Navigator;

public final class HomeController {
    private final Navigator navigator;
    public HomeController(Navigator navigator) { this.navigator = navigator; }
    @FXML private void onIniziaClicked() { navigator.showSimulator(); }
}
