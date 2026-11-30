package de.uniks.pmst25.project.controller.ingame;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public final class CardAnimationService {

    private static final Duration DURATION =
            Duration.millis(450);

    private final Pane animationLayer;

    private final List<ParallelTransition> activeAnimations =
            new ArrayList<>();

    private boolean destroyed;

    public CardAnimationService(
            Pane animationLayer
    ) {
        this.animationLayer = animationLayer;
    }

    public void animateMovement(
            Node source,
            Node target,
            Runnable onFinished
    ) {
        if (destroyed
                || animationLayer == null
                || source == null
                || target == null
                || source.getScene() == null
                || target.getScene() == null) {

            runSafely(onFinished);
            return;
        }

        WritableImage snapshot =
                createSnapshot(source);

        if (snapshot == null) {
            runSafely(onFinished);
            return;
        }

        ImageView animatedCard =
                new ImageView(snapshot);

        animatedCard.setPreserveRatio(true);
        animatedCard.setMouseTransparent(true);

        double cardWidth =
                Math.max(
                        70,
                        source.getBoundsInLocal()
                                .getWidth()
                );

        animatedCard.setFitWidth(cardWidth);

        double cardHeight =
                snapshot.getHeight()
                        * cardWidth
                        / snapshot.getWidth();

        Point2D start =
                getTopLeftPosition(
                        source
                );

        Point2D end =
                getCenteredTargetPosition(
                        target,
                        cardWidth,
                        cardHeight
                );

        animatedCard.relocate(
                start.getX(),
                start.getY()
        );

        animationLayer
                .getChildren()
                .add(animatedCard);

        TranslateTransition movement =
                new TranslateTransition(
                        DURATION,
                        animatedCard
                );

        movement.setByX(
                end.getX() - start.getX()
        );

        movement.setByY(
                end.getY() - start.getY()
        );

        RotateTransition rotation =
                new RotateTransition(
                        DURATION,
                        animatedCard
                );

        rotation.setByAngle(10);

        ScaleTransition scale =
                new ScaleTransition(
                        DURATION,
                        animatedCard
                );

        scale.setToX(0.88);
        scale.setToY(0.88);

        FadeTransition fade =
                new FadeTransition(
                        DURATION,
                        animatedCard
                );

        fade.setFromValue(1.0);
        fade.setToValue(0.85);

        ParallelTransition animation =
                new ParallelTransition(
                        movement,
                        rotation,
                        scale,
                        fade
                );

        activeAnimations.add(animation);

        animation.setOnFinished(event -> {
            activeAnimations.remove(animation);

            animationLayer
                    .getChildren()
                    .remove(animatedCard);

            runSafely(onFinished);
        });

        animation.play();
    }

    private WritableImage createSnapshot(
            Node source
    ) {
        Bounds bounds =
                source.getBoundsInLocal();

        int width =
                (int) Math.ceil(
                        Math.max(
                                bounds.getWidth(),
                                1
                        )
                );

        int height =
                (int) Math.ceil(
                        Math.max(
                                bounds.getHeight(),
                                1
                        )
                );

        WritableImage image =
                new WritableImage(
                        width,
                        height
                );

        SnapshotParameters parameters =
                new SnapshotParameters();

        parameters.setFill(
                Color.TRANSPARENT
        );

        return source.snapshot(
                parameters,
                image
        );
    }

    private Point2D getTopLeftPosition(
            Node node
    ) {
        Bounds screenBounds =
                node.localToScreen(
                        node.getBoundsInLocal()
                );

        if (screenBounds == null) {
            return Point2D.ZERO;
        }

        return animationLayer.screenToLocal(
                screenBounds.getMinX(),
                screenBounds.getMinY()
        );
    }

    private Point2D getCenteredTargetPosition(
            Node target,
            double cardWidth,
            double cardHeight
    ) {
        Bounds targetBounds =
                target.localToScreen(
                        target.getBoundsInLocal()
                );

        if (targetBounds == null) {
            return Point2D.ZERO;
        }

        double targetCenterX =
                targetBounds.getMinX()
                        + targetBounds.getWidth() / 2;

        double targetCenterY =
                targetBounds.getMinY()
                        + targetBounds.getHeight() / 2;

        return animationLayer.screenToLocal(
                targetCenterX - cardWidth / 2,
                targetCenterY - cardHeight / 2
        );
    }

    private void runSafely(
            Runnable action
    ) {
        if (action != null
                && !destroyed) {
            action.run();
        }
    }

    public void destroy() {
        destroyed = true;

        for (ParallelTransition animation
                : activeAnimations) {
            animation.stop();
        }

        activeAnimations.clear();

        if (animationLayer != null) {
            animationLayer
                    .getChildren()
                    .clear();
        }
    }
}