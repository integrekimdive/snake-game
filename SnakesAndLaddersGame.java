import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.swing.border.Border;

public class SnakesAndLaddersGame extends JFrame {
    
    // CONSTANTS
    private static final int BOARD_SIZE = 100;
    private static final int GRID_SIZE = 10;
    private static final int CELL_SIZE = 70;
    private static final int BOARD_WIDTH = GRID_SIZE * CELL_SIZE;
    private static final int BOARD_HEIGHT = GRID_SIZE * CELL_SIZE;
    private static final int PANEL_WIDTH = BOARD_WIDTH + 80;  // Extra padding
    private static final int WINDOW_HEIGHT = BOARD_HEIGHT + 300; // Much more height
    
    // ANIMATION VARIABLES
    private Timer animationTimer;
    private int animationFrame = 0;
    private boolean isAnimating = false;
    private Point animationStart, animationEnd;
    private int animatingPlayer = -1;
    
    // DATA STRUCTURES
    private Map<Integer, Integer> snakes;
    private Map<Integer, Integer> ladders;
    private int[] playerPositions;
    
    // GAME STATE VARIABLES
    private int currentPlayer;
    private int numberOfPlayers;
    private Random random;
    private boolean gameOver;
    private int winner;
    private int lastDiceRoll = 0;
    
    // UI COMPONENTS
    private JPanel gamePanel;
    private JPanel controlPanel;
    private JPanel headerPanel;
    private JButton rollDiceButton;
    private JLabel statusLabel;
    private JLabel diceLabel;
    private JLabel titleLabel;
    private Color[] playerColors;
    private Color[] playerGradients;
    
    public SnakesAndLaddersGame() {
        initializeDataStructures();
        initializeUI();
        initializeGame();
        setupAnimations();
    }
    
    private void initializeDataStructures() {
        snakes = new HashMap<>();
        ladders = new HashMap<>();
        random = new Random();
        
        // Enhanced snake positions
        snakes.put(16, 6);
        snakes.put(47, 26);
        snakes.put(49, 11);
        snakes.put(56, 53);
        snakes.put(62, 19);
        snakes.put(64, 60);
        snakes.put(87, 24);
        snakes.put(93, 73);
        snakes.put(95, 75);
        snakes.put(98, 78);
        
        // Enhanced ladder positions
        ladders.put(1, 38);
        ladders.put(4, 14);
        ladders.put(9, 21);
        ladders.put(21, 42);
        ladders.put(28, 84);
        ladders.put(36, 44);
        ladders.put(51, 67);
        ladders.put(71, 91);
        ladders.put(80, 100);
        
        // Premium color palette
        playerColors = new Color[]{
            new Color(220, 20, 60),    // Crimson
            new Color(30, 144, 255),   // Dodger Blue
            new Color(50, 205, 50),    // Lime Green
            new Color(255, 140, 0),    // Dark Orange
            new Color(138, 43, 226),   // Blue Violet
            new Color(255, 20, 147)    // Deep Pink
        };
        
        // Gradient colors for 3D effect
        playerGradients = new Color[]{
            new Color(255, 99, 132),   // Lighter crimson
            new Color(54, 162, 235),   // Lighter blue
            new Color(75, 192, 192),   // Lighter green
            new Color(255, 159, 64),   // Lighter orange
            new Color(153, 102, 255),  // Lighter violet
            new Color(255, 99, 132)    // Lighter pink
        };
    }
    
    private void initializeUI() {
        setTitle("SNAKES & LADDERS - PREMIUM EDITION");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setResizable(false);
        
        // Set modern look and feel - removed for compatibility
        
        createHeaderPanel();
        createGamePanel();
        createControlPanel();
        
        // Main frame styling
        getContentPane().setBackground(new Color(15, 15, 35)); // Dark blue-black
        
        pack();
        setLocationRelativeTo(null);
        
        // Add subtle shadow effect
        getRootPane().setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedBevelBorder(),
            BorderFactory.createLoweredBevelBorder()
        ));
    }
    
    private void createHeaderPanel() {
        headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(46, 125, 50),
                    getWidth(), getHeight(), new Color(27, 94, 32)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Add glassmorphism effect
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fillRoundRect(10, 10, getWidth() - 20, getHeight() - 20, 15, 15);
            }
        };
        
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(PANEL_WIDTH, 80));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Create title with modern styling
        titleLabel = new JLabel("SNAKES & LADDERS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setOpaque(false);
        
        // Add subtle text shadow effect
        Border textBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(5, 5, 5, 5),
            BorderFactory.createLineBorder(new Color(255, 255, 255, 50), 1, true)
        );
        
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);
    }
    
    private void createGamePanel() {
        gamePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                drawEnhancedBoard(g2d);
                drawPremiumSnakesAndLadders(g2d);
                drawAnimatedPlayers(g2d);
                drawParticleEffects(g2d);
            }
        };
        
        gamePanel.setPreferredSize(new Dimension(PANEL_WIDTH, BOARD_HEIGHT + 80));
        gamePanel.setBackground(new Color(15, 15, 35));
        gamePanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40)); // Generous padding
        
        add(gamePanel, BorderLayout.CENTER);
    }
    
    private void createControlPanel() {
        controlPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Create gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(33, 37, 41),
                    getWidth(), getHeight(), new Color(52, 58, 64)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setPreferredSize(new Dimension(PANEL_WIDTH, 140)); // Increased height
        controlPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30)); // More padding
        
        // Create modern dice button
        rollDiceButton = new JButton("ROLL DICE") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setPaint(new GradientPaint(0, 0, new Color(255, 193, 7), 
                                                  0, getHeight(), new Color(255, 235, 59)));
                } else if (getModel().isRollover()) {
                    g2d.setPaint(new GradientPaint(0, 0, new Color(255, 235, 59), 
                                                  0, getHeight(), new Color(255, 213, 79)));
                } else {
                    g2d.setPaint(new GradientPaint(0, 0, new Color(255, 215, 0), 
                                                  0, getHeight(), new Color(255, 193, 7)));
                }
                
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Add inner shadow
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 15, 15);
                
                super.paintComponent(g);
            }
        };
        
        rollDiceButton.setFont(new Font("Arial", Font.BOLD, 18));
        rollDiceButton.setForeground(new Color(33, 37, 41));
        rollDiceButton.setPreferredSize(new Dimension(200, 45));
        rollDiceButton.setMaximumSize(new Dimension(200, 45));
        rollDiceButton.setOpaque(false);
        rollDiceButton.setContentAreaFilled(false);
        rollDiceButton.setBorderPainted(false);
        rollDiceButton.setFocusPainted(false);
        rollDiceButton.addActionListener(new DiceRollListener());
        rollDiceButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Create modern status labels
        statusLabel = new JLabel("Welcome to Premium Snakes & Ladders!");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        statusLabel.setForeground(new Color(248, 249, 250));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        diceLabel = new JLabel("Ready to Roll!");
        diceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        diceLabel.setForeground(new Color(206, 212, 218));
        diceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add components with spacing
        controlPanel.add(statusLabel);
        controlPanel.add(Box.createVerticalStrut(8));
        controlPanel.add(diceLabel);
        controlPanel.add(Box.createVerticalStrut(12));
        controlPanel.add(rollDiceButton);
        
        add(controlPanel, BorderLayout.SOUTH);
    }
    
    private void setupAnimations() {
        animationTimer = new Timer(50, e -> {
            animationFrame++;
            if (animationFrame > 20) {
                animationFrame = 0;
                isAnimating = false;
                animationTimer.stop();
            }
            gamePanel.repaint();
        });
    }
    
    private void drawEnhancedBoard(Graphics2D g2d) {
        // Draw board with premium styling
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                int x = col * CELL_SIZE;
                int y = row * CELL_SIZE;
                
                // Create alternating pattern with gradients
                Color baseColor, accentColor;
                if ((row + col) % 2 == 0) {
                    baseColor = new Color(248, 249, 250);
                    accentColor = new Color(233, 236, 239);
                } else {
                    baseColor = new Color(241, 243, 245);
                    accentColor = new Color(222, 226, 230);
                }
                
                // Draw cell with gradient
                GradientPaint cellGradient = new GradientPaint(
                    x, y, baseColor, x + CELL_SIZE, y + CELL_SIZE, accentColor
                );
                g2d.setPaint(cellGradient);
                g2d.fillRoundRect(x, y, CELL_SIZE, CELL_SIZE, 8, 8);
                
                // Draw border with glass effect
                g2d.setColor(new Color(108, 117, 125, 100));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(x, y, CELL_SIZE, CELL_SIZE, 8, 8);
                
                // Add inner highlight
                g2d.setColor(new Color(255, 255, 255, 150));
                g2d.setStroke(new BasicStroke(1f));
                g2d.drawRoundRect(x + 1, y + 1, CELL_SIZE - 2, CELL_SIZE - 2, 6, 6);
                
                // Draw cell number with shadow
                int cellNumber = getCellNumber(row, col);
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                
                // Text shadow
                g2d.setColor(new Color(0, 0, 0, 100));
                FontMetrics fm = g2d.getFontMetrics();
                String numStr = String.valueOf(cellNumber);
                int textX = x + (CELL_SIZE - fm.stringWidth(numStr)) / 2;
                int textY = y + fm.getAscent() + 3;
                g2d.drawString(numStr, textX + 1, textY + 1);
                
                // Main text
                g2d.setColor(new Color(52, 58, 64));
                g2d.drawString(numStr, textX, textY);
            }
        }
    }
    
    private void drawPremiumSnakesAndLadders(Graphics2D g2d) {
        g2d.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        // Draw premium ladders
        for (Map.Entry<Integer, Integer> ladder : ladders.entrySet()) {
            Point start = getCoordinates(ladder.getKey());
            Point end = getCoordinates(ladder.getValue());
            
            if (start.x >= 0 && end.x >= 0) {
                int x1 = 40 + start.x * CELL_SIZE + CELL_SIZE / 2;
                int y1 = 40 + start.y * CELL_SIZE + CELL_SIZE / 2;
                int x2 = 40 + end.x * CELL_SIZE + CELL_SIZE / 2;
                int y2 = 40 + end.y * CELL_SIZE + CELL_SIZE / 2;
                
                // Ladder shadow
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.drawLine(x1 - 6, y1 + 2, x2 - 6, y2 + 2);
                g2d.drawLine(x1 + 10, y1 + 2, x2 + 10, y2 + 2);
                
                // Main ladder with gradient effect
                GradientPaint ladderGradient = new GradientPaint(
                    x1, y1, new Color(139, 69, 19),
                    x2, y2, new Color(160, 82, 45)
                );
                g2d.setPaint(ladderGradient);
                g2d.drawLine(x1 - 8, y1, x2 - 8, y2);
                g2d.drawLine(x1 + 8, y1, x2 + 8, y2);
                
                // Ladder rungs with 3D effect
                int steps = Math.abs(y2 - y1) / 40 + 3;
                for (int i = 0; i <= steps; i++) {
                    int rungY = y1 + i * (y2 - y1) / steps;
                    g2d.setColor(new Color(101, 67, 33));
                    g2d.drawLine(x1 - 8, rungY, x1 + 8, rungY);
                    g2d.setColor(new Color(160, 82, 45));
                    g2d.drawLine(x1 - 8, rungY - 1, x1 + 8, rungY - 1);
                }
                
                // Ladder glow effect
                g2d.setColor(new Color(255, 215, 0, 80));
                g2d.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2d.drawLine(x1, y1, x2, y2);
            }
        }
        
        // Draw premium snakes
        for (Map.Entry<Integer, Integer> snake : snakes.entrySet()) {
            Point start = getCoordinates(snake.getKey());
            Point end = getCoordinates(snake.getValue());
            
            if (start.x >= 0 && end.x >= 0) {
                int x1 = start.x * CELL_SIZE + CELL_SIZE / 2;
                int y1 = start.y * CELL_SIZE + CELL_SIZE / 2;
                int x2 = end.x * CELL_SIZE + CELL_SIZE / 2;
                int y2 = end.y * CELL_SIZE + CELL_SIZE / 2;
                
                // Create curved snake path
                Path2D.Double snakePath = new Path2D.Double();
                snakePath.moveTo(x1, y1);
                
                int midX = (x1 + x2) / 2 + (int)(Math.sin(animationFrame * 0.3) * 20);
                int midY = (y1 + y2) / 2;
                snakePath.curveTo(midX - 40, midY, midX + 40, midY, x2, y2);
                
                // Snake shadow
                g2d.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.draw(snakePath);
                
                // Main snake body with gradient
                g2d.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                GradientPaint snakeGradient = new GradientPaint(
                    x1, y1, new Color(34, 139, 34),
                    x2, y2, new Color(50, 205, 50)
                );
                g2d.setPaint(snakeGradient);
                g2d.draw(snakePath);
                
                // Snake head with 3D effect
                g2d.setPaint(new RadialGradientPaint(
                    x1, y1, 15,
                    new float[]{0f, 0.7f, 1f},
                    new Color[]{new Color(220, 20, 60), new Color(178, 34, 34), new Color(128, 0, 0)}
                ));
                g2d.fillOval(x1 - 15, y1 - 15, 30, 30);
                
                // Snake eyes
                g2d.setColor(Color.WHITE);
                g2d.fillOval(x1 - 8, y1 - 8, 6, 6);
                g2d.fillOval(x1 + 2, y1 - 8, 6, 6);
                g2d.setColor(Color.BLACK);
                g2d.fillOval(x1 - 6, y1 - 6, 3, 3);
                g2d.fillOval(x1 + 4, y1 - 6, 3, 3);
                
                // Snake tail
                g2d.setPaint(new RadialGradientPaint(
                    x2, y2, 8,
                    new float[]{0f, 1f},
                    new Color[]{new Color(50, 205, 50), new Color(34, 139, 34)}
                ));
                g2d.fillOval(x2 - 8, y2 - 8, 16, 16);
            }
        }
    }
    
    private void drawAnimatedPlayers(Graphics2D g2d) {
        for (int i = 0; i < numberOfPlayers; i++) {
            if (playerPositions[i] > 0) {
                Point coords = getCoordinates(playerPositions[i]);
                if (coords.x >= 0) {
                    int baseX = coords.x * CELL_SIZE + 20 + (i * 10); // Better spacing
                    int baseY = coords.y * CELL_SIZE + 45; // Lower position to avoid numbers
                    
                    // Animation offset
                    int offsetX = 0, offsetY = 0;
                    if (isAnimating && animatingPlayer == i) {
                        float progress = animationFrame / 20f;
                        offsetX = (int)((animationEnd.x - animationStart.x) * progress);
                        offsetY = (int)((animationEnd.y - animationStart.y) * progress);
                    }
                    
                    int x = baseX + offsetX;
                    int y = baseY + offsetY + (int)(Math.sin((animationFrame + i * 60) * 0.2) * 2);
                    
                    // Player shadow
                    g2d.setColor(new Color(0, 0, 0, 80));
                    g2d.fillOval(x + 2, y + 20, 22, 8);
                    
                    // 3D player piece with gradient
                    RadialGradientPaint playerGradient = new RadialGradientPaint(
                        x + 12, y + 8, 15,
                        new float[]{0f, 0.6f, 1f},
                        new Color[]{playerGradients[i], playerColors[i], playerColors[i].darker()}
                    );
                    g2d.setPaint(playerGradient);
                    g2d.fillOval(x, y, 24, 24);
                    
                    // Outer ring with glow
                    g2d.setStroke(new BasicStroke(3f));
                    g2d.setColor(new Color(255, 255, 255, 200));
                    g2d.drawOval(x - 1, y - 1, 26, 26);
                    
                    // Inner highlight
                    g2d.setPaint(new RadialGradientPaint(
                        x + 8, y + 6, 8,
                        new float[]{0f, 1f},
                        new Color[]{new Color(255, 255, 255, 150), new Color(255, 255, 255, 0)}
                    ));
                    g2d.fillOval(x + 4, y + 4, 16, 16);
                    
                    // Player number with shadow
                    g2d.setFont(new Font("Arial", Font.BOLD, 14));
                    String playerNum = String.valueOf(i + 1);
                    FontMetrics fm = g2d.getFontMetrics();
                    int textX = x + (24 - fm.stringWidth(playerNum)) / 2;
                    int textY = y + (24 + fm.getAscent()) / 2 - 2;
                    
                    // Text shadow
                    g2d.setColor(new Color(0, 0, 0, 150));
                    g2d.drawString(playerNum, textX + 1, textY + 1);
                    
                    // Main text
                    g2d.setColor(Color.WHITE);
                    g2d.drawString(playerNum, textX, textY);
                }
            }
        }
    }
    
    private void drawParticleEffects(Graphics2D g2d) {
        if (lastDiceRoll > 0) {
            // Draw dice sparkles
            g2d.setColor(new Color(255, 215, 0, 100 + (int)(Math.sin(animationFrame * 0.5) * 50)));
            for (int i = 0; i < 8; i++) {
                int sparkleX = (int)(300 + Math.cos(animationFrame * 0.3 + i) * 30);
                int sparkleY = (int)(400 + Math.sin(animationFrame * 0.3 + i) * 30);
                g2d.fillOval(sparkleX, sparkleY, 3, 3);
            }
        }
        
        // Winner celebration particles
        if (gameOver && winner >= 0) {
            g2d.setColor(playerColors[winner]);
            for (int i = 0; i < 20; i++) {
                int confettiX = (int)(Math.random() * PANEL_WIDTH);
                int confettiY = (int)(Math.random() * PANEL_WIDTH + Math.sin(animationFrame * 0.1 + i) * 50);
                g2d.fillRect(confettiX, confettiY, 4, 8);
            }
        }
    }
    
    private void initializeGame() {
        String input = JOptionPane.showInputDialog(this, 
            "Enter number of players (2-6):", "Game Setup", 
            JOptionPane.QUESTION_MESSAGE);
        
        try {
            numberOfPlayers = Integer.parseInt(input);
            if (numberOfPlayers < 2 || numberOfPlayers > 6) {
                numberOfPlayers = 2;
                JOptionPane.showMessageDialog(this, "Invalid input. Setting to 2 players.");
            }
        } catch (NumberFormatException e) {
            numberOfPlayers = 2;
            JOptionPane.showMessageDialog(this, "Invalid input. Setting to 2 players.");
        }
        
        playerPositions = new int[numberOfPlayers];
        for (int i = 0; i < numberOfPlayers; i++) {
            playerPositions[i] = 0;
        }
        
        currentPlayer = 0;
        gameOver = false;
        winner = -1;
        updateStatusLabel();
    }
    
    private Point getCoordinates(int position) {
        if (position == 0) return new Point(-1, -1);
        position--;
        int row = 9 - (position / GRID_SIZE);
        int col;
        if ((9 - row) % 2 == 0) {
            col = position % GRID_SIZE;
        } else {
            col = GRID_SIZE - 1 - (position % GRID_SIZE);
        }
        return new Point(col, row);
    }
    
    private int getCellNumber(int row, int col) {
        int bottomRow = 9 - row;
        int baseNumber = bottomRow * GRID_SIZE;
        if (bottomRow % 2 == 0) {
            return baseNumber + col + 1;
        } else {
            return baseNumber + (GRID_SIZE - col);
        }
    }
    
    private class DiceRollListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (gameOver) {
                resetGame();
                return;
            }
            
            int diceRoll = random.nextInt(6) + 1;
            lastDiceRoll = diceRoll;
            diceLabel.setText("Rolled: " + diceRoll);
            
            Point oldCoords = getCoordinates(playerPositions[currentPlayer]);
            int oldPosition = playerPositions[currentPlayer];
            int newPosition = oldPosition + diceRoll;
            
            if (newPosition <= BOARD_SIZE) {
                playerPositions[currentPlayer] = newPosition;
                Point newCoords = getCoordinates(newPosition);
                
                // Start animation
                if (oldCoords.x >= 0 && newCoords.x >= 0) {
                    animationStart = oldCoords;
                    animationEnd = newCoords;
                    animatingPlayer = currentPlayer;
                    isAnimating = true;
                    animationFrame = 0;
                    animationTimer.start();
                }
                
                // Check for snakes and ladders
                if (snakes.containsKey(newPosition)) {
                    int snakeTail = snakes.get(newPosition);
                    playerPositions[currentPlayer] = snakeTail;
                    JOptionPane.showMessageDialog(SnakesAndLaddersGame.this, 
                        "SNAKE BITE! Player " + (currentPlayer + 1) + 
                        " slides down to " + snakeTail + "!");
                } else if (ladders.containsKey(newPosition)) {
                    int ladderTop = ladders.get(newPosition);
                    playerPositions[currentPlayer] = ladderTop;
                    JOptionPane.showMessageDialog(SnakesAndLaddersGame.this, 
                        "LADDER CLIMB! Player " + (currentPlayer + 1) + 
                        " climbs up to " + ladderTop + "!");
                }
                
                // Check win condition
                if (playerPositions[currentPlayer] == BOARD_SIZE) {
                    gameOver = true;
                    winner = currentPlayer;
                    rollDiceButton.setText("NEW GAME");
                    JOptionPane.showMessageDialog(SnakesAndLaddersGame.this, 
                        "VICTORY! Player " + (winner + 1) + " wins the game!");
                }
            }
            
            if (!gameOver) {
                currentPlayer = (currentPlayer + 1) % numberOfPlayers;
            }
            
            updateStatusLabel();
            gamePanel.repaint();
        }
    }
    
    private void updateStatusLabel() {
        if (gameOver) {
            statusLabel.setText("CHAMPION: Player " + (winner + 1) + "!");
            statusLabel.setForeground(new Color(255, 215, 0)); // Gold color for winner
        } else {
            statusLabel.setText("Player " + (currentPlayer + 1) + "'s Turn" + 
                              " (Position: " + playerPositions[currentPlayer] + ")");
            statusLabel.setForeground(playerColors[currentPlayer]);
        }
    }
    
    private void resetGame() {
        for (int i = 0; i < numberOfPlayers; i++) {
            playerPositions[i] = 0;
        }
        currentPlayer = 0;
        gameOver = false;
        winner = -1;
        lastDiceRoll = 0;
        rollDiceButton.setText("ROLL DICE");
        diceLabel.setText("Ready to Roll!");
        updateStatusLabel();
        gamePanel.repaint();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                // Enable anti-aliasing for smoother graphics
                System.setProperty("awt.useSystemAAFontSettings", "on");
                System.setProperty("swing.aatext", "true");
                
                new SnakesAndLaddersGame().setVisible(true);
            }}
        );}
        }
    
