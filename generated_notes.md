# MultiCore

## Overview

Minecraft builds the 3D shape of every chunk it shows you in the background, then draws the result.
That chunk building runs on one big shared helper pool that also handles world generation, resource
loading, and other background jobs, so chunk building often waits its turn, and while it waits your
other cores are not helping with it.

MultiCore gives chunk building its own dedicated set of worker threads, sized automatically for the
number of cores your machine actually reports. Chunk building no longer sits behind unrelated jobs,
so the work spreads over your cores and terrain appears with less waiting after fast travel, while
the main game thread waits less for work that could have happened elsewhere.

Nothing about how the world looks, generates, or behaves changes. MultiCore only changes which
thread does the chunk building.

## Features

- Detects your usable logical CPU cores automatically, including cases where the operating system or
  a virtual machine only gives Minecraft part of the machine.
- Runs chunk building on a dedicated worker pool instead of the pool shared with everything else.
- Leaves one core free for the game thread and the render thread, so the game itself is never
  starved by the workers.
- Never oversubscribes your CPU. Requesting more threads than your cores allows is capped to the
  safe amount.
- Worker threads only exist while they are needed, they shut down cleanly when you quit, and they
  can never keep the game running after you close it.
- Works entirely client side. It has no effect on servers, does not require anything from them, and
  is safe to use on any multiplayer server that allows client mods.

## How to Use

Just install it and play. There is nothing to bind, click, or type.

On first launch a small settings file appears in your Minecraft config folder where you can tweak two
values:

- **enabled**: set to `false` to turn MultiCore off and go back to Minecraft's own threading.
- **workerThreads**: the number of worker threads. `0` means automatic, which is your detected core
  count minus one. Any number you enter is capped at that automatic amount, so you cannot accidentally
  make it harm your framerate.

Changes take effect the next time you start the game.

## Tips & Tricks

- Leave `workerThreads` at `0` unless you have a specific reason. Automatic already uses every core
  that is safe to use.
- On laptops or small form factor PCs that get hot, lowering the value a little can keep temperatures
  and fan noise down with barely any difference in chunk loading speed.
- MultiCore stacks well with other performance mods, because it does not change rendering, world
  generation, or game logic.
- If you ever want to compare, set `enabled=false` and restart. You get exactly vanilla behaviour
  back, with no leftover settings or data to clean up.

## Known Limitations

- The benefit depends on your hardware. On a 2 core machine there is only one core left for workers,
  so the difference is small. On 6, 8, or more cores it is much more noticeable.
- Chunk building is only one of the jobs Minecraft runs in the background. MultiCore deliberately
  does not touch world generation, resource loading, or anything else, since moving those can cause
  instability.
- Loading the game, opening menus, and starting a world rely on lots of other work that MultiCore
  does not accelerate.
- A single very heavy chunk, such as a large redstone machine, still has to be built as one job and
  cannot be split across cores.
- The visible improvement shows up mostly when flying or moving quickly through the world, where
  lots of chunks need building at once.
- MultiCore adds no items, blocks, mobs, or textures, so there is no custom art to swap out and
  nothing new appears in game.
