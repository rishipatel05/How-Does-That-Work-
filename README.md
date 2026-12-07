# How Does That Work?

Open this directory in Android Studio as a Gradle project. This is based on the supplied repository snapshot; package, build configuration and dependencies are unchanged. MainActivity launches the home layout. The remaining screen states are independently available in Android Studio Compose Preview in PrototypeScreens.kt. To run a different screen on a device temporarily, replace HomeScreen in PrototypeApp with the desired composable inside a Box with the same padding.

- MainActivity.kt: entry point and scaffold.
- PrototypeStyle.kt: palette and static component descriptions.
- FanIllustration.kt: reusable layered Canvas illustration, with static part visibility and highlight parameters.
- PrototypeScreens.kt: home, search results, scan and match, disassembly, individual details, completion and four reassembly states.
- ui/theme/Theme.kt: light palette.

The provided callbacks intentionally default to no-ops. No navigation graph, real search, camera permission, recognition, hit testing, state mutation, database, animation, or 3D rendering is implemented. Preview arguments are sample display data. The Android layout adapts desktop-style hover wording to tap instructions, and uses native serif fonts and simplified artwork. The camera control is text for now; replace with a camera icon during visual polish. Gold buttons use dark text for legibility.