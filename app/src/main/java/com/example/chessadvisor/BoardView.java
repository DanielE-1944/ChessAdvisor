package com.example.chessadvisor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Square;

import java.util.ArrayList;
import java.util.List;

/** לוח שחמט: ציור, סימון משבצות ולחיצות. הלוח עצמו (Board) מנוהל ב-MainActivity. */
public class BoardView extends View {

    public interface OnSquareClickListener {
        void onSquareClick(Square square);
    }

    private static final int COLOR_LIGHT = 0xFFF0D9B5;
    private static final int COLOR_DARK = 0xFFB58863;
    private static final int COLOR_LAST_MOVE = 0x80F6F669;
    private static final int COLOR_SELECTED = 0x8064B5F6;
    private static final int COLOR_HINT = 0xCC2E9E44;
    private static final int COLOR_TARGET = 0x66000000;

    private final Paint squarePaint = new Paint();
    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pieceFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pieceStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint coordPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path arrowPath = new Path();

    private Board board;
    private Square selected;
    private List<Square> targets = new ArrayList<>();
    private Square hintFrom, hintTo, lastFrom, lastTo;
    private boolean flipped = false;
    private OnSquareClickListener listener;

    public BoardView(Context context) {
        super(context);
        init();
    }

    public BoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        pieceFill.setStyle(Paint.Style.FILL);
        pieceFill.setTextAlign(Paint.Align.CENTER);
        pieceStroke.setStyle(Paint.Style.STROKE);
        pieceStroke.setTextAlign(Paint.Align.CENTER);
        coordPaint.setTextAlign(Paint.Align.LEFT);
    }

    // ---------- API ללוח ----------

    public void setBoard(Board board) {
        this.board = board;
        invalidate();
    }

    public void setSelection(Square selected, List<Square> targets) {
        this.selected = selected;
        this.targets = targets == null ? new ArrayList<Square>() : targets;
        invalidate();
    }

    public void setHint(Square from, Square to) {
        this.hintFrom = from;
        this.hintTo = to;
        invalidate();
    }

    public void setLastMove(Square from, Square to) {
        this.lastFrom = from;
        this.lastTo = to;
        invalidate();
    }

    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
        invalidate();
    }

    public boolean isFlipped() {
        return flipped;
    }

    public void setOnSquareClickListener(OnSquareClickListener l) {
        this.listener = l;
    }

    // ---------- מדידה וציור ----------

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        setMeasuredDimension(w, w); // לוח ריבועי
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = getWidth() / 8f;
        if (size <= 0) return;

        pieceFill.setTextSize(size * 0.78f);
        pieceStroke.setTextSize(size * 0.78f);
        pieceStroke.setStrokeWidth(size * 0.035f);
        coordPaint.setTextSize(size * 0.2f);

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                int file = flipped ? 7 - col : col;
                int rank = flipped ? row : 7 - row;
                Square sq = squareAt(file, rank);

                float left = col * size;
                float top = row * size;
                boolean darkSquare = (file + rank) % 2 == 0; // a1 כהה

                squarePaint.setColor(darkSquare ? COLOR_DARK : COLOR_LIGHT);
                canvas.drawRect(left, top, left + size, top + size, squarePaint);

                if (sq == lastFrom || sq == lastTo) fillSquare(canvas, left, top, size, COLOR_LAST_MOVE);
                if (sq == selected) fillSquare(canvas, left, top, size, COLOR_SELECTED);

                // קואורדינטות: מספר שורה בעמודה השמאלית, אות עמודה בשורה התחתונה
                coordPaint.setColor(darkSquare ? COLOR_LIGHT : COLOR_DARK);
                if (col == 0) {
                    canvas.drawText(String.valueOf(rank + 1), left + size * 0.05f, top + size * 0.22f, coordPaint);
                }
                if (row == 7) {
                    canvas.drawText(String.valueOf((char) ('a' + file)),
                            left + size * 0.78f, top + size * 0.95f, coordPaint);
                }

                // כלי
                if (board != null) {
                    Piece piece = board.getPiece(sq);
                    if (piece != Piece.NONE) {
                        drawPiece(canvas, piece, left + size / 2f, top + size / 2f);
                    }
                }

                // יעדים חוקיים של הכלי הנבחר
                if (targets.contains(sq)) {
                    overlayPaint.setColor(COLOR_TARGET);
                    boolean occupied = board != null && board.getPiece(sq) != Piece.NONE;
                    if (occupied) {
                        overlayPaint.setStyle(Paint.Style.STROKE);
                        overlayPaint.setStrokeWidth(size * 0.08f);
                        canvas.drawCircle(left + size / 2f, top + size / 2f, size * 0.42f, overlayPaint);
                    } else {
                        overlayPaint.setStyle(Paint.Style.FILL);
                        canvas.drawCircle(left + size / 2f, top + size / 2f, size * 0.14f, overlayPaint);
                    }
                }
            }
        }

        // המהלך המומלץ: חץ מעל הכלים (הצעה בלבד, הכלי לא זז)
        if (hintFrom != null && hintTo != null) drawHintArrow(canvas, size);
    }

    /** מצייר חץ ממרכז משבצת המוצא למרכז משבצת היעד. */
    private void drawHintArrow(Canvas canvas, float size) {
        float x1 = centerX(hintFrom, size), y1 = centerY(hintFrom, size);
        float x2 = centerX(hintTo, size), y2 = centerY(hintTo, size);
        float dx = x2 - x1, dy = y2 - y1;
        float len = (float) Math.hypot(dx, dy);
        if (len == 0) return;
        float ux = dx / len, uy = dy / len; // כיוון החץ
        float nx = -uy, ny = ux;            // ניצב לחץ

        float half = size * 0.08f;     // חצי עובי הקו
        float headHalf = size * 0.22f; // חצי רוחב הראש
        float bx = x2 - ux * size * 0.38f, by = y2 - uy * size * 0.38f; // בסיס הראש

        arrowPath.reset();
        arrowPath.moveTo(x1 + nx * half, y1 + ny * half);
        arrowPath.lineTo(bx + nx * half, by + ny * half);
        arrowPath.lineTo(bx + nx * headHalf, by + ny * headHalf);
        arrowPath.lineTo(x2, y2);
        arrowPath.lineTo(bx - nx * headHalf, by - ny * headHalf);
        arrowPath.lineTo(bx - nx * half, by - ny * half);
        arrowPath.lineTo(x1 - nx * half, y1 - ny * half);
        arrowPath.close();

        overlayPaint.setStyle(Paint.Style.FILL);
        overlayPaint.setColor(COLOR_HINT);
        canvas.drawPath(arrowPath, overlayPaint);
    }

    private float centerX(Square sq, float size) {
        int file = sq.ordinal() % 8;
        return ((flipped ? 7 - file : file) + 0.5f) * size;
    }

    private float centerY(Square sq, float size) {
        int rank = sq.ordinal() / 8;
        return ((flipped ? rank : 7 - rank) + 0.5f) * size;
    }

    private void fillSquare(Canvas canvas, float left, float top, float size, int color) {
        overlayPaint.setStyle(Paint.Style.FILL);
        overlayPaint.setColor(color);
        canvas.drawRect(left, top, left + size, top + size, overlayPaint);
    }

    private void drawPiece(Canvas canvas, Piece piece, float cx, float cy) {
        String name = piece.name(); // למשל WHITE_KNIGHT
        boolean white = name.startsWith("WHITE");
        String glyph;
        if (name.endsWith("KING")) glyph = "\u265A";
        else if (name.endsWith("QUEEN")) glyph = "\u265B";
        else if (name.endsWith("ROOK")) glyph = "\u265C";
        else if (name.endsWith("BISHOP")) glyph = "\u265D";
        else if (name.endsWith("KNIGHT")) glyph = "\u265E";
        else glyph = "\u265F";
        // FE0E מכריח תצוגת טקסט ולא אימוג'י צבעוני (חשוב לרגלי)
        glyph = glyph + "\uFE0E";

        pieceFill.setColor(white ? 0xFFFFFFFF : 0xFF111111);
        pieceStroke.setColor(white ? 0xFF222222 : 0xFF111111);

        Paint.FontMetrics fm = pieceFill.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(glyph, cx, baseline, pieceStroke);
        canvas.drawText(glyph, cx, baseline, pieceFill);
    }

    // ---------- לחיצות ----------

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                return true;
            case MotionEvent.ACTION_UP:
                float size = getWidth() / 8f;
                int col = (int) (event.getX() / size);
                int row = (int) (event.getY() / size);
                if (col >= 0 && col < 8 && row >= 0 && row < 8) {
                    int file = flipped ? 7 - col : col;
                    int rank = flipped ? row : 7 - row;
                    if (listener != null) listener.onSquareClick(squareAt(file, rank));
                }
                performClick();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    // ---------- עזרים ----------

    /** file ו-rank בטווח 0..7 (0,0 = a1). */
    public static Square squareAt(int file, int rank) {
        return Square.valueOf("" + (char) ('A' + file) + (rank + 1));
    }
}
