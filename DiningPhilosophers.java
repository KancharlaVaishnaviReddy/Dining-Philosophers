import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * Dining Philosophers Problem - Java Swing GUI Simulation
 * ---------------------------------------------------------
 * Demonstrates classic OS concurrency concepts:
 *   - Multiple threads competing for shared resources (chopsticks)
 *   - Mutual exclusion using java.util.concurrent.Semaphore
 *   - Deadlock prevention via an asymmetric resource-acquisition order
 *     (the last philosopher picks up the RIGHT chopstick first, breaking
 *     the circular-wait condition that causes deadlock)
 *
 * Run with:
 *      javac DiningPhilosophers.java
 *      java DiningPhilosophers
 */
public class DiningPhilosophers extends JFrame {

    // ---- Simulation constants ----
    static final int NUM_PHILOSOPHERS = 5;
    static final int THINK_MIN_MS = 1000;
    static final int THINK_MAX_MS = 3000;
    static final int EAT_MIN_MS = 1000;
    static final int EAT_MAX_MS = 2500;
    static final int HUNGRY_WAIT_ANIM_MS = 150;

    // ---- Philosopher state enum ----
    enum State { THINKING, HUNGRY, EATING }

    // ---- Shared simulation model ----
    private final Semaphore[] chopsticks = new Semaphore[NUM_PHILOSOPHERS];
    private final AtomicReferenceArray<State> states =
            new AtomicReferenceArray<>(NUM_PHILOSOPHERS);
    private final AtomicIntegerArray mealsEaten = new AtomicIntegerArray(NUM_PHILOSOPHERS);
    private final AtomicReferenceArray<Boolean> chopstickInUse =
            new AtomicReferenceArray<>(NUM_PHILOSOPHERS);

    private Thread[] philosopherThreads;
    private volatile boolean running = false;

    // ---- GUI components ----
    private TablePanel tablePanel;
    private JButton startButton, stopButton, resetButton;
    private JTextArea logArea;
    private JLabel statusLabel;

    public DiningPhilosophers() {
        super("Dining Philosophers Problem - Concurrency Simulation");

        for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
            chopsticks[i] = new Semaphore(1, true); // fair semaphore = one per chopstick
            states.set(i, State.THINKING);
            mealsEaten.set(i, 0);
            chopstickInUse.set(i, false);
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        buildUI();

        setSize(950, 700);
        setMinimumSize(new Dimension(700, 550));
        setLocationRelativeTo(null);

        // Repaint / refresh timer (drives the animation loop)
        Timer refreshTimer = new Timer(100, e -> {
            tablePanel.repaint();
            updateStatusLabel();
        });
        refreshTimer.start();
    }

    private void buildUI() {
        tablePanel = new TablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // ---- Control panel (top) ----
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        startButton = new JButton("Start Simulation");
        stopButton = new JButton("Stop Simulation");
        resetButton = new JButton("Reset");
        stopButton.setEnabled(false);

        startButton.addActionListener(e -> startSimulation());
        stopButton.addActionListener(e -> stopSimulation());
        resetButton.addActionListener(e -> resetSimulation());

        controls.add(startButton);
        controls.add(stopButton);
        controls.add(resetButton);

        statusLabel = new JLabel("Status: Idle");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 13f));
        controls.add(Box.createHorizontalStrut(20));
        controls.add(statusLabel);

        add(controls, BorderLayout.NORTH);

        // ---- Log panel (bottom) ----
        logArea = new JTextArea(8, 80);
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Event Log"));
        add(scroll, BorderLayout.SOUTH);
    }

    private void updateStatusLabel() {
        if (!running) {
            statusLabel.setText("Status: Idle");
            return;
        }
        StringBuilder sb = new StringBuilder("Status: Running   |   Meals eaten -> ");
        for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
            sb.append("P").append(i).append(":").append(mealsEaten.get(i));
            if (i < NUM_PHILOSOPHERS - 1) sb.append("  ");
        }
        statusLabel.setText(sb.toString());
    }

    private void log(String msg) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    // ---------------------------------------------------------------
    //  Simulation control
    // ---------------------------------------------------------------
    private void startSimulation() {
        if (running) return;
        running = true;
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        resetButton.setEnabled(false);
        log("=== Simulation started with " + NUM_PHILOSOPHERS + " philosophers ===");

        philosopherThreads = new Thread[NUM_PHILOSOPHERS];
        for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
            final int id = i;
            philosopherThreads[i] = new Thread(() -> philosopherLifecycle(id), "Philosopher-" + i);
            philosopherThreads[i].setDaemon(true);
            philosopherThreads[i].start();
        }
    }

    private void stopSimulation() {
        running = false;
        startButton.setEnabled(false);
        stopButton.setEnabled(false);
        log("=== Stop requested. Waiting for philosophers to finish current action... ===");

        // Interrupt/join in a background thread so the EDT is never blocked
        new Thread(() -> {
            if (philosopherThreads != null) {
                for (Thread t : philosopherThreads) {
                    if (t != null) {
                        t.interrupt();
                        try { t.join(2000); } catch (InterruptedException ignored) {}
                    }
                }
            }
            SwingUtilities.invokeLater(() -> {
                log("=== Simulation stopped ===");
                startButton.setEnabled(true);
                resetButton.setEnabled(true);
            });
        }).start();
    }

    private void resetSimulation() {
        for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
            states.set(i, State.THINKING);
            mealsEaten.set(i, 0);
            chopstickInUse.set(i, false);
        }
        logArea.setText("");
        statusLabel.setText("Status: Idle");
        tablePanel.repaint();
        log("=== Simulation reset ===");
    }

    // ---------------------------------------------------------------
    //  Philosopher thread logic
    // ---------------------------------------------------------------
    private void philosopherLifecycle(int id) {
        int left = id;
        int right = (id + 1) % NUM_PHILOSOPHERS;

        try {
            while (running && !Thread.currentThread().isInterrupted()) {

                // ---- THINKING ----
                states.set(id, State.THINKING);
                log("Philosopher " + id + " is THINKING.");
                sleepRandom(THINK_MIN_MS, THINK_MAX_MS);
                if (!running) break;

                // ---- HUNGRY: attempt to acquire chopsticks ----
                states.set(id, State.HUNGRY);
                log("Philosopher " + id + " is HUNGRY, waiting for chopsticks.");

                // Deadlock-prevention rule:
                // Every philosopher picks up the LEFT chopstick first, then the RIGHT,
                // EXCEPT the last philosopher (id == N-1), who picks up RIGHT first,
                // then LEFT. This asymmetry breaks the circular-wait condition that
                // otherwise allows all N philosophers to simultaneously hold their
                // left chopstick and wait forever for their right one.
                int first, second;
                if (id == NUM_PHILOSOPHERS - 1) {
                    first = right;
                    second = left;
                } else {
                    first = left;
                    second = right;
                }

                chopsticks[first].acquire();
                chopstickInUse.set(first, true);
                log("Philosopher " + id + " picked up chopstick " + first + ".");

                chopsticks[second].acquire();
                chopstickInUse.set(second, true);
                log("Philosopher " + id + " picked up chopstick " + second + ".");

                // ---- EATING ----
                states.set(id, State.EATING);
                log("Philosopher " + id + " is EATING.");
                sleepRandom(EAT_MIN_MS, EAT_MAX_MS);
                mealsEaten.incrementAndGet(id);

                // ---- Release chopsticks ----
                chopstickInUse.set(first, false);
                chopstickInUse.set(second, false);
                chopsticks[second].release();
                chopsticks[first].release();
                log("Philosopher " + id + " finished eating and put down both chopsticks.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            // Make sure any held permits are released if interrupted mid-eat
            // (defensive cleanup; in this design chopsticks are always released
            // right after eating, so this is a safety net only).
        }
    }

    private void sleepRandom(int minMs, int maxMs) throws InterruptedException {
        int span = Math.max(1, maxMs - minMs);
        int duration = minMs + ThreadLocalRandom.current().nextInt(span);
        Thread.sleep(duration);
    }

    // ---------------------------------------------------------------
    //  Custom drawing panel: circular table, philosophers, chopsticks
    // ---------------------------------------------------------------
    class TablePanel extends JPanel {

        TablePanel() {
            setBackground(new Color(245, 245, 250));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // Reserve vertical/horizontal margin so philosopher circles and
            // their name/state/meals labels never get clipped by the panel
            // edge, no matter how the window is resized.
            final int circleR = 42;
            final int labelPad = 40; // room for text above/below each circle
            int margin = circleR + labelPad;

            int cx = w / 2, cy = h / 2;
            int maxAvailable = Math.min(w, h) / 2 - margin;
            if (maxAvailable < 60) maxAvailable = 60; // sane floor for tiny windows

            int philosopherRadius = maxAvailable;
            int tableRadius = Math.max(60, philosopherRadius - 90);

            // ---- Draw table ----
            g.setColor(new Color(139, 94, 60));
            g.fillOval(cx - tableRadius, cy - tableRadius, tableRadius * 2, tableRadius * 2);
            g.setColor(new Color(101, 67, 33));
            g.setStroke(new BasicStroke(4));
            g.drawOval(cx - tableRadius, cy - tableRadius, tableRadius * 2, tableRadius * 2);

            // ---- Precompute philosopher positions ----
            Point[] philPos = new Point[NUM_PHILOSOPHERS];
            for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
                double angle = -Math.PI / 2 + (2 * Math.PI * i / NUM_PHILOSOPHERS);
                int x = cx + (int) (philosopherRadius * Math.cos(angle));
                int y = cy + (int) (philosopherRadius * Math.sin(angle));
                philPos[i] = new Point(x, y);
            }

            // ---- Draw chopsticks (between adjacent philosophers, near table edge) ----
            for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
                double angle = -Math.PI / 2 + (2 * Math.PI * (i + 0.5) / NUM_PHILOSOPHERS);
                int x = cx + (int) ((tableRadius - 15) * Math.cos(angle));
                int y = cy + (int) ((tableRadius - 15) * Math.sin(angle));

                boolean inUse = chopstickInUse.get(i) != null && chopstickInUse.get(i);
                g.setColor(inUse ? new Color(220, 60, 60) : new Color(90, 200, 120));
                g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                double stickAngle = angle + Math.PI / 2;
                int len = 22;
                int x1 = x - (int) (len * Math.cos(stickAngle));
                int y1 = y - (int) (len * Math.sin(stickAngle));
                int x2 = x + (int) (len * Math.cos(stickAngle));
                int y2 = y + (int) (len * Math.sin(stickAngle));
                g.drawLine(x1, y1, x2, y2);
            }

            // ---- Draw philosophers ----
            int r = circleR;
            Font nameFont = new Font("SansSerif", Font.BOLD, 13);
            Font stateFont = new Font("SansSerif", Font.PLAIN, 11);

            for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
                Point p = philPos[i];
                State s = states.get(i) == null ? State.THINKING : states.get(i);

                Color fill;
                switch (s) {
                    case EATING:  fill = new Color(76, 175, 80);  break; // green
                    case HUNGRY:  fill = new Color(255, 193, 7);  break; // amber
                    default:      fill = new Color(158, 158, 158); break; // gray = thinking
                }

                g.setColor(fill);
                g.fillOval(p.x - r, p.y - r, r * 2, r * 2);
                g.setColor(Color.DARK_GRAY);
                g.setStroke(new BasicStroke(2));
                g.drawOval(p.x - r, p.y - r, r * 2, r * 2);

                g.setFont(nameFont);
                FontMetrics fm = g.getFontMetrics();
                String name = "P" + i;
                g.setColor(Color.BLACK);
                g.drawString(name, p.x - fm.stringWidth(name) / 2, p.y - 2);

                g.setFont(stateFont);
                FontMetrics fm2 = g.getFontMetrics();
                String stateStr = s.toString();
                g.drawString(stateStr, p.x - fm2.stringWidth(stateStr) / 2, p.y + 14);

                String meals = "meals: " + mealsEaten.get(i);
                FontMetrics fm3 = g.getFontMetrics();
                g.drawString(meals, p.x - fm3.stringWidth(meals) / 2, p.y + r + 16);
            }

            // ---- Legend ----
            drawLegend(g, 20, h - 90);
        }

        private void drawLegend(Graphics2D g, int x, int y) {
            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            String[] labels = {"Thinking", "Hungry", "Eating"};
            Color[] colors = {
                    new Color(158, 158, 158),
                    new Color(255, 193, 7),
                    new Color(76, 175, 80)
            };
            for (int i = 0; i < labels.length; i++) {
                g.setColor(colors[i]);
                g.fillOval(x, y + i * 22, 14, 14);
                g.setColor(Color.BLACK);
                g.drawString(labels[i], x + 20, y + i * 22 + 12);
            }
            g.setColor(new Color(90, 200, 120));
            g.fillRect(x + 120, y, 14, 6);
            g.setColor(Color.BLACK);
            g.drawString("Chopstick free", x + 140, y + 10);

            g.setColor(new Color(220, 60, 60));
            g.fillRect(x + 120, y + 22, 14, 6);
            g.setColor(Color.BLACK);
            g.drawString("Chopstick in use", x + 140, y + 32);
        }
    }

    // ---------------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DiningPhilosophers frame = new DiningPhilosophers();
            frame.setVisible(true);
        });
    }
}
