# Initial Content Registration

> Status: registration scaffold only; gameplay behavior is not implemented.

The first code milestone registers the four custom non-weapon items identified in the source audit:

- `beargrylls:zombie_ham`
- `beargrylls:zombie_leather`
- `beargrylls:spider_leg`
- `beargrylls:creeper_leg`

They currently use plain `Item` properties. This is deliberate: no food values, use duration, effects, or consumption behavior are assigned until the corresponding legacy properties and interaction rules have been extracted and verified.

The items are exposed in a dedicated BearGrylls creative tab. English and Simplified Chinese display names are included.

The next content work should add the skull block/item and zombie armor only after their registration and behavior details have been checked against the original JAR.
