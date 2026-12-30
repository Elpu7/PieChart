PieChart is a small client-side mod that lets you open Minecraft's debug pie chart with a normal keybind instead of using `F3 + 1`.

It also includes an editor mode where you can move and scale the pie chart on screen to fit your HUD layout.

<p align="center">
  <img alt="Fabric supported" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg">
  <img alt="NeoForge supported" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/neoforge_vector.svg">
  <img alt="Quilt supported" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/quilt_vector.svg">
</p>

<p align="center">
  <a href="https://github.com/Elpu7/PieChart/actions/workflows/ci.yml"><img alt="CI status" src="https://github.com/Elpu7/PieChart/actions/workflows/ci.yml/badge.svg"></a>
</p>

## Features

- Toggle the debug pie chart with a configurable keybind
- Open the editor through Mod Menu or a separate keybind
- Drag the pie chart to reposition it
- Resize the pie chart with live preview
- Client-side only
- Localization available through [Elib](https://modrinth.com/mod/elib)

## Default keybinds

- `F6` - Toggle pie chart
- `F7` - Open pie chart editor

Updating preserves your saved keybinds, including an old `F8` binding. To switch
to the new default, reset only the PieChart toggle in Minecraft's Key Binds menu.

## Requirements

### Fabric

- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Elib](https://modrinth.com/mod/elib)
- [Mod Menu](https://modrinth.com/mod/modmenu) (optional)

### NeoForge

- [Elib](https://modrinth.com/mod/elib)

### Quilt

- [Elib](https://modrinth.com/mod/elib)
- [Mod Menu](https://modrinth.com/mod/modmenu) (optional)

## Verifying JAR provenance

Sign in with `gh auth login`, extract the JAR if it was downloaded in a CI
artifact ZIP, and run:

```sh
gh attestation verify path/to/piechart.jar --repo Elpu7/PieChart
```

For a JAR published by the Modrinth workflow, add
`--signer-workflow Elpu7/PieChart/.github/workflows/release.yml` to verify its
release workflow. Add `--source-digest <commit-sha>` to verify a specific commit.

## Branches and releases

| Branch | Minecraft | Modrinth |
| --- | --- | --- |
| `master` | Latest development target | Preview |
| `release/26.4.1` | 26.4.1 | Preview and publish |
| `release/26.4` | 26.4 | Preview and publish |
| `release/26.3` | 26.3 | Preview and publish |

Develop on `master` and port fixes to the matching release branches. CI runs
on branch pushes and pull requests. CodeQL also runs on pushes to the four
branches above. CI creates JAR attestations after a successful push to one of
these four branches in the canonical repository.

1. Run **Modrinth Release** in **preview** mode with the Minecraft version, loaders
   and changelog for the release. Preview makes public read requests.
2. On the matching release branch, select **publish** after the preview passes.
   The workflow checks the branch, Gradle version suffix and each selected JAR's
   Minecraft range. Select only loaders tested on that version. The current
   NeoForge JAR for the 26.4.1 line declares Minecraft 26.4, so use
   `release/26.4` for NeoForge 26.4 releases.
3. The publishing job verifies the validated JARs' GitHub attestations against the
   release workflow, commit and branch. Reruns verify existing releases and stop
   on conflicts.

The release workflow verifies the configured Elib dependency in public Maven
and Modrinth for each selected loader and Minecraft version.

In GitHub, restrict the `modrinth` Environment to the three exact release-branch
names above and store `MODRINTH_TOKEN` as an environment secret. Protect
`master` and the three release branches with required CI, actionlint, dependency
review and CodeQL checks, and block force pushes and branch deletion.
