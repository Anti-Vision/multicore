<p align="center">
  <img src="assets/multicore-logo.svg" alt="MultiCore logo" width="180">
</p>

# MultiCore

<p align="center">
  <a href="https://github.com/Anti-Vision/multicore/blob/main/LICENSE">
    <img src="https://img.shields.io/github/license/Anti-Vision/multicore?label=LICENSE&color=blue&style=for-the-badge" alt="License">
  </a>
  <a href="https://github.com/Anti-Vision/multicore/releases">
    <img src="https://img.shields.io/github/v/release/Anti-Vision/multicore?label=LATEST%20VERSION&style=for-the-badge&color=blue" alt="Latest Version">
  </a>
  <a href="https://github.com/Anti-Vision/multicore/issues">
    <img src="https://img.shields.io/github/issues/Anti-Vision/multicore?label=ISSUES&style=for-the-badge&color=green" alt="Open Issues">
  </a>
  <a href="https://github.com/Anti-Vision/multicore/commits/main/">
    <img src="https://img.shields.io/github/last-commit/Anti-Vision/multicore?label=LAST%20COMMIT&color=green&style=for-the-badge" alt="Last Commit">
  </a>
</p>

Better CPU utilisation for Minecraft.\
MultiCore aims to improve Minecraft's CPU utilisation by distributing suitable background workloads across multiple CPU cores.

## Quick Info

- **Client-Side Only.**
- **Required Dependencies:** [Fabric API](https://modrinth.com/mod/fabric-api).
- **Fabric Version:** Use **0.20.1** or higher.

## Features

- **Multi-Core Processing:** Uses available logical CPU threads for supported background tasks.
- **Optimised Chunk Meshing:** Distributes chunk meshing workloads across worker threads.
- **Automatic Operation:** Works automatically after launching Minecraft.
- **Client-Side:** No server installation required.
- **Lightweight:** No extra menus, commands, HUD elements, or keybinds.

## How It Works

Minecraft has several workloads that can run independently. MultiCore uses a dedicated worker pool to handle supported tasks in parallel, helping make better use of available CPU resources without interfering with the main game and rendering threads.

**Note:** Not every Minecraft task can safely run across multiple cores. MultiCore focuses on workloads that support parallel processing.

## Other

<p align="left">
  <a href="https://modrinth.com/mod/multi-core">
    <img src="https://img.shields.io/modrinth/dt/multi-core?label=DOWNLOADS&style=for-the-badge&color=green&logo=modrinth&logoColor=white" alt="Modrinth Downloads">
  </a>
</p>

- If you find a bug or would like to suggest something, do so on our [Discord](https://discord.gg/T5mMeaBDbY) or [GitHub](https://github.com/Anti-Vision/multicore/issues).
- This is a one-man project, and suggestions, bug reports, and contributions are appreciated.
- **Tags:** MultiCore, Performance, Optimisation, CPU, Multithreading, Fabric, Minecraft.
