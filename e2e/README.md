# End-to-end test

HeadlessMC runs a real Minecraft client with an offline account on a private Xvfb
display. The test creates a creative world with commands enabled, checks the
`/timecontrol` commands and their boundaries, gives the Time Accelerator, Time
Decelerator and Time Stopper, uses them, and checks the command feedback and
held-item overlay. It also checks that game time runs faster at 800%, freezes
while stopped, and resumes afterwards.

On Linux, install Python 3 (standard library only), Xvfb, xdotool, ImageMagick,
Mesa software rendering with EGL (used by Minecraft 26.3+) and x11-xserver-utils. Use Java 25 for HeadlessMC and
pass the game's JDK with `--game-java /path/to/jdk` (repeatable; `JAVA_HOME_*`
is detected automatically). Downloads need internet access. Run one test at a
time.

```sh
./gradlew build
python3 e2e/run.py --minecraft 26.4.1 --jar build/libs
```

`--jar` also accepts an exact jar path. `build/e2e/` (override with `--work`)
holds cached downloads, `screenshots/fabric-<minecraft>/`, launcher `logs/` and
`players/*/logs/latest.log`. Each run recreates the test player directories.

To cover another release, run its jar locally and add its Minecraft version to
the `e2e` matrix in `.github/workflows/build.yml`. Check the English button
labels in `run.py` and the overlay text in `src/main/resources/assets/timecontrol/lang/en_us.json`
when Minecraft changes them.
