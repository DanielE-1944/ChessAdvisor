package com.example.chessadvisor;

import android.content.res.Resources;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.PieceType;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;

import java.util.ArrayList;
import java.util.List;

/** בונה טקסט ניתוח לצד אחד, לפי מאפיינים פשוטים של העמדה. */
final class PositionAnalyzer {
    private static final int[] VALUE = {1, 3, 3, 5, 9, 0}; // לפי סדר PieceType

    static String describe(Resources res, Board board, Side side) {
        Side enemy = side == Side.WHITE ? Side.BLACK : Side.WHITE;
        String[] names = res.getStringArray(R.array.piece_names);
        int[] own = new int[8], opp = new int[8]; // מסכת שורות של רגלים בכל טור
        int material = 0, undeveloped = 0, center = 0;
        List<String> hanging = new ArrayList<>();

        for (int i = 0; i < 64; i++) {
            int file = i % 8, rank = i / 8;
            Square sq = BoardView.squareAt(file, rank);
            if ((file == 3 || file == 4) && (rank == 3 || rank == 4)) {
                center += Long.bitCount(board.squareAttackedBy(sq, side));
                Piece c = board.getPiece(sq);
                if (c != Piece.NONE && c.getPieceSide() == side) center++;
            }
            Piece p = board.getPiece(sq);
            if (p == Piece.NONE) continue;
            PieceType type = p.getPieceType();
            boolean mine = p.getPieceSide() == side;
            material += (mine ? 1 : -1) * VALUE[type.ordinal()];
            if (type == PieceType.PAWN) (mine ? own : opp)[file] |= 1 << rank;
            if (!mine) continue;
            int home = side == Side.WHITE ? 0 : 7;
            if (rank == home && ((type == PieceType.KNIGHT && (file == 1 || file == 6))
                    || (type == PieceType.BISHOP && (file == 2 || file == 5)))) undeveloped++;
            if (type != PieceType.KING && board.squareAttackedBy(sq, enemy) != 0
                    && board.squareAttackedBy(sq, side) == 0) {
                hanging.add(names[type.ordinal()] + " \u200E" + sq.name().toLowerCase(java.util.Locale.US));
            }
        }

        List<String> isolated = new ArrayList<>(), doubled = new ArrayList<>(), passed = new ArrayList<>();
        for (int f = 0; f < 8; f++) {
            if (own[f] == 0) continue;
            String letter = String.valueOf((char) ('a' + f));
            boolean left = f > 0 && own[f - 1] != 0, right = f < 7 && own[f + 1] != 0;
            if (!left && !right) isolated.add(letter);
            if (Integer.bitCount(own[f]) > 1) doubled.add(letter);
            for (int r = 1; r < 7; r++) {
                if ((own[f] & (1 << r)) == 0) continue;
                // שורות שלפני הרגלי
                int ahead = side == Side.WHITE ? (0xFF << (r + 1)) & 0xFF : (1 << r) - 1;
                int blockers = opp[f] | (f > 0 ? opp[f - 1] : 0) | (f < 7 ? opp[f + 1] : 0);
                if ((blockers & ahead) == 0) passed.add("\u200E" + letter + (r + 1));
            }
        }

        StringBuilder out = new StringBuilder();
        line(out, material > 0 ? res.getString(R.string.an_material_up, material)
                : material < 0 ? res.getString(R.string.an_material_down, -material)
                : res.getString(R.string.an_material_equal));

        Square king = board.getKingSquare(side);
        int k = king.ordinal();
        boolean castled = k / 8 == (side == Side.WHITE ? 0 : 7) && (k % 8 <= 2 || k % 8 >= 6);
        line(out, res.getString(board.squareAttackedBy(king, enemy) != 0 ? R.string.an_king_check
                : castled ? R.string.an_king_flank : R.string.an_king_center));
        line(out, res.getString(R.string.an_center, center));
        if (undeveloped > 0) line(out, res.getString(R.string.an_undeveloped, undeveloped));
        add(out, res, R.string.an_isolated, isolated);
        add(out, res, R.string.an_doubled, doubled);
        add(out, res, R.string.an_passed, passed);
        add(out, res, R.string.an_hanging, hanging);
        return out.toString();
    }

    private static void line(StringBuilder out, String s) {
        out.append("• ").append(s).append('\n');
    }

    private static void add(StringBuilder out, Resources res, int id, List<String> items) {
        if (!items.isEmpty()) line(out, res.getString(id, String.join(", ", items)));
    }
}
