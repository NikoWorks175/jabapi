# jabapi

A developer-friendly Java API for Minecraft mods using Fabric.

jabapi provides small, explicit helpers for common mod tasks. It keeps Minecraft and Fabric types available, rather than replacing them with a separate abstraction.

## Supported environment

- Minecraft 26.4.1
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.169.5+26.4.1

## Add jabapi to a mod

Add Maven Central and the dependency to your build.gradle:

~~~groovy
repositories {
    mavenCentral()
}

dependencies {
    modImplementation "io.github.nikoworks175:jabapi:0.1.0"
}
~~~

Declare jabapi as a dependency in the mod's fabric.mod.json:

~~~json
{
    "depends": {
        "jabapi": ">=0.1.0"
    }
}
~~~

Keep the normal Fabric Loader, Fabric API, and Minecraft dependencies required by your project.

## Initialize a mod

Implement JabMod and provide the mod ID. jabapi creates a context for that mod and passes it to initialize.

~~~java
package example;

import dev.jabapi.JabContext;
import dev.jabapi.JabMod;

public final class ExampleMod implements JabMod {

    @Override
    public String modId() {
        return "examplemod";
    }

    @Override
    public void initialize(JabContext mod) {
        mod.logger().info("Example mod started.");
    }
}
~~~

Declare ExampleMod as the main Fabric entrypoint in the mod's fabric.mod.json.

## Register items

The item factory receives an Item.Properties instance with the registry ID already assigned.

~~~java
import net.minecraft.world.item.Item;

mod.registries().item(
    "ruby",
    properties -> new Item(properties.stacksTo(16))
);
~~~

Custom item classes can use the same method:

~~~java
mod.registries().item(
    "ruby_tool",
    RubyToolItem::new
);
~~~

## Register blocks

Use block when the block should not have a corresponding inventory item:

~~~java
import net.minecraft.world.level.block.Block;

mod.registries().block(
    "ruby_ore",
    properties -> new Block(properties.strength(3.0F, 6.0F))
);
~~~

Use blockWithItem when the block should also be obtainable as an item:

~~~java
var rubyBlock = mod.registries().blockWithItem(
    "ruby_block",
    properties -> new Block(properties.strength(3.0F, 6.0F))
);
~~~

The returned value exposes both instances:

~~~java
rubyBlock.block();
rubyBlock.item();
~~~

### Customize the block item

The overload with an item factory is useful when the block needs a custom BlockItem class or different item properties. jabapi assigns the item registry ID before passing the properties to the factory.

~~~java
import net.minecraft.world.item.BlockItem;

var rubyBlock = mod.registries().blockWithItem(
    "ruby_block",
    properties -> new Block(properties.strength(3.0F, 6.0F)),
    (block, itemProperties) -> new BlockItem(
        block,
        itemProperties.stacksTo(16).useBlockDescriptionPrefix()
    )
);
~~~

## Events

Register callbacks from the mod's initialize method.

~~~java
import net.minecraft.network.chat.Component;

mod.events().onPlayerJoin((player, server) -> {
    player.sendSystemMessage(
        Component.literal("Welcome to the server!")
    );
});

mod.events().onPlayerLeave((player, server) -> {
    mod.logger().info("{} left the server.", player.getName().getString());
});

mod.events().onServerTick(server -> {
    // Runs at the end of each server tick.
});
~~~

Server lifecycle callbacks are also available:

~~~java
mod.events().onServerStarting(server -> {
    // Startup has begun; the server is not fully ready yet.
});

mod.events().onServerStarted(server -> {
    // The server has started and its worlds are available.
});

mod.events().onServerStopping(server -> {
    // The server is shutting down.
});

mod.events().onServerStopped(server -> {
    // The server has stopped.
});
~~~

## Configuration

Create a typed JSON configuration for the current mod:

~~~java
public final class ExampleConfig {
    public boolean showJoinMessage = true;
    public int startingCoins = 0;
}
~~~

Load it during initialization:

~~~java
import dev.jabapi.config.JabConfig;

JabConfig<ExampleConfig> config = mod.configs().load(
    "general",
    ExampleConfig.class,
    ExampleConfig::new
);
~~~

The file is stored at `config/<modid>/general.json`. The file is created from the default values when it does not exist.

Read and update values through the configuration object, then save explicitly:

~~~java
if (config.get().showJoinMessage) {
    // Send the welcome message.
}

config.get().startingCoins = 100;
config.save();
~~~

Use `reload()` to read the file again after an external change. Invalid JSON raises `JabConfigException`; jabapi does not silently replace a broken file with defaults.

## Development

Build the library:

~~~bash
./gradlew clean build
~~~

Publish to the local Maven repository:

~~~bash
./gradlew publishToMavenLocal
~~~

Generated artifacts are available under build/libs.

## Maven coordinates

~~~text
io.github.nikoworks175:jabapi:0.1.0
~~~

The published artifact is available from Maven Central.
