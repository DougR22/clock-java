/*
 * This moveable resizable clock was generated in VS Code by Codex GPT-6.2 Sol with Medium reasoning effort.
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** A resizable desktop clock that displays the local time and date. */
public class Clock {
    private static final DateTimeFormatter CLOCK_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss  EEE M/d", Locale.ENGLISH);
    // Measure the longest display format so the clock has room for two-digit months and days.
    private static final String WIDEST_DISPLAY = "00:00:00  Wed 12/31";
    private static final Font CLOCK_FONT = new Font(Font.MONOSPACED, Font.BOLD, 16);
    private static final int RESIZE_MARGIN = 8;
    private static final int MIN_WIDTH = 100;
    private static final int MIN_HEIGHT = 44;
    private static final Color[] BACKGROUND_COLORS = {
        new Color(0x000080), // Dark blue
        new Color(0xFF9200), // Orange
        new Color(0xFFD600), // Yellow
        new Color(0x2EA043), // Green
        new Color(0x2155CD), // Blue
        new Color(0x4B0082), // Indigo
        new Color(0x8425AC), // Violet
        Color.BLACK
    };
    private static final int STARTUP_COLOR_INDEX = BACKGROUND_COLORS.length - 1;
    private static final int[][] DRAG_CURSORS = {
        {Cursor.NW_RESIZE_CURSOR, Cursor.N_RESIZE_CURSOR, Cursor.NE_RESIZE_CURSOR},
        {Cursor.W_RESIZE_CURSOR, Cursor.MOVE_CURSOR, Cursor.E_RESIZE_CURSOR},
        {Cursor.SW_RESIZE_CURSOR, Cursor.S_RESIZE_CURSOR, Cursor.SE_RESIZE_CURSOR}
    };

    public static void main(String[] args) {
        // Create the Swing interface on the event dispatch thread.
        SwingUtilities.invokeLater(Clock::showWindow);
    }

    private static void showWindow() {
        JLabel timeLabel = new JLabel(WIDEST_DISPLAY, SwingConstants.CENTER);
        timeLabel.setFont(CLOCK_FONT);
        timeLabel.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        timeLabel.setOpaque(true);
        setClockColors(timeLabel, STARTUP_COLOR_INDEX);
        timeLabel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                fitClockFont(timeLabel);
            }
        });

        JFrame window = new JFrame("Digital Clock");
        window.setUndecorated(true);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.add(timeLabel, BorderLayout.CENTER);
        enableMouseControls(window, timeLabel);
        window.setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));
        window.pack();
        window.setLocationRelativeTo(null);
        timeLabel.setText(LocalDateTime.now().format(CLOCK_FORMAT));
        window.setVisible(true);

        // Poll several times per second so the label updates soon after the second changes.
        Timer timer = new Timer(200, event -> timeLabel.setText(LocalDateTime.now().format(CLOCK_FORMAT)));
        timer.start();
    }

    private static void fitClockFont(JLabel timeLabel) {
        Insets padding = timeLabel.getInsets();
        int width = timeLabel.getWidth() - padding.left - padding.right;
        int height = timeLabel.getHeight() - padding.top - padding.bottom;
        int smallest = 1;
        int largest = Math.max(smallest, height);
        // Binary-search for the largest font that fits within the padded label.
        while (smallest < largest) {
            int size = smallest + (largest - smallest + 1) / 2;
            FontMetrics metrics = timeLabel.getFontMetrics(CLOCK_FONT.deriveFont((float) size));
            if (metrics.stringWidth(WIDEST_DISPLAY) <= width && metrics.getHeight() <= height) {
                smallest = size;
            } else {
                largest = size - 1;
            }
        }
        if (timeLabel.getFont().getSize() != smallest) {
            timeLabel.setFont(CLOCK_FONT.deriveFont((float) smallest));
        }
    }

    // On either axis, -1 marks the near edge, 1 the far edge, and 0 the interior.
    private static int resizeDirection(int position, int length) {
        if (position < RESIZE_MARGIN) {
            return -1;
        }
        return position >= length - RESIZE_MARGIN ? 1 : 0;
    }

    private static void setClockColors(JLabel timeLabel, int colorIndex) {
        timeLabel.setBackground(BACKGROUND_COLORS[colorIndex]);
        if (colorIndex == STARTUP_COLOR_INDEX) {
            timeLabel.setForeground(Color.GREEN);
        } else {
            timeLabel.setForeground(colorIndex >= 1 && colorIndex <= 3 ? Color.BLACK : Color.WHITE);
        }
    }

    private static void enableMouseControls(JFrame window, JLabel timeLabel) {
        MouseAdapter dragHandler = new MouseAdapter() {
            private Point dragStart;
            private Rectangle startBounds;
            private int horizontalEdge;
            private int verticalEdge;
            private int colorIndex = STARTUP_COLOR_INDEX;
            private boolean dragged;

            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && !dragged) {
                    colorIndex = (colorIndex + 1) % BACKGROUND_COLORS.length;
                    setClockColors(timeLabel, colorIndex);
                }
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                int column = resizeDirection(event.getX(), timeLabel.getWidth()) + 1;
                int row = resizeDirection(event.getY(), timeLabel.getHeight()) + 1;
                timeLabel.setCursor(Cursor.getPredefinedCursor(DRAG_CURSORS[row][column]));
            }

            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    dragged = false;
                    // Use screen coordinates because the label can move or resize during the drag.
                    dragStart = event.getLocationOnScreen();
                    startBounds = window.getBounds();
                    horizontalEdge = resizeDirection(event.getX(), timeLabel.getWidth());
                    verticalEdge = resizeDirection(event.getY(), timeLabel.getHeight());
                }
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                if (dragStart == null) {
                    return;
                }
                int dx = event.getXOnScreen() - dragStart.x;
                int dy = event.getYOnScreen() - dragStart.y;
                // Remember any movement so a drag cannot also cycle the background color.
                dragged |= dx != 0 || dy != 0;
                // Dragging the interior moves the window. Dragging an edge or corner resizes it.
                if (horizontalEdge == 0 && verticalEdge == 0) {
                    window.setLocation(startBounds.x + dx, startBounds.y + dy);
                    return;
                }

                int width = Math.max(MIN_WIDTH, startBounds.width + horizontalEdge * dx);
                int height = Math.max(MIN_HEIGHT, startBounds.height + verticalEdge * dy);
                int x = startBounds.x;
                int y = startBounds.y;
                // Anchor the opposite edge when resizing from the left or top, even at the minimum size.
                if (horizontalEdge < 0) {
                    x += startBounds.width - width;
                }
                if (verticalEdge < 0) {
                    y += startBounds.height - height;
                }
                window.setBounds(x, y, width, height);
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    dragStart = null;
                    mouseMoved(event);
                }
            }
        };
        timeLabel.addMouseListener(dragHandler);
        timeLabel.addMouseMotionListener(dragHandler);
    }
}
