# ![CMH Enchanted Book Piles](docs/images/title.png)

A small client-side Fabric mod for Minecraft 1.20.1. Enchanted books placed with Supplementaries, or stored in a chiseled bookshelf, show their enchantment: each one has its own drawn book, and the chiseled bookshelf shows its colours. Guide books and other books from the supported mods get their own pile too.

- Requires Fabric Loader 0.15+, Fabric API and Supplementaries.
- With [Easy Magic](https://modrinth.com/mod/easy-magic) installed, chiseled bookshelf contents reach the client too.
- Made for Create Me a Home, but it works in any pack that has these mods.

## Supported mods

- **Supplementaries**: enchanted books in book piles use the matching models. A book with several enchantments shows its highest one (on a tie, the first on the book).
- **Easy Magic**: optionally synchronizes chiseled bookshelf contents to the client.
- **Enchantments**: 103 books, for the vanilla enchantments (and Lunge) and those of Alex's Caves, Better Archeology, Clutter, Create, Deeper and Darker, Farmer's Delight, Supplementaries and Things. Unlisted enchantments fall back to the original appearance.
- **Other books**: piles for the writable, written and knowledge books, the five Stellarity tomes, and the guide books of Aether, Alex's Caves, Aquamirae, Camerapture, Clutter, Hexalia, Lavender, Patchouli and Things. Supplementaries and the chiseled bookshelf only take a book in `#supplementaries:placeable_books` and `#minecraft:bookshelf_books`; Create Me a Home adds these books to both tags.

To add a book from another mod, see [Adding a book](docs/adding-a-book.md).

The style is inspired by [Even Better Enchants](https://modrinth.com/resourcepack/even-better-enchants) by Mythitorium and [Better Enchant Books](https://www.planetminecraft.com/texture-pack/yomny-pack-better-enchanted-book/) by Yomna; no texture or symbol from them is used, and neither pack is required.

## Works well with

- **Easy Magic** ([Modrinth](https://modrinth.com/mod/easy-magic), [GitHub](https://github.com/Fuzss/easymagic)): for chiseled bookshelves on servers: it sends their contents to the client, so their colours show.
- **Bibliophilia | Enchanted Books** ([Modrinth](https://modrinth.com/resourcepack/bibliophilia)): for the item icons of [Alex's Caves Continued](https://modrinth.com/mod/alexs-caves-continued), [Create Fabric](https://modrinth.com/mod/create-fabric), [Deeper and Darker](https://modrinth.com/mod/deeperdarker), [Farmer's Delight Refabricated](https://modrinth.com/mod/farmers-delight-refabricated) and [102 more](docs/compatibility.md#bibliophilia). It needs a CIT mod.
- **Even Better Enchants** ([Modrinth](https://modrinth.com/resourcepack/even-better-enchants)): for the item icons of Minecraft's enchanted books, in the style these piles follow. It needs a CIT mod.
- **Even Better Enchanted Books – Hold My Enchanted Book Items** ([Modrinth](https://modrinth.com/resourcepack/even-better-enchanted-books)): for the item icons of Minecraft's enchanted books, by the author of Better Enchant Books, which inspired these piles. It needs a CIT mod.

## Building

Requires Java 17.

```
./gradlew build
```

The jar is written to `build/libs/`.

## Textures

The pile textures and `book_colors.json` are drawn by Python scripts, pixel by pixel from code, on the UV layout of Supplementaries' enchanted book model (nothing is copied from Supplementaries). The scripts are kept with Create Me a Home's internal files. The chiseled bookshelf overlays are unchanged since 1.0.0 and were painted by `gen_textures.py`, in this repository's history.

## AI notice

Across Create Me a Home, AI assistants were first used only for automation: the build, release and test scripts, and the checks run before each release. Their role has since grown to speed up development.

This project is written with AI coding assistants, mainly Claude (Anthropic): the Java code, the build, release and test scripts, and the text of this README and of the Modrinth page.

It stays human-curated: Peyrlac decides what is made and how it looks, tests every change in game and validates it before release. The design and the artistic direction are Peyrlac's.

No image-generation AI is used: the book textures are drawn by scripts written with the assistant, following Peyrlac's art direction and validated by Peyrlac.

## License

GNU GPL v3, see [LICENSE](LICENSE), with additional terms in [NOTICE](NOTICE): forks must keep the credit and a link to the original, be marked as modified, and never be presented as someone else's work. Made by Peyrlac for the [Create Me a Home](https://modrinth.com/modpack/create-me-a-home) modpack.
