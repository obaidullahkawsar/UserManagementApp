package usermanagementapp;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

public class MainAppController implements Initializable {

    @FXML
    private Label label;

    @FXML
    private ImageView profileImage;

    @FXML
    private Label welcomeLabel;

    @FXML
    private VBox sideBarButton;

    @FXML
    private AnchorPane mainContainer;  // Main container for dynamic forms

    @FXML
    private StackPane rootPane; // Root StackPane from FXML for dragging

    private Button selectedButton;

    @FXML
    private Button closeButton;

    @FXML
    private Button minimizeButton;

    private double xOffset = 0;  // For dragging
    private double yOffset = 0;

    // ICON COLORS
    private static final Color DEFAULT_COLOR = Color.BLACK;
    private static final Color HOVER_COLOR = Color.BLACK;
    private static final Color SELECTED_COLOR = Color.WHITE;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        /* ================= DRAG WINDOW ================= */
        rootPane.setOnMousePressed((MouseEvent event) -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        rootPane.setOnMouseDragged((MouseEvent event) -> {
            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });

        // ================= CLOSE & MINIMIZE =================
        closeButton.setOnAction(e -> {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        });

        minimizeButton.setOnAction(e -> {
            Stage stage = (Stage) minimizeButton.getScene().getWindow();
            stage.setIconified(true);
        });

        /* ================= PROFILE IMAGE ================= */
        try {
            Image image = new Image(getClass().getResourceAsStream("/images/default.jpg"));
            profileImage.setImage(image);

            double radius = profileImage.getFitWidth() / 2;
            profileImage.setClip(new Circle(radius, radius, radius));

        } catch (Exception e) {
            System.out.println("Profile image not found");
        }

        /* ================= ICON MAP ================= */
        Map<String, String> icons = Map.of(
                "Home", "dashboardIcon.png",
                "Manage Students", "studentsIcon.png",
                "Manage Books", "bookIcon.png",
                "Issue Books", "issueIcon.png",
                "Return Books", "returnIcon.png",
                "Manage Reports", "reportIcon.png",
                "Manage Users", "userIcon.png",
                "Settings", "settingsIcon.png",
                "Sign Out", "logoutIcon.png"
        );

        /* ================= ADD ICONS & EVENTS ================= */
        for (Node node : sideBarButton.getChildren()) {

            if (node instanceof Button btn) {

                // Set icon
                String iconFile = icons.get(btn.getText());
                if (iconFile != null) {
                    try {
                        ImageView icon = new ImageView(
                                new Image(getClass().getResourceAsStream("/images/" + iconFile))
                        );
                        icon.setFitWidth(20);
                        icon.setFitHeight(20);
                        tintIcon(icon, DEFAULT_COLOR);
                        btn.setGraphic(icon);
                        btn.setGraphicTextGap(10);
                        btn.setUserData(icon);
                    } catch (Exception e) {
                        System.out.println("Icon not found: " + iconFile);
                    }
                }

                // CLICK (SELECT + dynamic form load)
                btn.setOnAction(e -> {
                    selectButton(btn);  // Highlight sidebar button

                    // Load corresponding form
                    switch (btn.getText()) {
                        case "Home":
                            loadForm("/allforms/homepage/Home.fxml");
                            break;
                        case "Manage Students":
                            loadForm("/allforms/ManageStudents.fxml");
                            break;
                        case "Manage Books":
                            loadForm("/allforms/ManageBooks.fxml");
                            break;
                        case "Issue Books":
                            loadForm("/allforms/IssueBooks.fxml");
                            break;
                        case "Return Books":
                            loadForm("/allforms/ReturnBooks.fxml");
                            break;
                        case "Manage Reports":
                            loadForm("/allforms/ManageReports.fxml");
                            break;
                        case "Manage Users":
                            loadForm("/allforms/usermanagement/ManageUsers.fxml");
                            break;
                        case "Settings":
                            loadForm("/allforms/Settings.fxml");
                            break;
                        case "Sign Out":
                            System.out.println("Sign Out clicked");
                            break;
                    }
                });

                // HOVER ENTER
                btn.setOnMouseEntered(e -> handleHover(btn, true));

                // HOVER EXIT
                btn.setOnMouseExited(e -> handleHover(btn, false));
            }
        }

        // Load Home page by default
        loadForm("/allforms/homepage/Home.fxml");
       
    }

    /* ================= HOVER HANDLER ================= */
    private void handleHover(Button btn, boolean hover) {
        if (btn == selectedButton) {
            return;
        }
        ImageView icon = (ImageView) btn.getUserData();
        if (icon != null) {
            tintIcon(icon, hover ? HOVER_COLOR : DEFAULT_COLOR);
        }
    }

    /* ================= BUTTON SELECTION ================= */
    private void selectButton(Button btn) {
        if (selectedButton != null) {
            ImageView oldIcon = (ImageView) selectedButton.getUserData();
            if (oldIcon != null) {
                tintIcon(oldIcon, DEFAULT_COLOR);
            }
            selectedButton.getStyleClass().remove("selected");
        }

        selectedButton = btn;
        btn.getStyleClass().add("selected");

        ImageView newIcon = (ImageView) btn.getUserData();
        if (newIcon != null) {
            tintIcon(newIcon, SELECTED_COLOR);
        }
        System.out.println(btn.getText() + " selected");
    }

    /* ================= ICON COLOR METHOD ================= */
    private void tintIcon(ImageView icon, Color color) {
        Blend blend = new Blend(
                BlendMode.SRC_ATOP,
                null,
                new ColorInput(
                        0, 0,
                        icon.getFitWidth(),
                        icon.getFitHeight(),
                        color
                )
        );
        icon.setEffect(blend);
    }

    /* ================= LOAD FORM INTO MAIN CONTAINER ================= */
    private void loadForm(String fxmlPath) {
        URL resource = getClass().getResource(fxmlPath);
        if (resource == null) {
            System.err.println("FXML not found: " + fxmlPath);
            return;
        }
        try {
            AnchorPane pane = FXMLLoader.load(resource);
            mainContainer.getChildren().setAll(pane);
            AnchorPane.setTopAnchor(pane, 0.0);
            AnchorPane.setBottomAnchor(pane, 0.0);
            AnchorPane.setLeftAnchor(pane, 0.0);
            AnchorPane.setRightAnchor(pane, 0.0);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleButtonAction(javafx.event.ActionEvent event) {
        label.setText("Hello World!");
    }
}
