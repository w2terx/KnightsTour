

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Stack;

/**
 * The KnightsTour is a Java Application made with Swing that is a simulation of the Knight's Tour Puzzle.
 * The User will move a knight across an 8x8 board, trying to visit each tile one time while following 
 * the rules of a knight in chess.
 * Points are awarded by visiting a new tile and deducted for backtracking tiles.
 * 
 * @author Logan Lewis
 * @version 1.0
 */
public class KnightsTour extends JFrame {
	
	//The size of the grid (8x8).
    private static final int GRID_SIZE = 8;
    
    //2D array of buttons that represent the tiles on the grid.
    private JButton[][] tiles = new JButton[GRID_SIZE][GRID_SIZE];
    
    //2D array of booleans that show if a tile has been visited or not.
    private boolean[][] visited = new boolean[GRID_SIZE][GRID_SIZE];
    
    //Stack that stores history of the knight's moves for the backtracking process.
    private Stack<int[]> historyOfMoves = new Stack<>();
    
    //The current row and column position of the knight.
    private int currentRow = 0, currentCol = 0;
    
    //The player's current score.
    private int points = 0;
    
    //The label that displays the player's current score.
    private JLabel pointsLabel = new JLabel("Points: 0");

    /**
     * Constructor method for the KnightsTour application that initializes the GUI components.
     */
    public KnightsTour() {
        setTitle("Knight's Tour");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Creates the board.
        JPanel boardPanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE));
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                JButton button = new JButton();
                button.setBackground((row + col) % 2 == 0 ? Color.WHITE : Color.GRAY);
                tiles[row][col] = button;
                button.addActionListener(new MoveActionListener(row, col));
                boardPanel.add(button);
            }
        }
        add(boardPanel, BorderLayout.CENTER);

        // Initialize first position
        tiles[currentRow][currentCol].setText("K");
        visited[currentRow][currentCol] = true;
        
        // Push initial position
        historyOfMoves.push(new int[]{currentRow, currentCol});

        // Status panel
        JPanel statusPanel = new JPanel();
        statusPanel.add(pointsLabel);
        add(statusPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * validMove checks if a move to a specific row and column are within the bounds of a 
     * valid knight's move.
     * 
     * @param row the targeted row.
     * @param col the targeted column.
     * @return True if the move is a valid one. False if the move is invalid.
     */
    private boolean validMove(int row, int col) {
        if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) {
            return false; // Out of bounds
        }
        int rowDiff = Math.abs(row - currentRow);
        int colDiff = Math.abs(col - currentCol);
        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }

    /**
     * Controls the knight's movements, including backtracking, score updates, and win conditions.
     * 
     * @param row the targeted row.
     * @param col the targeted column.
     */
    private void knightMovement(int row, int col) {
        if (!validMove(row, col)) {
            JOptionPane.showMessageDialog(this, "Invalid Move!");
            return;
        }

        // Handle backtracking
        if (visited[row][col]) {
            if (!historyOfMoves.isEmpty()) {
                int[] previousMove = historyOfMoves.peek(); // Get the most recent move
                if (row == previousMove[0] && col == previousMove[1]) {
                    // Allow backtracking to the most recent move
                    points -= 10; // Deduct points for backtracking
                    historyOfMoves.pop(); // Remove the last move from the history
                    visited[currentRow][currentCol] = false; // Mark the tile as able to be revisited.
                    tiles[currentRow][currentCol].setText(""); // Remove "X" from the tile
                } else {
                    // Prevents skipping moves
                    JOptionPane.showMessageDialog(this, "You cannot back up that far! You may only back up to the most previous move.");
                    return;
                }
            }
        } else {
            points += 10; // Add points for visiting a new tile
            visited[row][col] = true; // Mark tile as visited
            historyOfMoves.push(new int[]{currentRow, currentCol}); // Push the current position onto the stack
            tiles[currentRow][currentCol].setText("X"); // Mark the current tile with "X"
        }

        // Update the knight's position
        currentRow = row;
        currentCol = col;
        tiles[currentRow][currentCol].setText("K"); // Show the knight's position
        pointsLabel.setText("Points: " + points);

        // Check for win condition
        if (isWin()) {
            JOptionPane.showMessageDialog(this,
                "Congratulations! You completed the Knight's Tour!\nYour score: " + points + " points.");
        }
    }

    /**
     * Checks to see if the player has won the game by visiting all the tiles on the board.
     * 
     * @return True if all the squares have been visited. False if there are unvisited squares remaining.
     */
    private boolean isWin() {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                if (!visited[row][col]) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * This inner class handles the action events when a tile is clicked.
     */
    private class MoveActionListener implements ActionListener {
        private final int row, col;

        /**
         * Constructs an action listener for any specific tile.
         * 
         * @param row the row of the tile.
         * @param col the column of the tile.
         */
        public MoveActionListener(int row, int col) {
            this.row = row;
            this.col = col;
        }

        /**
         * Gets ran when a tile is clicked, which then calls the knightMovement method.
         */
        public void actionPerformed(ActionEvent e) {
            knightMovement(row, col);
        }
    }

    /**
     * The main method that launches the application.
     * 
     * @param args command-line arguments.
     */
    public static void main(String[] args) {
        new KnightsTour();
    }
}
