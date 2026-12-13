# EssentialOB

**Minecraft 1.21 – 1.21.x** · Spigot / Paper / Purpur · by **ShadowGamerIND**

EssentialOB is an orbital-strike command suite for server operators **and** a
key-activated VIP layer for normal players. Every command is hidden from players
who have not proven they are allowed to see it.

```
/activate OB-KM-WQ-PL-ZX-TR
```

Typing the key unlocks the **entire command surface for that player only**.
Nobody else is told, nobody else can see the list, and nobody else can use the
commands until they enter the key themselves.

---

## The activation system

| Rule | Behaviour |
|------|-----------|
| **Operators** | Full access, no key required (optional: `activation.requires-key-for-ops`) |
| **Console** | Full access |
| **Normal players** | Nothing at all — no tab-complete, no help entries, no `Unknown command` leaks |
| **After `/activate <key>`** | The whole EssentialOB surface unlocks for that player only |
| **Other players** | Never notified, never see the command list, never see the activation messages |
| **Persistence** | Stored in `plugins/EssentialOB/activated.yml` and survives restarts |
| **Sessions** | Optional re-login requirement per restart (`activation.require-login-each-session`) |

Wrong keys are rejected silently (plus an optional console log that never stores
what the player guessed).

---

## Commands

All commands live behind the gate above.

| Command | Description |
|---------|-------------|
| `/activate <key>` | Unlock EssentialOB for yourself |
| `/essential` | Open the command hub (GUI or text list) |
| `/essential help` | Print every command you can use |
| `/essential status` | Show your access state, activation and session |
| `/essential <strike>` | Receive the matching strike rod |
| `/essential stasis <x> <y> <z>` | Bind a stasis escape point |
| `/essential totem <x> <y> <z>` | Bind a pop-teleports-you totem |
| `/essential fire <strike>` | Cast a strike at your crosshair instead of using a rod |
| `/essential give <player> <strike>` | Hand somebody a rod |
| `/essential setrod <player> <strike>` | Staff-only rod delivery |
| `/essential activate\|deactivate <player>` | Staff-only activation control |
| `/essential reload` | Reload config + activations |
| `/ondeactivate` | Lock EssentialOB again on your own account |
| `/obadmin` | Staff tooling (`activate`, `deactivate`, `list`, `key`, `regions`, `reload`, `unlock`, `lock`) |

### Strike types

| Type | Effect |
|------|--------|
| `nuke` | Ringed orbital barrage with a centre charge |
| `stab` | Instant tunnel down to bedrock |
| `dogs` | A pack of armoured wolves that follow you |
| `chunkeater` | Erase an entire chunk |
| `stasis` | Bound teleport point, consumed on use |
| `wither` | Skull rain that hunts nearby players |
| `totem` | Totem of Undying that teleports you when it pops |

---

## Configuration

```yaml
activation:
  key: "OB-KM-WQ-PL-ZX-TR"      # the hardcoded key
  require-login-each-session: false
  remember: true
  log-failed-attempts: true
  sounds: true
  hide-from-unactivated: true

gui:
  enabled: true

protected-regions: {}            # named cubes where strikes refuse to fire

# protected-regions:
#   spawn:
#     world: world
#     min: [-100, 0, -100]
#     max: [100, 320, 100]

strikes:
  nuke:     { enabled: true }
  stab:     { enabled: true }
  dogs:     { enabled: true }
  chunkeater: { enabled: true }
  stasis:   { enabled: true }
  wither:   { enabled: true }
  totem:    { enabled: true }

rod:
  distance: 100
  throw-rod: true
```

Strike tuning (`nuke.*`, `stab.*`, `dogs.*`, `wither.*`) is unchanged from
OrbitalStrike, so existing worlds keep their settings.

---

## Permissions

| Node | Default | Meaning |
|------|---------|---------|
| `essentialob.use` | op | Use strikes (granting it also counts as staff access) |
| `essentialob.give` | op | Give rods to other players |
| `essentialob.admin` | op | Activation management, reload, protected regions |
| `essentialob.op` | op | Explicit full access |
| `orbital.use` / `orbital.give` | op | Legacy nodes, still honoured |

Operators (`isOp()`) always have access regardless of permissions.

---

## Installation

1. Drop `EssentialOB-2.0.0.jar` into `plugins/`.
2. Set `max-tnt-per-tick` to `1000` in `spigot.yml`.
3. Start the server — `plugins/EssentialOB/config.yml` is generated.
4. Tell the people you want to have access the key: `OB-KM-WQ-PL-ZX-TR`.
5. They run `/activate OB-KM-WQ-PL-ZX-TR` and `/essential` lists everything.

## Notes

- Strikes are private: no broadcasts, no titles, no join messages for anyone but
  the acting player.
- `/obadmin key` lets staff print the key when they need it.
- `/ondeactivate` wipes your own activation.
- Protected regions block strikes before a single TNT is spawned.
