# Adding a book from another mod

This guide gives a book from another mod its own look in Supplementaries book piles and in the chiseled bookshelf. It covers enchanted books with a mod's enchantments, and other books such as guide books.

The examples use a made-up mod, `examplemod`, with an enchantment `examplemod:frostbite` and a guide book `examplemod:field_guide`.

![Guide books from other mods, each shown as a pile of three and in a chiseled bookshelf](images/1.1.0/other-books.png)

## How the mod finds a book's look

The mod gives every book a **name**, then looks for files with that name.

- **Enchanted book**: the name comes from its enchantment. A vanilla enchantment uses its path: `sharpness`. A mod's enchantment uses its namespace and path: `examplemod/frostbite`.
- **Several enchantments**: the highest level wins. On a tie, the first enchantment on the book wins. Enchantments that are not registered in the game are skipped.
- **Any other book**: the name comes from `book_items.json`. The mod tries `<item id>#<CustomModelData>` first, then the plain item id. An item that is not listed keeps its usual look.

With that name, the mod reads these files, all under `assets/cmh_book_piles/`:

| File | Used for | If it is missing |
|---|---|---|
| `models/block/book_pile/<name>.json` | the book in a Supplementaries pile | Supplementaries draws its own book |
| `book_colors.json`, key `<name>` | the book in a chiseled bookshelf | the shelf keeps its vanilla look |

The mod never falls back to a book's second enchantment. If the winning enchantment has no model, Supplementaries draws its own book.

## The files

### 1. Texture

- A PNG of 32×16 pixels.
- Path: `assets/cmh_book_piles/textures/block/book_pile/<name>.png`, for example `.../book_pile/examplemod/frostbite.png`.
- It uses the UV layout of Supplementaries' enchanted book model. Start from a texture of this repository, such as [written_book.png](../src/main/resources/assets/cmh_book_piles/textures/block/book_pile/written_book.png), and keep its layout.

### 2. Model

Path: `assets/cmh_book_piles/models/block/book_pile/examplemod/frostbite.json`

```json
{
  "parent": "supplementaries:block/books/book_enchanted",
  "textures": {
    "0": "cmh_book_piles:block/book_pile/examplemod/frostbite",
    "particle": "cmh_book_piles:block/book_pile/examplemod/frostbite"
  }
}
```

Only the two texture paths change from one book to the next.

### 3. Shelf colours

In `assets/cmh_book_piles/book_colors.json`:

```json
{
  "examplemod/frostbite": ["#3a5a8c", "#d8f0ff"]
}
```

The two colours are `#rrggbb` values: the cover first, then the accent. On the chiseled bookshelf, the cover colour fills the book and the accent colours its band.

Vanilla does not send a shelf's contents to clients. Books on shelves need [Easy Magic](https://modrinth.com/mod/easy-magic) installed; without it, shelves keep their vanilla look.

### 4. Books that are not enchanted books

In `assets/cmh_book_piles/book_items.json`, map the item id to a book name:

```json
{
  "examplemod:field_guide": "examplemod/field_guide",
  "minecraft:written_book#90000": "examplemod/cursed_diary"
}
```

The second line shows the `CustomModelData` form: written books with `CustomModelData` 90000 get their own look, and other written books keep theirs. The book name is up to you; this repository uses `<namespace>/<item path>`.

Then add a texture, a model and colours for that name, as in steps 1 to 3.

### 5. Tags

Supplementaries only places books in `#supplementaries:placeable_books`. The chiseled bookshelf only takes books in `#minecraft:bookshelf_books`. Enchanted books are placeable already. For any other book, add the item to both tags in a data pack, on the server:

- `data/supplementaries/tags/items/placeable_books.json`
- `data/minecraft/tags/items/bookshelf_books.json`

```json
{
  "values": [
    {"id": "examplemod:field_guide", "required": false}
  ]
}
```

`"required": false` keeps the tag loading when the other mod is not installed.

## Two ways to ship it

### In a resource pack

You don't need to rebuild the mod. It reads these files from every resource pack:

- Models and textures under `assets/cmh_book_piles/` are found in any pack.
- `book_colors.json` and `book_items.json` are merged across packs, so your pack only needs your own entries. When two packs set the same key, the higher pack wins.
- A broken JSON file is skipped, with a warning in the log. The other files still load.

```
my-book-pack/
  pack.mcmeta                  (pack_format 15 for Minecraft 1.20.1)
  assets/cmh_book_piles/
    book_colors.json
    book_items.json
    models/block/book_pile/examplemod/frostbite.json
    textures/block/book_pile/examplemod/frostbite.png
```

Press F3+T in game to reload the resource packs and see your changes.

### In this repository

Put the same files under `src/main/resources/assets/cmh_book_piles/`. Then:

1. Add the mod to "Supported mods" in the [README](../README.md).
2. Add it to `modrinth-dependencies.json` as an `optional` dependency, with its Modrinth project id.
3. Add a line to `CHANGELOG.md`.
4. Build with `./gradlew build`.

## Check in game

- Place three books as a pile: each one shows your texture.
- Put a book in a chiseled bookshelf, with Easy Magic installed: it shows your colours.
- For an enchanted book, also try one with two enchantments, to see which one wins.
