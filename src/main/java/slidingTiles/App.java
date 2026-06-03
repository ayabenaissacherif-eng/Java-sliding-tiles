package slidingTiles;

import javafx.application.Application;
import javafx.stage.Stage;
import slidingTiles.gui.AppScene;

public class App extends Application {
    AppScene appScene;
    private static final int DEFAULT_WIDTH = 720;
    private static final int DEFAULT_HEIGHT = 520;

    @Override
    public void start(Stage stage) {
        this.appScene = new AppScene(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        stage.setTitle("Sliding Tiles Game");
        stage.setScene(this.appScene);
        stage.setResizable(false);
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        if (this.appScene != null) {
            this.appScene.stopGameSystems();
        }
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}