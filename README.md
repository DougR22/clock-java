# Java Digital Clock

[Clock.java](Clock.java) is a borderless Swing desktop clock. It shows the local time in 24-hour `HH:mm:ss` format, followed by a three-letter English weekday and a month/day date without leading zeros. For example, `14:05:09  Sun 2/4`.

Code was generated in VS Code by Codex GPT-6.2 Sol with Medium reasoning effort.

## Requirements and launch

Use a JDK with Swing on a computer with a graphical desktop. The single-file launch command requires JDK 11 or later. Swing comes with the JDK.

Open a terminal in the folder containing `Clock.java` and run:

```text
java Clock.java
```

To compile and run in separate steps:

```text
javac Clock.java
java Clock
```

## Controls

- **Move** by holding the left mouse button and dragging the center of the pane.
- **Resize** by dragging any edge or corner. The text scales to fit the pane, which has a minimum size of 100 × 44 pixels.
- **Change colors** by left-clicking the pane. It starts with bright green text on black. Clicks cycle through dark blue, orange, yellow, green, blue, indigo, and violet backgrounds.
- **Close on Windows** by pressing `Alt+F4` while the clock window is active.
