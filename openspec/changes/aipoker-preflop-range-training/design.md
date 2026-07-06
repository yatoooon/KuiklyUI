# Design

`PreflopScenario` is the stable lookup key. It includes table size, game format,
effective stack, ante, rake, open size, Hero position, and prior action.
`PreflopRangeCatalog` maps a scenario and one of the canonical 169 starting hands to
an action. The page does not contain range thresholds, so imported solver data can
replace the catalog without changing UI code.

The initial catalog is explicitly sample integration data, not solved GTO output.
Production data must include source/version, stack depth, open size, rake model, action
frequencies, and supported action history.

The page uses a 375dp design width and scales dimensions and typography from the
available content width. Vertical overflow is handled by the root scroller. Content
width is capped at 600dp and centered on wider hosts; native safe-area insets are
applied without scaling.
