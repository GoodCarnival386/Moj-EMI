# Moj-EMI

An unofficial fork of [EMI](https://github.com/emilyploszaj/emi) by Emi.
GoodCarnival386 maintains the Moj-EMI modifications, including adaptive recipe
layouts, recipe text sizing, and JEI preview compatibility.

NeoForge 1.21.1 EMI build using Mojang mappings and Java 21. The mod ID is `emi`; install this instead of, not alongside, other EMI builds.

## Why Moj-EMI?

The original EMI uses Yarn mappings. This fork refactors the code to use
Mojang's official mappings (Mojmap), so contributors can start adapting the
JEI integration sooner when a major JEI update changes its API. The "Moj" in
Moj-EMI comes from Mojmap.

JEI is included as a local runtime dependency from the BlameJared Maven repository:

```gradle
localRuntime "mezz.jei:jei-${minecraft_version}-neoforge:${jei_version}"
```

The configured JEI version is `19.76.1.484`. For JEI API types in source code,
add the matching `-common-api` and `-neoforge-api` artifacts as `compileOnly`.

Run `gradlew.bat build` to build, or `gradlew.bat runClient` to launch the client.
On Linux or macOS, use `sh ./gradlew build` or `sh ./gradlew runClient`.
The first build needs network access to download dependencies. The mod JAR is
written to `build/libs/`.

## Versions and pull requests

Ordinary builds, including builds from a fresh clone and pull requests, use a
UTC snapshot version (`yyyyMMdd-HHmmss`). For a release, run
`sh ./gradlew build -PreleaseBuild=true` (Windows: `gradlew.bat build -PreleaseBuild=true`).
This uses `mod_version` from `gradle.properties` for both the JAR name and the
version reported by NeoForge. Neither command publishes anything.

GitHub Actions runs **Build** and **Dedicated server** on pull requests and on
pushes to `main`. The server job boots a temporary NeoForge development server,
waits for readiness, sends `stop`, and checks shutdown. After the first workflow
run, select both job names as required status checks in the `main` branch ruleset
to prevent merging failing pull requests.

## License

Original EMI: copyright (c) 2022 Emi. Moj-EMI modifications: copyright (c)
2026 GoodCarnival386. Both are distributed under the [MIT License](LICENSE).
Keep the copyright notices and permission notice when redistributing the
software or substantial portions of it. The mod JAR includes `META-INF/LICENSE`.
Third-party tools and dependencies retain their own licenses.