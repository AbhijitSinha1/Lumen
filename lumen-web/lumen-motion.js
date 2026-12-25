/* Lumen 2.4 — Living Motion progressive enhancement (zero dependencies, < 4 KB minified). */
(function (root) {
  const D = document.documentElement, mq = (q) => typeof matchMedia == "function" && matchMedia(q).matches;
  const css = (k, d) => getComputedStyle(D).getPropertyValue(k).trim() || d;
  const on = (e, t, f) => (e.addEventListener(t, f), () => e.removeEventListener(t, f));
  const sa = (e, o) => { for (const k in o) e.setAttribute(k, o[k]); return e; };
  const R = (e) => e.getBoundingClientRect();

  function motionTier() {
    if (mq("(prefers-reduced-motion:reduce)")) return "reduced";
    const m = D.dataset.motion;
    return /^(reduced|focused|expressive)$/.test(m) ? m : D.dataset.density == "compact" && mq("(pointer:fine)") ? "focused" : "expressive";
  }

  function bindSpecularCards(sel) {
    const offs = [];
    for (const el of document.querySelectorAll(sel)) {
      el.dataset.specular = "true";
      const sp = (x, y) => (el.style.setProperty("--pointer-x", x), el.style.setProperty("--pointer-y", y));
      offs.push(on(el, "pointermove", (e) => {
        if (!mq("(pointer:fine)") || motionTier() != "expressive") return;
        const r = R(el); sp(e.clientX - r.left + "px", e.clientY - r.top + "px");
      }), on(el, "pointerleave", () => sp("-999px", "-999px")));
    }
    return () => offs.forEach((f) => f());
  }

  function bindLiquidNav(nav) {
    if (!nav) return () => {};
    nav.classList.add("lumen-nav-liquid");
    const p = nav.querySelector(".lumen-nav-pill") || Object.assign(document.createElement("div"), { className: "lumen-nav-pill" });
    if (!p.parentNode) nav.prepend(p);
    let init = 0;
    const sync = (inst) => {
      const a = nav.querySelector('[aria-current="page"]');
      if (!a) return (p.style.opacity = "0");
      const nr = R(nav), ar = R(a), t = motionTier();
      const d = css("--lumen-dur-snappy", "260ms"), e = css(t == "expressive" ? "--lumen-spring-expressive" : "--lumen-spring-snappy", "ease-out");
      Object.assign(p.style, {
        opacity: "1", transition: inst || !init || t == "reduced" ? "none" : `transform ${d} ${e},width ${d} ${e},height ${d} ${e}`,
        transform: `translate3d(${ar.left - nr.left}px,${ar.top - nr.top}px,0)`, width: ar.width + "px", height: ar.height + "px",
      });
      init = 1;
    };
    sync(1);
    const ob = new MutationObserver(() => sync(0));
    ob.observe(nav, { subtree: true, attributes: true, attributeFilter: ["aria-current"] });
    const off = on(window, "resize", () => sync(1));
    return () => (ob.disconnect(), off());
  }

  function flipList(box, mutate) {
    if (!box || typeof mutate != "function") return;
    if (motionTier() == "reduced") return mutate();
    const first = new Map(Array.from(box.children, (e) => [e, R(e)]));
    mutate();
    const tr = `transform ${css("--lumen-dur-spatial", "360ms")} ${css("--lumen-spring-spatial", "ease-out")}`;
    for (const e of box.children) {
      const a = first.get(e); if (!a) continue;
      const b = R(e), dx = a.left - b.left, dy = a.top - b.top;
      if (Math.abs(dx) < .5 && Math.abs(dy) < .5) continue;
      const s = e.style; s.transition = "none"; s.transform = `translate3d(${dx}px,${dy}px,0)`;
      R(e); s.transition = tr; s.transform = "";
    }
  }

  function resample(v, n) {
    if (!v || v.length < 2) return [];
    const lo = Math.min(...v), sp = Math.max(...v) - lo || 1, u = v.map((x) => (x - lo) / sp);
    return Array.from({ length: n }, (_, i) => {
      const p = (i / (n - 1)) * (u.length - 1), k = Math.floor(p);
      return u[k] + (u[Math.min(k + 1, u.length - 1)] - u[k]) * (p - k);
    });
  }

  function bindMagneticChart(svg, init, onScrub) {
    if (!svg) return { update() {}, destroy() {} };
    const N = 24, P = "var(--lumen-primary)", mk = (t, a) => sa(document.createElementNS("http://www.w3.org/2000/svg", t), a);
    let data = init || [], cur = resample(data, N), raf = 0;
    svg.innerHTML = "";
    const path = mk("path", { fill: "none", stroke: P, "stroke-width": 2.25, "stroke-linecap": "round", "stroke-linejoin": "round" });
    const guide = mk("line", { y1: 0, y2: "100%", stroke: "var(--lumen-ink-muted)", "stroke-width": 1, "stroke-dasharray": "4 4", opacity: 0 });
    const dot = mk("circle", { r: 4, fill: P, stroke: "var(--lumen-surface-raised)", "stroke-width": 2, opacity: 0 });
    svg.append(mk("line", { x1: 0, x2: "100%", y1: "50%", y2: "50%", stroke: "var(--lumen-chart-grid)", "stroke-width": 1 }), path, guide, dot);
    const wh = () => [svg.viewBox.baseVal.width || svg.clientWidth || 300, svg.viewBox.baseVal.height || svg.clientHeight || 80];
    const draw = (pts) => { const [w, h] = wh(); path.setAttribute("d", pts.map((y, i) => `${i ? "L" : "M"}${((i / (N - 1)) * w).toFixed(1)},${(8 + (1 - y) * (h - 16)).toFixed(1)}`).join(" ")); };
    draw(cur);
    const update = (next) => {
      data = next || []; const tgt = resample(data, N);
      if (motionTier() == "reduced" || cur.length != N) return draw((cur = tgt));
      const from = cur.slice(), t0 = performance.now(); cancelAnimationFrame(raf);
      const step = (now) => {
        const p = Math.min(1, (now - t0) / 360), e = 1 - (1 - p) ** 3;
        draw((cur = from.map((v, i) => v + (tgt[i] - v) * e)));
        if (p < 1) raf = requestAnimationFrame(step);
      };
      raf = requestAnimationFrame(step);
    };
    const mv = (ev) => {
      if (data.length < 2) return;
      const r = R(svg), [w, h] = wh(), i = Math.round(Math.max(0, Math.min(1, (ev.clientX - r.left) / (r.width || 1))) * (data.length - 1));
      const lo = Math.min(...data), x = (i / (data.length - 1)) * w, y = 8 + (1 - (data[i] - lo) / (Math.max(...data) - lo || 1)) * (h - 16);
      sa(guide, { x1: x, x2: x, opacity: .7 }); sa(dot, { cx: x, cy: y, opacity: 1 });
      if (onScrub) onScrub(i, data[i]);
    };
    const lv = () => { guide.setAttribute("opacity", 0); dot.setAttribute("opacity", 0); if (onScrub) onScrub(null, null); };
    const offs = [on(svg, "pointermove", mv), on(svg, "pointerdown", mv), on(svg, "pointerleave", lv)];
    return { update, destroy() { cancelAnimationFrame(raf); offs.forEach((f) => f()); } };
  }

  const LumenMotion = { motionTier, bindSpecularCards, bindLiquidNav, flipList, bindMagneticChart };
  if (typeof module != "undefined" && module.exports) module.exports = LumenMotion; else root.LumenMotion = LumenMotion;
})(typeof window != "undefined" ? window : globalThis);
