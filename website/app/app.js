import { Chess, DEFAULT_POSITION } from './chess.js';
import { PIECES } from './pieces.js';

const T = {
  en: {
    analyze: 'Analyze position', stopA: 'Stop and show the analysis', summary: 'Summary:', W: 'White', B: 'Black',
    val: n => `Piece value: ${n}`, same: 'equal', kCheck: 'The king is in check', kFlank: 'The king is on the flank', kCenter: 'The king is in the center or has not castled',
    center: 'Control of the center:', undev: 'Undeveloped minor pieces:', isolated: 'Isolated pawns on file:', doubled: 'Doubled pawns on file:', passed: 'Passed pawns:', hanging: 'Undefended and attacked:',
    ask: 'What is the best move?', stop: 'Stop and show the move', undo: 'Undo', flip: 'Flip board', reset: 'New game',
    time: 'Thinking time', sec: s => `${s} sec`, fen: 'Position (FEN)', load: 'Load', badFen: 'This position is not valid. Check the FEN text.',
    white: 'White to move', black: 'Black to move', check: 'check', start: 'Make moves on the board, then ask for the best move.',
    loading: 'Loading Stockfish…', thinking: 'Thinking…', best: 'Best move:', eval: 'Evaluation:', depth: 'depth',
    wAdv: 'White is better', bAdv: 'Black is better', equal: 'equal', wMate: n => `White mates in ${n}`, bMate: n => `Black mates in ${n}`,
    mateW: 'Checkmate. White wins.', mateB: 'Checkmate. Black wins.', stale: 'Stalemate. Draw.', draw: 'Draw.',
    play: 'Play this move', fail: 'The engine could not be loaded. Check the connection and try again.',
    open: 'Open source:', empty: 'empty',
    iTitle: 'Add to your Home Screen', i1: 'Tap Share, next to the address bar or at the bottom of the screen.', i2: 'Choose “Add to Home Screen”.', i3: 'Open ChessAdvisor from its icon.', iHide: 'Got it',
    names: { k: 'king', q: 'queen', r: 'rook', b: 'bishop', n: 'knight', p: 'pawn' }, w: 'White', b: 'Black'
  },
  he: {
    analyze: 'נתח מצב', stopA: 'עצירה והצגת הניתוח', summary: 'סיכום:', W: 'לבן', B: 'שחור',
    val: n => `ערך הכלים: ${n}`, same: 'שווה', kCheck: 'המלך בשח', kFlank: 'המלך באגף', kCenter: 'המלך במרכז או לא הוצרח',
    center: 'שליטה במרכז:', undev: 'כלים קלים שלא פותחו:', isolated: 'רגלים מבודדים בטור:', doubled: 'רגלים כפולים בטור:', passed: 'רגלים חופשיים:', hanging: 'כלים מותקפים ללא הגנה:',
    ask: 'מה המהלך הטוב ביותר?', stop: 'עצירה והצגת המהלך', undo: 'ביטול מהלך', flip: 'היפוך לוח', reset: 'משחק חדש',
    time: 'זמן חישוב', sec: s => `${s} שנ׳`, fen: 'עמדה (FEN)', load: 'טעינה', badFen: 'העמדה לא תקינה. כדאי לבדוק את טקסט ה-FEN.',
    white: 'תור הלבן', black: 'תור השחור', check: 'שח', start: 'משחקים מהלכים על הלוח, ואז שואלים מה המהלך הטוב ביותר.',
    loading: 'טוען את Stockfish…', thinking: 'חושב…', best: 'המהלך המומלץ:', eval: 'הערכה:', depth: 'עומק',
    wAdv: 'יתרון ללבן', bAdv: 'יתרון לשחור', equal: 'שוויון', wMate: n => `מט ללבן בעוד ${n}`, bMate: n => `מט לשחור בעוד ${n}`,
    mateW: 'מט. הלבן ניצח.', mateB: 'מט. השחור ניצח.', stale: 'פט. תיקו.', draw: 'תיקו.',
    play: 'לשחק את המהלך', fail: 'לא ניתן לטעון את המנוע. כדאי לבדוק את החיבור ולנסות שוב.',
    open: 'קוד פתוח:', empty: 'ריק',
    iTitle: 'הוספה למסך הבית', i1: 'לוחצים על שיתוף, ליד שורת הכתובת או בתחתית המסך.', i2: 'בוחרים “הוספה למסך הבית”.', i3: 'פותחים את ChessAdvisor מהסמל.', iHide: 'הבנתי',
    names: { k: 'מלך', q: 'מלכה', r: 'צריח', b: 'רץ', n: 'פרש', p: 'רגלי' }, w: 'לבן', b: 'שחור'
  },
  ru: {
    analyze: 'Анализ позиции', stopA: 'Остановить и показать анализ', summary: 'Итог:', W: 'Белые', B: 'Чёрные',
    val: n => `Ценность фигур: ${n}`, same: 'равная', kCheck: 'Король под шахом', kFlank: 'Король на фланге', kCenter: 'Король в центре или ещё не рокировался',
    center: 'Контроль центра:', undev: 'Неразвитые лёгкие фигуры:', isolated: 'Изолированные пешки на вертикали:', doubled: 'Сдвоенные пешки на вертикали:', passed: 'Проходные пешки:', hanging: 'Под ударом без защиты:',
    ask: 'Какой ход лучший?', stop: 'Остановить и показать ход', undo: 'Отменить', flip: 'Повернуть', reset: 'Новая игра',
    time: 'Время расчёта', sec: s => `${s} с`, fen: 'Позиция (FEN)', load: 'Загрузить', badFen: 'Позиция некорректна. Проверьте текст FEN.',
    white: 'Ход белых', black: 'Ход чёрных', check: 'шах', start: 'Сделайте ходы на доске и спросите лучший ход.',
    loading: 'Загрузка Stockfish…', thinking: 'Думаю…', best: 'Лучший ход:', eval: 'Оценка:', depth: 'глубина',
    wAdv: 'лучше у белых', bAdv: 'лучше у чёрных', equal: 'равенство', wMate: n => `Мат в ${n}, выигрывают белые`, bMate: n => `Мат в ${n}, выигрывают чёрные`,
    mateW: 'Мат. Белые выиграли.', mateB: 'Мат. Чёрные выиграли.', stale: 'Пат. Ничья.', draw: 'Ничья.',
    play: 'Сделать этот ход', fail: 'Не удалось загрузить движок. Проверьте соединение и попробуйте снова.',
    open: 'Открытый код:', empty: 'пусто',
    iTitle: 'Добавить на экран «Домой»', i1: 'Нажмите «Поделиться» рядом с адресной строкой или внизу экрана.', i2: 'Выберите «На экран „Домой“».', i3: 'Откройте ChessAdvisor с иконки.', iHide: 'Понятно',
    names: { k: 'король', q: 'ферзь', r: 'ладья', b: 'слон', n: 'конь', p: 'пешка' }, w: 'белые', b: 'чёрные'
  }
};

const $ = id => document.getElementById(id);
const store = {
  get(k) { try { return localStorage.getItem('ca.' + k); } catch { return null; } },
  set(k, v) { try { localStorage.setItem('ca.' + k, v); } catch { /* private mode */ } }
};

const wanted = new URLSearchParams(location.search).get('lang') || store.get('lang') || navigator.language.slice(0, 2).replace('iw', 'he');
let lang = T[wanted] ? wanted : 'en';
store.set('lang', lang);
if (location.search) history.replaceState(null, '', location.pathname);   // a reload keeps the chosen language
let game = new Chess();
let startFen = DEFAULT_POSITION;
let flipped = store.get('flip') === '1';
let selected = null;
let best = null;      // {from, to, promotion, white score, depth}
let analysis = null;  // {kind, value} from White's side; the text itself is built in render()
let job = 'best';     // what the engine was asked for: best | analyze
let phase = 'idle';   // idle | loading | thinking | failed
const t = () => T[lang];

/* ---------- saved game ---------- */
function save() {
  store.set('game', JSON.stringify({ startFen, moves: game.history({ verbose: true }).map(m => m.lan) }));
}
try {
  const s = JSON.parse(store.get('game'));
  if (s) {
    const g = new Chess(s.startFen);
    s.moves.forEach(m => g.move(m));
    game = g; startFen = s.startFen;
  }
} catch { /* start fresh */ }

/* ---------- engine ---------- */
let worker = null, ready = false, busy = false, discard = false, info = null, pending = false;

function boot() {
  worker = new Worker('engine/stockfish-19-lite-single.js');
  worker.onmessage = e => onLine(String(e.data));
  worker.onerror = () => { worker.terminate(); worker = null; ready = busy = pending = discard = false; phase = 'failed'; render(); };
  worker.postMessage('uci');
}

function onLine(line) {
  if (line === 'uciok') { worker.postMessage('setoption name Hash value 32'); worker.postMessage('isready'); }
  else if (line === 'readyok') { ready = true; if (pending) search(); }
  else if (line.startsWith('info ') && !discard) {
    const s = line.match(/ depth (\d+).* score (cp|mate) (-?\d+)(?! (?:lower|upper)bound)/);
    if (s && !/bound/.test(line)) { info = { depth: +s[1], kind: s[2], value: +s[3] }; renderInfo(); }
  } else if (line.startsWith('bestmove')) {
    busy = false;
    const m = line.split(' ')[1];
    if (!discard && m && m !== '(none)') {
      const sign = game.turn() === 'w' ? 1 : -1;
      // An analysis never gives away the move: it is shown only when asked for.
      if (job === 'analyze') analysis = info ? { kind: info.kind, value: info.value * sign } : {};
      else best = { from: m.slice(0, 2), to: m.slice(2, 4), promotion: m[4], ...(info && { depth: info.depth, kind: info.kind, value: info.value * sign }) };
      phase = 'idle';
    }
    discard = false;
    if (pending) search(); else render();
  }
}

function search() {
  pending = false; busy = true; discard = false; info = null; phase = 'thinking';
  const moves = game.history({ verbose: true }).map(m => m.lan).join(' ');
  worker.postMessage(`position fen ${startFen}${moves ? ' moves ' + moves : ''}`);
  worker.postMessage(`go movetime ${$('time').value}`);
  render();
}

function ask(what) {
  if (phase === 'thinking') { worker.postMessage('stop'); return; }
  job = what; analysis = null;
  best = null; selected = null; pending = true; phase = 'loading';
  if (!worker) boot();
  if (ready && !busy) search(); else render();
}

function changed() {           // the position changed: drop any answer or running search
  best = null; analysis = null; selected = null; pending = false;
  if (busy) { discard = true; worker.postMessage('stop'); }
  phase = 'idle';
  save(); render();
}

/* ---------- moves ---------- */
function tryMove(from, to, promotion = 'q') {
  try { game.move({ from, to, promotion }); } catch { return false; }
  changed();
  return true;
}

function tap(sq) {
  if (selected && selected !== sq && tryMove(selected, sq)) return;
  const p = game.get(sq);
  selected = p && p.color === game.turn() && selected !== sq ? sq : null;
  renderBoard();
}

/* ---------- drawing ---------- */
const cells = [];
for (let i = 0; i < 64; i++) {
  const b = document.createElement('button');
  b.type = 'button';
  b.addEventListener('click', () => tap(b.dataset.sq));
  $('board').append(b);
  cells.push(b);
}
const arrow = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
arrow.setAttribute('class', 'arrow');
arrow.setAttribute('viewBox', '0 0 8 8');
arrow.setAttribute('aria-hidden', 'true');
$('board').append(arrow);

/* The best move, from the middle of one square to the middle of the other. */
function drawArrow() {
  if (!best) { arrow.innerHTML = ''; return; }
  const at = sq => {
    const x = sq.charCodeAt(0) - 97, y = 8 - sq[1];
    return [(flipped ? 7 - x : x) + .5, (flipped ? 7 - y : y) + .5];
  };
  const [x1, y1] = at(best.from), [x2, y2] = at(best.to);
  const len = Math.hypot(x2 - x1, y2 - y1), ux = (x2 - x1) / len, uy = (y2 - y1) / len;
  const p = (x, y, side) => `${(x - uy * side).toFixed(3)},${(y + ux * side).toFixed(3)}`;
  const bx = x2 - ux * .38, by = y2 - uy * .38;
  arrow.innerHTML = `<polygon points="${[p(x1, y1, .08), p(bx, by, .08), p(bx, by, .22), p(x2, y2, 0), p(bx, by, -.22), p(bx, by, -.08), p(x1, y1, -.08)].join(' ')}"/>`;
}

function renderBoard() {
  const targets = new Map(selected ? game.moves({ square: selected, verbose: true }).map(m => [m.to, !!m.captured]) : []);
  cells.forEach((b, i) => {
    const x = flipped ? 7 - i % 8 : i % 8, y = flipped ? 7 - (i >> 3) : i >> 3;
    const sq = 'abcdefgh'[x] + (8 - y), p = game.get(sq);
    b.dataset.sq = sq;
    b.className = 'sq' + ((x + y) % 2 ? ' d' : '') +
      (sq === selected ? ' sel' : '') + (targets.has(sq) ? ' can' + (targets.get(sq) ? ' cap' : '') : '');
    b.setAttribute('aria-label', `${sq}, ${p ? `${t()[p.color]} ${t().names[p.type]}` : t().empty}`);
    b.innerHTML = (p ? `<svg viewBox="0 0 100 100" aria-hidden="true"><path class="${p.color}" d="${PIECES['b' + p.type]}"/>${p.color === 'w' ? `<path fill="#17110C" d="${PIECES['w' + p.type]}"/>` : ''}</svg>` : '') +
      (i % 8 === 0 ? `<span class="co r">${sq[1]}</span>` : '') + (i > 55 ? `<span class="co f">${sq[0]}</span>` : '');
  });
  drawArrow();
}

/* ---------- position analysis, the same points as in the Android app ---------- */
const VALUE = { p: 1, n: 3, b: 3, r: 5, q: 9, k: 0 };
const ltr = s => `\u2066${s}\u2069`;

function describe(side) {
  const enemy = side === 'w' ? 'b' : 'w', home = side === 'w' ? '1' : '8';
  const own = Array.from({ length: 8 }, () => []), opp = Array.from({ length: 8 }, () => []);
  const hanging = [];
  let material = 0, undeveloped = 0, center = 0, king;

  for (const sq of ['d4', 'e4', 'd5', 'e5']) {
    center += game.attackers(sq, side).length + (game.get(sq)?.color === side ? 1 : 0);
  }
  for (const p of game.board().flat()) {
    if (!p) continue;
    const mine = p.color === side, sq = p.square;
    material += (mine ? 1 : -1) * VALUE[p.type];
    if (p.type === 'p') (mine ? own : opp)[sq.charCodeAt(0) - 97].push(+sq[1]);
    if (!mine) continue;
    if (p.type === 'k') { king = sq; continue; }
    if (sq[1] === home && ((p.type === 'n' && 'bg'.includes(sq[0])) || (p.type === 'b' && 'cf'.includes(sq[0])))) undeveloped++;
    if (game.isAttacked(sq, enemy) && !game.isAttacked(sq, side)) hanging.push(`${t().names[p.type]} ${ltr(sq)}`);
  }

  const isolated = [], doubled = [], passed = [];
  own.forEach((ranks, f) => {
    if (!ranks.length) return;
    const file = 'abcdefgh'[f];
    if (!own[f - 1]?.length && !own[f + 1]?.length) isolated.push(ltr(file));
    if (ranks.length > 1) doubled.push(ltr(file));
    const blockers = [f - 1, f, f + 1].flatMap(i => opp[i] || []);
    ranks.sort().forEach(r => {
      if (!blockers.some(b => side === 'w' ? b > r : b < r)) passed.push(ltr(file + r));
    });
  });

  const lines = [
    t().val(material ? ltr((material > 0 ? '+' : '') + material) : t().same),
    game.isAttacked(king, enemy) ? t().kCheck : king[1] === home && !'def'.includes(king[0]) ? t().kFlank : t().kCenter,
    `${t().center} ${center}`
  ];
  if (undeveloped) lines.push(`${t().undev} ${undeveloped}`);
  for (const [k, items] of Object.entries({ isolated, doubled, passed, hanging })) {
    if (items.length) lines.push(`${t()[k]} ${items.join(', ')}`);
  }
  return lines;
}

function renderAnalysis() {
  $('analysis').hidden = !analysis;
  $('analysis').replaceChildren(...(analysis ? ['w', 'b'] : []).flatMap(side => {
    const h = document.createElement('h2'), ul = document.createElement('ul');
    h.textContent = side === 'w' ? t().W : t().B;
    ul.append(...describe(side).map(s => { const li = document.createElement('li'); li.textContent = s; return li; }));
    return [h, ul];
  }));
}

function scoreText(s, label = t().eval) {
  if (s.kind === 'mate') return s.value > 0 ? t().wMate(s.value) : t().bMate(-s.value);
  const v = s.value / 100;
  const side = Math.abs(v) < 0.1 ? t().equal : v > 0 ? t().wAdv : t().bAdv;
  return `${label} \u2066${v > 0 ? '+' : ''}${v.toFixed(2)}\u2069 (${side})`;
}

function renderInfo() {
  if (phase !== 'thinking' || !info) return;
  $('detail').textContent = `${t().depth} ${info.depth}`;
}

function render() {
  const over = game.isGameOver();
  document.documentElement.lang = lang;
  document.documentElement.dir = lang === 'he' ? 'rtl' : 'ltr';
  document.querySelectorAll('[data-t]').forEach(e => { e.textContent = t()[e.dataset.t]; });
  $('home').href = lang === 'en' ? '/' : `/${lang}/`;
  [...$('time').options].forEach(o => { o.textContent = t().sec(o.value / 1000); });
  $('turn').textContent = over ? '' : (game.turn() === 'w' ? t().white : t().black) + (game.inCheck() ? ` · ${t().check}` : '');
  $('turn').hidden = over;

  let head = t().start, detail = '';
  if (over) head = game.isCheckmate() ? (game.turn() === 'b' ? t().mateW : t().mateB) : game.isStalemate() ? t().stale : t().draw;
  else if (phase === 'loading') head = t().loading;
  else if (phase === 'thinking') head = t().thinking;
  else if (phase === 'failed') head = t().fail;
  else if (best) {
    head = `${t().best} \u2066${best.from} → ${best.to}${best.promotion ? ' = ' + best.promotion.toUpperCase() : ''}\u2069`;
    if (best.kind) detail = `${scoreText(best)} · ${t().depth} ${best.depth}`;
  }
  else if (analysis) head = analysis.kind ? scoreText(analysis, t().summary) : t().analyze;
  $('result').textContent = head;
  $('detail').textContent = detail;
  $('play').hidden = !best;
  const thinking = phase === 'thinking', off = over || phase === 'loading';
  $('ask').textContent = thinking && job === 'best' ? t().stop : t().ask;
  $('ask').disabled = off || (thinking && job !== 'best');
  $('analyze').textContent = thinking && job === 'analyze' ? t().stopA : t().analyze;
  $('analyze').disabled = off || (thinking && job !== 'analyze');
  renderAnalysis();
  $('undo').disabled = !game.history().length;
  if (document.activeElement !== $('fen')) $('fen').value = game.fen();
  renderBoard();
  renderInfo();
}

/* ---------- controls ---------- */
[500, 1000, 2000, 3000, 5000, 10000].forEach(ms => $('time').add(new Option('', ms)));
$('time').value = store.get('time') || '2000';
if (!$('time').value) $('time').value = '2000';
$('time').onchange = () => store.set('time', $('time').value);
$('lang').value = lang;
$('lang').onchange = () => { lang = $('lang').value; store.set('lang', lang); render(); };
$('ask').onclick = () => ask('best');
$('analyze').onclick = () => ask('analyze');
$('play').onclick = () => best && tryMove(best.from, best.to, best.promotion);
$('undo').onclick = () => { game.undo(); changed(); };
$('flip').onclick = () => { flipped = !flipped; store.set('flip', flipped ? '1' : '0'); renderBoard(); };
$('reset').onclick = () => { game = new Chess(); startFen = DEFAULT_POSITION; $('fenError').textContent = ''; changed(); };
$('fenForm').onsubmit = e => {
  e.preventDefault();
  let g;
  try {
    g = new Chess($('fen').value.trim());
    // The side that just moved may not be left in check: Stockfish cannot search such a position.
    const other = g.turn() === 'w' ? 'b' : 'w';
    if (g.isAttacked(g.findPiece({ type: 'k', color: other })[0], g.turn())) throw 0;
  } catch { $('fenError').textContent = t().badFen; return; }
  $('fenError').textContent = '';
  $('fen').blur();
  game = g; startFen = g.fen();
  changed();
};

/* ---------- Home Screen hint, Apple devices only ---------- */
const apple = /iPhone|iPad|iPod/.test(navigator.userAgent) || (/Macintosh/.test(navigator.userAgent) && navigator.maxTouchPoints > 1);
const installed = navigator.standalone || matchMedia('(display-mode: standalone)').matches;
$('install').hidden = !apple || installed || store.get('noInstall') === '1';
$('hideInstall').onclick = () => { store.set('noInstall', '1'); $('install').hidden = true; };

render();
if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js').catch(() => {});
