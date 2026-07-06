# AIPoker preflop range training

## Why

The AIPoker product currently has no training workflow. Players need to study a
different 169-hand preflop range for each seat and for each preceding action.

## What changes

- Add a parameterized preflop scenario model keyed by table size, game format, stack
  depth, ante, rake, open size, Hero position, and prior action.
- Add a 13x13 starting-hand range viewer.
- Add a lightweight action quiz with session accuracy.
- Keep range data behind a catalog boundary so solver exports can replace sample data.

## Scope

The first version covers six-max and nine-max unopened pots and facing one open
raise. Multiway pots, limps, three-bets, four-bets, mixed frequencies, persistence,
and solver import are follow-up work.
