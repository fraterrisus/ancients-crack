package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.AncientsApp;
import javafx.scene.Node;

public interface IsNode {
    Node asNode();

    void setApp(AncientsApp app);
}
