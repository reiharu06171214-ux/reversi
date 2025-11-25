import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class reversi {
    private static final int WIDTH = 320 + 16;
    private static final int HEIGHT = 340 + 20;
    private static final int GRID_X = 8;
    private static final int GRID_Y = 8;
    private static final int GRID_SIZE = 40;

    public static void main(String[] args) {
        JFrame gameFrame = new JFrame();
        gameFrame.getContentPane().add(new CanvasBoard(WIDTH, HEIGHT, GRID_X, GRID_Y, GRID_SIZE));

        gameFrame.setTitle("GameFrame");
        gameFrame.setSize(WIDTH, HEIGHT);
        gameFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        gameFrame.setResizable(false);
        gameFrame.setVisible(true);
    }
}

class CanvasBoard extends JPanel implements MouseListener {
    private int WIDTH;
    private int HEIGHT;
    private int GRID_X;
    private int GRID_Y;
    private int GRID_SIZE;
    private GridInfo gridInfo;
    private String strDisp;

    CanvasBoard(int width, int height, int x, int y, int size) {
        WIDTH = width;
        HEIGHT = height;
        GRID_X = x;
        GRID_Y = y;
        GRID_SIZE = size;
        strDisp = "";
        gridInfo = new GridInfo(GRID_X, GRID_Y);
        this.addMouseListener(this);
    }

    public void mouseClicked(MouseEvent e) {
        int clickPosX = e.getX();
        int clickPosY = e.getY();
        int clickTileX = 0;
        int clickTileY = 0;

        strDisp = "";

        // クリックされたマスを計算
        for (int i = 0; i < GRID_X; i++) {
            if (i * GRID_SIZE <= clickPosX && clickPosX < (i + 1) * GRID_SIZE) {
                clickTileX = i;
                break;
            }
        }
        for (int i = 0; i < GRID_Y; i++) {
            if (i * GRID_SIZE <= clickPosY && clickPosY < (i + 1) * GRID_SIZE) {
                clickTileY = i;
                break;
            }
        }

        // 石を置き、反転処理
        gridInfo.reverseGridStateFlg(clickTileX, clickTileY, false);

        // 手番側に置けるマスがあるかチェック
        boolean blnRet = gridInfo.chkPath();
        if (blnRet == true) {
            strDisp = "置けるマスがないためパスします。";
            gridInfo.updTebanFlg();

            // 両者パス → ゲーム終了
            blnRet = gridInfo.chkPath();
            if (blnRet == true) {
                int black = gridInfo.getStoneCount(gridInfo.BLACK_STATE);
                int white = gridInfo.getStoneCount(gridInfo.WHITE_STATE);

                if (black > white) {
                    strDisp = "ゲーム終了！ 黒の勝ち！ (" + black + " 対 " + white + ")";
                } else if (white > black) {
                    strDisp = "ゲーム終了！ 白の勝ち！ (" + white + " 対 " + black + ")";
                } else {
                    strDisp = "ゲーム終了！ 引き分け！ (" + black + " 対 " + white + ")";
                }
            }
        }

        repaint();
    }

    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(new Color(0, 120, 0));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setColor(Color.black);
        for (int y = 0; y < GRID_Y; y++) g.drawLine(0, y * GRID_SIZE, WIDTH, y * GRID_SIZE);
        for (int x = 0; x < GRID_X; x++) g.drawLine(x * GRID_SIZE, 0, x * GRID_SIZE, HEIGHT);

        for (int y = 0; y < GRID_Y; y++) {
            for (int x = 0; x < GRID_X; x++) {
                g.setColor(gridInfo.getGridStoneColor(x, y));
                g.fillOval(x * GRID_SIZE + 5, y * GRID_SIZE + 5, 30, 30);
            }
        }

        g.setColor(Color.red);
        g.drawString(strDisp, 40, 180);
    }
}

class GridInfo {
    public final int NON_STATE = 0;
    public final int BLACK_STATE = 1;
    public final int WHITE_STATE = 2;

    private int GRID_X;
    private int GRID_Y;
    private int gridStateFlg[][];
    private int tebanFlg;

    GridInfo(int xCnt, int yCnt) {
        GRID_X = xCnt;
        GRID_Y = yCnt;
        gridStateFlg = new int[GRID_Y][GRID_X];

        for (int y = 0; y < GRID_Y; y++)
            for (int x = 0; x < GRID_X; x++)
                gridStateFlg[y][x] = NON_STATE;

        // 初期配置
        gridStateFlg[3][3] = WHITE_STATE;
        gridStateFlg[4][4] = WHITE_STATE;
        gridStateFlg[4][3] = BLACK_STATE;
        gridStateFlg[3][4] = BLACK_STATE;

        tebanFlg = BLACK_STATE;
    }

    public int getGridStateFlg(int x, int y) {
        return gridStateFlg[y][x];
    }

    public Color getGridStoneColor(int x, int y) {
        switch (gridStateFlg[y][x]) {
            case BLACK_STATE: return Color.black;
            case WHITE_STATE: return Color.white;
            default: return new Color(0, 120, 0);
        }
    }

    // ここが反転処理（元のまま）
    public int reverseGridStateFlg(int gridX, int gridY, boolean chkOnlyFlg) {
        boolean blnRet;
        int ownColor = tebanFlg;
        int revColor = (ownColor == BLACK_STATE ? WHITE_STATE : BLACK_STATE);

        int revCnt = 0;
        int left = 0, leftTop = 0, top = 0, rightTop = 0, right = 0, rightDown = 0, down = 0, leftDown = 0;

        if (getGridStateFlg(gridX, gridY) != NON_STATE) return 0;

        int loopX, loopY;

        // 左
        loopX = gridX - 1;
        while (chkReverse(loopX, gridY, revColor)) { left++; loopX--; if (loopX < 0) { left = 0; break; } }
        if (left > 0 && gridStateFlg[gridY][loopX] != ownColor) left = 0;

        // 左上
        loopX = gridX - 1; loopY = gridY - 1;
        while (chkReverse(loopX, loopY, revColor)) { leftTop++; loopX--; loopY--; if (loopX < 0 || loopY < 0) { leftTop = 0; break; } }
        if (leftTop > 0 && gridStateFlg[loopY][loopX] != ownColor) leftTop = 0;

        // 上
        loopY = gridY - 1;
        while (chkReverse(gridX, loopY, revColor)) { top++; loopY--; if (loopY < 0) { top = 0; break; } }
        if (top > 0 && gridStateFlg[loopY][gridX] != ownColor) top = 0;

        // 右上
        loopX = gridX + 1; loopY = gridY - 1;
        while (chkReverse(loopX, loopY, revColor)) { rightTop++; loopX++; loopY--; if (loopX >= GRID_X || loopY < 0) { rightTop = 0; break; } }
        if (rightTop > 0 && gridStateFlg[loopY][loopX] != ownColor) rightTop = 0;

        // 右
        loopX = gridX + 1;
        while (chkReverse(loopX, gridY, revColor)) { right++; loopX++; if (loopX >= GRID_X) { right = 0; break; } }
        if (right > 0 && gridStateFlg[gridY][loopX] != ownColor) right = 0;

        // 右下
        loopX = gridX + 1; loopY = gridY + 1;
        while (chkReverse(loopX, loopY, revColor)) { rightDown++; loopX++; loopY++; if (loopX >= GRID_X || loopY >= GRID_Y) { rightDown = 0; break; } }
        if (rightDown > 0 && gridStateFlg[loopY][loopX] != ownColor) rightDown = 0;

        // 下
        loopY = gridY + 1;
        while (chkReverse(gridX, loopY, revColor)) { down++; loopY++; if (loopY >= GRID_Y) { down = 0; break; } }
        if (down > 0 && gridStateFlg[loopY][gridX] != ownColor) down = 0;

        // 左下
        loopX = gridX - 1; loopY = gridY + 1;
        while (chkReverse(loopX, loopY, revColor)) { leftDown++; loopX--; loopY++; if (loopX < 0 || loopY >= GRID_Y) { leftDown = 0; break; } }
        if (leftDown > 0 && gridStateFlg[loopY][loopX] != ownColor) leftDown = 0;

        revCnt = left + leftTop + top + rightTop + right + rightDown + down + leftDown;

        if (revCnt > 0 && chkOnlyFlg == false) {
            actionReverseGrid(gridX, gridY, ownColor, left, leftTop, top, rightTop, right, rightDown, down, leftDown);
            setGridStateFlg(gridX, gridY, ownColor);
            tebanFlg = (ownColor == BLACK_STATE ? WHITE_STATE : BLACK_STATE);
        }

        return revCnt;
    }

    private boolean actionReverseGrid(int gridX, int gridY, int revColor, int L, int LT, int T, int RT, int R, int RD, int D, int LD) {
        boolean ret = false;

        for (int i = 1; i <= L; i++) { gridStateFlg[gridY][gridX - i] = revColor; ret = true; }
        for (int i = 1; i <= LT; i++) { gridStateFlg[gridY - i][gridX - i] = revColor; ret = true; }
        for (int i = 1; i <= T; i++) { gridStateFlg[gridY - i][gridX] = revColor; ret = true; }
        for (int i = 1; i <= RT; i++) { gridStateFlg[gridY - i][gridX + i] = revColor; ret = true; }
        for (int i = 1; i <= R; i++) { gridStateFlg[gridY][gridX + i] = revColor; ret = true; }
        for (int i = 1; i <= RD; i++) { gridStateFlg[gridY + i][gridX + i] = revColor; ret = true; }
        for (int i = 1; i <= D; i++) { gridStateFlg[gridY + i][gridX] = revColor; ret = true; }
        for (int i = 1; i <= LD; i++) { gridStateFlg[gridY + i][gridX - i] = revColor; ret = true; }

        return ret;
    }

    private boolean chkReverse(int x, int y, int color) {
        if (x < 0 || x >= GRID_X || y < 0 || y >= GRID_Y) return false;
        return (gridStateFlg[y][x] == color);
    }

    // 🔥ここが勝敗判定に必要
    public int getStoneCount(int color) {
        int count = 0;
        for (int y = 0; y < GRID_Y; y++)
            for (int x = 0; x < GRID_X; x++)
                if (gridStateFlg[y][x] == color) count++;
        return count;
    }

    // パス判定
    public boolean chkPath() {
        for (int y = 0; y < GRID_Y; y++)
            for (int x = 0; x < GRID_X; x++)
                if (reverseGridStateFlg(x, y, true) > 0) return false;
        return true;
    }

    // 手番更新
    public void updTebanFlg() {
        tebanFlg = (tebanFlg == BLACK_STATE ? WHITE_STATE : BLACK_STATE);
    }

    public void setGridStateFlg(int x, int y, int color) {
        gridStateFlg[y][x] = color;
    }
}
