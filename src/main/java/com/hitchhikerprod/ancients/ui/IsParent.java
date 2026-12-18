package com.hitchhikerprod.ancients.ui;

import javafx.scene.Node;
import javafx.scene.Parent;

import java.net.URL;

public interface IsParent extends IsNode {
    Parent asParent();

    void setStylesheets(URL url);

    default Node asNode() {
        return asParent();
    }
}
