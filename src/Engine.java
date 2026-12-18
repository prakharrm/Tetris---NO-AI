import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

class Engine extends JPanel implements Runnable {
    Thread gameThread;

    static final int screenWidth = 400;
    static final int screenHeight = 800;

    private Timer gravity;

    static int cols = 10;
    static int rows = 20;

    static int[][] gameState = new int[rows][cols];
    static int[][] playerState = new int[rows][cols];

    Draw draw = new Draw(gameState);

    public Engine() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true); // Improves rendering performance
        this.setFocusable(true);      // Allows panel to receive keyboard input

        initPlayer();
    }

    public void startGameThread () {
        gameThread = new Thread(this);

        gameThread.start();
        ArrowPress();
    }

    public void run () {
        gravity = new Timer(1000, (e) -> {
            StateMatrixManipulation.moveDown();
            repaint();
        });

        gravity.start();
    }

    public void ArrowPress() {
        // right arrow
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("RIGHT"), "moveRight");
        getActionMap().put("moveRight", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StateMatrixManipulation.moveRight();
                repaint();

            }
        });
        // left arrow
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("LEFT"), "moveLeft");
        getActionMap().put("moveLeft", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StateMatrixManipulation.moveLeft();
                repaint();
            }
        });
        // up arrow
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("UP"), "moveUp");
        getActionMap().put("moveUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StateMatrixManipulation.rotateBlock();
                repaint();
            }
        });
        // down arrow
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("DOWN"), "moveDown");
        getActionMap().put("moveDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StateMatrixManipulation.moveDown();
                repaint();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "spaceAction");
        getActionMap().put("spaceAction", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StateMatrixManipulation.placeBlock();
                initPlayer();
                score();
                repaint();
            }
        });

    }

    static public void initPlayer() {
        generateRandomShape();
    }

    static void generateRandomShape() {
        int random = ThreadLocalRandom.current().nextInt(1, 6);
        switch (random) {
            case 1:
                playerState[0][0] = 1;
                playerState[0][1] = 1;
                playerState[0][2] = 1;
                playerState[1][1] = 1;
                playerState[2][1] = 1;
                break;
            case 2:
                playerState[0][4] = 1;
                playerState[0][5] = 1;
                playerState[1][4] = 1;
                playerState[1][5] = 1;
                break;
            case 3:
                playerState[0][4] = 1;
                playerState[1][4] = 1;
                playerState[2][4] = 1;
                playerState[2][5] = 1;
                playerState[2][6] = 1;
                break;
            case 4:
                playerState[0][2] = 1;
                playerState[0][3] = 1;
                playerState[0][4] = 1;
                playerState[0][5] = 1;
                break;
            case 5:
                playerState[0][3] = 1;
                playerState[1][3] = 1;
                playerState[1][4] = 1;
                playerState[2][4] = 1;
                break;
        }
    }

    public void score() {
        for(int r = 0; r < rows; r++) {
            boolean score = true;
            for(int c = 0; c < cols; c++) {
                if(gameState[r][c] == 0) {
                    score = false;
                    break;
                }
            }
            if(score) {
                for(int i = r-1; i>=0; i--) {
                    if(i!=0) {
                        gameState[i+1] = gameState[i];
                    } else {
                        Arrays.fill(gameState[0], 0);
                    }
                }
            }
        }
    }

    static class StateMatrixManipulation {
        static void moveRight() {

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (playerState[r][c] == 1) {
                        if (c + 1 >= cols || gameState[r][c + 1] == 1) return;
                    }
                }
            }

            for (int r = 0; r < rows; r++) {
                for (int c = cols - 1; c > 0; c--) {
                    playerState[r][c] = playerState[r][c - 1];
                }
                playerState[r][0] = 0;
            }
        }

        static void moveLeft() {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (playerState[r][c] == 1) {
                        if (c - 1 < 0 || gameState[r][c - 1] == 1) return;
                    }
                }
            }

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols - 1; c++) {
                    playerState[r][c] = playerState[r][c + 1];
                }
                playerState[r][cols - 1] = 0;
            }
        }

        static void moveDown(){
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (playerState[r][c] == 1) {
                        if (r + 1 >= rows || gameState[r + 1][c] == 1) return;
                    }
                }
            }

            for (int r = rows - 1; r > 0; r--) {
                for (int c = 0; c < cols; c++) {
                    playerState[r][c] = playerState[r - 1][c];
                }
            }
            for (int c = 0; c < cols; c++) {
                playerState[0][c] = 0;
            }
        }

        static void placeBlock() {
            outerLoop:
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (playerState[r][c] == 1) {
                        if (r + 1 >= rows || gameState[r + 1][c] == 1) break outerLoop;
                        moveDown();
                    }
                }
            }

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if(playerState[r][c] == 1) {
                        gameState[r][c] = 1;
                    }

                }
            }

            for(int[] row : playerState) {
                Arrays.fill(row, 0);
            }
        }

        static void rotateBlock() {
            int rows = playerState.length;
            int cols = playerState[0].length;

            int minR = rows, maxR = -1, minC = cols, maxC = -1;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (playerState[r][c] == 1) {
                        if (r < minR) minR = r;
                        if (r > maxR) maxR = r;
                        if (c < minC) minC = c;
                        if (c > maxC) maxC = c;
                    }
                }
            }
            if (maxR == -1) return;

            int size = Math.max(maxR - minR + 1, maxC - minC + 1);
            int[][] temp = new int[size][size];

            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    if (minR + r < rows && minC + c < cols) {
                        temp[r][c] = playerState[minR + r][minC + c];
                    }
                }
            }

            int[][] rotated = new int[size][size];
            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    rotated[c][size - 1 - r] = temp[r][c];
                }
            }

            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    if (rotated[r][c] == 1) {
                        int targetR = minR + r;
                        int targetC = minC + c;
                        if (targetR < 0 || targetR >= rows || targetC < 0 || targetC >= cols ||
                                gameState[targetR][targetC] == 1) {
                            return;
                        }
                    }
                }
            }

            for (int r = 0; r < rows; r++) {
                java.util.Arrays.fill(playerState[r], 0);
            }
            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    if (rotated[r][c] == 1) {
                        playerState[minR + r][minC + c] = 1;
                    }
                }
            }
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.WHITE);
        draw.drawGameState(g2, gameState, playerState);
        g2.dispose();
    }
}

