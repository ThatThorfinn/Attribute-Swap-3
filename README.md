# Combat Swap (Fabric, Minecraft 26.2)

Client-side PvP helper.

- **Shield -> Axe**: hit a blocking enemy with a sword / mace / spear and you instantly swap to your axe (disables their shield).
- **Breach swap**: hit an armored enemy with a sword / spear and you swap to your **Breach mace**.
- **Swap back** to your original slot after a configurable delay.
- Config menu (`K`) + keybinds, saved to `config/combatswap.json`.

| Key | Action |
|---|---|
| K | Open menu |
| H | Master on/off |
| J | Shield -> Axe on/off |
| N | Breach swap on/off |
| M | Swap back on/off |

All rebindable in Options > Controls > Combat Swap. Weapons must be on your **hotbar**.

## Build
Needs JDK 25.
```
gradle wrapper      # once, if you want ./gradlew
./gradlew build
```
Jar: `build/libs/combat-swap-1.0.0.jar`. Pushing to GitHub also builds it automatically (Actions > build > artifacts).
