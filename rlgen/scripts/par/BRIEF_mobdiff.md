# Brief for the mob-difficulty agents (read fully)

Two agents port RLCraft 2.9.3's mob-difficulty mods to NeoForge 1.21.1 for one player (NukeClips), personal use only. Already in this
repo (mod `rlgen/`; read `CLAUDE.md` and `AUDIT.md` at the repo root): world gen, Ice and Fire 1.7.1, Lycanites 2.0.8.9, Simple Difficulty,
First Aid, No Tree Punching, Spartan Weaponry/Shields/Fire, RLCombat, Elenai Dodge, ShieldBreak, each as its own mod with its 1.12 id and
packages (see e.g. `rlgen/src/main/java/com/github/alexthe666/iceandfire` for how ports are done).

## THE rule (the user insists on it)
Port the OLD 1.12 code and behaviour with RLCraft's config values ($S/pack/x/overrides/config; scripts in $S/pack/x/overrides/scripts,
e.g. LootTweaker_Champions.zs). Never copy behaviour, numbers, models or assets from modern versions of these mods. Use 1.21 code only for
how to call the 1.21 API. Keep 1.12 quirks. These mods act on every mob, including the ported Ice and Fire and Lycanites mobs (entity ids
`iceandfire:*` and `lycanitesmobs:*` are the same as in 1.12, so the config blacklists/whitelists apply 1:1).

## Setup
- `git reset --hard origin/claude/sweet-cannon-iqmaol` first (must contain 25dba975 "v0.13.0").
- Each mod is its own NeoForge mod in the same jar with its ORIGINAL id: own `@Mod` class, own `[[mods]]` entry in neoforge.mods.toml,
  own DeferredRegisters, 1.12 package/class names kept (whatever the decompiled jars use). Only ADD lines to shared files.
- 1.12 capabilities become 1.21 data attachments; 1.12 Forge events map to NeoForge events.

## Who does what (branches)
- `mobdiff/scaling`: Scaling Health 1.3.42 (`scalinghealth`, plus the parts of SilentLib 3.0.14 it uses, as mod `silentlib` or folded
  into scalinghealth if tiny) and Bloodmoon 1.5.3 (`bloodmoon`).
- `mobdiff/elites`: Infernal Mobs (`infernalmobs`) and Champions 1.0.11 (`champions`).
Push at least every 20-30 minutes (`git push -u origin HEAD:<branch>`). Usage limits or a container restart can stop you at any moment;
unpushed work can be lost.

## Shared resources (read-only, outside your worktree)
S=/tmp/claude-0/s/768144825375/scratchpad ; P=$S/par
- Decompiled with MCP names + assets: $S/dec/<jar name without .jar> (jars in $S/jars). When decompiled
  code looks wrong, check the bytecode with `javap -c -p` (decompilers make mistakes). Other RLCraft jars: $S/pack/names.tsv (projectID,
  fileID, file); download via the CurseForge api/v1/mods/<p>/files/<f>/download redirect, decompile with $S/tools/vineflower.jar, then
  `python3 $S/scripts/srg2mcp.py $S/mc/stable <dir>`.
- 1.12.2 vanilla source (MCP names): $S/mc/src. 1.21.1 + NeoForge source: $S/mcsrc. RLCraft pack: $S/pack/x (configs in overrides/config,
  scripts in overrides/scripts).
- Region tools: `python3 $P/area.py $P <run>/world/region x0 y0 z0 x1 y1 z1`, $P/readmca.py.

## Machine rules
- Build ONLY with `$P/build.sh <your worktree>/rlgen [gradle args]`. Never call ./gradlew directly.
- Dedicated server tests ONLY with `$P/withserver.sh <your worktree>/rlgen <log> <test script> [seed]` (machine-wide lock, one server or
  client at a time; keep sessions under ~10 min; RCON via `python3 $P/rcon.py "cmd" ...`).
- Client tests: `$P/withclient.sh <your worktree>/rlgen <log> <world dir> <out prefix> [secs] [shots]` (real client on a virtual
  screen joined into a copy of <world dir>, e.g. <worktree>/rlgen/run/world made by withserver.sh, with a datapack whose
  #minecraft:tick function sets up the scene once a player exists, guarded by a scoreboard flag). Game window 854x480 in the middle of
  the 1280x720 screenshot. Look at the PNGs with the Read tool.
- Never start servers/clients any other way, never kill java/gradle/Xvfb processes you did not start through these scripts.
- Commit often, messages ending with exactly:
    Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>
    Claude-Session: https://claude.ai/code/session_01UGB4AErBBhcoyLTW3XR5EJ
  Do not bump the version, do not edit CLAUDE.md/AUDIT.md. No model names in commits or code. Style: 3-space indent; comments cite the
  1.12 class being ported.

## Report (short, at the end)
What is ported and how faithful (anything approximate or missing), how you tested (server results, screenshots you looked at), stubs
left, branch and last pushed commit.
