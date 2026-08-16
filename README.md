<div align="center">

# 🍽️ Dining Philosophers Problem
### A Live, Visual Java Concurrency Simulation

<img src="https://img.shields.io/badge/Java-8%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/>
<img src="https://img.shields.io/badge/GUI-Java%20Swing-4E9BCD?style=for-the-badge&logo=java&logoColor=white" alt="Swing"/>
<img src="https://img.shields.io/badge/Concurrency-Threads%20%26%20Semaphores-2E8B57?style=for-the-badge" alt="Concurrency"/>
<img src="https://img.shields.io/badge/Deadlock-Prevented-DC143C?style=for-the-badge" alt="Deadlock Prevented"/>
<img src="https://img.shields.io/badge/License-MIT-6A5ACD?style=for-the-badge" alt="MIT License"/>

<br/>

<img src="https://img.shields.io/badge/status-active-success?style=flat-square&color=brightgreen" alt="status"/>
<img src="https://img.shields.io/badge/platform-Windows%20%7C%20macOS%20%7C%20Linux-informational?style=flat-square&color=blueviolet" alt="platform"/>
<img src="https://img.shields.io/badge/build-single%20file-blue?style=flat-square" alt="single file"/>

**A multithreaded Java Swing app that doesn't just solve the classic
Dining Philosophers problem — it lets you *watch* the solution work,
live, thread by thread.**

</div>

<br/>

<p align="center">
  <img src="screenshots/screenshot-02-running.png" width="85%" alt="Simulation running screenshot"/>
</p>

<br/>

## 📚 Table of Contents

| | | |
|---|---|---|
| 🧠 [Overview](#-overview) | ✨ [Features](#-features) | 🖼️ [Screenshots](#️-screenshots) |
| 📋 [Requirements](#-requirements) | 🚀 [Getting Started](#-getting-started) | ⚙️ [How It Works](#️-how-it-works) |
| 🗂️ [Project Structure](#️-project-structure) | 🔭 [Possible Extensions](#-possible-extensions) | 📄 [License](#-license) |

<br/>

## 🧠 Overview

> The **Dining Philosophers problem**, posed by Edsger Dijkstra in 1965,
> is one of the most famous illustrations of synchronization challenges
> in concurrent computing.

Five philosophers sit around a circular table. Between each adjacent pair
lies a single chopstick, and each philosopher needs **both** chopsticks
beside them to eat. Everyone alternates between **thinking** and
**eating**, forever. The challenge is making sure the system never runs
into:

| Problem | Description |
|---|---|
| 🔒 **Deadlock** | Every philosopher grabs their left chopstick simultaneously, then waits forever for their right — total gridlock. |
| 🍽️ **Starvation** | The scheduling is technically deadlock-free, but one unlucky philosopher never actually gets to eat. |

This project solves both using **Java semaphores** for mutual exclusion
and an **asymmetric chopstick-acquisition order** that structurally
eliminates the circular wait — then renders the entire thing as a live,
color-coded Swing GUI so the synchronization logic is something you can
*see happen*, not just reason about on paper.

<br/>

## ✨ Features

- 🧵 **5 independent philosopher threads**, each cycling through
  `Thinking → Hungry → Eating` on its own randomized schedule.
- 🔐 **Semaphore-based chopstick locking** using
  `java.util.concurrent.Semaphore` — one binary semaphore per chopstick,
  acting as a clean mutex.
- 🛡️ **Deadlock prevention** via asymmetric lock ordering — a minimal,
  elegant fix with no global lock and no external arbitrator required.
- 🎨 **Live animated GUI** with a circular dining table:
  - 🩶 Gray = Thinking
  - 🟡 Amber = Hungry (waiting on chopsticks)
  - 🟢 Green = Eating
  - Chopsticks drawn green (free) or red (currently held)
- 🔢 **Per-philosopher meal counters** to visually confirm fairness —
  no philosopher starves, even over long runs.
- 📜 **Live event log** with a timestamped trace of every think / wait /
  acquire / eat / release action across all threads.
- ▶️ **Start / Stop / Reset controls** for full interactive control.
- 🧹 **Clean shutdown** — stopping the simulation interrupts and joins
  every philosopher thread without ever freezing the UI.

<br/>

## 🖼️ Screenshots

<table>
<tr>
<td width="50%"><img src="screenshots/screenshot-01-idle.png" alt="Idle state"/><br/><div align="center"><b>Idle</b><br/><sub>All philosophers thinking, all chopsticks free</sub></div></td>
<td width="50%"><img src="screenshots/screenshot-02-running.png" alt="Running state"/><br/><div align="center"><b>Running</b><br/><sub>Mixed eating / hungry / thinking states in real time</sub></div></td>
</tr>
<tr>
<td width="50%"><img src="screenshots/screenshot-03-running.png" alt="Running, contention"/><br/><div align="center"><b>Chopstick Contention</b><br/><sub>Threads actively competing for shared resources</sub></div></td>
<td width="50%"><img src="screenshots/screenshot-04-running.png" alt="Running, fair meal counts"/><br/><div align="center"><b>Fair Scheduling</b><br/><sub>Meal counts climb evenly — no starvation</sub></div></td>
</tr>
<tr>
<td width="50%"><img src="screenshots/screenshot-05-stopped.png" alt="Stopped state"/><br/><div align="center"><b>Stopped</b><br/><sub>All threads interrupted and joined cleanly</sub></div></td>
<td width="50%"><img src="screenshots/screenshot-06-stopped.png" alt="Stopped, event log"/><br/><div align="center"><b>Full Event Log</b><br/><sub>Complete trace of the shutdown sequence</sub></div></td>
</tr>
</table>

<br/>

## 📋 Requirements

| Requirement | Details |
|---|---|
| ☕ JDK | Version 8 or later (developed & tested on JDK 21) |
| 🖥️ Platform | Windows, macOS, or Linux — any desktop environment with a display |
| 📦 Dependencies | **None** — pure Java SE (Swing, AWT, `java.util.concurrent`) |

> This is a native desktop Swing application, not a web app — it needs a
> local display to run.

<br/>

## 🚀 Getting Started

**1. Get the code**

```bash
git clone <this-repository-url>
cd dining-philosophers-java
```

**2. Compile**

```bash
javac DiningPhilosophers.java
```

**3. Run**

```bash
java DiningPhilosophers
```

**4. Interact**

Click **▶️ Start Simulation** to launch the philosopher threads. Use
**⏹️ Stop Simulation** to pause them, and **🔄 Reset** to clear state and
run again. Watch the event log at the bottom for a live, human-readable
trace of every lock acquisition and release.

<br/>

## ⚙️ How It Works

### 🧵 Concurrency Model

- Each philosopher runs on its own `Thread`, executing an independent
  think → get hungry → eat loop indefinitely.
- Each of the 5 chopsticks is a `Semaphore(1)` — a binary semaphore
  functioning as a mutex, guaranteeing only one philosopher can hold a
  given chopstick at a time.
- Shared UI-facing state (`state`, `mealsEaten`, `chopstickInUse`) lives
  in `AtomicReferenceArray` / `AtomicIntegerArray`, giving the Swing
  repaint timer lock-free, thread-safe reads without adding contention
  on the philosophers' hot path.
- A `javax.swing.Timer` repaints the UI on the Event Dispatch Thread
  every 100ms, fully decoupling rendering from the worker threads —
  philosopher threads never touch Swing components directly.

### 🛡️ Deadlock Prevention Strategy

The naive solution — every philosopher picks up their **left** chopstick
first, then their **right** — can deadlock: if all five reach for their
left chopstick at the same instant, every philosopher ends up holding one
chopstick and waiting forever for the other. This is the textbook
**circular wait** condition.

This project breaks that symmetry with one simple rule:

> 🔑 Every philosopher picks up **left → right** — **except the last
> philosopher**, who picks up **right → left**.

```java
if (id == NUM_PHILOSOPHERS - 1) {
    first  = right;   // last philosopher reaches for the shared
    second = left;    // chopstick in the opposite order
} else {
    first  = left;
    second = right;
}
```

Because one philosopher's acquisition order is reversed, at least one
pair of neighbors is always contending for the *same* chopstick first.
It becomes structurally impossible for all five philosophers to
simultaneously hold exactly one chopstick each while blocked on the
other — eliminating the circular wait and guaranteeing the system can
**never** deadlock, no matter how the threads are scheduled or how long
the simulation runs.

<br/>

## 🗂️ Project Structure

```
.
├── DiningPhilosophers.java   # Single-file application: model, GUI, and threads
├── README.md                 # This file
├── LICENSE                   # MIT license
├── .gitignore                # Ignores compiled .class files, IDE clutter
└── screenshots/               # Screenshots used throughout this README
    ├── screenshot-01-idle.png
    ├── screenshot-02-running.png
    ├── screenshot-03-running.png
    ├── screenshot-04-running.png
    ├── screenshot-05-stopped.png
    └── screenshot-06-stopped.png
```

The entire application lives in a single file for easy reading and
compilation, organized into clearly commented sections:

| Section | Responsibility |
|---|---|
| Constants & shared state | Semaphores, atomic state arrays, timing configuration |
| `buildUI()` | Assembles the Swing window: table panel, controls, event log |
| `startSimulation()` / `stopSimulation()` / `resetSimulation()` | Lifecycle management for philosopher threads |
| `philosopherLifecycle(id)` | The core concurrency logic — think, acquire, eat, release |
| `TablePanel` *(inner class)* | Custom-painted table, philosophers, and chopsticks |

<br/>

## 🔭 Possible Extensions

Ideas for taking this project further:

- 🔄 Swap the asymmetric-ordering fix for a **resource-hierarchy** or
  **arbitrator/waiter** solution and compare behavior side by side.
- ⏱️ Add a **starvation detector** that flags any philosopher who hasn't
  eaten within a configurable time window.
- 🎛️ Make the number of philosophers configurable at runtime via the UI.
- 🐢🐇 Add adjustable think/eat speed sliders to stress-test the
  simulation under different timing conditions.
- 📊 Log throughput statistics (meals per minute) to benchmark different
  locking strategies against each other.

<br/>

## 📄 License

This project is released under the **[MIT License](LICENSE)** — free to
use, modify, and build on for learning, teaching, or your own projects.

<br/>

<div align="center">

**Built to make a classic concurrency problem something you can actually *watch* happen.**

<img src="https://img.shields.io/badge/Made%20with-Java%20%E2%98%95-ED8B00?style=flat-square" alt="Made with Java"/>

</div>
