package tetris_game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Random;

public class tetris_wind extends JFrame {
    public static final int BOARD_WIDTH = 10;  
    public static final int BOARD_HEIGHT = 20; 
    private static final int TILE_SIZE = 30;
    private static final Color[] COLORS = {Color.CYAN, Color.BLUE, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.MAGENTA, Color.RED};

    private int[][] board = new int[BOARD_HEIGHT][BOARD_WIDTH];
    private Tetromino currentTetromino;
    private Timer timer;

    public tetris_wind() {
        setTitle("Tetris");
        setSize(BOARD_WIDTH * TILE_SIZE, BOARD_HEIGHT * TILE_SIZE);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });

        currentTetromino = Tetromino.getRandomTetromino();
        timer = new Timer(500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moveDown();
                repaint();
            }
        });
        timer.start();
    }

    private void handleKeyPress(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT:
                currentTetromino.moveLeft(board);
                break;
            case KeyEvent.VK_RIGHT:
                currentTetromino.moveRight(board);
                break;
            case KeyEvent.VK_DOWN:
                moveDown();
                break;
            case KeyEvent.VK_UP:
                currentTetromino.rotate(board);
                break;
        }
        repaint();
    }

    private void moveDown() {
        if (!currentTetromino.moveDown(board)) {
            placeTetromino();
            clearLines();
            currentTetromino = Tetromino.getRandomTetromino();
            if (!canPlaceTetromino(currentTetromino)) {
                timer.stop();
                JOptionPane.showMessageDialog(this, "Game Over!");
            }
        }
    }

    private void placeTetromino() {
        for (int y = 0; y < currentTetromino.shape.length; y++) {
            for (int x = 0; x < currentTetromino.shape[y].length; x++) {
                if (currentTetromino.shape[y][x] != 0) {
                    board[currentTetromino.y + y][currentTetromino.x + x] = currentTetromino.colorIndex + 1;
                }
            }
        }
    }

    private void clearLines() {
        for (int y = 0; y < BOARD_HEIGHT; y++) {
            boolean fullLine = true;
            for (int x = 0; x < BOARD_WIDTH; x++) {
                if (board[y][x] == 0) {
                    fullLine = false;
                    break;
                }
            }
            if (fullLine) {
                for (int row = y; row > 0; row--) {
                    System.arraycopy(board[row - 1], 0, board[row], 0, BOARD_WIDTH);
                }
                for (int x = 0; x < BOARD_WIDTH; x++) {
                    board[0][x] = 0;
                }
            }
        }
    }

    private boolean canPlaceTetromino(Tetromino tetromino) {
        for (int y = 0; y < tetromino.shape.length; y++) {
            for (int x = 0; x < tetromino.shape[y].length; x++) {
                if (tetromino.shape[y][x] != 0) {
                    int boardX = tetromino.x + x;
                    int boardY = tetromino.y + y;
                    if (boardX < 0 || boardX >= BOARD_WIDTH || boardY < 0 || boardY >= BOARD_HEIGHT || board[boardY][boardX] != 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        drawBoard(g);
 drawTetromino(g, currentTetromino);
    }

    private void drawBoard(Graphics g) {
        for (int y = 0; y < BOARD_HEIGHT; y++) {
            for (int x = 0; x < BOARD_WIDTH; x++) {
                if (board[y][x] != 0) {
                    g.setColor(COLORS[board[y][x] - 1]);
                    g.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
            }
        }
    }

    private void drawTetromino(Graphics g, Tetromino tetromino) {
        g.setColor(COLORS[tetromino.colorIndex]);
        for (int y = 0; y < tetromino.shape.length; y++) {
            for (int x = 0; x < tetromino.shape[y].length; x++) {
                if (tetromino.shape[y][x] != 0) {
                    g.fillRect((tetromino.x + x) * TILE_SIZE, (tetromino.y + y) * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            tetris_wind game = new tetris_wind();
            game.setVisible(true);
        });
    }
}

class Tetromino {
    public int[][] shape;
    public int x, y;
    public int colorIndex;

    public Tetromino(int[][] shape, int colorIndex) {
        this.shape = shape;
        this.colorIndex = colorIndex;
        this.x = 3; 
        this.y = 0; 
    }

    public static Tetromino getRandomTetromino() {
        Random rand = new Random();
        int type = rand.nextInt(7);
        switch (type) {
            case 0: return new Tetromino(new int[][]{{1, 1, 1, 1}}, 0); // I
            case 1: return new Tetromino(new int[][]{{1, 1, 1}, {0, 1, 0}}, 1); // T
            case 2: return new Tetromino(new int[][]{{1, 1, 0}, {0, 1, 1}}, 2); // Z
            case 3: return new Tetromino(new int[][]{{0, 1, 1}, {1, 1, 0}}, 3); // S
            case 4: return new Tetromino(new int[][]{{1, 1}, {1, 1}}, 4); // O
            case 5: return new Tetromino(new int[][]{{1, 1, 1}, {1, 0, 0}}, 5); // L
            case 6: return new Tetromino(new int[][]{{1, 1, 1}, {0, 0, 1}}, 6); // J
            default: return null;
        }
    }

    public boolean moveDown(int[][] board) {
        y++;
        if (!canMove(board)) {
            y--;
            return false;
        }
        return true;
    }

    public void moveLeft(int[][] board) {
        x--;
        if (!canMove(board)) {
            x++;
        }
    }

    public void moveRight(int[][] board) {
        x++;
        if (!canMove(board)) {
            x--;
        }
    }

    public void rotate(int[][] board) {
        int[][] rotatedShape = new int[shape[0].length][shape.length];
        for (int y = 0; y < shape.length; y++) {
            for (int x = 0; x < shape[y].length; x++) {
                rotatedShape[x][shape.length - 1 - y] = shape[y][x];
            }
        }
        shape = rotatedShape;
        if (!canMove(board)) {
            rotatedShape = new int[shape[0].length][shape.length];
            for (int y = 0; y < shape.length; y++) {
                for (int x = 0; x < shape[y].length; x++) {
                    rotatedShape[x][shape.length - 1 - y] = shape[y][x];
                }
            }
            shape = rotatedShape;
        }
    }

    private boolean canMove(int[][] board) {
        for (int y = 0; y < shape.length; y++) {
            for (int x = 0; x < shape[y].length; x++) {
                if (shape[y][x] != 0) {
                    int boardX = x + this.x;
                    int boardY = y + this.y;
                    if (boardX < 0 || boardX >= tetris_wind.BOARD_WIDTH || boardY < 0 || boardY >= tetris_wind.BOARD_HEIGHT || board[boardY][boardX] != 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}