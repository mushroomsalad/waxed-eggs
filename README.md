# Waxed Eggs

Preserve turtle and sniffer eggs as decorations with honeycomb. Wax placed eggs or craft an ordinary egg with one honeycomb. Waxed eggs never hatch; waxed turtle eggs cannot be trampled. Use an axe on a placed waxed egg to remove wax and resume hatching.

Waxed eggs keep their appearance; they have separate item/block names, retain hatch stage while placed, and preserve turtle cluster count during waxing/scraping. Normal egg mechanics remain unchanged. Harvest waxed turtle eggs with Silk Touch, as with vanilla turtle eggs. Waxed sniffer eggs drop normally.

For the Minecraft 26.4.1 build, see the [fabric-26.4.1 branch](https://github.com/mushroomsalad/waxed-eggs/tree/fabric-26.4.1).

## Installation

- Minecraft 26.3
- Fabric Loader 0.20.1+
- Version-matched Fabric API
- Java 25

Install on both client and server for multiplayer; multiplayer has not been verified. This is a beta; back up worlds before installing or removing it.

## Building

Install JDK 25, Python 3, bash and zip tools. Run `python3 deps.py`, then `JAVA_HOME=/path/to/jdk25 bash build.sh`. Build scripts download official game and loader dependencies and verify known checksums. No Minecraft game binaries are included.

Run `JAVA_HOME=/path/to/jdk25 bash test.sh` to repeat the isolated tests. The GameTest harness uses only the exact version-matched Fabric resource loader, creative tab and API base modules. The full Fabric API is required for normal play.

## License

[MIT](LICENSE). See [NOTICE](NOTICE) for game-asset boundaries.
