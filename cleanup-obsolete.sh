#!/usr/bin/env sh
# Run once from the app/ module folder AFTER unzipping over it.
# Removes files that were moved or replaced; leaving them would cause "redeclaration" errors.
set -e
rm -f src/main/java/com/fexed/spacecadetpinball/di/AppModule.kt
rm -f src/main/java/com/fexed/spacecadetpinball/domain/GameKey.kt
rm -f src/main/java/com/fexed/spacecadetpinball/domain/PostHighScoreUseCase.kt
rm -f src/main/java/com/fexed/spacecadetpinball/domain/UploadScoreUseCase.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/base/ArcadeKit.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/game/CabinetControls.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/game/PinballFrame.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/game/model/AudioState.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/game/model/PlungerSheet.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/leaderboard/model/RankedPlayer.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/settings/model/UpdateState.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/theme/PinballColors.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/util/DrawExtensions.kt
rm -f src/main/java/com/fexed/spacecadetpinball/ui/util/ModifierExtensions.kt
rmdir src/main/java/com/fexed/spacecadetpinball/ui/leaderboard/model src/main/java/com/fexed/spacecadetpinball/ui/settings/model 2>/dev/null || true
echo "Done. Now: ./gradlew assembleDebug"
