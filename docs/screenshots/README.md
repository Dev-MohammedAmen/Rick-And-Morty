# Screenshots

Rendered on the JVM by `ScreenshotGenerator` (Robolectric + Roborazzi), no device needed:

```bash
./gradlew :app:testDebugUnitTest --tests "*ScreenshotGenerator" -Pscreenshots
```

Each `*-dark.png` / `*-light.png` pair is one screen in both themes. Portals appear
in their canvas version here; Android 13+ devices draw the smoother shader version. The `.jpeg` files are device
captures of the previous design. `portal-logo.svg` is the brand mark in the root README header.

`tour.gif` and `device-*.png` were captured on a real phone, with the system bars cropped off.
