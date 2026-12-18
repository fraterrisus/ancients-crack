package com.hitchhikerprod.ancients.ui;

import com.hitchhikerprod.ancients.data.Monster;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.util.Callback;

public class CellFactories {
    static final Callback<TableColumn<Monster, Integer>, TableCell<Monster, Integer>> CENTERING_INTEGER_CELL_FACTORY =
            col -> new TableCell<>() {
                @Override
                protected void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    setAlignment(Pos.CENTER);
                    this.setText(empty ? "—" : item.toString());
                }
            };
}
