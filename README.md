# CrynaTags 1.0.0

Paper plugin source project. Build with JDK 25 + Maven:

```bash
mvn -U clean package
```

Output: `target/CrynaTags-1.0.0.jar`

## Runtime dependencies
- Paper server
- LuckPerms (optional; use permission nodes / `settings.require-tag-permission`)
- PlaceholderAPI (optional; enables `%crynatags_tag%`, `%crynatags_tag_id%`, `%crynatags_tag_<player>%`)
- PacketEvents (optional dependency recognized at startup; no packet manipulation is required for scoreboard suffix tags)

## Commands
- `/crynatags create <id> <MiniMessage>`
- `/crynatags delete <id>`
- `/crynatags set <player> <id>`
- `/crynatags apply <player> <id>`
- `/crynatags remove <player>`
- `/crynatags list`
- `/crynatags reload`
- `/tags` and `/tags apply <id>`

Tag text is MiniMessage. Tags are stored in `config.yml`; player assignments are stored in `players.yml`.

## Compatibility notes
The project compiles against the Paper 1.21.5 API and targets Java 21 bytecode while being buildable with JDK 25. This avoids Java 25 bytecode preventing startup on Java 21 servers. Newer Paper releases may run it, but every listed server build must be tested before claiming full compatibility. PacketEvents is declared as an optional integration dependency; actual tag display is handled through Bukkit/Paper scoreboard teams, not custom packets.
