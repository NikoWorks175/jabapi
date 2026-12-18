# Just Another Boring API

A developer-friendly API for Minecraft Java mods using Fabric.

## Current target

- Minecraft 26.4.1
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.169.5+26.4.1

## Features

- Simplified mod initialization.
- Per-mod context.
- Identifier creation.
- Item registration.
- Block registration.
- Block and BlockItem registration.
- Player join events.
- Player leave events.
- Server tick events.

## Example

```java
package example;

import dev.jabapi.JabContext;
import dev.jabapi.JabMod;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ExampleMod implements JabMod {

    @Override
    public String modId() {
        return "examplemod";
    }

    @Override
    public void initialize(JabContext mod) {

        mod.logger().info("Example mod started.");

        mod.registries().item("ruby", Item::new);

        var rubyBlock = mod.registries().blockWithItem(
            "ruby_block",
            properties -> new Block(
                properties.strength(3.0F, 6.0F)
            )
        );

        mod.events().onPlayerJoin((player, server) -> {
            player.sendSystemMessage(
                Component.literal("Welcome to the server!")
            );
        });

        mod.events().onPlayerLeave((player, server) -> {
            mod.logger().info(
                "{} left the server.",
                player.getName().getString()
            );
        });

        mod.events().onServerTick(server -> {
            // Runs at the end of each server tick.
        });
    }
}
```

The example mod must declare `ExampleMod` as its main Fabric entrypoint in its own `fabric.mod.json`.

## Development

Build:

```bash
./gradlew clean build
```

Publish to the local Maven repository:

```bash
./gradlew publishToMavenLocal
```

The generated artifacts are available under `build/libs`.

## Maven coordinates

- Group: `dev.jabapi`
- Artifact: `jabapi`
- Version: `0.1.0`

The public Maven Central namespace must be verified before the first remote publication.
