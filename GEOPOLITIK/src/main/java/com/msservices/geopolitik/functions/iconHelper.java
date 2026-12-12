package com.msservices.geopolitik.functions;

import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Factory for crisp vector SVG UI glyphs and framed raster icon badges.
 * Avoids text/emoji glyphs so every screen renders uniform iconography.
 */
public final class iconHelper {

    public static final String SVG_LOCK = "M12 1a5 5 0 0 0-5 5v3H5a2 2 0 0 0-2 2v8a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-8a2 2 0 0 0-2-2h-2V6a5 5 0 0 0-5-5zm-3 5a3 3 0 0 1 6 0v3H9V6zm3 7a2 2 0 0 1 1 3.73V18h-2v-1.27A2 2 0 0 1 12 13z";
    public static final String SVG_UNLOCK = "M17 9h-8V6a3 3 0 0 1 5.9-0.75l1.94-0.5A5 5 0 0 0 7 6v3H5a2 2 0 0 0-2 2v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-8a2 2 0 0 0-2-2zm-5 8h-2v-1.27A2 2 0 1 1 12 15.73V17z";
    public static final String SVG_CLOSE = "M18.3 5.71L12 12l6.3 6.29-1.41 1.42L10.59 13.4 4.29 19.71 2.88 18.3 9.17 12 2.88 5.71 4.29 4.3 10.59 10.6 16.89 4.3z";
    public static final String SVG_RESET = "M12 5V2L7 6.5 12 11V8a4 4 0 1 1-4 4H6a6 6 0 1 0 6-7z";
    public static final String SVG_CHEVRON_LEFT = "M15.41 7.41L14 6l-6 6 6 6 1.41-1.41L10.83 12z";
    public static final String SVG_CHEVRON_RIGHT = "M8.59 16.59L10 18l6-6-6-6-1.41 1.41L13.17 12z";
    public static final String SVG_CHEVRON_DOWN = "M7.41 8.59L12 13.17l4.59-4.58L18 10l-6 6-6-6z";
    public static final String SVG_CHEVRON_UP = "M7.41 15.41L12 10.83l4.59 4.58L18 14l-6-6-6 6z";
    public static final String SVG_ARROW_RIGHT = "M4 11h12.17l-5.58-5.59L12 4l8 8-8 8-1.41-1.41L16.17 13H4z";

    private iconHelper() {
    }

    /** Creates a scaled vector icon inside a fixed-size StackPane container. */
    public static StackPane createVectorIcon(String pathData, double size, Color color) {
        SVGPath svg = new SVGPath();
        svg.setContent(pathData);
        svg.setFill(color);
        double scale = size / 24.0;
        svg.setScaleX(scale);
        svg.setScaleY(scale);

        StackPane container = new StackPane(svg);
        container.setAlignment(Pos.CENTER);
        container.setPrefSize(size, size);
        container.setMinSize(size, size);
        container.setMaxSize(size, size);
        return container;
    }

    /** Wraps an Image inside a clean framed badge for consistent edges on opaque JPGs. */
    public static StackPane createFramedIcon(Image image, double iconSize) {
        ImageView view = new ImageView(image);
        view.setFitWidth(iconSize);
        view.setFitHeight(iconSize);
        view.setPreserveRatio(true);
        view.setSmooth(true);

        StackPane frame = new StackPane(view);
        frame.getStyleClass().add("icono-marco");
        frame.setAlignment(Pos.CENTER);
        return frame;
    }
}
