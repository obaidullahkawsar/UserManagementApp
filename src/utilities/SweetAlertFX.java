package utilities;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class SweetAlertFX {

    public enum AlertType {
        SUCCESS, ERROR, WARNING, INFO, QUESTION
    }

    private static final Color SUCCESS_COLOR = Color.web("#10B981");
    private static final Color ERROR_COLOR = Color.web("#EF4444");
    private static final Color WARNING_COLOR = Color.web("#F59E0B");
    private static final Color INFO_COLOR = Color.web("#3B82F6");
    private static final Color QUESTION_COLOR = Color.web("#8B5CF6");

    private static final String SUCCESS_ICON = "✓";
    private static final String ERROR_ICON = "✕";
    private static final String WARNING_ICON = "⚠";
    private static final String INFO_ICON = "ℹ";
    private static final String QUESTION_ICON = "?";

    public static void showAlert(String title, String message, AlertType type) {
        showAlert(title, message, type, null, null);
    }

    public static void showAlert(String title, String message, AlertType type, Runnable onConfirm, Runnable onCancel) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setResizable(false);

        Color alertColor = getColorForType(type);
        String icon = getIconForType(type);

        // Create the complete alert container
        StackPane alertContainer = createAlertContainer(title, message, type, alertColor, icon, stage, onConfirm, onCancel);

        // Create scene with the alert container
        Scene scene = new Scene(alertContainer);
        scene.setFill(Color.TRANSPARENT);

        // Enable anti-aliasing
        alertContainer.setCache(true);
        alertContainer.setCacheHint(CacheHint.QUALITY);

        stage.setScene(scene);
        stage.centerOnScreen();

        // Animate entrance - SweetAlert's signature "pop" animation
        animateSweetAlertEntrance(alertContainer, stage);
    }

    private static StackPane createAlertContainer(String title, String message, AlertType type,
            Color alertColor, String icon, Stage stage,
            Runnable onConfirm, Runnable onCancel) {
        // Create the main content VBox
        VBox contentBox = new VBox(15);
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setPadding(new Insets(35, 40, 25, 40));
        contentBox.setMaxWidth(550);
        contentBox.setMinWidth(450);

        // Add colored border and shadow directly to contentBox
        contentBox.setStyle(
                "-fx-background-color: white;"
                + "-fx-background-radius: 5;"
                + "-fx-border-radius: 5;"
                + "-fx-border-color: " + toRGBCode(alertColor) + ";"
                + "-fx-border-width: 3px;"
        );

        // Icon with SweetAlert-style animation
        StackPane iconContainer = createSweetAlertIcon(icon, alertColor, type);

        // Title
        Label titleLabel = new Label(title);
        titleLabel.setStyle(
                "-fx-font-size: 24px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #2D3748;"
        );
        titleLabel.setAlignment(Pos.CENTER);
        titleLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(380);

        // Message
        Label messageLabel = new Label(message);
        messageLabel.setStyle(
                "-fx-font-size: 16px;"
                + "-fx-text-fill: #718096;"
        );
        messageLabel.setAlignment(Pos.CENTER);
        messageLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(380);

        // Buttons
        HBox buttonBox = createButtons(type, alertColor, stage, onConfirm, onCancel);

        // Add all components to content box
        contentBox.getChildren().addAll(iconContainer, titleLabel, messageLabel, buttonBox);

        // Add drop shadow effect
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.2));
        shadow.setRadius(0);
        shadow.setSpread(0.1);
        shadow.setOffsetX(0);
        shadow.setOffsetY(5);
        contentBox.setEffect(shadow);

        // Create final container with StackPane for clipping
        StackPane finalContainer = new StackPane();

        // Add the contentBox to the container
        finalContainer.getChildren().add(contentBox);

        // Add clipping for rounded corners
        Rectangle clip = new Rectangle();
        clip.setArcWidth(10);
        clip.setArcHeight(10);
        clip.widthProperty().bind(finalContainer.widthProperty());
        clip.heightProperty().bind(finalContainer.heightProperty());
        finalContainer.setClip(clip);

        return finalContainer;
    }

    private static StackPane createSweetAlertIcon(String icon, Color color, AlertType type) {
        StackPane container = new StackPane();
        container.setPrefSize(90, 90);

        // Outer ring (animated)
        Circle outerRing = new Circle(40);
        outerRing.setFill(Color.TRANSPARENT);
        outerRing.setStroke(color);
        outerRing.setStrokeWidth(3);
        outerRing.setOpacity(0);

        // Inner circle
        Circle innerCircle = new Circle(35);
        innerCircle.setFill(color.deriveColor(0, 1, 1, 0.1));
        innerCircle.setOpacity(0);

        // Icon
        Label iconLabel = new Label(icon);
        iconLabel.setStyle(String.format(
                "-fx-font-size: 40px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: %s;",
                toRGBCode(color)
        ));
        iconLabel.setOpacity(0);

        container.getChildren().addAll(outerRing, innerCircle, iconLabel);

        // Store references for animation
        container.setUserData(new IconAnimationData(outerRing, innerCircle, iconLabel, type));

        return container;
    }

    private static HBox createButtons(AlertType type, Color color, Stage stage,
            Runnable onConfirm, Runnable onCancel) {
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        if (type == AlertType.QUESTION) {
            Button cancelBtn = createSweetAlertButton("Cancel", Color.web("#718096"), false);
            Button confirmBtn = createSweetAlertButton("Confirm", color, true);

            cancelBtn.setOnAction(e -> {
                animateSweetAlertExit(stage);
                if (onCancel != null) {
                    onCancel.run();
                }
            });

            confirmBtn.setOnAction(e -> {
                animateSweetAlertExit(stage);
                if (onConfirm != null) {
                    onConfirm.run();
                }
            });

            buttonBox.getChildren().addAll(cancelBtn, confirmBtn);
        } else {
            Button okBtn = createSweetAlertButton("OK", color, true);
            okBtn.setMinWidth(100);

            okBtn.setOnAction(e -> {
                animateSweetAlertExit(stage);
                if (onConfirm != null) {
                    onConfirm.run();
                }
            });

            buttonBox.getChildren().add(okBtn);
        }

        return buttonBox;
    }

    private static Button createSweetAlertButton(String text, Color color, boolean isPrimary) {
        Button button = new Button(text);
        button.setPrefSize(100, 42);

        String baseStyle = String.format(
                "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: %s;"
                + "-fx-background-color: %s;"
                + "-fx-background-radius: 21;"
                + "-fx-border-radius: 21;"
                + "-fx-cursor: hand;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 4,0,0,2);",
                isPrimary ? "white" : "#4A5568",
                isPrimary ? toRGBCode(color) : "#EDF2F7"
        );

        button.setStyle(baseStyle);

        // Hover animation
        button.hoverProperty().addListener((obs, oldVal, isHovering) -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), button);
            if (isHovering) {
                st.setToX(1.03);
                st.setToY(1.03);
                String hoverColor = isPrimary ? toRGBCode(color.darker()) : "#E2E8F0";
                button.setStyle(baseStyle.replace(
                        isPrimary ? toRGBCode(color) : "#EDF2F7",
                        hoverColor
                ));
            } else {
                st.setToX(1.0);
                st.setToY(1.0);
                button.setStyle(baseStyle);
            }
            st.play();
        });

        // Press animation
        button.setOnMousePressed(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
            st.setToX(0.97);
            st.setToY(0.97);
            st.play();
        });

        button.setOnMouseReleased(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        return button;
    }

    private static void animateSweetAlertEntrance(Node container, Stage stage) {
        // Initial state - scaled down and transparent
        container.setScaleX(0.5);
        container.setScaleY(0.5);
        container.setOpacity(0);

        // SweetAlert's signature "pop" animation
        Timeline timeline = new Timeline(
                // First: Scale up quickly
                new KeyFrame(Duration.millis(0),
                        new KeyValue(container.scaleXProperty(), 0.5, Interpolator.EASE_OUT),
                        new KeyValue(container.scaleYProperty(), 0.5, Interpolator.EASE_OUT),
                        new KeyValue(container.opacityProperty(), 0, Interpolator.EASE_OUT)
                ),
                new KeyFrame(Duration.millis(200),
                        new KeyValue(container.scaleXProperty(), 1.05, Interpolator.EASE_OUT),
                        new KeyValue(container.scaleYProperty(), 1.05, Interpolator.EASE_OUT),
                        new KeyValue(container.opacityProperty(), 1, Interpolator.EASE_OUT)
                ),
                // Second: Bounce back slightly
                new KeyFrame(Duration.millis(300),
                        new KeyValue(container.scaleXProperty(), 0.98, Interpolator.EASE_OUT),
                        new KeyValue(container.scaleYProperty(), 0.98, Interpolator.EASE_OUT)
                ),
                // Third: Settle to normal
                new KeyFrame(Duration.millis(400),
                        new KeyValue(container.scaleXProperty(), 1.0, Interpolator.EASE_OUT),
                        new KeyValue(container.scaleYProperty(), 1.0, Interpolator.EASE_OUT)
                )
        );

        // Animate icon after container animation
        PauseTransition pause = new PauseTransition(Duration.millis(200));
        pause.setOnFinished(e -> animateSweetAlertIcon(container));

        timeline.setOnFinished(e -> {
            stage.show();
            pause.play();
        });

        timeline.play();
    }

    private static void animateSweetAlertIcon(Node container) {
        // Find the icon container
        StackPane borderWrapper = (StackPane) container;
        VBox contentBox = (VBox) borderWrapper.getChildren().get(0);
        StackPane iconContainer = (StackPane) contentBox.getChildren().get(0);

        if (iconContainer.getUserData() instanceof IconAnimationData data) {
            // SweetAlert icon animation sequence
            switch (data.type) {
                case SUCCESS ->
                    animateSuccessIcon(data);
                case ERROR ->
                    animateErrorIcon(data);
                case WARNING ->
                    animateWarningIcon(data);
                case INFO, QUESTION ->
                    animateBasicIcon(data);
            }
        }
    }

    private static void animateSuccessIcon(IconAnimationData data) {
        // Success icon: Circle draws around, then checkmark appears
        Circle outerRing = data.outerRing;
        Circle innerCircle = data.innerCircle;
        Label icon = data.iconLabel;

        // First: Draw the outer ring
        Timeline drawRing = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(outerRing.opacityProperty(), 0),
                        new KeyValue(outerRing.strokeDashOffsetProperty(), 100)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(outerRing.opacityProperty(), 1),
                        new KeyValue(outerRing.strokeDashOffsetProperty(), 0)
                )
        );

        // Second: Show inner circle and icon
        Timeline showIcon = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(innerCircle.opacityProperty(), 0),
                        new KeyValue(icon.opacityProperty(), 0),
                        new KeyValue(icon.scaleXProperty(), 0.5),
                        new KeyValue(icon.scaleYProperty(), 0.5)
                ),
                new KeyFrame(Duration.millis(400),
                        new KeyValue(innerCircle.opacityProperty(), 1)
                ),
                new KeyFrame(Duration.millis(800),
                        new KeyValue(icon.opacityProperty(), 1),
                        new KeyValue(icon.scaleXProperty(), 1.0),
                        new KeyValue(icon.scaleYProperty(), 1.0)
                )
        );

        // Play sequentially
        SequentialTransition sequence = new SequentialTransition(drawRing, showIcon);
        sequence.play();
    }

    private static void animateErrorIcon(IconAnimationData data) {
        // Error icon: X appears with a shake
        Circle innerCircle = data.innerCircle;
        Label icon = data.iconLabel;

        Timeline animation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(innerCircle.opacityProperty(), 0),
                        new KeyValue(icon.opacityProperty(), 0),
                        new KeyValue(icon.rotateProperty(), 0)
                ),
                new KeyFrame(Duration.millis(300),
                        new KeyValue(innerCircle.opacityProperty(), 1)
                ),
                new KeyFrame(Duration.millis(500),
                        new KeyValue(icon.opacityProperty(), 1),
                        new KeyValue(icon.rotateProperty(), 0)
                ),
                // Shake animation
                new KeyFrame(Duration.millis(550),
                        new KeyValue(icon.rotateProperty(), -10)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(icon.rotateProperty(), 10)
                ),
                new KeyFrame(Duration.millis(650),
                        new KeyValue(icon.rotateProperty(), -5)
                ),
                new KeyFrame(Duration.millis(700),
                        new KeyValue(icon.rotateProperty(), 5)
                ),
                new KeyFrame(Duration.millis(750),
                        new KeyValue(icon.rotateProperty(), 0)
                )
        );

        animation.play();
    }

    private static void animateWarningIcon(IconAnimationData data) {
        // Warning icon: Pulse animation
        Circle innerCircle = data.innerCircle;
        Label icon = data.iconLabel;

        Timeline animation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(innerCircle.opacityProperty(), 0),
                        new KeyValue(icon.opacityProperty(), 0),
                        new KeyValue(icon.scaleXProperty(), 0.8),
                        new KeyValue(icon.scaleYProperty(), 0.8)
                ),
                new KeyFrame(Duration.millis(400),
                        new KeyValue(innerCircle.opacityProperty(), 1)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(icon.opacityProperty(), 1),
                        new KeyValue(icon.scaleXProperty(), 1.1),
                        new KeyValue(icon.scaleYProperty(), 1.1)
                ),
                new KeyFrame(Duration.millis(800),
                        new KeyValue(icon.scaleXProperty(), 1.0),
                        new KeyValue(icon.scaleYProperty(), 1.0)
                )
        );

        animation.play();
    }

    private static void animateBasicIcon(IconAnimationData data) {
        // Basic icon: Simple fade and scale
        Circle innerCircle = data.innerCircle;
        Label icon = data.iconLabel;

        Timeline animation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(innerCircle.opacityProperty(), 0),
                        new KeyValue(icon.opacityProperty(), 0),
                        new KeyValue(icon.scaleXProperty(), 0.5),
                        new KeyValue(icon.scaleYProperty(), 0.5)
                ),
                new KeyFrame(Duration.millis(400),
                        new KeyValue(innerCircle.opacityProperty(), 1)
                ),
                new KeyFrame(Duration.millis(600),
                        new KeyValue(icon.opacityProperty(), 1),
                        new KeyValue(icon.scaleXProperty(), 1.0),
                        new KeyValue(icon.scaleYProperty(), 1.0)
                )
        );

        animation.play();
    }

    private static void animateSweetAlertExit(Stage stage) {
        Node container = stage.getScene().getRoot();

        Timeline exitAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(container.scaleXProperty(), 1.0, Interpolator.EASE_IN),
                        new KeyValue(container.scaleYProperty(), 1.0, Interpolator.EASE_IN),
                        new KeyValue(container.opacityProperty(), 1, Interpolator.EASE_IN)
                ),
                new KeyFrame(Duration.millis(200),
                        new KeyValue(container.scaleXProperty(), 0.8, Interpolator.EASE_IN),
                        new KeyValue(container.scaleYProperty(), 0.8, Interpolator.EASE_IN),
                        new KeyValue(container.opacityProperty(), 0, Interpolator.EASE_IN)
                )
        );

        exitAnimation.setOnFinished(e -> stage.close());
        exitAnimation.play();
    }

    private static Color getColorForType(AlertType type) {
        return switch (type) {
            case SUCCESS ->
                SUCCESS_COLOR;
            case ERROR ->
                ERROR_COLOR;
            case WARNING ->
                WARNING_COLOR;
            case INFO ->
                INFO_COLOR;
            case QUESTION ->
                QUESTION_COLOR;
        };
    }

    private static String getIconForType(AlertType type) {
        return switch (type) {
            case SUCCESS ->
                SUCCESS_ICON;
            case ERROR ->
                ERROR_ICON;
            case WARNING ->
                WARNING_ICON;
            case INFO ->
                INFO_ICON;
            case QUESTION ->
                QUESTION_ICON;
        };
    }

    private static String toRGBCode(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255)
        );
    }

    // Helper class for icon animation data
    private static class IconAnimationData {

        Circle outerRing;
        Circle innerCircle;
        Label iconLabel;
        AlertType type;

        IconAnimationData(Circle outerRing, Circle innerCircle, Label iconLabel, AlertType type) {
            this.outerRing = outerRing;
            this.innerCircle = innerCircle;
            this.iconLabel = iconLabel;
            this.type = type;
        }
    }

    // Convenience methods
    public static void showSuccess(String title, String message) {
        showAlert(title, message, AlertType.SUCCESS);
    }

    public static void showError(String title, String message) {
        showAlert(title, message, AlertType.ERROR);
    }

    public static void showWarning(String title, String message) {
        showAlert(title, message, AlertType.WARNING);
    }

    public static void showInfo(String title, String message) {
        showAlert(title, message, AlertType.INFO);
    }

    public static void showQuestion(String title, String message, Runnable onConfirm, Runnable onCancel) {
        showAlert(title, message, AlertType.QUESTION, onConfirm, onCancel);
    }
}
