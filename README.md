# MANS AI — Safe Edition

Android app prototype for experimental Brawl Stars dodge assistance.

## Included
- Android MediaProjection screen capture.
- Lightweight red/orange projectile-candidate pixel heuristic.
- Safe-mode decision engine that stays still when no candidate threat is found.
- Optional AccessibilityService joystick gesture control.
- Live diagnostics screen.
- GitHub Actions workflow for debug APK builds.

## Get the APK
Open **Actions → Build MANS AI APK → latest successful run → Artifacts → MANS-AI-debug-APK**.

## First launch
1. Install the APK.
2. Open MANS AI and enable its Accessibility Service in Android Settings.
3. Return to MANS AI and start screen capture.
4. Test in training mode first. The default virtual joystick location assumes landscape gameplay and may need calibration for a particular device/game layout.

## Important limitations
This is an experimental prototype, not a reliable game-playing AI. Its current detector uses simple red/orange pixel heuristics; it does not yet track projectile motion across frames, identify the player's exact position, or understand every brawler's attacks. False detections and missed threats are possible. Automatic gestures may conflict with manual controls. Stop the service immediately if it behaves unexpectedly.
