# Automatic release builds

The `release.yml` workflow publishes reobfuscated mod JARs for pushes to
`arena/7b85b4be-immersive-engineering` and `master`. For 1.7.10 it builds two variants from the same sources:
`Immersive.Engineering-v0.7.10-client.jar` (EventHelper not required) and
`Immersive.Engineering-v0.7.10-server.jar` (EventHelper required). Use one variant,
not both. Both include the common fixes; server-side protection hooks are active
only in the server build. Server users must install EventHelper separately.

The build uses Java 8 and compiles against a pinned checkout of the EventHelper
1.13.8 source tree, producing its development JAR locally. Other optional mod
APIs are compile-only dependencies; they are not bundled into the release JAR.
The workflow verifies the variant metadata and only publishes if both builds
succeed. For a detailed Russian change list, add a UTF-8 Markdown bullet list at
`.github/release-notes/<version>.md` for the version in `build.gradle`. The
release generator validates and uses that file; if absent, it uses bullet points
from the release commit message or, as a last resort, its subject. Each bullet
becomes a separate row in the Russian table `# | Тип | Описание изменения | Коммит`.
Prefix a bullet with a category, for example `- [Исправлено] Description`.
Supported categories are `Добавлено`, `Изменено`, `Исправлено`, `Удалено`,
`Проверено` and `Ограничение`; untagged historical bullets default to
`Изменено`. The commit column identifies the built release commit, not
necessarily the original author of every individual change. Use accurate,
specific descriptions, including important limitations and actual test status.
Keep notes accurate about incomplete features and verify them before publishing. Each release uses a unique tag containing the Minecraft version, run
ID and attempt, and is not marked as the repository's "latest" release.

Push workflows must exist in the branch being pushed. The workflow is maintained on `arena/7b85b4be-immersive-engineering`; separately copy the workflow and `.github/scripts/release_notes.py` into `master` to enable both branches.
Enable GitHub Actions and allow workflows to write repository contents. The
workflow can also be started manually on either supported branch. The `master`
build retains its original single-JAR 1.12.2 setup.

Compilation alone does not test actual game behaviour or compatibility with
other mods. These legacy versions depend on external Maven repositories and
Gradle distributions remaining available. Check the Actions log if they fail.
