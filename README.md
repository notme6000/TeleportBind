# Teleport Bind Plugin

A Minecraft Paper plugin for version 1.21.8 that adds craftable teleportation bind items, allowing players to summon each other across the world.

## Features

- **Custom Crafting Recipe**: Create teleport binds using ender pearls and gold ingots
- **Player Binding**: Each bind is uniquely tied to its creator
- **Cross-Player Summoning**: Share binds with other players to let them summon you
- **Enchantment Effects**: Visual glow effect on bind items (configurable)
- **Cooldown System**: Prevent spam usage with customizable cooldowns
- **Permission System**: Fine-grained control over who can craft and use binds
- **Single Use Items**: Binds are consumed after use for balance

## Crafting Recipe

Craft a teleport bind using this pattern in a crafting table:

![Teleport Bind Crafting Recipe](images/crafting.png)

## Usage

1. **Crafting**: Use the recipe above to create a teleport bind
2. **Sharing**: Give the bind to other players
3. **Summoning**: Right-click while holding the bind to summon the creator to your location
4. **Consumption**: The bind is consumed after use

The bind item displays the creator's name and has a distinctive enchanted appearance.

## Installation

1. Download the latest JAR file from the [Releases](../../releases) page
2. Place the JAR file in your server's `plugins/` directory
3. Restart your server
4. Configure the plugin to your liking in `plugins/TeleportBindPlugin/config.yml`

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `teleportbind.craft` | Allows crafting teleport binds | true |
| `teleportbind.use` | Allows using teleport binds | true |
| `teleportbind.bypass` | Bypass cooldowns and restrictions | op |

## Configuration

Default `config.yml`:

```yaml
# Cooldown settings (in seconds)
cooldown:
  enabled: true
  teleport-bind: 300
  global-cooldown: 60

# Recipe settings
recipe:
  enabled: true
  permission-required: true

# Item settings
item:
  display-name: "&dTeleport Bind &7[&6{creator}&7]"
  lore:
    - "&7Right-click to summon &6{creator}"
    - "&7to your location"
    - ""
    - "&eSingle use item"
  enchantment-effect: true
  custom-model-data: 10001

# Message settings
messages:
  no-permission: "&cYou don't have permission to use this!"
  cooldown-active: "&cYou must wait &6{time}&c seconds before using another teleport bind!"
  creator-offline: "&cThe creator of this bind is currently offline!"
  teleport-success: "&aYou have been summoned by &6{player}&a!"
  teleport-summoned: "&aYou have summoned &6{creator}&a to your location!"
  item-received: "&aYou have crafted a Teleport Bind!"
  invalid-item: "&cThis teleport bind is invalid!"
```

## Commands

This plugin doesn't add any chat commands. All functionality is accessed through the crafting recipe and item interactions.

## Building from Source

### Prerequisites

- Java 21 or later
- Maven 3.6+
- Minecraft Paper 1.21.8 server

### Build Steps

1. Clone the repository:
```bash
git clone https://github.com/notme6000/TeleportBindPlugin.git
cd TeleportBindPlugin
```

2. Build the plugin:
```bash
mvn clean package
```

3. The built JAR will be at `target/TeleportBindPlugin-1.0.0.jar`

## Development

### Project Structure

```
TeleportBindPlugin/
├── src/main/java/com/notme6000/teleportbind/
│   ├── TeleportBindPlugin.java      # Main plugin class
│   ├── managers/
│   │   ├── ItemManager.java         # Item creation and management
│   │   └── RecipeManager.java       # Custom recipe handling
│   └── listeners/
│       ├── PlayerInteractListener.java    # Item usage handling
│       └── CraftItemListener.java         # Crafting event handling
├── src/main/resources/
│   ├── plugin.yml                   # Plugin metadata
│   └── config.yml                   # Configuration file
└── pom.xml                         # Maven configuration
```

### API Usage

The plugin uses Paper's persistent data containers to store creator information on items, ensuring compatibility and data persistence.

## Support

- **Issues**: Report bugs or request features on the [GitHub Issues](../../issues) page
- **Compatibility**: Designed for Paper 1.21.8, may work with other 1.21.x versions
- **Updates**: Check the releases page for updates and compatibility information

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.

## Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues for bugs and feature requests.

---

**Note**: This plugin requires a Paper 1.21.8 server. It will not work with CraftBukkit/Spigot or other Minecraft versions without modification.
