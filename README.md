<h1 align="center">
  <img src=".github/logo.png" alt="time control thumbnail" width="300">
</h1>

<div align="center">

[![modrinth](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg)](https://modrinth.com/mod/time-controller)
[![github](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/github_vector.svg)](https://github.com/xhyrom/timecontrol)

![fabric](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg)
![quilt](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/quilt_vector.svg)

[![ko-fi](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/donate/kofi-singular-alt_vector.svg)](https://ko-fi.com/xhyrom)

</div>

**Time Control** lets you speed up, slow down, and stop time in Minecraft with three magic items.

## What is Time Control?

Time Control is a Fabric mod that gives you control over the flow of time. Use the Time Accelerator, Time Decelerator, and Time Stopper to change how fast the world ticks. The mod works on both the client and the server.

## How do I use it?

The items are obtained in creative mode or with commands. They have no survival recipes.

- **Time Accelerator** speeds time up. Each use adds 50% above 100%, or doubles the rate below 100%, up to 800%.
- **Time Decelerator** slows time down. Each use subtracts 50% above 100%, or halves the rate below 100%, down to 3.125%.
- **Time Stopper** stops time completely. Use it again to resume.

While holding one of the items, an overlay shows the current time rate. Operators can also use `/timecontrol accelerate`, `/timecontrol decelerate`, `/timecontrol stop`, and `/timecontrol set <0.03125-8.0>`.

### Minecraft versions

- **Fabric:** 1.19.3–1.19.4, 1.20–1.20.1, 1.20.4, 1.21–1.21.3, 1.21.4–1.21.11, 26.1–26.4.1.

Choose the jar whose version range includes your game. Fabric builds need Fabric API; builds for 26.x also need Fabric Loader 0.20.1 or later and Java 25. Quilt can load the Fabric build.

## Building

Each Minecraft version group lives on its own branch (`1.21.11`, `26.1`, `26.2`, `26.3`, `26.4`, ...). Check out the branch for the version you want and run the Gradle wrapper:

```sh
git switch 1.21.11
./gradlew build
```

Use JDK 21 for branches up to 1.21.11 and JDK 25 for 26.x branches. The built jar is written to `build/libs/`.

See the [end-to-end test](e2e/README.md) to run a real headless client.

## License

This project is licensed under the [Apache License 2.0](LICENSE).
