package com.dabi.habitv.tray.controller.dl;

import com.dabi.habitv.tray.model.ActionProgress;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

public class PluginColumn extends TableColumn<ActionProgress, String> {

    public PluginColumn() {
        super("Plugin");
        setPrefWidth(50);

        setCellValueFactory(new Callback<CellDataFeatures<ActionProgress, String>, ObservableValue<String>>() {

            @Override
            public ObservableValue<String> call(CellDataFeatures<ActionProgress, String> param) {
                return new SimpleStringProperty(
                        param.getValue().getEpisode().getCategory().getPlugin());
            }
        });
    }
}
