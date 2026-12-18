#!/usr/bin/env sh
# Run once from the project root AFTER copying this zip's contents over the project.
# Removes files replaced by the Kotlin/Compose rewrite (they would break the build or bloat the APK).
set -e
rm -f settings.gradle build.gradle app/build.gradle
J=app/src/main/java/com/fexed/spacecadetpinball
rm -f $J/GameState.java $J/HighScoreHandler.java $J/JNIEntryPoint.java $J/LeaderboardActivity.java \
      $J/LeaderboardAdapter.java $J/LeaderboardElement.java $J/MainActivity.java $J/PrefsHelper.java \
      $J/Settings.java $J/StateHelper.java
R=app/src/main/res
rm -f $R/layout/activity_main.xml $R/layout/activity_settings.xml $R/layout/activity_leaderboard.xml \
      $R/layout/leaderboard_element.xml
rm -f $R/drawable/border.xml $R/drawable/line.xml $R/drawable/line_drawable.xml \
      $R/drawable/thumb.xml $R/drawable/thumb_drawable.xml \
      $R/drawable/chevron_left.xml $R/drawable/chevron_right.xml
rm -rf $R/drawable-night $R/values-night
rm -rf app/src/androidTest/java/com/fexed/spacecadetpinball/HighScoreHandlerTest.java
rmdir $R/layout 2>/dev/null || true
echo "Done. Now run: ./gradlew wrapper --gradle-version 9.9.4 && ./gradlew assembleDebug"
