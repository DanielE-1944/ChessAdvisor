package com.example.chessadvisor;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * עטיפה לתהליך Stockfish שמדברת איתו בפרוטוקול UCI.
 * הקריאות חוסמות, ולכן חובה להפעיל אותן מ-Thread רקע ולא מה-UI Thread.
 */
public class StockfishEngine {

    /** תוצאת חיפוש. הערכים הם מנקודת המבט של הצד שבתורו. */
    public static final class Result {
        /** מהלך בפורמט UCI, למשל "e2e4" או "e7e8q". "(none)" אם אין מהלך חוקי. */
        public final String bestMove;
        /** הערכה בסנטי-רגלים (100 = יתרון של רגלי). null אם יש מט. */
        public final Integer scoreCp;
        /** מט בעוד N מהלכים: חיובי = הצד שבתורו ימט, שלילי = יומט. null אם אין מט. */
        public final Integer mateIn;
        public final int depth;
        public final String pv;

        Result(String bestMove, Integer scoreCp, Integer mateIn, int depth, String pv) {
            this.bestMove = bestMove;
            this.scoreCp = scoreCp;
            this.mateIn = mateIn;
            this.depth = depth;
            this.pv = pv;
        }

        public boolean hasMove() {
            return bestMove != null && !bestMove.equals("(none)") && !bestMove.equals("0000");
        }
    }

    private final String path;
    private volatile Process process;
    private volatile BufferedReader reader;
    private volatile BufferedWriter writer;

    public StockfishEngine(String executablePath) {
        this.path = executablePath;
    }

    /** מפעיל את המנוע (אם עדיין לא רץ) ומבצע לחיצת יד UCI. */
    public synchronized void start() throws IOException {
        if (process != null) return;

        File file = new File(path);
        if (!file.exists()) {
            throw new FileNotFoundException(path);
        }

        Process p = new ProcessBuilder(path).redirectErrorStream(true).start();
        process = p;
        reader = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8));
        writer = new BufferedWriter(new OutputStreamWriter(p.getOutputStream(), StandardCharsets.UTF_8));

        try {
            send("uci");
            waitFor("uciok");
            int threads = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 1));
            send("setoption name Threads value " + threads);
            send("setoption name Hash value 32");
            send("isready");
            waitFor("readyok");
        } catch (IOException e) {
            close();
            throw e;
        }
    }

    /**
     * מבקש את המהלך הטוב ביותר בעמדה.
     *
     * @param fen        העמדה בפורמט FEN
     * @param moveTimeMs זמן חישוב במילי-שניות
     */
    public synchronized Result getBestMove(String fen, int moveTimeMs) throws IOException {
        start();
        try {
            send("ucinewgame");
            send("position fen " + fen);
            send("go movetime " + moveTimeMs);

            Integer cp = null;
            Integer mate = null;
            int depth = 0;
            String pv = "";

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("bestmove")) {
                    String[] parts = line.trim().split("\\s+");
                    String best = parts.length > 1 ? parts[1] : "(none)";
                    return new Result(best, cp, mate, depth, pv);
                }
                if (line.startsWith("info ") && line.contains(" score ")
                        && !line.contains(" lowerbound") && !line.contains(" upperbound")) {
                    String[] t = line.trim().split("\\s+");
                    for (int i = 0; i < t.length; i++) {
                        if (t[i].equals("depth") && i + 1 < t.length) {
                            depth = parseIntSafe(t[i + 1], depth);
                        } else if (t[i].equals("score") && i + 2 < t.length) {
                            if (t[i + 1].equals("cp")) {
                                cp = parseIntSafe(t[i + 2], 0);
                                mate = null;
                            } else if (t[i + 1].equals("mate")) {
                                mate = parseIntSafe(t[i + 2], 0);
                                cp = null;
                            }
                        } else if (t[i].equals("pv")) {
                            StringBuilder sb = new StringBuilder();
                            for (int j = i + 1; j < t.length; j++) {
                                if (sb.length() > 0) sb.append(' ');
                                sb.append(t[j]);
                            }
                            pv = sb.toString();
                            break;
                        }
                    }
                }
            }
            throw new IOException("Stockfish closed unexpectedly");
        } catch (IOException e) {
            close();
            throw e;
        }
    }

    /** מבקש מהמנוע לעצור את החיפוש הנוכחי (בטוח לקרוא מ-Thread אחר). */
    public void stop() {
        try {
            send("stop");
        } catch (IOException ignored) {
        }
    }

    /** סוגר את המנוע. אפשר להפעיל שוב אחר כך עם start(). */
    public void close() {
        Process p = process;
        process = null;
        try {
            send("quit");
        } catch (IOException ignored) {
        }
        if (p != null) {
            p.destroy();
        }
        reader = null;
        writer = null;
    }

    // ---------- פנימי ----------

    private void send(String command) throws IOException {
        BufferedWriter w = writer;
        if (w == null) throw new IOException("Engine is not running");
        synchronized (w) {
            w.write(command);
            w.write("\n");
            w.flush();
        }
    }

    private void waitFor(String token) throws IOException {
        BufferedReader r = reader;
        if (r == null) throw new IOException("Engine is not running");
        String line;
        while ((line = r.readLine()) != null) {
            if (line.trim().equals(token)) return;
        }
        throw new IOException("Stockfish closed before returning " + token);
    }

    private static int parseIntSafe(String s, int fallback) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
