package com.animalcursor;

import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.scene.image.WritableImage;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.robot.Robot;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.util.UUID;
import java.util.prefs.Preferences;

public class Main extends Application {
    private final ImageView cat = new ImageView();
    private final Preferences prefs = Preferences.userNodeForPackage(Main.class);
    private Image sprites, rest, actions, eating;
    private final Tray tray = new Tray();
    private Idle idle;
    private AnimationTimer timer;
    private Sounds sounds;

    @Override public void start(Stage panel) {
        try {
            if (!System.getProperty("os.name").startsWith("Windows"))
                throw new IllegalStateException("El modo escritorio necesita Windows. Puedes abrir demo.html.");
            setup(panel);
        } catch (RuntimeException | LinkageError error) {
            error.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "No se pudo iniciar el gato. " + error).showAndWait();
            Platform.exit();
        }
    }

    private void setup(Stage panel) {
        Windows windows = new Windows();
        Robot mouse = new Robot();
        Image original = load("sprites.png");
        Image resting = load("rest.png");
        Image acting = load("actions.png");
        Image meal = load("meal.png");
        var coats = new HBox(5);
        var group = new ToggleGroup();
        var selected = Coat.from(prefs.get("coat", "GINGER"));
        var coatName = new Label();
        for (Coat coat : Coat.values()) {
            var thumbnail = new ImageView(tint(new WritableImage(original.getPixelReader(),0,0,128,128),coat));
            thumbnail.setFitWidth(46);
            thumbnail.setFitHeight(46);
            var button = new ToggleButton("", thumbnail);
            button.setAccessibleText(coat.label);
            button.setTooltip(new Tooltip(coat.label));
            button.setToggleGroup(group);
            button.setOnAction(e -> {
                button.setSelected(true);
                sprites = tint(original,coat);
                rest = tint(resting,coat);
                actions = tint(acting,coat);
                eating = tint(meal,coat);
                idle = new Idle(sprites,coat);
                coatName.setText("Pelaje · " + coat.label);
                prefs.put("coat",coat.name());
            });
            coats.getChildren().add(button);
            if (coat == selected) button.fire();
        }
        Stage pet = new Stage(StageStyle.TRANSPARENT);
        pet.setTitle("AnimalCursor-" + UUID.randomUUID());
        pet.setAlwaysOnTop(true);
        pet.setResizable(false);
        var effects = new Effects();
        var layer = new Pane(effects,cat);
        layer.setStyle("-fx-background-color: transparent");
        pet.setScene(new Scene(layer, Effects.W, Effects.H, Color.TRANSPARENT));
        pet.setOpacity(0);
        pet.show();
        windows.passThrough(pet.getTitle());

        var size = new Slider(32, 128, prefs.getInt("size", 96));
        var caption = new Label();
        caption.textProperty().bind(size.valueProperty().asString("Tamaño del gato · %.0f px"));
        size.valueProperty().addListener((o, old, value) -> prefs.putInt("size", value.intValue()));
        var visible = new CheckBox("Mostrar el gato");
        visible.setSelected(true);
        sounds = new Sounds();
        var sound = new CheckBox(sounds.available() ? "Sonido" : "Audio no disponible");
        sound.setSelected(sounds.available() && prefs.getBoolean("sound", true));
        sound.setDisable(!sounds.available());
        var volume = new Slider(0, 100, prefs.getInt("volume", 35));
        var level = new Label();
        level.textProperty().bind(volume.valueProperty().asString("Volumen · %.0f %%"));
        volume.disableProperty().bind(sound.selectedProperty().not());
        Runnable adjust = () -> sounds.volume(sound.isSelected() && visible.isSelected()
                ? volume.getValue()/100 : 0);
        adjust.run();
        sound.selectedProperty().addListener((o, old, on) -> {
            prefs.putBoolean("sound", on);
            adjust.run();
        });
        visible.selectedProperty().addListener((o, old, on) -> adjust.run());
        volume.valueProperty().addListener((o, old, value) -> {
            prefs.putInt("volume", (int)Math.round(value.doubleValue()));
            adjust.run();
        });
        var profile = new ComboBox<Personality>();
        profile.getItems().addAll(Personality.values());
        profile.setValue(Personality.from(prefs.get("profile", "NORMAL")));
        profile.setOnAction(e -> prefs.put("profile", profile.getValue().name()));
        var preview = new Button("Probar maullido");
        preview.disableProperty().bind(sound.selectedProperty().not()
                .or(visible.selectedProperty().not()).or(volume.valueProperty().isEqualTo(0, .001)));
        preview.setOnAction(e -> sounds.meow());
        var purr = new Button(sounds.hasPurr() ? "Probar ronroneo" : "Ronroneo no disponible");
        var endPreview = new PauseTransition(Duration.seconds(9));
        if (sounds.hasPurr()) {
            purr.disableProperty().bind(preview.disabledProperty());
            endPreview.setOnFinished(e -> {
                sounds.previewPurr(false);
                purr.setText("Probar ronroneo");
            });
            purr.setOnAction(e -> {
                if (endPreview.getStatus() == javafx.animation.Animation.Status.RUNNING) {
                    endPreview.stop();
                    sounds.previewPurr(false);
                    purr.setText("Probar ronroneo");
                } else {
                    sounds.previewPurr(true);
                    purr.setText("Parar prueba");
                    endPreview.playFromStart();
                }
            });
            purr.disabledProperty().addListener((o,old,disabled) -> {
                if (disabled) {
                    endPreview.stop();
                    sounds.previewPurr(false);
                    purr.setText("Probar ronroneo");
                }
            });
        } else purr.setDisable(true);
        var quit = new Button("Salir");
        quit.setOnAction(e -> Platform.exit());
        var point = mouse.getMousePosition();
        var motion = new Motion(point.getX(), point.getY(), System.nanoTime()/1_000_000);
        var groom = new Button("Asearse");
        var jump = new Button("Saltar");
        groom.setOnAction(e -> motion.preview(Motion.Pose.GROOM));
        jump.setOnAction(e -> motion.preview(Motion.Pose.JUMP));
        var actionsBar = new HBox(12, groom, jump);
        actionsBar.disableProperty().bind(visible.selectedProperty().not());
        var trail = option("Dejar huellas", "trail", false);
        var stroke = option("Caricias con el puntero", "stroke", true);
        var petting = new Button("Acariciar");
        var food = new Button("Dar pescado");
        var ball = new Button("Lanzar ovillo");
        petting.setOnAction(e -> interact(motion, Play.Kind.PET));
        food.setOnAction(e -> interact(motion, Play.Kind.FISH));
        ball.setOnAction(e -> interact(motion, Play.Kind.YARN));
        ball.getStyleClass().add("primary");
        var toys = new HBox(8, ball, petting, food);
        toys.disableProperty().bind(visible.selectedProperty().not());

        motion.bedX = prefs.getDouble("bedX",Double.NaN);
        motion.bedY = prefs.getDouble("bedY",0);
        if (!Double.isNaN(motion.bedX) && Screen.getScreensForRectangle(motion.bedX,motion.bedY,1,1).isEmpty())
            motion.bedX = Double.NaN;
        var bed = new Button("Elegir rincón");
        var reset = new Button("Quitar");
        var hint = new Label(Double.isNaN(motion.bedX) ? "Descansa junto al puntero." : "Rincón guardado.");
        hint.setWrapText(true);
        hint.setMaxWidth(365);
        var delay = new PauseTransition(Duration.seconds(3));
        bed.setOnAction(e -> {
            hint.setText("Coloca el puntero donde dormirá. Tienes 3 segundos.");
            delay.playFromStart();
        });
        delay.setOnFinished(e -> {
            var target = mouse.getMousePosition();
            motion.bedX = target.getX();
            motion.bedY = target.getY();
            prefs.putDouble("bedX",motion.bedX);
            prefs.putDouble("bedY",motion.bedY);
            hint.setText("Rincón guardado. Irá allí tras 15 s de inactividad.");
        });
        reset.setOnAction(e -> {
            delay.stop();
            motion.bedX = Double.NaN;
            prefs.remove("bedX");
            prefs.remove("bedY");
            hint.setText("Descansa junto al puntero.");
        });

        var title = new Label("Animal Mouse Cursor");
        title.getStyleClass().add("title");
        var subtitle = new Label("Tu compañero de escritorio   ·   v0.7");
        subtitle.getStyleClass().add("subtitle");
        var tabs = new TabPane(
            tab("Mi gato", coatName, coats, caption, size,
                new HBox(12,new Label("Personalidad"),profile), trail),
            tab("Jugar", new Label("Actividades"), toys, actionsBar, stroke,
                new Label("Pasa el puntero de lado a lado sobre su cabeza.")),
            tab("Descanso", new Label("Rincón para dormir"),hint,new HBox(8,bed,reset),
                new Separator(),sound,level,volume,new HBox(8,preview,purr)));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setPrefHeight(342);
        boolean installed = tray.install(() -> {
            panel.show();
            panel.setIconified(false);
            panel.toFront();
            panel.requestFocus();
        }, visible::fire, sound::fire);
        var hide = new Button(installed ? "Enviar a la bandeja" : "Minimizar");
        hide.getStyleClass().add("primary");
        hide.setOnAction(e -> {
            if (installed) panel.hide();
            else panel.setIconified(true);
        });
        var footer = new HBox(12,visible,hide,quit);
        footer.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        var controls = new VBox(10, title,subtitle,tabs,footer);
        controls.setPadding(new Insets(20));
        panel.setTitle("Animal Mouse Cursor · 0.7");
        panel.getIcons().add(new WritableImage(original.getPixelReader(),0,0,128,128));
        var scene = new Scene(controls);
        scene.getStylesheets().add(getClass().getResource("/panel.css").toExternalForm());
        panel.setScene(scene);
        panel.setResizable(false);
        panel.setOnCloseRequest(e -> {
            if (installed) {
                e.consume();
                panel.hide();
            } else Platform.exit();
        });
        if (installed) panel.iconifiedProperty().addListener((o,old,minimized) -> {
            if (minimized) Platform.runLater(() -> { if (panel.isIconified()) panel.hide(); });
        });
        panel.show();
        timer = new AnimationTimer() {
            @Override public void handle(long nanos) {
                if (!visible.isSelected()) {
                    if (pet.getOpacity() != 0) pet.setOpacity(0);
                    return;
                }
                var p = mouse.getMousePosition();
                double side = Math.round(size.getValue());
                long now = System.nanoTime()/1_000_000;
                motion.profile = profile.getValue();
                var before = motion.pose;
                boolean overPanel = (panel.isFocused() && panel.isShowing() && !panel.isIconified()
                        && p.getX() >= panel.getX() && p.getX() <= panel.getX()+panel.getWidth()
                        && p.getY() >= panel.getY() && p.getY() <= panel.getY()+panel.getHeight());
                boolean clicked = windows.pressed() && !overPanel;
                if (stroke.isSelected() && !clicked && !overPanel && before == Motion.Pose.IDLE
                        && motion.play.stroke(now,p.getX(),p.getY(),motion.x,motion.y,side))
                    interact(motion,Play.Kind.PET);
                motion.update(now,p.getX(),p.getY(),clicked,side*.55);
                sounds.change(before, motion.pose, now, motion.profile);
                var screens = Screen.getScreensForRectangle(motion.x, motion.y, 1, 1);
                var bounds = (screens.isEmpty() ? Screen.getPrimary() : screens.getFirst()).getBounds();
                double left = Math.clamp(motion.x-Effects.W/2, bounds.getMinX(), Math.max(bounds.getMinX(),bounds.getMaxX()-Effects.W));
                double centerY = motion.y - side*.46*motion.lift();
                double top = Math.clamp(centerY-Effects.H/2, bounds.getMinY(), Math.max(bounds.getMinY(),bounds.getMaxY()-Effects.H));
                pet.setX(Math.round(left));
                pet.setY(Math.round(top));
                render(motion, side, nanos);
                cat.relocate(Math.clamp(motion.x-left-side/2, 0, Effects.W-side),
                             Math.clamp(centerY-top-side/2, 0, Effects.H-side));
                effects.draw(motion,left,top,cat.getLayoutX()+side/2,cat.getLayoutY()+side/2,side,now,trail.isSelected());
                if (pet.getOpacity() == 0) pet.setOpacity(1);
            }
        };
        timer.start();
    }

    private Tab tab(String name, javafx.scene.Node... nodes) {
        var box = new VBox(12,nodes);
        box.getStyleClass().add("section");
        nodes[0].getStyleClass().add("section-name");
        return new Tab(name,box);
    }

    private CheckBox option(String label, String key, boolean initial) {
        var box = new CheckBox(label);
        box.setSelected(prefs.getBoolean(key,initial));
        box.selectedProperty().addListener((o,old,value) -> prefs.putBoolean(key,value));
        return box;
    }

    private void interact(Motion m, Play.Kind kind) {
        var screens = Screen.getScreensForRectangle(m.x,m.y,1,1);
        var bounds = (screens.isEmpty() ? Screen.getPrimary() : screens.getFirst()).getBounds();
        double dx = bounds.getMaxX()-m.x > 280 ? 245 : -245;
        m.play.start(kind,System.nanoTime()/1_000_000,m.x,m.y,dx);
        if (kind == Play.Kind.PET) sounds.happy();
    }

    private Image tint(Image original, Coat coat) {
        if (coat == Coat.GINGER) return original;
        int w = (int)original.getWidth(), h = (int)original.getHeight();
        var pixels = new int[w*h];
        var format = javafx.scene.image.PixelFormat.getIntArgbInstance();
        original.getPixelReader().getPixels(0,0,w,h,format,pixels,0,w);
        for (int i=0; i<pixels.length; i++) pixels[i] = coat.tint(pixels[i]);
        var tinted = new WritableImage(w,h);
        tinted.getPixelWriter().setPixels(0,0,w,h,format,pixels,0,w);
        return tinted;
    }

    private Image load(String name) {
        Image image = new Image(getClass().getResource("/cat/" + name).toExternalForm());
        if (image.isError()) throw new IllegalStateException(name, image.getException());
        return image;
    }

    private void render(Motion m, double side, long nanos) {
        int pose = switch (m.pose) {
            case SIT -> 0;
            case LIE -> 1;
            case SLEEP -> 2;
            case STRETCH -> 3;
            default -> -1;
        };
        int row = switch (m.pose) {
            case WALK -> 1;
            case RUN -> 2;
            case JUMP -> 1;
            default -> 0;
        };
        cat.setImage(switch (m.pose) {
            case EAT -> eating;
            case IDLE -> idle.frame(m.blinking(), nanos, m.profile);
            case JUMP, GROOM -> actions;
            default -> pose < 0 ? sprites : rest;
        });
        int column = pose < 0 ? m.frame() : pose % 2;
        cat.setViewport(new Rectangle2D(column*128, (pose < 0 ? row : pose/2)*128, 128, 128));
        cat.setFitWidth(side);
        cat.setFitHeight(side);
        cat.setScaleX(m.direction);
        double breath = pose < 0 ? 0 : .025*Math.sin(nanos/550_000_000.0);
        cat.setScaleY(1+breath);
        cat.setTranslateY(-side*breath*.4);
    }

    @Override public void stop() {
        tray.remove();
        if (timer != null) timer.stop();
        if (sounds != null) sounds.close();
    }
    public static void main(String[] args) { launch(args); }
}
