# DeluxeBazaar

A fully configurable bazaar/shop plugin for Spigot, Paper and Folia
servers, inspired by the bazaar found on popular skyblock servers.
Players sell items into orders, buy from existing offers, and view
their progress across categories and items.

## Features

- Buy / sell flow with order books per item
- Category and item GUIs, fully configurable
- Player limits, taxes and per-item caps
- Folia support
- Vault economy support, with optional alternative economies
  (CoinsEngine, RoyaleEconomy, PlayerPoints, TokenManager, EcoBits, etc.)
- PlaceholderAPI support
- HeadDatabase, MMOItems, ExecutableItems, EcoItems, libreforge / eco
  item support
- Optional Redis sync via DeluxeBazaarRedis

## Requirements

- Spigot / Paper / Folia (api-version 1.13, built against the 26.x API; runs on 1.8 - 26.x)
- Java 17 or newer
- Optional integrations (soft dependencies): Vault, CoinsEngine,
  HeadDatabase, ProtocolLib, RoyaleEconomy, PlaceholderAPI, PlayerPoints,
  TokenManager, Lands, EcoBits, ExecutableItems, MMOItems, EcoItems,
  libreforge, eco, DeluxeBazaarRedis, EdPrison, CMI

## Commands

- `/bazaar` (aliases: `/deluxebazaar`, `/bz`, `/bzr`) — open the bazaar
- `/bazaaradmin` (aliases: `/deluxebazaaradmin`, `/bzadmin`, `/bzradmin`) — admin tools

## Installation

1. Drop `DeluxeBazaar.jar` into your server's `plugins/` folder.
2. Start the server once to generate the default configuration.
3. Edit the files in `plugins/DeluxeBazaar/`, then reload or restart.

## Configuration

The plugin generates a set of YAML files under `plugins/DeluxeBazaar/`
covering category and item definitions, GUI layouts, messages, economy
settings and integration toggles. Most behavior — item lists, prices,
limits, GUI titles, sounds — is driven from these files.

## Building

Requires JDK 21+ (the build emits Java 17 bytecode):

```bash
./gradlew build
```

The shaded plugin jar is written to
`build/libs/DeluxeBazaar-10.6.jar` (NBT-API, AnvilGUI, SignGUI and
exp4j are bundled and relocated under `me.sedattr.deluxebazaar.*`).
GitHub Actions (`.github/workflows/build.yml`) builds the same way on
every push / pull request and attaches the jar as a workflow artifact;
pushing a `v*` tag also publishes it on a GitHub Release.

All soft-dependency APIs are resolved from public Maven repositories.
The only exception is RoyaleEconomy, which publishes no Maven artifact:
minimal compile-time stubs live in `api-stubs/` and are never packaged
into the jar (the real classes come from the RoyaleEconomy plugin at
runtime). Dropping jars into a local `libraries/` folder is no longer
needed or read by the build.

## License

See `LICENSE`.
