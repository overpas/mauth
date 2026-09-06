# mauth Constitution

Non-negotiable principles for this project. They apply to every spec, plan, and change, and they
overrule `AGENTS.md` and any prompt.

## Core Principles

Each principle states one norm, and names the check that settles whether a change meets it. The
order is not a priority order; where two principles pull apart, the principle that names the other
states which one wins. Concrete examples of what passes and what fails belong in `AGENTS.md`, which
may illustrate a principle but never contradict one.

### I. Naming

Names carry the meaning that comments would. A name MUST state intent, not type, mechanism, or
implementation. One concept MUST have one word across the whole codebase; two words for one
concept, or one word for two concepts, MUST be corrected on sight. Abbreviations MUST NOT be
invented — only ones already standard in the domain are allowed. A name MUST also be short: length
is counted in words, a standard abbreviation counting as one and a feature or module name used as a
prefix counting as one, and the range is 1–3 words for a variable, 1–4 for a function, 1–3 for an
interface, and 1–5 for a class or object that implements one. Test function names are exempt. A
name MUST NOT repeat what its enclosing type, file, or module already states —
`PdfRenderer.render()`, never `PdfRenderer.renderPdf()` — and a name that cannot fit its range
names more than one concept, so the declaration MUST be split. A declaration
that needs prose to be understood MUST be renamed or split, never commented.

**Check**: a reader who knows the domain can say what a declaration does from its name and
signature alone, and no name exceeds its range or restates its context.

**Rationale**: comments are forbidden, so names carry the entire explanatory load; a name that
repeats its context adds length without adding meaning.

### II. Encapsulation

Encapsulation is ownership. Logic about one concept MUST live in the one construct — class, file, or
module — that owns that concept, and every caller MUST reach it through that construct's own
operation. A rule MUST NOT be restated at a call site: a caller that recomputes what an owner
already knows MUST call the owner instead. A construct MUST publish the operation and hide how it
works — no caller reads its parts to redo its job, and no caller sets its state to steer its
behaviour. A type MUST hold its own invariants — a value that can be invalid MUST NOT be
representable, and a caller MUST NOT be made responsible for checking it.

**Check**: each rule of a concept has exactly one home, and every caller goes through it.

**Rationale**: a concept whose rules sit in one owner changes in one edit; copies drift apart, and
every detail a caller reaches into becomes a constraint the owner can no longer change.

### III. Isolation

Isolation is visibility. Every declaration MUST carry the narrowest visibility that compiles:
`private`, then `internal`, and `public` only for what another module calls. An internal type MUST
NOT appear in a public signature, return type, or exposed property. Mutable state MUST NOT be
published; expose a read-only view. Where a construct is simplest as a bare class or object but that
construction forces it `public`, this principle overrules Principle IV: declare the interface the
other module calls, and keep the implementation `internal`.

**Check**: removing `public` from a declaration breaks another module — otherwise it should not be
public.

**Rationale**: what is not visible cannot be depended on, and what cannot be depended on stays free
to change.

### IV. Simplicity

The simplest construction that satisfies the spec MUST be chosen. An abstraction MUST have two
live implementations or two live call sites before it exists — no interface, no generic parameter,
no plugin point for one implementation. A test fake counts as a second implementation. An interface
that is the only way to keep its single implementation `internal` is required, not speculative;
Principle III overrules this one there. Configuration flags, indirection layers, and dependencies
MUST NOT be introduced for anticipated needs. A dependency MUST be justified in the plan against
writing the code directly. An operation with a new purpose MUST NOT be added to a type that already serves one
purpose. Where a caller needs a second behaviour, the default is a new construct that uses the
existing type; widening it is permitted only where the plan names the composition alternative and
states why it is worse. A type that gains a second operation MUST be re-checked against Principle I,
and a name that now covers two concepts MUST be split.

**Check**: every interface in the change has a second implementation, a second caller, or an
`internal` implementation that only it can hide, every new dependency is named in the plan, and
every operation added to an existing type names the rejected composition alternative.

**Rationale**: every speculative seam carries cost with no delivery behind it.

### V. Reusability

Code MUST sit at the widest scope its meaning allows, and no wider. Behaviour that two callers need
belongs in one place both reach: a shared function before a second copy, a `core:*` module before a
copy in each feature, and `commonMain` before an `expect`/`actual` pair — a platform source set
carries only what the target platform truly differs on. Repetition is not duplication: two
constructs that look alike but answer to different concepts MUST stay apart. Code MUST be unified
only where both copies must change together for the same reason; where one can change while the
other does not, the shared type is wrong and the copies stay. Two features built to the same shape
are not one feature.

**Check**: every unified construct names the one reason its callers change together, and every
repetition left in place names the reason one copy can change without the other.

**Rationale**: reuse that follows meaning removes work; reuse that follows shape welds together
things that were only briefly alike.

### VI. Scalable Dependency Growth

A construct MUST absorb the Nth collaborator of a kind without being edited. Collaborators that
share a type MUST arrive as one collection that the construct iterates or looks up in, never as N
named parameters selected by a branch. A member MUST join by registering itself, and adding one MUST
touch only that member and the single place it registers. A `when` over a sealed type is correct
where each branch holds distinct logic, and wrong where it only picks a collaborator behind a shared
interface. This rule reaches only a kind that grows: a collaborator that is the sole one of its
kind,
and is not expected to gain siblings, MUST be taken as a named parameter, because a collection built
to hold one member is a speculative seam that Principle IV forbids.

**Check**: for every kind that can gain a member, adding the Nth one touches only that member and
its registration.

**Rationale**: growth that costs one file scales; growth that costs an edit in every construct that
selects a member does not.

### VII. Component Modularity

Each Gradle module MUST serve one purpose, and its path MUST name that purpose: `core:*` holds a
capability that several features use, `feature:*` holds one screen or flow, and a `:tags` or
`:ui-test` module holds only the surface its parent shares with tests. Each module MUST carry a
`README.md` at its root that states in one to five sentences what the module holds and who calls
it; it MUST NOT list files or restate the code. A module MUST depend on another module's public API
only — never on its internals, its test fixtures, or its transitive dependencies. Dependencies MUST
form a directed acyclic graph: `feature:*` may depend on `core:*`, `core:*` MUST NOT depend on
`feature:*`, and no cycle is permitted at any level. A feature MUST NOT reference another feature;
shared behaviour moves down into `core:*`. A new capability MUST land in a new or existing module
whose purpose covers it, never as a grab-bag addition to an unrelated one.

**Check**: the dependency graph is acyclic, no `core:*` module names a `feature:*` module, and
every module has a `README.md` of at most five sentences that matches what the module holds.

**Rationale**: boundaries the build enforces are the only boundaries that hold.

### VIII. Testability

Every behaviour change MUST arrive with a test that fails without it. If a change is behavioral or
not is decided by the creator of the checklist. A unit MUST be testable without a device, an
emulator, or a network. Test doubles MUST be fakes owned by the module under test, not mocks of
types the module does not own. A test MUST assert observable behaviour, never an implementation
detail.

**Check**: the new test fails against the old code and passes against the new code.

**Rationale**: a design that resists testing is a design with hidden coupling; the test is the
first consumer that reports it.

### IX. Verifiable Completeness

A task is complete only when a command proves it. Every spec requirement MUST name the test or the
command that verifies it, and completion MUST NOT be claimed without that command's output. A
requirement that cannot be phrased as a check MUST be rewritten until it can. Partial work MUST be
reported as partial, with the unfinished part named.

**Check**: every requirement in the spec names a command, and that command has been run.

**Rationale**: "done" without evidence is a guess, and a guess in a checklist is worse than a
blank.

### X. Clean Change

A build warning MUST NOT block a change. A change SHOULD leave the build free of new warnings, and
a warning that reveals a defect MUST be fixed as that defect; a warning inherent to a tool or to an
idiom the project already uses MAY stand, and MUST be named in the change description rather than
hidden. A suppression MUST be the narrowest scope that works, and its reason MUST be stated in the
change description — never as a code comment. Dead code, unused parameters, unused imports, and
commented-out blocks MUST be deleted in the same change that orphans them. A change MUST NOT leave
a `TODO` that no tracked issue covers.

**Check**: the change leaves no dead code, unused parameter, unused import, commented-out block, or
untracked `TODO`. New build warnings are reported in the change description, not treated as a
blocker.

**Rationale**: rot that ships once is rot every later reader must first rule out.

### XI. Security

A change MUST NOT introduce a vulnerability, and MUST NOT weaken a protection already in place.
Every input from outside the app — a scanned code, a deep link, an imported file, clipboard
content, a stored row — is untrusted and MUST be validated before use. A change MUST NOT widen the
attack surface: a new exported component, permission, network call, or piece of code loaded at run
time MUST be named and justified in the spec. Secrets and derived codes are the highest-value
asset: they MUST NOT reach a log, a crash report, an analytics payload, an error message, an
unencrypted store, or the network, and they MUST NOT leave the device. Cryptographic behaviour MUST
use platform or vetted library primitives; hand-rolled cryptography is forbidden. A change that
touches an untrusted input path, secret storage, key derivation, or the OTP algorithm MUST carry
tests for that path and MUST be called out in its description. A protection that the code does not
yet meet is tracked debt: a change MAY leave the gap open, but MUST NOT deepen it.

**Check**: the change validates every external input it reads, adds no exported surface the spec
does not name, sends no secret to a log, a file, or the network, and carries a test for every
security path it touches.

**Rationale**: the weakest path decides; an app that guards its secrets but trusts its inputs is
not secure.

## Target Platform Constraints

- Secrets MUST be held in an encrypted store whose key lives in the target platform's secure store:
  the keystore on Android, the keychain on iOS. Desktop has no equivalent, so its protection is
  weaker by design, and a spec that touches secret storage MUST state what desktop does instead.
  The code does not meet this yet: secrets are held unencrypted at rest on all three targets.
  Principle XI governs the gap as tracked debt, recorded in
  `.debt/001-secrets-unencrypted-at-rest.md` — a change MUST NOT deepen it.

## Build Infrastructure Constraints

Build infrastructure is what assembles the app: the Gradle build, the version catalog, and the
convention plugins.

- Principles I–VII apply to build infrastructure in its own terms: a convention plugin is named for
  what it does, hides its internals, stays as simple as the build allows, is reused instead of
  copied into module build files, absorbs a new module without being edited, and serves one
  purpose.

## Development Workflow

- A change MUST follow the full path: specify, clarify, plan, checklist, tasks, analyze,
  implement, converge — repeating implement and converge until converge reports Converged. No
  stage may be skipped. Code written ahead of its spec MUST be reverted or retro-specified before
  review. `AGENTS.md` names the commands that carry out each stage; this file names the stages, so
  that a change of tooling cannot silently change the rule.

  **Check**: `./gradlew allTests`, `./gradlew koverVerify`, `./scripts/android-e2e-test.sh` and
  `./scripts/ios-e2e.sh` have all been run, and their output reported, before completion is
  claimed.
- The result of every command named in that check MUST be reported truthfully, including failures
  and any suite that did not run.
- Any new file MUST be added to git in the same turn that creates it.
- A review MUST run the check named under every principle above. A violation blocks the merge; the
  fix is either compliance or an amendment, never a workaround.

## Governance

- This constitution supersedes `AGENTS.md` and any prompt. Where they conflict, this file wins.
- An amendment needs a pull request that changes this file, states the effect on open specs, and
  updates the version block below.
- Versions follow SemVer: MAJOR removes or redefines a principle, MINOR adds one or materially
  expands guidance, PATCH clarifies wording.
- A change that a principle forbids MUST be refused. Propose an amendment instead of a workaround.
- Compliance is reviewed at every plan approval and every code review; unjustified complexity is
  cause for rejection.
- A completed feature directory under `specs/` is an immutable record. New work opens a new
  directory; a closed one is never edited.

**Version**: 6.2.0 | **Ratified**: 2026-08-28 | **Last Amended**: 2026-09-05
