<p align="center">
    <img src="assets/composed-banner.webp" alt="Composed — Compose without Overdose.">
</p>

<p align="center">
    <img src="https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin Version">
    <img src="https://img.shields.io/badge/Compose-Multiplatform-4285F4" alt="Compose Multiplatform">

<a href="https://android-arsenal.com/api?level=21">
    <img src="https://img.shields.io/badge/API-21%2B-brightgreen.svg?style=flat" alt="API 21+">
</a>

<a href="https://central.sonatype.com/artifact/io.github.w2sv/composed-core">
    <img src="https://img.shields.io/maven-central/v/io.github.w2sv/composed-core" alt="Maven Central">
</a>

<a href="https://w2sv.github.io/Composed/">
    <img src="https://img.shields.io/badge/docs-API_reference-blue" alt="API Reference">
</a>

<a href="https://w2sv.github.io/Composed/playground/">
    <img src="https://img.shields.io/badge/playground-WebAssembly-654FF0?logo=webassembly&logoColor=white" alt="WebAssembly Playground">
</a>

<a href="https://github.com/w2sv/Composed/actions/workflows/build.yaml">
    <img src="https://github.com/w2sv/Composed/actions/workflows/build.yaml/badge.svg" alt="Build">
</a>

<img src="https://img.shields.io/github/license/w2sv/Composed" alt="License">
</p>

<p align="center">
    <img src="https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white" alt="Android">
    <img src="https://img.shields.io/badge/iOS-000000?logo=apple&logoColor=white" alt="iOS">
    <img src="https://img.shields.io/badge/JVM%2FDesktop-4C2A73?logo=openjdk&logoColor=white" alt="JVM and Desktop">
    <img src="https://img.shields.io/badge/Wasm-654FF0?logo=webassembly&logoColor=white" alt="WebAssembly">
</p>

---

<p align="center">
    <b>Reusable building blocks and utilities for Compose Multiplatform.</b>
</p>

Composed extends [Compose Multiplatform](https://github.com/jetbrains/compose-multiplatform) with focused APIs for recurring UI problems — from small utilities for state, effects, and modifier composition to reusable animation controllers, layouts, gesture and focus coordination, and Material 3 extensions.
The library aims to fill practical gaps in the Compose API without introducing a framework, design system, or opinionated component library.

See the [API reference](https://w2sv.github.io/Composed/) for the full documentation, or check out the interactive [Playground](https://w2sv.github.io/Composed/playground/) in the browser (currently not looking great on phone screens tho).

## ✨ API highlights

<details>
<summary><strong>Modifier composition</strong></summary>
<br>

Conditionally build modifier chains without repeatedly starting from `Modifier`:

```kotlin
Modifier
    .padding(16.dp)
    .then {
        when {
            isSelected -> background(Color.Green)
            isDisabled -> alpha(0.5f)
            else -> this
        }
    }
    .thenIf(isFocused) {
        border(1.dp, Color.Blue)
    }
    .thenIfNotNull(backgroundColor) {
        background(it)
    }
```

</details>

<details>
<summary><strong>Deferred padding</strong></summary>
<br>

Read animated state inside `deferredPadding` so changes can update layout without recomposing the caller.
Reading `expansionProgress.value` in a `Modifier.padding` argument would also trigger recomposition.

```kotlin
Modifier.deferredPadding(
    top = { lerp(0.dp, 16.dp, expansionProgress.value) }
)
```

</details>

<details>
<summary><strong>Shake animation</strong></summary>
<br>

Apply a configurable horizontal shake animation:

```kotlin
val shakeController = rememberShakeController(
    amplitude = 20.dp,
    durationMillis = 400,
    frequencyHz = 8f,
    decay = 0.5f
)

Box(modifier = Modifier.shakenBy(shakeController))

scope.launch {
    shakeController.shake()
}
```

</details>

<details>
<summary><strong>Lazy grid item entrances</strong></summary>
<br>

Stagger lazy grid items from the edge associated with the current scroll direction:

```kotlin
val gridState = rememberLazyGridState()
val entranceState = rememberLazyGridItemEntranceState(gridState)

LazyVerticalGrid(
    columns = GridCells.Fixed(3),
    state = gridState
) {
    items(
        items = products,
        key = { it.id }
    ) { product ->
        ProductCard(
            product = product,
            modifier = Modifier.animateLazyGridItemEntrance(
                itemKey = product.id,
                state = entranceState,
                delay = LazyGridItemEntranceDelay.diagonal(
                    mainAxisInterval = 200.milliseconds,
                    crossAxisInterval = 100.milliseconds
                )
            )
        )
    }
}
```

The API also supports horizontal grids. You can implement your own LazyGridItemEntranceDelay strategies,
configure whether an item animation should be shown on every composition or only once per key, and more.

</details>

<details>
<summary><strong>Animated spacing rows and columns</strong></summary>
<br>

Using `AnimatedVisibility` inside a stock `Column(verticalArrangement = Arrangement.spacedBy(...))` leaves the
arrangement spacing outside the visibility animation. The child collapses, but the full gap remains until composition
changes, which can produce an empty gap or a visible jump. `AnimatedSpacingColumn` animates that spacing together with
the child's occupied height and keeps the gaps on both sides symmetric. `AnimatedSpacingRow` provides the equivalent
behavior for a horizontal layout.

```kotlin
// The 12.dp gaps do not participate in AnimatedVisibility's transition.
Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    AnimatedVisibility(visible = firstVisible) { FirstFilter() }
    AnimatedVisibility(visible = secondVisible) { SecondFilter() }
}
```

Use the animated-spacing scope instead:

```kotlin
@OptIn(ExperimentalAnimatedSpacingApi::class)
@Composable
fun FilterList(filters: List<Filter>, selectedFilters: Set<Filter>) {
    AnimatedSpacingColumn(
        spacing = 12.dp,
        horizontalAlignment = Alignment.Start,
        animation = AnimatedSpacingColumnAnimation(animationSpec = spring())
    ) {
        filters.forEach { filter ->
            AnimatedVisibility(
                visible = filter in selectedFilters,
                label = "${filter.id}:visibility"
            ) {
                FilterChip(
                    selected = true,
                    onClick = { /* ... */ },
                    label = { Text(filter.label) }
                )
            }
        }
    }
}
```

Both layouts retain the respective stock scope's weight and alignment modifiers, including alignment lines and row
baselines. Animated weighted children progressively release and redistribute their allocation as they disappear.
Ordinary weighted children follow the stock `Row` and `Column` allocation behavior.

These are eager experimental layouts, not lazy containers or drop-in replacements for every `Row`/`Column` arrangement.
They support fixed spacing, and animated weight redistribution costs more than ordinary weight measurement. See the API
reference for the complete behavior and limitations, or read the concise
[implementation notes](docs/animated-spacing.md) for measurement, rounding, and performance details.

</details>

<details>
<summary><strong>Slot-based TLayout (Android)</strong></summary>
<br>

`TLayout` places a required central slot between optional leading and trailing slots. An optional below slot
aligns with the central slot by default. Override individual anchors and add margins to adjust the spacing and
alignment. This example extends the supporting content to the parent's end edge.

```kotlin
import com.w2sv.composed.layout.Margins
import com.w2sv.composed.layout.TLayout

TLayout(Modifier.fillMaxWidth()) {
    leading { Icon(icon, contentDescription = null) }
    central(margins = Margins(start = 8.dp, end = 8.dp)) {
        Text("Notifications")
    }
    trailing { Switch(checked = enabled, onCheckedChange = onEnabledChange) }
    below(
        margins = Margins(top = 4.dp),
        anchors = { defaults.copy(end = parent.end) }
    ) {
        Text("Get alerts for new messages.")
    }
}
```

</details>

<details>
<summary><strong>Snackbar launching</strong></summary>
<br>

Show snackbars from event handlers without manually carrying around a `SnackbarHostState`, `CoroutineScope`, and, on Android, a `Context`:

```kotlin
val snackbarLauncher = rememberSnackbarLauncher(snackbarHostState)

Button(
    onClick = {
        snackbarLauncher.show { MySnackbarVisuals(message = getString(R.string.saved)) }
    }
) {
    Text("Save")
}
```

Compared to the usual pattern:

```kotlin
val scope = rememberCoroutineScope()
val context = LocalContext.current

Button(
    onClick = {
        scope.launch {
            snackbarHostState.showSnackbar(
                MySnackbarVisuals(
                    message = context.getString(R.string.saved)
                )
            )
        }
    }
) {
    Text("Save")
}
```

`SnackbarLauncher` keeps coroutine launching and snackbar presentation behind one non-suspending API while still exposing the current snackbar state and explicit replacement or dismissal operations.
For suspending snackbar display, you may use the `SnackbarController`.

</details>

<details>
<summary><strong>Focus clearing</strong></summary>
<br>

Coordinate focus clearing from anywhere in the composition without passing around a `FocusManager`:

```kotlin
val focusClearingController = rememberFocusClearingController()

focusClearingController.Bind()

Column(modifier = Modifier.clearFocusOnTap(focusClearingController)) {
    // ...
}

Button(onClick = focusClearingController::requestClearFocus) {
    Text("Clear focus")
}
```

`FocusClearingController` can also automatically clear focus when the IME transitions from visible
to hidden.

</details>

## 📦 Modules

| Module                 | Description                                                                        |
|------------------------|------------------------------------------------------------------------------------|
| `composed-animation`   | Reusable animation controllers, animated spacing layouts, and lazy-grid entrances. |
| `composed-core`        | General-purpose Compose utilities. Contains also Android-only utilities.           |
| `composed-layout`      | Slot-based `TLayout` with configurable ConstraintLayout anchors (Android).          |
| `composed-material3`   | Utilities and extensions for Compose Material 3 layouts, drawers, and snackbars.   |
| `composed-navigation3` | Type-safe back stacks and guarded navigation utilities for Navigation 3.           |

## 🚀 Installation

Add `composed-layout` to an Android module or the `androidMain` dependencies of a multiplatform module.
Include `google()` in your dependency repositories to resolve AndroidX ConstraintLayout.

### Inline

```kotlin
dependencies {
    implementation("io.github.w2sv:composed-animation:<version>")
    implementation("io.github.w2sv:composed-core:<version>")
    implementation("io.github.w2sv:composed-layout:<version>")
    implementation("io.github.w2sv:composed-material3:<version>")
    implementation("io.github.w2sv:composed-navigation3:<version>")
}
```

### Version Catalog (`libs.versions.toml`)

```toml
[versions]
w2sv-composed = "<version>"

[libraries]
w2sv-composed-animation = { module = "io.github.w2sv:composed-animation", version.ref = "w2sv-composed" }
w2sv-composed-core = { module = "io.github.w2sv:composed-core", version.ref = "w2sv-composed" }
w2sv-composed-layout = { module = "io.github.w2sv:composed-layout", version.ref = "w2sv-composed" }
w2sv-composed-material3 = { module = "io.github.w2sv:composed-material3", version.ref = "w2sv-composed" }
w2sv-composed-navigation3 = { module = "io.github.w2sv:composed-navigation3", version.ref = "w2sv-composed" }
```

**build.gradle.kts:**

```kotlin
dependencies {
    implementation(libs.w2sv.composed.animation)
    implementation(libs.w2sv.composed.core)
    implementation(libs.w2sv.composed.layout)
    implementation(libs.w2sv.composed.navigation3)
    implementation(libs.w2sv.composed.material3)
}
```

## 🖥️ Playground

The [`playground module`](playground) provides Compose Desktop and Wasm browser apps for interactively exploring and testing visual and behavioral APIs.

### Web

Try the playground web app [directly in your browser](https://w2sv.github.io/Composed/playground/).

To run the Wasm app locally:

```kotlin
./gradlew :playground:wasmJsBrowserDevelopmentRun
```

### Desktop

Run the desktop app with:

```kotlin
./gradlew :playground:run [--args=<sample-id>]
```

To see the available sample IDs and detailed usage instructions:

```kotlin
./gradlew :playground:usage
```

## 📄 License

Designed and developed by w2sv (Janek Zangenberg).

Licensed under the [Apache License 2.0](LICENSE).
