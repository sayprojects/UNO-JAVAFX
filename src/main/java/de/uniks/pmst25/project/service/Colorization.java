package de.uniks.pmst25.project.service;

public final class Colorization {

    private static Runnable themeChangeListener;
    private static ColorMode currentColorMode = ColorMode.LIGHT;

    private static final Bundle LIGHT = new Bundle(
            "#eef5ff",
            "#ffffff",
            "#172033",
            "#334155",
            "#334155",
            "#ffffff",
            "#cbd5e1",
            "rgba(15, 23, 42, 0.48)",
            "#ffffff"
    );

    private static final Bundle DARK = new Bundle(
            "#020817",
            "#1e293b",
            "#f8fafc",
            "#cbd5e1",
            "#3b4c66",
            "#ffffff",
            "#64748b",
            "rgba(2, 6, 23, 0.78)",
            "#172033"
    );

    private Colorization() {
    }

    public static ColorMode getCurrentColorMode() {
        return currentColorMode;
    }

    public static void setCurrentColorMode(ColorMode value) {
        if (value == null || currentColorMode == value) {
            return;
        }

        currentColorMode = value;

        if (themeChangeListener != null) {
            themeChangeListener.run();
        }
    }

    public static void setThemeChangeListener(Runnable listener) {
        themeChangeListener = listener;
    }

    public static boolean isDarkMode() {
        return currentColorMode == ColorMode.DARK;
    }

    public static String getRootStyle() {
        Bundle current = currentColorMode == ColorMode.DARK
                ? DARK
                : LIGHT;

        return String.format(
                "-app-background: %s;"
                        + "-panel-background: %s;"
                        + "-text-color: %s;"
                        + "-muted-text-color: %s;"
                        + "-button-background: %s;"
                        + "-button-text: %s;"
                        + "-border-color: %s;"
                        + "-overlay-color: %s;"
                        + "-cards-background: %s;",
                current.applicationBackground(),
                current.panelBackground(),
                current.textColor(),
                current.mutedTextColor(),
                current.buttonBackground(),
                current.buttonText(),
                current.borderColor(),
                current.overlayColor(),
                current.cardsBackground()
        );
    }

    private record Bundle(
            String applicationBackground,
            String panelBackground,
            String textColor,
            String mutedTextColor,
            String buttonBackground,
            String buttonText,
            String borderColor,
            String overlayColor,
            String cardsBackground
    ) {
    }
}