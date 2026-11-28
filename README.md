# CMH Enchanted Book Piles

A small client-side Fabric mod for Minecraft 1.20.1. Enchanted books placed with Supplementaries, or stored in a chiseled bookshelf, show the colours of their enchantment, in the style of [Even Better Enchants](https://modrinth.com/resourcepack/even-better-enchants).

- Requires Fabric Loader 0.15+, Fabric API and Supplementaries.
- With [Easy Magic](https://modrinth.com/mod/easy-magic) installed, chiseled bookshelf contents reach the client too.
- Made for Create Me a Home, but it works in any pack that has these mods.

## Supported mods

- **Supplementaries**: enchanted books in book piles use the matching models.
- **Easy Magic**: optionally synchronizes chiseled bookshelf contents to the client.
- **Enchantment colours**: the included models and colours cover vanilla enchantments and selected enchantments from Better Archeology, Clutter, Create, Deeper and Darker, Farmer's Delight, Obscure API, Supplementaries, and Things. Unlisted enchantments fall back to the original appearance.

The appearance is inspired by Even Better Enchants; that resource pack is not required.

## Building

Requires Java 17.

```
./gradlew build
```

The jar is written to `build/libs/`.

## Textures

`gen_textures.py` paints the placed-book textures, the chiseled bookshelf overlays and `book_colors.json`. It samples the cover and accent colours of each enchanted book item texture; nothing is copied from Supplementaries. It needs Python 3 with Pillow:

```
python gen_textures.py <pack>/kubejs/assets/cmh/textures/item/enchanted_book
```

## AI notice

AI assistants help with the automation of this project: build, release, test and maintenance scripts, and the checks run before each release. They work under Peyrlac's direction: Peyrlac decides what is made, tests it and validates every change before it is released. The design and the artistic direction are Peyrlac's. No image-generation AI is used: the book textures are made by `gen_textures.py` from colours sampled from existing textures.

## License

GNU GPL v3, see [LICENSE](LICENSE), with additional terms in [NOTICE](NOTICE): forks must keep the credit and a link to the original, be marked as modified, and never be presented as someone else's work. Made by Peyrlac for the [Create Me a Home](https://modrinth.com/modpack/create-me-a-home) modpack.
