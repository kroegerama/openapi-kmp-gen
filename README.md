![KMP Targets][kmp-targets-badge]
![API Level][api-level-badge]

![GitHub Actions Workflow Status][actions-badge]
[![Maven Central Version][maven-central-badge]][maven-central]
[![Gradle Plugin Portal Version][plugin-portal-badge]][plugin-portal]

[kmp-targets-badge]: https://img.shields.io/badge/kmp%20targets-JVM%20Android%20iOS%20macOS%20Windows%20Linux-blue?style=flat
[api-level-badge]: https://img.shields.io/badge/min%20sdk-API%2021-blue?style=flat
[actions-badge]: https://img.shields.io/github/actions/workflow/status/kroegerama/openapi-kmp-gen/gradle.yml?style=flat
[maven-central-badge]: https://img.shields.io/maven-central/v/com.kroegerama.openapi-kmp-gen/companion?style=flat
[maven-central]: https://central.sonatype.com/search?namespace=com.kroegerama.openapi-kmp-gen
[plugin-portal-badge]: https://img.shields.io/gradle-plugin-portal/v/com.kroegerama.openapi-kmp-gen?style=flat
[plugin-portal]: https://plugins.gradle.org/plugin/com.kroegerama.openapi-kmp-gen

# OpenAPI KMP Gen

This gradle plugin, the CLI (and companion library) are the successor of the jvm/android only
plugin [OpenAPI KGen](https://github.com/kroegerama/openapi-kgen). It comes with support for KMP and the targets JVM, Android, iOS, macOS,
Windows and Linux.

## Features

- Kotlin Multiplatform
- Coroutines
- Either responses
- HTTP Status responses
- Json support via kotlinx-serialization
- Date types via kotlinx-datetime
- Http calls via ktor
- Supports security (`oauth2` and `openIdConnect` schemes are generated as bearer auth)
- Keycloak / OpenID Connect companion client (password, client-credentials, Authorization Code + PKCE and Device Authorization (RFC 8628) grants,
  automatic token refresh)
- Generated named primitives
- `additionalProperties` (typed and free-form maps, also combined with declared properties)
- Allows injection of decorators for ktor client, serialization, etc.
- Allows filtering of APIs to only generate a subset of the OpenAPI using tags

### Example

- OpenAPI 3.0 [testspec_30.yaml](generated/testspec_30.yaml) will
  generate: [generated_30](generated/src/commonMain/kotlin/com/kroegerama/kmp/gen/generated30)
- OpenAPI 3.1 [testspec_31.yaml](generated/testspec_31.yaml) will
  generate: [generated_31](generated/src/commonMain/kotlin/com/kroegerama/kmp/gen/generated31)

## Technologies used

### Generator

- [Kotlin Poet](https://github.com/square/kotlinpoet)
- [Airlift Airline](https://github.com/airlift/airline)
- [Swagger Parser](https://github.com/swagger-api/swagger-parser)

### Generated Code

- [Ktor](https://ktor.io/)
- [Arrow](https://arrow-kt.io/)
- [KotlinX Serialization](https://kotlinlang.org/docs/serialization.html)
- [KotlinX DateTime](https://github.com/Kotlin/kotlinx-datetime)

## Gradle plugin

The plugin can be used by any JVM, Android or KMP project.

Modify your `libs.versions.toml`, add

```toml
[versions]
kmpgen = "<latest.version>"
# ...

[plugins]
kmpgen = { id = "com.kroegerama.openapi-kmp-gen", version.ref = "kmpgen" }
# ...
```

Register the plugin in your toplevel `build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.kmpgen) apply false
    // ...
}
```

Add the plugin in your module `build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.kmpgen)
    // ...
}

// ...

kmpgen {
    spec(
        packageName = "com.myproject.api"
    ) {
        specFile = file("my-spec.yaml")
    }
    /* if you want to generate multiple specs
    spec(
        packageName = "com.myproject.api2"
    ) {
        specFile = file("my-spec-2.yaml")
    }
     */
}
```

### Requirements

- Gradle 9.0 or newer
- Android Gradle plugin 9.0 or newer (Android modules only)
- Kotlin Gradle plugin 2.3.0 or newer

Declare the plugin at the same level as the Android Gradle plugin and the Kotlin Gradle plugin, usually all of them in the toplevel `plugins {}`
block with `apply false`. If the plugin is declared in a different build script than AGP or KGP, it cannot see their classes and the build fails
with a `NoClassDefFoundError`.

AGP's built-in Kotlin uses KGP 2.2.10 up to AGP 9.5 unless the build declares a newer one. In Android modules without a Kotlin plugin of their
own, declare `org.jetbrains.kotlin.plugin.serialization` with version 2.3.0 or newer in the same `plugins {}` block as AGP, which raises KGP to
that version. Declaring it only in the module's build script does not.

### IDE sync

In Kotlin Multiplatform modules, a sync in IntelliJ, or in Android Studio with an Android target, runs the generate tasks. In plain
`kotlin("jvm")` modules and Android modules without Kotlin Multiplatform it does not, so the generated classes show as unresolved after a clean.
Run a build once, or add `kmpgenGenerateAll` to "Execute Before Sync" in the Gradle tool window.

### Regenerating

Gradle only tracks the root spec file as an input. Run the generate task with `--rerun` in these cases:

- The spec is split into several files via `$ref` and a referenced file was edited.
- The spec is loaded from a remote `specUri` and the server version changed.

```
./gradlew kmpgenGenerate_<packageName> --rerun
```

## Companion library

The companion library is automatically added as a dependency, when the plugin is added. It centralizes the most important building blocks, all
generated apis need. The library can be used by any project (KMP or non-KMP).

- [Companion Readme](companion/README.md)

```toml
[versions]
kmpgen = "<latest.version>"
# ...

[libraries]
kmpgen-companion = { module = "com.kroegerama.openapi-kmp-gen:companion", version.ref = "kmpgen" }
# ...
```

## CLI

If you just want to generate code without using a gradle plugin, the CLI can be used:

```
NAME
        openapi-kmpgen generate - Generate code from the specified OpenAPI Spec.

SYNOPSIS
        openapi-kmpgen generate [(-a | --generate-all-named-schemas)]
                [--allow-parse-errors] [(-l <limit apis> | --limit-apis <limit apis>)]
                (-o <output directory> | --output <output directory>)
                [(-p <package name> | --package-name <package name>)]
                [(-s | --output-src)] [(-v | --verbose)] [--] <spec file>

OPTIONS
        -a, --generate-all-named-schemas


        --allow-parse-errors
            Try to generate classes, even if parsing errors occur in the spec.

        -l <limit apis>, --limit-apis <limit apis>
            If set, generate only these APIs (set via tag) and their models.
            Comma separated list. Example: "auth,app"

        -o <output directory>, --output <output directory>


        -p <package name>, --package-name <package name>


        -s, --output-src


        -v, --verbose


        --
            This option can be used to separate command-line options from the
            list of argument, (useful when arguments might be mistaken for
            command-line options

        <spec file>
            Spec file (yaml/json). Can be a file or url.
```

## License

```
Copyright 2020 kroegerama

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
