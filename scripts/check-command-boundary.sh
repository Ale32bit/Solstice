#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

source_root="src/main/java/me/alexdevs/solstice"

# Add each command migrated to the thin-command contract here.
files=(
  "modules/note/commands/NotesCommand.java"
  "modules/home/commands/HomeCommand.java"
  "modules/home/commands/HomeOtherCommand.java"
  "modules/home/commands/SetHomeCommand.java"
  "modules/home/commands/DeleteHomeCommand.java"
  "modules/home/commands/HomesCommand.java"
  "modules/feed/commands/FeedCommand.java"
  "modules/heal/commands/HealCommand.java"
  "modules/trash/commands/TrashCommand.java"
  "modules/broadcast/commands/BroadcastCommand.java"
  "modules/broadcast/commands/PlainBroadcastCommand.java"
  "modules/mute/commands/MuteCommand.java"
  "modules/mute/commands/UnmuteCommand.java"
  "modules/ignore/commands/IgnoreCommand.java"
  "modules/ignore/commands/IgnoreListCommand.java"
  "modules/powertool/commands/PowerToolCommand.java"
  "modules/warp/commands/WarpCommand.java"
  "modules/warp/commands/SetWarpCommand.java"
  "modules/warp/commands/DeleteWarpCommand.java"
  "modules/warp/commands/WarpsCommand.java"
  "modules/mail/commands/MailCommand.java"
  "modules/jail/commands/JailCommand.java"
  "modules/jail/commands/JailsCommand.java"
  "modules/jail/commands/UnjailCommand.java"
  "modules/kit/commands/KitCommand.java"
  "modules/ban/commands/BanCommand.java"
  "modules/ban/commands/TempBanCommand.java"
  "modules/ban/commands/UnbanCommand.java"
  "modules/afk/commands/ActiveTimeCommand.java"
  "modules/notifications/commands/NotificationsCommand.java"
  "modules/cooldown/commands/CooldownCommand.java"
  "modules/fly/commands/FlyCommand.java"
  "modules/god/commands/GodCommand.java"
  "modules/extinguish/commands/ExtinguishCommand.java"
  "modules/ignite/commands/IgniteCommand.java"
  "modules/suicide/commands/SuicideCommand.java"
  "modules/miscellaneous/commands/SpeedCommand.java"
  "modules/miscellaneous/commands/NudgeCommand.java"
  "modules/miscellaneous/commands/TopCommand.java"
  "modules/smite/commands/SmiteCommand.java"
  "modules/item/commands/MoreCommand.java"
  "modules/item/commands/RepairCommand.java"
  "modules/item/commands/ItemNameCommand.java"
  "modules/item/commands/ItemLoreCommand.java"
  "modules/hat/commands/HatCommand.java"
  "modules/skull/commands/SkullCommand.java"
  "modules/enderchest/commands/EnderChestCommand.java"
  "modules/inventorySee/commands/InventorySeeCommand.java"
  "modules/utilities/commands/AnvilCommand.java"
  "modules/utilities/commands/CartographyCommand.java"
  "modules/utilities/commands/GrindstoneCommand.java"
  "modules/utilities/commands/LoomCommand.java"
  "modules/utilities/commands/SmithingCommand.java"
  "modules/utilities/commands/StonecutterCommand.java"
  "modules/utilities/commands/WorkbenchCommand.java"
  "modules/kit/commands/KitsCommand.java"
  "modules/back/commands/BackCommand.java"
  "modules/spawn/commands/FirstSpawnCommand.java"
  "modules/spawn/commands/SetFirstSpawnCommand.java"
  "modules/spawn/commands/SetSpawnCommand.java"
  "modules/teleportHere/commands/TeleportHereCommand.java"
  "modules/teleportOffline/commands/TeleportOfflineCommand.java"
  "modules/teleportPosition/commands/TeleportPositionCommand.java"
  "modules/rtp/commands/RTPCommand.java"
  "modules/experiments/commands/SafeTeleportCommand.java"
  "modules/experiments/commands/KittyCannonCommand.java"
  "modules/experiments/commands/RocketCommand.java"
  "modules/helpOp/commands/HelpOpCommand.java"
  "modules/kick/commands/KickCommand.java"
)

patterns=(
  ".teleport("
  ".teleportTo("
  ".safeTeleport("
  ".setHealth("
  ".setFoodLevel("
  ".setSaturation("
  ".clearFire("
  ".setRemainingFireTicks("
  ".getInventory("
  ".openMenu("
  "new SimpleMenuProvider("
  "new SimpleGui("
  ".broadcastSystemMessage("
  ".connection.disconnect("
  ".getBans("
  ".kill("
  ".setDeltaMovement("
  ".addEffect("
  ".removeEffect("
  "playerData().saveAll("
)

failures=()

for relative in "${files[@]}"; do
  file="$source_root/$relative"
  if [[ ! -f "$file" ]]; then
    failures+=("Missing migrated command: $file")
    continue
  fi

  for pattern in "${patterns[@]}"; do
    matches=$(grep -F -n -- "$pattern" "$file" | grep -v 'module\.' || true)
    if [[ -n "$matches" ]]; then
      failures+=("$file: forbidden '$pattern'")
      while IFS= read -r match; do
        failures+=("  $match")
      done <<< "$matches"
    fi
  done
done

if (( ${#failures[@]} > 0 )); then
  printf 'Command boundary violations:\n' >&2
  printf '%s\n' "${failures[@]}" >&2
  exit 1
fi

echo "Command boundary check passed for ${#files[@]} migrated command(s)."
