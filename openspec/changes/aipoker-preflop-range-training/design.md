# Design

`PreflopScenario` is the stable lookup key. It includes table size, fixed-point
strategy parameters, Hero position, and prior action. `PreflopStrategyRepository`
maps a scenario and one of the canonical 169 starting hands to an action
distribution measured in basis points. `PreflopRangeCatalog` is the curated
repository implementation. The page does not contain range thresholds, so imported
solver data can replace the repository without changing UI code.

The catalog uses versioned, explicit hand memberships instead of runtime hand-strength
thresholds. The first curated chart supports six-max and nine-max cash games at 100BB,
without ante, with 5% rake and a 2.5BB open size. Unsupported parameters are not exposed
by the page and are rejected by the catalog.

Selection normalization and quiz behavior live in a pure `PreflopTrainingReducer`.
The Kuikly page observes one immutable training state and only renders state or
dispatches user actions. Inspecting a range cell is independent from answering a
quiz question.

The curated chart is teaching reference data, not solved GTO output. Production data
must include source/version, stack depth, open size, rake model, action frequencies,
and supported action history.

The page uses a 375dp design width and scales dimensions and typography from the
available content width. Vertical overflow is handled by the root scroller. Content
width is capped at 600dp and centered on wider hosts; native safe-area insets are
applied without scaling.
