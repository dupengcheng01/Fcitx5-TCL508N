# ADR-0001: Scheme-Aware Physical T9 Key Contract

- Status: Accepted
- Date: 2026-07-09

## Context

The original physical T9 rules treated short `1` as the punctuation entry key
for Pinyin and English, while `*` controlled English case or inserted a literal
star. That assignment does not extend to the requested Chinese mechanisms:

- Mobile Stroke input needs `1..5` for horizontal, vertical, left-falling,
  dot/right-falling, and bend strokes. `6` is needed as the unknown-stroke
  wildcard.
- Zhuyin input needs `1` for the `ㄅㄆㄇㄈ` group.
- English has no letter group on short `1`, so it can use the key for case.

This project calls the first mechanism **Stroke** or **mobile Stroke input**.
Its Chinese product name is `笔画九键`/`筆畫九鍵`. It is not Wubi 86, which
uses Latin root codes and a different input model.

A literal global key map would either block Stroke and Zhuyin or force users to
learn unrelated punctuation keys in each mechanism. The physical key path is
also latency-sensitive: it must not gain dictionary work, Rime calls, or view
measurement as more mechanisms are added.

## Decision

### 1. Share semantic roles, not literal digit meanings

The `*` and `#` keys have one predictable physical-phone contract across the
three top-level modes. Digits remain owned by the active text scheme; they are
never overloaded as text-candidate shortcuts. Number mode is literal digit
entry, with symbols reached through its dedicated short-`*` surface.

| Mode / scheme | Short `1` | Short `*` | Long `*` | Short `#` | Long `#` |
| --- | --- | --- | --- | --- | --- |
| Pinyin | Syllable separator while composing; literal apostrophe while idle | Open/toggle Chinese punctuation | Insert literal `*` | Cycle top-level mode | Insert literal `#` |
| Stroke | Horizontal stroke | Open/toggle Chinese punctuation | Insert literal `*` | Cycle top-level mode | Insert literal `#` |
| Zhuyin | `ㄅㄆㄇㄈ` group | Open/toggle Chinese punctuation | Insert literal `*` | Cycle top-level mode | Insert literal `#` |
| Smart English | Cycle `abc -> Abc -> ABC -> abc` | Open/toggle English punctuation | Insert literal `*` | Cycle top-level mode | Insert literal `#` |
| Simple English | Cycle `abc -> Abc -> ABC -> abc` | Open/toggle English punctuation | Insert literal `*` | Cycle top-level mode | Insert literal `#` |
| Number | Literal digit `1` | Open number symbols/operators | Insert literal `*` | Cycle top-level mode | Insert literal `#` |

The top-level short-`#` cycle is Chinese -> English -> number. Pinyin, Stroke,
and Zhuyin remain Chinese input schemes and are changed through the Rime
scheme selector, not the top-level mode cycle. The right soft key maps to
Delete/Clear while the IME owns an active text session; it must not invoke the
system Back action.

Text candidate navigation is D-pad only. Left/right moves one candidate at a
time; moving right past the fifth candidate enters the next page at its first
candidate, and moving left before the first candidate returns to the previous
page at its last candidate. The page number is displayed at the right side of
the candidate strip. Numeric candidate shortcuts, including long-press digit
shortcuts, are disabled for text composition. Candidate selection never commits
on a timeout; only OK/center (or the scheme-specific short `0` confirmation
below) commits the focused candidate.

The candidate strip is shown only while the user has active text composition,
multi-tap input, or a punctuation selection open. Idle next-word prediction
must not keep the strip visible. The strip shows at most five candidates per
page and does not create a numeric or alphabetic on-screen keypad.

### 2. Keep confirmation rules mechanism-specific

`0` cannot be a universal confirm key because Zhuyin needs it for `ㄧㄨㄩ`.
Physical OK/center remains the universal candidate confirmation.

- Pinyin: short `0` confirms the focused Pinyin or Hanzi row; idle `0` inserts
a space. When continuous Chinese prediction is visible, short `0` confirms
the focused prediction.
- Stroke: short `0` confirms the highlighted Hanzi; idle `0` inserts a space.
OK/center confirms the same highlighted candidate, including a continuous
prediction.
- Zhuyin: `0` enters `ㄧㄨㄩ`; OK/center confirms the Hanzi candidate.
- All Chinese schemes: numeric keys feed the active scheme and never select a
candidate. Pinyin uses `1` as its syllable separator; Stroke and Zhuyin retain
their maps below.
- English: short `0` confirms with the existing spacing/prediction policy or
inserts a space when no composition is active. Other numeric keys feed
multi-tap or Smart English T9; a long press may insert that key's literal digit
but cannot select a candidate.
- Number: every `0..9` key inserts its digit on release, regardless of hold
duration. Short `*` opens the number symbol/operator surface. Short `#` cycles
the top-level mode; long `#` inserts a literal `#`.

Short `#` does not perform Return or search in any mode. Long `#` inserts the
literal character and does not change modes. Long `*` inserts a literal star;
short `*` opens or toggles the current mode's punctuation/symbol surface.
Punctuation choices are confirmed with OK/center, and the candidate strip hides
when the choice is committed or canceled.

Smart English predictions are not pending user input. Punctuation entry,
mode switching, literal-star insertion, and Return clear prediction context so
an unaccepted suggestion is never inserted later. Only explicit candidate
confirmation (`0` where supported or OK/center) accepts a predicted word.
Actual digit composition keeps its selected-word commit behavior before
punctuation or mode switching.

Continuous Chinese prediction is a visible Chinese candidate surface, not a
hidden composition. OK/center and Pinyin/Stroke short `0` select it. Backspace
dismisses the prediction before deleting editor text. Typing a new scheme digit
replaces prediction with a new composition; Zhuyin's `0` remains a reading
input key rather than a prediction-confirm key.

### 3. Use the following Chinese code maps

Stroke uses semantic tokens so the engine Adapter, not the physical key flow,
owns backend spelling:

| Key | Token | Display |
| --- | --- | --- |
| `1` | `HORIZONTAL` | 横 |
| `2` | `VERTICAL` | 竖 |
| `3` | `LEFT_FALLING` | 撇 |
| `4` | `DOT_OR_RIGHT_FALLING` | 点/捺 |
| `5` | `BEND` | 折 |
| `6` | `UNKNOWN` | 未知笔画 |

Short `7..9` are consumed while Stroke composition is active so digits cannot
leak into the editor. Long presses never select candidates; when a scheme does
not assign a key during composition, its existing literal-digit fallback is
preserved. The Stroke Adapter translates `UNKNOWN` to a backend query without
exposing that encoding to the key flow or UI. For the Rime Adapter,
exact `1..5` codes use one native table prism. Up to two `6` tokens are expanded
only for the active query (at most 25 indexed lookups), then a bounded result
pool is deduplicated and reranked by candidate quality. Wildcard combinations
are not compiled because the twelve-position algebra prototype exceeded 1 GB
deployment RSS on the target phone.

Zhuyin uses the researched phone T9 grouping:

| Key | Zhuyin group |
| --- | --- |
| `0` | `ㄧㄨㄩ` |
| `1` | `ㄅㄆㄇㄈ` |
| `2` | `ㄉㄊㄋㄌ` |
| `3` | `ㄍㄎㄏ` |
| `4` | `ㄐㄑㄒ` |
| `5` | `ㄓㄔㄕㄖ` |
| `6` | `ㄗㄘㄙ` |
| `7` | `ㄚㄛㄜㄝ` |
| `8` | `ㄞㄟㄠㄡ` |
| `9` | `ㄢㄣㄤㄥㄦ` |

The first Zhuyin version omits dedicated tone keys and lets the engine rank
readings. Tone entry may be added later only if user testing shows that
candidate ranking cannot replace it.

Confirming a Zhuyin reading pins its syllables to their source digit spans,
without rewriting the raw input. Appending resolves only the remaining tail;
an incomplete selected syllable may still gain a final. A complete selected
syllable cannot silently merge with the next key into a different reading.
Deleting through a pinned span releases that span and later choices, while a
partial Hanzi commit preserves and rebases choices beyond the consumed prefix.
Reading options are constrained before truncation, so the option limit cannot
erase an explicit choice. An incompatible extension remains a no-match state
until the user edits it, rather than reverting to unrestricted matching.
The candidate-read budget applies to matching results, not the first unfiltered
engine entries. Reads are batched in the ordered engine lane and cancelled when
the source or filter changes; sparse global indices remain attached through
local paging and selection. This prevents a low-ranked reading from appearing
empty without turning a key press into an uninterruptible full-list scan.

The phone's Back-as-delete mapping belongs to the visible input panel, not
merely to a focused editor. Hiding the panel restores ordinary app Back.
Ownership remains fixed for each physical press/repeat/release sequence, even
when the panel hides or opens halfway through it. Dedicated Delete keys retain
their normal editor behavior independently of panel visibility.

### 4. Keep mode switching shallow for users

Short `#` cycles only the top-level modes: Chinese, English, and number. Pinyin,
Stroke, and Zhuyin are Chinese input schemes, not extra entries in that cycle.
Long `#` is always literal. The full Rime Dictionary Switch remains the schema
menu and focuses the active scheme.

The active scheme is shown in the T9 mode label. The Pinyin schema is named
`拼音九键` rather than the now-ambiguous `中文九键`; the old name remains only
as a compatibility alias when classifying an existing deployment.

Quick Settings has one mode-aware prediction slot. In Chinese mode it toggles
continuous Chinese prediction; in English mode the same position toggles
Predictive English. This keeps a stable shortcut layout without presenting an
English-only action while the user is typing Chinese. Rime schemas must not
expose their own `prediction` switch; the app owns the persisted preference and
applies the engine option.

Each enabled Chinese scheme has an independent Simplified/Traditional default.
The default is applied once when that scheme becomes active, not continuously
enforced, so a user can still make a temporary Rime-side script change. Stroke
uses Rime's `simplification` option while Pinyin and Zhuyin use
`traditionalization`; `ChineseT9OutputScriptPolicy` hides that polarity
difference from settings and the physical-key path.

### 5. Preserve one command-based hot path

`PhysicalT9KeyFlow` remains the owner of key-down/key-up pairing, held-duration
long press, and mode dispatch. Scheme Modules reduce an immutable state
snapshot to semantic commands such as:

- `CycleEnglishCase`
- `ShowChinesePunctuationCandidates`
- `ShowEnglishPunctuationCandidates`
- `CommitChineseCandidateAndShowPunctuation`
- `CommitChineseCodePreview`
- `CycleChineseSchemeOrCommitLiteralStar`
- `CommitLiteralStar`

Command names must not encode the old key that happened to trigger them.
`PhysicalT9CommandExecutor` and host Adapters own side effects. Replaced `1`
punctuation deferral and key-named English star commands are deleted rather
than retained as fallback behavior.

Chinese candidate selection is asynchronous. The punctuation follow-up is
therefore chained to successful Rime selection instead of rendering the
punctuation row immediately. This prevents the later candidate event from
overwriting or flashing the punctuation surface. Selection runs on the
service's serialized Fcitx queue and carries both a composition ticket and a
shown-source ticket. New input, paging, or a scheme transition invalidates the
operation before an obsolete original index can be committed.

### 6. Reuse the candidate snapshot pipeline

Every input scheme produces three compact values:

1. A composition snapshot: raw tokens, resolved reading/code, and generation.
2. A candidate snapshot: candidates, cursor, page, original indices, and
   source generation.
3. A presentation snapshot: top preview, optional filter row, focus, and
   visibility.

New schemes join `T9CandidateUiSnapshotPipeline`; they do not add RecyclerView
branches, independent paging state, or direct view mutation in
`FcitxInputMethodService`. Pinyin, Stroke, and Zhuyin may use different Rime
schemas, but their Adapters publish the same render-ready candidate contract.

Candidate freshness is interpreted at the scheme boundary. Pinyin validates
Latin readings, Stroke validates its stroke preedit, and Zhuyin validates
Bopomofo comments. The Pinyin bulk-filter session is not a generic Chinese
stage: Stroke and Zhuyin bypass it and use the shared local page budget. This
prevents a Pinyin-specific readiness heuristic from hiding or delaying valid
non-Pinyin candidates.

Bulk-filter state and local-pager state have independent reset operations.
Disabling the Pinyin bulk source for Stroke or Zhuyin must not erase an
unchanged local page, width budget, or source cache. While a replacement frame
is pending or hidden, the pipeline invalidates its shown-interaction ticket so
OK and numeric shortcuts cannot select candidates that are no longer visible.

Scheme transitions are identified by a normalized T9 scheme, not by the broad
Rime input-method name or by one raw status label. Rime can publish the schema
id and localized submode name for the same activation; those aliases produce
one transition operation, which clears composition, loading, source, focus, and
presentation state once. Service reconnect still initializes from the cached
current input method in case the original change event was missed. Stroke and
Zhuyin raw sessions store only their digit codes; short `#` is a terminal
literal-code commit and does not add a second boundary syntax that local
Backspace would need to mirror.

Engine readiness requires three proofs: the app is in Chinese mode, Rime owns
the active Fcitx input context, and the exact intended T9 schema is active.
Generic Rime Pinyin and an empty schema are transition states, never aliases for
Pinyin T9. Physical operations remain queued while the service activates Rime
and selects the intended schema through a typed plugin API. The typed selection
also repairs an Android plugin-bind race where an early `Unavailable` callback
is followed by a valid Rime input-method event; no translated status-action
label or legacy fallback participates in that recovery.

### 7. Keep key latency independent of dictionary size

The physical-key reducer performs O(1) classification and compact session
mutation. It performs no file access, dictionary scan, Rime call, coroutine
wait, or Android view measurement.

Each scheme caches candidate results by `(scheme, raw sequence, page,
dictionary generation)`. Dictionaries and Rime schemas warm when the IME or
input session starts, not on the first key. Slow engine results carry a
composition ticket containing scheme, raw input, and session revision; stale
results are discarded instead of briefly replacing a newer UI snapshot.
Unchanged presentation snapshots do not rebuild or rerender candidate rows.

## Consequences

- Existing users must relearn that short `#` cycles top-level modes, long `#`
  inserts a literal hash, short `*` opens punctuation/symbols, and long `*`
  inserts a literal star. Release notes and physical-key test documentation
  must call out the change.
- Pinyin retains its necessary `1` separator without blocking Stroke or Zhuyin.
- Text candidates are selected only with D-pad navigation and OK/center (or
  the documented scheme-specific `0` action); numeric candidate shortcuts and
  timeout auto-commit are disabled.
- Number mode emits digits directly. Its short-`*` surface provides operators
  without overloading digit keys.
- Adding Stroke or Zhuyin requires a composition/engine Adapter and snapshots,
  but no new candidate renderer or service-owned key state machine.
- External schemas, dictionaries, or algorithms require a license audit.
  GPL-licensed TT9 code or dictionary data must not be copied into this
  LGPL-licensed project without an explicit compatibility decision.

## Rejected Alternatives

### Keep `1` as punctuation everywhere

Rejected because it consumes required Stroke and Zhuyin input groups.

### Literally swap every `1` and `*` branch

Rejected because Pinyin, Stroke, Zhuyin, English, and number mode assign
different data roles to `1`; number mode also needs a literal `*` operator.

### Put every future rule in `FcitxInputMethodService`

Rejected because it would duplicate long-press and mode rules outside Physical
T9 Key Flow, reduce locality, and make key latency depend on Android side
effects.

### Give each mechanism its own candidate UI

Rejected because paging, focus, width, and floating-window timing bugs would
multiply. Mechanisms should differ before the candidate snapshot seam, not
after it.

## References

- [Rime Stroke schema](https://github.com/rime/rime-stroke/blob/master/stroke.schema.yaml)
- [Rime Bopomofo schema](https://github.com/rime/rime-bopomofo/blob/master/bopomofo.schema.yaml)
- [TT9 Bopomofo/Zhuyin proof of concept](https://github.com/taitungsun/tt9-bopomofo-zhuyin)
