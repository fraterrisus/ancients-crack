package com.hitchhikerprod.ancients.ui;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.util.Callback;

public class CellFactories {
    public static <S, T> Callback<TableColumn<S, T>, TableCell<S, T>> centeredCellFactory() {
        return col -> new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setAlignment(Pos.CENTER);
                this.setText(empty ? "—" : item.toString());
            }
        };
    }
}
