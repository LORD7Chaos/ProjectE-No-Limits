# ProjectE No Limits

**Requires:** ProjectE, MixinBooter. **Optional:** ProjectEX (its part of the mod is only activated when ProjectEX is installed).

Removes the 9.22 quintillion (`Long.MAX_VALUE`) cap on a player's EMC in ProjectE + ProjectEX (1.12.2).

## How it works
ProjectE stores a player's EMC as a `long`, so the cap cannot be raised by changing a constant.
This mod keeps the `long` "wallet" and adds a `BigInteger` **reserve** on top of it:

* total EMC = wallet + reserve; reserve > 0 only while the wallet is full (`Long.MAX_VALUE`)
* anything that does not fit into the wallet goes to the reserve instead of being deleted
* whenever EMC is spent the wallet is refilled from the reserve, so all original checks keep working
* the reserve is saved in the player NBT (`pnl_reserve`), copied to ProjectEX's offline provider,
  and synced to the client

Hooked: Transmutation Tablet (burn / transmute), Klein-star handling, ProjectEX Tablets, EMC Links,
Energy Links, Power Flowers, offline EMC. Practically unlimited (limited only by memory).

## Display
No extra texts or overlays: the **original** EMC texts show the real total.
When the wallet is full and a reserve exists, the original formatters print the total instead of 9.22E:

* ProjectEX `EMCFormat` - Stone/Arcane tables, EMC Link, HUD line, ProjectE tooltips (compact `123.46R`, full digits with Shift)
* ProjectE `TransmutationEMCFormatter` - the number on the Transmutation Tablet ("1.5 Sextillion")
* ProjectEX HUD "+X/s" rate is recalculated from the real total

Suffixes continue past ProjectEX's `Y`: `R` (1e27), `Q` (1e30), then `1.23e45`.

## Items worth more than a long
ProjectE only knows long values. Values above 9.22 quintillion are stored by this mod
(`config/projecte_no_limits_big_items.json`, synced to clients) and used for the exact price everywhere EMC is
really taken or given: Transmutation Tablet (take, shift-click, burn), ProjectEX Stone/Arcane/Alchemy tables
(take stack, take one, burn), tooltips and the small "how many can I take" number.

    /projecte setEMC 100000000000000000000000000000          (item in hand, no reload needed)
    /projecte setEMC modid:item [meta] 100000000000000000000000000000

Numbers that fit into a long still go through the original command unchanged.
Remove a value with `/pnlemc itememc clear` (item in hand).
Note: values that ProjectE *calculates* from recipes are still long; only values set as above are big.

## Command (OP)
`/pnlemc add | remove | set <n>` / `/pnlemc itememc <n|clear>` (silent, see the normal EMC displays) - `n` can be any size, e.g. `/pnlemc add 10000000000000000000000000`.

## Compact Sun
Ported from ProjectExpansion (Donovan_DMC, MIT; see LICENSE-ProjectExpansion.txt). Uses the original sun texture and both recipes, with ProjectEX 1.12.2 metadata. Compact Sun is registered only when ProjectEX is installed: the block, item, creative tab, recipes, advancements and player effects are unavailable otherwise. Put the sun directly below a Power Flower or above a ProjectEX Collector. Config: `config/projecte_no_limits_sun.cfg`. The Power Flower preserves overflow in NBT, including while its owner is offline. Collector transfers remain bounded by ProjectE's 1.12.2 long API. Based on the 1.16.5 implementation.
