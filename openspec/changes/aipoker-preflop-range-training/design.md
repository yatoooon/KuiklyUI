# Design

`PreflopScenario` is the stable lookup key. It includes table size, game format,
effective stack, ante, rake, open size, Hero position, and prior action.
`PreflopRangeCatalog` maps a scenario and one of the canonical 169 starting hands to
an action. The page does not contain range thresholds, so imported solver data can
replace the catalog without changing UI code.

The catalog uses versioned, explicit hand memberships instead of runtime hand-strength
thresholds. The first curated chart supports six-max and nine-max cash games at 100BB,
without ante, with 5% rake and a 2.5BB open size. Unsupported parameters are not exposed
by the page and are rejected by the catalog.

The curated chart is teaching reference data, not solved GTO output. Production data
must include source/version, stack depth, open size, rake model, action frequencies,
and supported action history.

The page uses a 375dp design width and scales dimensions and typography from the
available content width. Vertical overflow is handled by the root scroller. Content
width is capped at 600dp and centered on wider hosts; native safe-area insets are
applied without scaling.
