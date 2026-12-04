/* Glass Lock & Home Screen — vanilla ES6+, no dependencies */
(() => {
  'use strict';
  const $ = (id) => document.getElementById(id);
  const root = document.documentElement;
  const KEY = 'glassui:v1', WALL_KEY = 'glassui:wallpaper';

  // Built-in wallpapers are CSS gradients, so the repo needs no image assets.
  const WALLS = [
    'radial-gradient(circle at 30% 20%,#e5989b,transparent 55%),linear-gradient(160deg,#3a2230,#14101c)',
    'radial-gradient(circle at 70% 25%,#4cc9f0,transparent 50%),linear-gradient(160deg,#0b2a4a,#050a1c)',
    'radial-gradient(circle at 25% 30%,#8bd17c,transparent 50%),linear-gradient(160deg,#143324,#08120d)'
  ];
  WALLS.forEach((w, i) => root.style.setProperty(`--w${i}`, w));

  const PRESETS = {
    rose:     { accent: '#f7b2b2', clock: '#f7b2b2', tint: '#2d2323', wall: 0 },
    ocean:    { accent: '#9ad7ff', clock: '#9ad7ff', tint: '#14232f', wall: 1 },
    forest:   { accent: '#a8e6a1', clock: '#a8e6a1', tint: '#14261c', wall: 2 },
    lavender: { accent: '#d4b8ff', clock: '#d4b8ff', tint: '#251c33' },
    mono:     { accent: '#ffffff', clock: '#ffffff', tint: '#222222' }
  };
  const rgba = (hex, a) => {
    const n = parseInt(hex.slice(1), 16);
    return `rgba(${n >> 16},${(n >> 8) & 255},${n & 255},${a})`;
  };

  const TRACKS = [
    { t: 'Midnight Static', a: 'Neon Harbor', d: 214, c: '#e5989b,#6d597a' },
    { t: 'Slow Burn Over the Coastline', a: 'Pale Tides', d: 187, c: '#4cc9f0,#3a0ca3' },
    { t: 'Paper Lanterns', a: 'Hollow Pines', d: 242, c: '#8bd17c,#2d6a4f' },
    { t: 'After Hours', a: 'Violet Room', d: 198, c: '#f7b2b2,#355070' }
  ];

  const DEFAULTS = {
    mode: 'lock', wall: 0, blur: 18, accent: '#f7b2b2', clock: '#f7b2b2', clockOp: 65, tint: '#2d2323', tintOp: 38, h24: true,
    wText: '☁️', wTemp: 20, steps: 6240, active: 42, cal: 318, ear: 50, dev: 78
  };
  let S = { ...DEFAULTS };
  try { S = { ...DEFAULTS, ...JSON.parse(localStorage.getItem(KEY) || '{}') }; } catch (e) { /* ignore corrupt data */ }
  const save = () => { try { localStorage.setItem(KEY, JSON.stringify(S)); } catch (e) { /* storage full/blocked */ } };

  /* ---------- Clock & date ---------- */
  const pad = (n) => String(n).padStart(2, '0');
  function tick() {
    const d = new Date();
    let h = d.getHours();
    if (!S.h24) h = h % 12 || 12;
    $('hh').textContent = S.h24 ? pad(h) : String(h);
    $('mm').textContent = pad(d.getMinutes());
    $('date').textContent = d.toLocaleDateString('en-GB', { weekday: 'short', day: 'numeric', month: 'short' }).replace(/^(\w+)/, '$1,');
  }
  setInterval(tick, 1000);

  /* ---------- Gauges ---------- */
  function arc(el, pct, r) {
    const c = 2 * Math.PI * r;
    el.style.strokeDasharray = c;
    el.style.strokeDashoffset = c * (1 - Math.max(0, Math.min(100, pct)) / 100);
  }
  function renderStats() {
    $('weather').textContent = `${S.wText} ${S.wTemp}°`;
    $('sSteps').textContent = Number(S.steps).toLocaleString();
    $('sActive').textContent = S.active;
    $('sCal').textContent = S.cal;
    arc($('ringA'), Math.min(100, S.steps / 100), 28);
    arc($('ringB'), Math.min(100, S.active / 0.6), 20);
    arc($('gEar'), S.ear, 26); $('tEar').textContent = S.ear + '%';
    arc($('gDev'), S.dev, 26); $('tDev').textContent = S.dev + '%';
  }

  /* ---------- Battery API (with slider fallback) ---------- */
  let liveBattery = false;
  if (navigator.getBattery) {
    navigator.getBattery().then((b) => {
      liveBattery = true;
      const sync = () => { S.dev = Math.round(b.level * 100); renderStats(); syncInputs(); };
      b.addEventListener('levelchange', sync); sync();
      $('iDev').disabled = true;
      $('batNote').textContent = 'Device battery is read live from your browser.';
    }).catch(() => {});
  } else {
    $('batNote').textContent = 'Battery API unavailable here, so use the slider.';
  }

  /* ---------- Media player (simulated) ---------- */
  let ti = 0, pos = 0, playing = false;
  const fmt = () => TRACKS[ti];
  function renderTrack() {
    const t = fmt(), el = $('track');
    el.textContent = t.t; $('artist').textContent = t.a;
    el.classList.toggle('scroll', t.t.length > 22);
    $('thumb').style.setProperty('--art', `linear-gradient(135deg,${t.c})`);
  }
  function setPlaying(p) {
    playing = p;
    $('play').textContent = p ? '⏸' : '▶';
    $('play').setAttribute('aria-label', p ? 'Pause' : 'Play');
    $('app').classList.toggle('playing', p);
  }
  function go(step) { ti = (ti + step + TRACKS.length) % TRACKS.length; pos = 0; renderTrack(); $('prog').style.width = '0'; }
  setInterval(() => {
    if (!playing) return;
    pos++;
    if (pos >= fmt().d) go(1);
    $('prog').style.width = (pos / fmt().d * 100) + '%';
  }, 1000);
  $('play').onclick = () => setPlaying(!playing);
  $('prev').onclick = () => go(-1);
  $('next').onclick = () => go(1);
  $('dnd').onclick = (e) => {
    const on = e.currentTarget.getAttribute('aria-pressed') !== 'true';
    e.currentTarget.setAttribute('aria-pressed', on);
  };

  /* ---------- Mode switching & unlock gesture ---------- */
  function setMode(m) {
    S.mode = m; $('app').dataset.mode = m;
    document.querySelectorAll('[data-set]').forEach((b) => b.classList.toggle('on', b.dataset.set === m));
    save();
  }
  document.querySelectorAll('[data-set]').forEach((b) => (b.onclick = () => setMode(b.dataset.set)));
  $('unlock').onclick = () => setMode('home');
  let startY = null;
  const scr = document.querySelector('.screen');
  const down = (y) => { startY = y; };
  const up = (y) => { if (startY !== null && S.mode === 'lock' && startY - y > 70) setMode('home'); startY = null; };
  scr.addEventListener('touchstart', (e) => down(e.touches[0].clientY), { passive: true });
  scr.addEventListener('touchend', (e) => up(e.changedTouches[0].clientY));
  scr.addEventListener('mousedown', (e) => down(e.clientY));
  window.addEventListener('mouseup', (e) => up(e.clientY));

  /* ---------- Wallpaper ---------- */
  function applyWall() {
    let custom = null;
    try { custom = localStorage.getItem(WALL_KEY); } catch (e) {}
    const bg = S.wall === 'custom' && custom ? `url(${custom})` : WALLS[Number(S.wall) || 0];
    root.style.setProperty('--wall', bg);
    document.querySelectorAll('#walls button').forEach((b) => b.classList.toggle('on', String(S.wall) === b.dataset.w));
  }
  document.querySelectorAll('#walls button').forEach((b) => (b.onclick = () => { S.wall = Number(b.dataset.w); save(); applyWall(); }));
  $('upload').onchange = (e) => {
    const f = e.target.files[0]; if (!f) return;
    const r = new FileReader();
    r.onload = () => {
      try { localStorage.setItem(WALL_KEY, r.result); } catch (err) { alert('Image is too large to save, so it will reset on reload.'); }
      root.style.setProperty('--wall', `url(${r.result})`);
      S.wall = 'custom'; save(); applyWall();
    };
    r.readAsDataURL(f);
  };

  /* ---------- Settings drawer ---------- */
  const drawer = $('drawer');
  const toggleDrawer = (open) => { drawer.classList.toggle('open', open); drawer.setAttribute('aria-hidden', !open); };
  $('openSettings').onclick = () => toggleDrawer(true);
  $('closeSettings').onclick = () => toggleDrawer(false);
  document.addEventListener('keydown', (e) => { if (e.key === 'Escape') toggleDrawer(false); });

  function applyLook() {
    root.style.setProperty('--blur', S.blur + 'px');
    root.style.setProperty('--accent', S.accent);
    root.style.setProperty('--clock-fill', rgba(S.clock, S.clockOp / 100));
    root.style.setProperty('--glass', rgba(S.tint, S.tintOp / 100));
    $('blurOut').textContent = S.blur + 'px';
    $('clockOpOut').textContent = S.clockOp + '%';
    $('tintOpOut').textContent = S.tintOp + '%';
  }
  function syncInputs() {
    $('blur').value = S.blur; $('accent').value = S.accent; $('clockC').value = S.clock; $('clockOp').value = S.clockOp; $('tint').value = S.tint; $('tintOp').value = S.tintOp; $('h24').checked = S.h24;
    $('wText').value = S.wText; $('wTemp').value = S.wTemp;
    $('iSteps').value = S.steps; $('iActive').value = S.active; $('iCal').value = S.cal;
    $('iEar').value = S.ear; $('iDev').value = S.dev;
    $('earOut').textContent = S.ear + '%'; $('devOut').textContent = S.dev + '%';
  }
  // [input id, state key, parser, needs look refresh]
  [['blur', 'blur', Number, 1], ['accent', 'accent', String, 1], ['clockC', 'clock', String, 1], ['clockOp', 'clockOp', Number, 1], ['tint', 'tint', String, 1], ['tintOp', 'tintOp', Number, 1], ['wText', 'wText', String], ['wTemp', 'wTemp', Number],
   ['iSteps', 'steps', Number], ['iActive', 'active', Number], ['iCal', 'cal', Number],
   ['iEar', 'ear', Number], ['iDev', 'dev', Number]].forEach(([id, key, parse, look]) => {
    $(id).addEventListener('input', (e) => {
      S[key] = parse(e.target.value);
      if (look) applyLook();
      renderStats(); syncInputs(); save();
    });
  });
  document.querySelectorAll('#presets button').forEach((b) => (b.onclick = () => {
    const p = PRESETS[b.dataset.p];
    Object.assign(S, { accent: p.accent, clock: p.clock, tint: p.tint });
    if (p.wall !== undefined) S.wall = p.wall;
    applyLook(); applyWall(); syncInputs(); save();
  }));
  $('h24').onchange = (e) => { S.h24 = e.target.checked; tick(); save(); };
  $('reset').onclick = () => {
    S = { ...DEFAULTS };
    try { localStorage.removeItem(WALL_KEY); } catch (e) {}
    save(); init();
  };

  function init() {
    applyLook(); applyWall(); syncInputs(); renderStats(); renderTrack(); setMode(S.mode); tick();
  }
  init();
})();
