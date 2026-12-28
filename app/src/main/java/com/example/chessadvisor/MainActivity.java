package com.example.chessadvisor;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    /** זמני חישוב, באותו סדר כמו time_names ב-strings.xml */
    private static final int[] TIME_MS = {500, 1000, 3000, 5000, 10000};
    /** קודי השפות, באותו סדר כמו lang_names ב-languages.xml */
    private static final String[] LANG_CODES = {"en", "he", "ru"};
    private static final String START_FEN =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private static final String KEY_FEN = "fen";

    private final Board board = new Board();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private StockfishEngine engine;

    private BoardView boardView;
    private TextView tvStatus, tvResult;
    private Button btnBest, btnAnalyze;
    private Spinner spTime, spLang;
    private EditText etFen;

    private Square selected = null;
    private boolean busy = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        boardView = findViewById(R.id.boardView);
        tvStatus = findViewById(R.id.tvStatus);
        tvResult = findViewById(R.id.tvResult);
        btnBest = findViewById(R.id.btnBest);
        btnAnalyze = findViewById(R.id.btnAnalyze);
        spTime = findViewById(R.id.spTime);
        spLang = findViewById(R.id.spLang);
        etFen = findViewById(R.id.etFen);
        Button btnUndo = findViewById(R.id.btnUndo);
        Button btnFlip = findViewById(R.id.btnFlip);
        Button btnReset = findViewById(R.id.btnReset);
        Button btnLoad = findViewById(R.id.btnLoad);

        // ה-binary של Stockfish נארז כ-libstockfish.so ומחולץ לתיקיית הספריות של האפליקציה
        File exe = new File(getApplicationInfo().nativeLibraryDir, "libstockfish.so");
        engine = new StockfishEngine(exe.getAbsolutePath());

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.time_names, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTime.setAdapter(adapter);
        spTime.setSelection(1);

        setupLanguageSpinner();

        boardView.setBoard(board);
        boardView.setOnSquareClickListener(this::onSquareClick);

        btnBest.setOnClickListener(v -> analyze(false));
        btnAnalyze.setOnClickListener(v -> analyze(true));
        btnUndo.setOnClickListener(v -> undo());
        btnFlip.setOnClickListener(v -> boardView.setFlipped(!boardView.isFlipped()));
        btnReset.setOnClickListener(v -> loadFen(START_FEN));
        btnLoad.setOnClickListener(v -> loadFen(etFen.getText().toString().trim()));

        String savedFen = savedInstanceState == null ? null : savedInstanceState.getString(KEY_FEN);
        if (savedFen != null) {
            loadFen(savedFen);
        } else {
            refresh();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_FEN, board.getFen());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
        engine.close();
    }

    // ---------- משחק ----------

    private void onSquareClick(Square sq) {
        if (busy || isGameOver()) return;

        if (selected != null) {
            Move move = findLegalMove(selected, sq);
            if (move != null) {
                board.doMove(move);
                selected = null;
                boardView.setLastMove(move.getFrom(), move.getTo());
                boardView.setHint(null, null);
                tvResult.setText("");
                refresh();
                return;
            }
        }

        Piece piece = board.getPiece(sq);
        boolean ownPiece = piece != Piece.NONE && piece.getPieceSide() == board.getSideToMove();
        selected = (ownPiece && sq != selected) ? sq : null;
        refresh();
    }

    /** מחפש מהלך חוקי מ-from ל-to. בהכתרה בוחר תמיד מלכה. */
    private Move findLegalMove(Square from, Square to) {
        for (Move m : board.legalMoves()) {
            if (m.getFrom() == from && m.getTo() == to) {
                Piece promo = m.getPromotion();
                if (promo == Piece.NONE || promo.name().endsWith("QUEEN")) {
                    return m;
                }
            }
        }
        return null;
    }

    private void undo() {
        if (busy) return;
        if (board.getBackup().isEmpty()) return; // אין מה לבטל (undoMove זורק חריגה על היסטוריה ריקה)
        board.undoMove();
        selected = null;
        boardView.setLastMove(null, null);
        boardView.setHint(null, null);
        tvResult.setText("");
        refresh();
    }

    private void loadFen(String fen) {
        if (busy) return;
        if (!isValidFen(fen)) {
            Toast.makeText(this, R.string.error_fen, Toast.LENGTH_SHORT).show();
            return;
        }
        board.loadFromFen(fen);
        selected = null;
        boardView.setLastMove(null, null);
        boardView.setHint(null, null);
        tvResult.setText("");
        refresh();
    }

    /** בודק FEN על לוח זמני, כדי שלוח שגוי לא ישבש את הלוח הנוכחי. */
    private boolean isValidFen(String fen) {
        if (fen == null || fen.isEmpty()) return false;
        try {
            // בדיוק מלך לבן אחד ומלך שחור אחד
            String placement = fen.split("\\s+")[0];
            int whiteKings = 0, blackKings = 0;
            for (char c : placement.toCharArray()) {
                if (c == 'K') whiteKings++;
                if (c == 'k') blackKings++;
            }
            if (whiteKings != 1 || blackKings != 1) return false;

            Board tmp = new Board();
            tmp.loadFromFen(fen);
            tmp.legalMoves();
            tmp.isMated();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isGameOver() {
        return board.isMated() || board.isStaleMate() || board.isDraw();
    }

    private void refresh() {
        boardView.setBoard(board);

        List<Square> targets = new ArrayList<>();
        if (selected != null) {
            for (Move m : board.legalMoves()) {
                if (m.getFrom() == selected && !targets.contains(m.getTo())) {
                    targets.add(m.getTo());
                }
            }
        }
        boardView.setSelection(selected, targets);

        tvStatus.setText(statusText());
        etFen.setText(board.getFen());
    }

    private String statusText() {
        boolean whiteToMove = board.getSideToMove() == Side.WHITE;
        if (board.isMated()) {
            return getString(whiteToMove ? R.string.mate_black_wins : R.string.mate_white_wins);
        }
        if (board.isStaleMate() || board.isDraw()) {
            return getString(R.string.draw);
        }
        String turn = getString(whiteToMove ? R.string.turn_white : R.string.turn_black);
        if (board.isKingAttacked()) {
            turn += " — " + getString(R.string.check);
        }
        return turn;
    }

    // ---------- שפה ----------

    /** קוד השפה הנוכחית של האפליקציה: en, he או ru (כל השאר נחשב אנגלית). */
    private String currentLang() {
        String lang = getResources().getConfiguration().getLocales().get(0).getLanguage();
        if (lang.equals("he") || lang.equals("iw")) return "he"; // "iw" הוא הקוד הישן של עברית
        if (lang.equals("ru")) return "ru";
        return "en";
    }

    private int indexOfLang(String code) {
        for (int i = 0; i < LANG_CODES.length; i++) {
            if (LANG_CODES[i].equals(code)) return i;
        }
        return 0;
    }

    /** רשימה נפתחת של שפות. בחירה בשפה אחרת יוצרת את המסך מחדש בשפה החדשה (העמדה נשמרת). */
    private void setupLanguageSpinner() {
        ArrayAdapter<CharSequence> langAdapter = ArrayAdapter.createFromResource(
                this, R.array.lang_names, android.R.layout.simple_spinner_item);
        langAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLang.setAdapter(langAdapter);
        spLang.setSelection(indexOfLang(currentLang()), false);
        spLang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String target = LANG_CODES[position];
                // התעלמות מהבחירה הראשונית ומבחירה של השפה שכבר פעילה
                if (!target.equals(currentLang())) {
                    AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(target));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    // ---------- Stockfish ----------

    private void setBusy(boolean value) {
        busy = value;
        btnBest.setEnabled(!value);
        btnAnalyze.setEnabled(!value);
    }

    private void analyze(boolean full) {
        if (busy) return;
        if (isGameOver()) {
            tvResult.setText(R.string.game_over);
            return;
        }

        setBusy(true);
        tvResult.setText(R.string.thinking);
        boardView.setHint(null, null);
        // ביטול הבחירה, כדי שנגיעה אחת בלוח אחרי הניתוח לא תבצע מהלך
        selected = null;
        boardView.setSelection(null, null);

        final String fen = board.getFen();
        final boolean whiteToMove = board.getSideToMove() == Side.WHITE;
        final int timeMs = TIME_MS[Math.max(0, spTime.getSelectedItemPosition())];

        executor.execute(() -> {
            try {
                StockfishEngine.Result result = engine.getBestMove(fen, timeMs);
                runOnUiThread(() -> showResult(result, whiteToMove, full));
            } catch (IOException e) {
                runOnUiThread(() -> showEngineError(e));
            }
        });
    }

    private void showResult(StockfishEngine.Result r, boolean whiteToMove, boolean full) {
        if (isFinishing() || isDestroyed()) return;
        setBusy(false);

        if (!r.hasMove()) {
            tvResult.setText(R.string.no_moves);
            return;
        }

        // ניתוח מציג טקסט בלבד; חץ על הלוח מופיע רק בבקשת המהלך הטוב ביותר
        if (full) {
            tvResult.setText(analysisText(r, whiteToMove));
            return;
        }

        String best = r.bestMove; // למשל e2e4 או e7e8q
        Square from = Square.valueOf(best.substring(0, 2).toUpperCase(Locale.US));
        Square to = Square.valueOf(best.substring(2, 4).toUpperCase(Locale.US));
        boardView.setHint(from, to);

        String text = getString(R.string.best_move_fmt,
                best.substring(0, 2), best.substring(2, 4));
        String eval = evalText(r, whiteToMove);
        if (!eval.isEmpty()) {
            text += "\n" + getString(R.string.eval_fmt, eval);
        }
        if (r.depth > 0) {
            text += "\n" + getString(R.string.depth_fmt, r.depth);
        }
        tvResult.setText(text);
    }

    /** ניתוח ללבן ולשחור. לצד שלא בתורו המהלך הוא התגובה הצפויה (המהלך השני ב-pv). */
    private String analysisText(StockfishEngine.Result r, boolean whiteToMove) {
        String[] pv = r.pv.split(" ");
        String reply = pv.length > 1 ? pv[1] : null;
        String whiteMove = whiteToMove ? r.bestMove : reply;
        String blackMove = whiteToMove ? reply : r.bestMove;

        return getString(R.string.an_summary, evalText(r, whiteToMove))
                + "\n\n" + sideText(Side.WHITE, R.string.an_white, whiteMove)
                + "\n" + sideText(Side.BLACK, R.string.an_black, blackMove);
    }

    private String sideText(Side side, int title, String move) {
        String text = getString(title) + ":\n"
                + PositionAnalyzer.describe(getResources(), board, side);
        if (move != null && move.length() >= 4) {
            text += "• " + getString(R.string.an_plan,
                    "\u200E" + move.substring(0, 2) + "-" + move.substring(2, 4)) + "\n";
        }
        return text;
    }

    /** ממיר את ההערכה לנקודת מבט של הלבן. */
    private String evalText(StockfishEngine.Result r, boolean whiteToMove) {
        if (r.mateIn != null) {
            int n = whiteToMove ? r.mateIn : -r.mateIn; // חיובי = הלבן מטיל מט
            if (n > 0) return getResources().getQuantityString(R.plurals.mate_for_white, n, n);
            if (n < 0) return getResources().getQuantityString(R.plurals.mate_for_black, -n, -n);
            return "";
        }
        if (r.scoreCp == null) return "";
        double v = (whiteToMove ? r.scoreCp : -r.scoreCp) / 100.0;
        String suffix = v > 0 ? getString(R.string.adv_white)
                : v < 0 ? getString(R.string.adv_black)
                : getString(R.string.adv_equal);
        return String.format(Locale.US, "%+.2f", v) + " " + suffix;
    }

    private void showEngineError(IOException e) {
        if (isFinishing() || isDestroyed()) return;
        setBusy(false);
        if (e instanceof FileNotFoundException) {
            tvResult.setText(R.string.error_engine_missing);
        } else {
            tvResult.setText(getString(R.string.error_engine_failed, String.valueOf(e.getMessage())));
        }
    }
}
