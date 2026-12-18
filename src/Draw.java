import java.awt.*;

public class Draw {
    int[][] gameState;
    ;
    int gridSize = 40;

    public Draw (int[][] gameState) {
        this.gameState = gameState;

    }
    public void drawGameState(Graphics g,int[][] gameState, int[][] playerState) {
        for(int i=0; i<gameState.length;i++) {
            for(int j=0; j<gameState[0].length; j++) {
                if(gameState[i][j] == 1 || playerState[i][j] == 1) drawPixel(g, j, i);
            }
        }
    }



    void drawPixel(Graphics g, int row, int col) {
        g.fillRect(row * gridSize, col * gridSize, gridSize, gridSize);
    }
}
