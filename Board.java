package com.zetcode;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import javax.swing.Timer;

public class Board extends JPanel implements ActionListener {

    private final int B_WIDTH = 600;
    private final int B_HEIGHT = 600;
    private final int DOT_SIZE = 20;
    private final int ALL_DOTS = 900;
    private final int RAND_POS = 30;
    private final int DELAY = 100;

    private final int x[] = new int[ALL_DOTS];
    private final int y[] = new int[ALL_DOTS];

    private int dots;
    private int apple_x;
    private int apple_y;
    private int score;

    private boolean leftDirection = false;
    private boolean rightDirection = true;
    private boolean upDirection = false;
    private boolean downDirection = false;
    private boolean inGame = true;

    private Timer timer;

    public Board() {
        initBoard();
    }

    private void initBoard() {
        addKeyListener(new TAdapter());
        setBackground(new Color(34, 34, 34));
        setFocusable(true);
        setPreferredSize(new Dimension(B_WIDTH, B_HEIGHT));
        initGame();
    }

    private void initGame() {
        dots = 3;
        score = 0;

        for (int z = 0; z < dots; z++) {
            x[z] = 300 - z * DOT_SIZE;
            y[z] = 300;
        }

        locateApple();

        timer = new Timer(DELAY, this);
        timer.start();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        doDrawing(g2d);
    }

    private void doDrawing(Graphics2D g) {
        if (inGame) {
            // Draw grid
            g.setColor(new Color(45, 45, 45));
            for (int i = 0; i < B_WIDTH / DOT_SIZE; i++) {
                g.drawLine(i * DOT_SIZE, 0, i * DOT_SIZE, B_HEIGHT);
                g.drawLine(0, i * DOT_SIZE, B_WIDTH, i * DOT_SIZE);
            }

            // Draw apple with gradient effect
            g.setColor(new Color(220, 20, 20));
            g.fillOval(apple_x + 2, apple_y + 2, DOT_SIZE - 4, DOT_SIZE - 4);
            g.setColor(new Color(255, 60, 60));
            g.fillOval(apple_x + 4, apple_y + 4, DOT_SIZE / 2, DOT_SIZE / 2);

            // Draw snake
            for (int z = 0; z < dots; z++) {
                if (z == 0) {
                    // Snake head - bright green with eyes
                    g.setColor(new Color(50, 205, 50));
                    g.fillRoundRect(x[z] + 1, y[z] + 1, DOT_SIZE - 2, DOT_SIZE - 2, 8, 8);

                    // Draw eyes based on direction
                    g.setColor(Color.WHITE);
                    if (rightDirection) {
                        g.fillOval(x[z] + 12, y[z] + 5, 4, 4);
                        g.fillOval(x[z] + 12, y[z] + 11, 4, 4);
                    } else if (leftDirection) {
                        g.fillOval(x[z] + 4, y[z] + 5, 4, 4);
                        g.fillOval(x[z] + 4, y[z] + 11, 4, 4);
                    } else if (upDirection) {
                        g.fillOval(x[z] + 5, y[z] + 4, 4, 4);
                        g.fillOval(x[z] + 11, y[z] + 4, 4, 4);
                    } else if (downDirection) {
                        g.fillOval(x[z] + 5, y[z] + 12, 4, 4);
                        g.fillOval(x[z] + 11, y[z] + 12, 4, 4);
                    }

                    // Eye pupils
                    g.setColor(Color.BLACK);
                    if (rightDirection) {
                        g.fillOval(x[z] + 14, y[z] + 6, 2, 2);
                        g.fillOval(x[z] + 14, y[z] + 12, 2, 2);
                    } else if (leftDirection) {
                        g.fillOval(x[z] + 4, y[z] + 6, 2, 2);
                        g.fillOval(x[z] + 4, y[z] + 12, 2, 2);
                    } else if (upDirection) {
                        g.fillOval(x[z] + 6, y[z] + 4, 2, 2);
                        g.fillOval(x[z] + 12, y[z] + 4, 2, 2);
                    } else if (downDirection) {
                        g.fillOval(x[z] + 6, y[z] + 13, 2, 2);
                        g.fillOval(x[z] + 12, y[z] + 13, 2, 2);
                    }
                } else {
                    // Snake body - gradient from head to tail
                    int greenValue = 205 - (z * 3);
                    if (greenValue < 100) greenValue = 100;
                    g.setColor(new Color(40, greenValue, 40));
                    g.fillRoundRect(x[z] + 2, y[z] + 2, DOT_SIZE - 4, DOT_SIZE - 4, 6, 6);

                    // Add highlight
                    g.setColor(new Color(60, greenValue + 20, 60));
                    g.fillRoundRect(x[z] + 4, y[z] + 4, DOT_SIZE / 2, DOT_SIZE / 2, 4, 4);
                }
            }

            // Draw score
            g.setColor(Color.WHITE);
            Font scoreFont = new Font("Arial", Font.BOLD, 16);
            g.setFont(scoreFont);
            g.drawString("Score: " + score, 10, 20);
            g.drawString("Length: " + dots, 10, 40);

        } else {
            gameOver(g);
        }
    }

    private void gameOver(Graphics2D g) {
        String msg = "Game Over";
        String scoreMsg = "Final Score: " + score;
        String restartMsg = "Press SPACE to Restart";

        Font large = new Font("Arial", Font.BOLD, 40);
        Font medium = new Font("Arial", Font.BOLD, 20);
        Font small = new Font("Arial", Font.PLAIN, 16);

        FontMetrics metrLarge = getFontMetrics(large);
        FontMetrics metrMedium = getFontMetrics(medium);
        FontMetrics metrSmall = getFontMetrics(small);

        g.setColor(new Color(255, 50, 50));
        g.setFont(large);
        g.drawString(msg, (B_WIDTH - metrLarge.stringWidth(msg)) / 2, B_HEIGHT / 2 - 40);

        g.setColor(Color.WHITE);
        g.setFont(medium);
        g.drawString(scoreMsg, (B_WIDTH - metrMedium.stringWidth(scoreMsg)) / 2, B_HEIGHT / 2 + 10);

        g.setColor(new Color(150, 150, 150));
        g.setFont(small);
        g.drawString(restartMsg, (B_WIDTH - metrSmall.stringWidth(restartMsg)) / 2, B_HEIGHT / 2 + 50);
    }

    private void checkApple() {
        if ((x[0] == apple_x) && (y[0] == apple_y)) {
            dots++;
            score += 10;
            locateApple();
        }
    }

    private void move() {
        for (int z = dots; z > 0; z--) {
            x[z] = x[(z - 1)];
            y[z] = y[(z - 1)];
        }

        if (leftDirection) {
            x[0] -= DOT_SIZE;
        }

        if (rightDirection) {
            x[0] += DOT_SIZE;
        }

        if (upDirection) {
            y[0] -= DOT_SIZE;
        }

        if (downDirection) {
            y[0] += DOT_SIZE;
        }
    }

    private void checkCollision() {
        for (int z = dots; z > 0; z--) {
            if ((z > 4) && (x[0] == x[z]) && (y[0] == y[z])) {
                inGame = false;
            }
        }

        if (y[0] >= B_HEIGHT) {
            inGame = false;
        }

        if (y[0] < 0) {
            inGame = false;
        }

        if (x[0] >= B_WIDTH) {
            inGame = false;
        }

        if (x[0] < 0) {
            inGame = false;
        }

        if (!inGame) {
            timer.stop();
        }
    }

    private void locateApple() {
        int r = (int) (Math.random() * RAND_POS);
        apple_x = r * DOT_SIZE;

        r = (int) (Math.random() * RAND_POS);
        apple_y = r * DOT_SIZE;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (inGame) {
            checkApple();
            checkCollision();
            move();
        }

        repaint();
    }

    private class TAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();

            // Arrow key controls with 180-degree turn prevention
            if ((key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) && (!rightDirection)) {
                leftDirection = true;
                upDirection = false;
                downDirection = false;
            }

            if ((key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) && (!leftDirection)) {
                rightDirection = true;
                upDirection = false;
                downDirection = false;
            }

            if ((key == KeyEvent.VK_UP || key == KeyEvent.VK_W) && (!downDirection)) {
                upDirection = true;
                rightDirection = false;
                leftDirection = false;
            }

            if ((key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) && (!upDirection)) {
                downDirection = true;
                rightDirection = false;
                leftDirection = false;
            }

            // Restart game with SPACE
            if (key == KeyEvent.VK_SPACE && !inGame) {
                inGame = true;
                leftDirection = false;
                rightDirection = true;
                upDirection = false;
                downDirection = false;
                initGame();
            }
        }
    }
}