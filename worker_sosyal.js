// KünefeLauncher bulut: TAB logosu + arkadaşlar + mesajlaşma
// D1 bağlıysa (binding adı: DB) kalıcıdır; bağlı değilse bellekte çalışır (Worker yeniden başlarsa sıfırlanır).
const GM = {};
const CS = {};      // ad -> {c, t}  (kozmetik)
const SK = {};      // skin id -> base64 png (bellek)
// VIP seviyeleri: 1 VIP, 2 VIP+, 3 MVIP, 4 KünefeVIP. Eşya için gereken seviye:
const TIER_C = { 4: 1, 5: 1, 6: 1, 11: 1, 12: 1, 13: 1, 7: 2, 8: 2, 14: 2, 15: 2, 9: 3, 10: 3, 16: 3 };
const TIER_E = { 5: 1, 6: 1, 7: 1, 8: 2, 9: 2, 10: 3, 11: 3, 12: 4 };
const premC = c => PREM_C.includes(c) || c > 16;
const tierC = c => TIER_C[c] || (c > 16 ? 1 + (c % 3) : 99);
function vipTier(n, t) { const v = S.vip[n]; return v && v.exp > t ? v.tier : 0; }
const PREM_C = [4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16], PREM_E = [5,6,7,8,9,10,11,12];
let S = { users: {}, friends: {}, msgs: [], nextId: 1, seen: {}, gseen: {}, own: {}, vip: {}, inv: {} };
let loaded = false;
const J = (o, st = 200) => new Response(JSON.stringify(o), { status: st, headers: { "content-type": "application/json", "access-control-allow-origin": "*" } });
const VALID = /^\w{1,16}$/;

async function load(env) {
  if (!env.DB) return;
  try {
    await env.DB.exec("CREATE TABLE IF NOT EXISTS st (k TEXT PRIMARY KEY, v TEXT)");
    const r = await env.DB.prepare("SELECT v FROM st WHERE k='s'").first();
    if (r) S = Object.assign(S, JSON.parse(r.v));
    if (!S.own) S.own = {};
    if (!S.vip) S.vip = {};
    if (!S.inv) S.inv = {};
  } catch (e) {}
}
async function save(env) {
  if (!env.DB) return;
  try {
    await env.DB.prepare("INSERT INTO st(k,v) VALUES('s',?1) ON CONFLICT(k) DO UPDATE SET v=?1").bind(JSON.stringify(S)).run();
  } catch (e) {}
}
async function sha(t) {
  const b = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(t));
  return [...new Uint8Array(b)].map(x => x.toString(16).padStart(2, "0")).join("");
}
const fkey = (a, b) => [a, b].sort().join("|");
const now = () => Math.floor(Date.now() / 1000);

export default {
  async fetch(req, env) {
    const u = new URL(req.url);
    if (req.method === "OPTIONS") return J({});
    await load(env);
    const t = now();
    // --- eski uç noktalar (TAB logosu)
    if (u.pathname === "/ping" && req.method === "POST") {
      const n = (u.searchParams.get("name") || "").toLowerCase();
      if (!VALID.test(n)) return J({ ok: false }, 400);
      S.gseen[n] = t;
      S.seen[n] = t;
      const g = (u.searchParams.get("g") || "").slice(0, 40);
      const a = (u.searchParams.get("a") || "").slice(0, 40);
      if (g) GM[n] = { g, a, t }; else delete GM[n];
      return J({ ok: true });
    }
    if (u.pathname === "/online") {
      for (const k of Object.keys(S.gseen)) if (t - S.gseen[k] > 90) delete S.gseen[k];
      return J({ ok: true, names: Object.keys(S.gseen) });
    }
    // --- skin deposu: POST /skin/put?id=..  GET /skin/<id>.png
    if (u.pathname === "/skin/put" && req.method === "POST") {
      const id = u.searchParams.get("id") || "";
      if (!/^[0-9a-f]{8,32}$/.test(id)) return J({ ok: false, err: "id" }, 400);
      const buf = new Uint8Array(await req.arrayBuffer());
      if (buf.length < 100 || buf.length > 30000) return J({ ok: false, err: "Skin dosyası çok büyük/küçük" }, 400);
      if (!(buf[0] === 0x89 && buf[1] === 0x50 && buf[2] === 0x4e && buf[3] === 0x47)) return J({ ok: false, err: "PNG değil" }, 400);
      let bin = ""; for (let i = 0; i < buf.length; i++) bin += String.fromCharCode(buf[i]);
      const b64 = btoa(bin);
      SK[id] = b64;
      if (env.DB) { try { await env.DB.exec("CREATE TABLE IF NOT EXISTS sk (id TEXT PRIMARY KEY, v TEXT)"); await env.DB.prepare("INSERT INTO sk(id,v) VALUES(?1,?2) ON CONFLICT(id) DO UPDATE SET v=?2").bind(id, b64).run(); } catch (e) {} }
      return J({ ok: true });
    }
    if (u.pathname.startsWith("/skin/") && req.method === "GET") {
      const id = u.pathname.slice(6).replace(/\.png$/, "");
      if (!/^[0-9a-f]{8,32}$/.test(id)) return new Response("yok", { status: 404 });
      let b64 = SK[id];
      if (!b64 && env.DB) { try { const r = await env.DB.prepare("SELECT v FROM sk WHERE id=?1").bind(id).first(); if (r) b64 = r.v; } catch (e) {} }
      if (!b64) return new Response("yok", { status: 404 });
      const bin = atob(b64), out = new Uint8Array(bin.length);
      for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
      return new Response(out, { headers: { "content-type": "image/png", "cache-control": "public, max-age=60", "access-control-allow-origin": "*" } });
    }
    // --- kozmetik / sahiplik
    if (u.pathname === "/own" && req.method === "GET") {
      const n = (u.searchParams.get("name") || "").toLowerCase();
      const v = VALID.test(n) ? S.vip[n] : null;
      return J({ ok: true, own: VALID.test(n) ? (S.own[n] || []) : [], tier: vipTier(n, t), exp: v ? v.exp : 0 });
    }
    if (u.pathname === "/cos/set" && req.method === "POST") {
      const n = (u.searchParams.get("name") || "").toLowerCase();
      let c = parseInt(u.searchParams.get("c") || "0", 10) || 0;
      if (!VALID.test(n) || c < 0 || c > 40) return J({ ok: false }, 400);
      if (premC(c) && !(S.own[n] || []).includes("c" + c) && vipTier(n, t) < tierC(c)) c = 0;
      if (c > 0) CS[n] = { c, t }; else delete CS[n];
      S.gseen[n] = t; S.seen[n] = t;
      return J({ ok: true, c });
    }
    if (u.pathname === "/cos/all" && req.method === "GET") {
      const map = {};
      for (const [k, v] of Object.entries(CS)) { if (t - v.t > 120) delete CS[k]; else map[k] = v.c; }
      return J({ ok: true, map });
    }
    if (req.method !== "POST") return new Response("KunefeCloud");
    // --- kimlikli uç noktalar
    let b;
    try { b = await req.json(); } catch (e) { return J({ ok: false, err: "json" }, 400); }
    if (u.pathname === "/admin/grant" || u.pathname === "/admin/revoke" || u.pathname === "/admin/vip") {
      // Yönetici = (1) sunucu konsolu eklentisi: env.CONSOLE_KEY ile, ya da (2) launcher hesabı ADMINS listesinde
      const ck = String(b.key || "");
      if (!(env.CONSOLE_KEY && ck && ck === env.CONSOLE_KEY)) {
        const an = String(b.admin || "").toLowerCase(), at = String(b.token || "");
        const list = String(env.ADMINS || "").toLowerCase().split(",").map(x => x.trim()).filter(Boolean);
        if (!VALID.test(an) || at.length < 16) return J({ ok: false, err: "Launcher kimliği yok: oyunu KünefeLauncher ile aç" }, 403);
        if (!list.length) return J({ ok: false, err: "Worker'da ADMINS değişkeni tanımlı değil" }, 403);
        if (!list.includes(an)) return J({ ok: false, err: "'" + an + "' ADMINS listesinde yok" }, 403);
        const ah = await sha(at);
        if (!S.users[an]) S.users[an] = ah;
        else if (S.users[an] !== ah) return J({ ok: false, err: "Bu ad başka bir launcher'a kayıtlı (kimlik uyuşmuyor)" }, 403);
      }
      if (u.pathname === "/admin/vip") {
        const vn = String(b.name || "").toLowerCase(), tier = parseInt(b.tier, 10) || 0, days = parseInt(b.days, 10) || 30;
        if (!VALID.test(vn) || tier < 0 || tier > 4) return J({ ok: false, err: "tier 0-4" }, 400);
        if (tier === 0) delete S.vip[vn]; else S.vip[vn] = { tier, exp: t + days * 86400 };
        await save(env);
        return J({ ok: true, vip: S.vip[vn] || null });
      }
      const n = String(b.name || "").toLowerCase(), it = String(b.item || "").toLowerCase();
      if (!VALID.test(n) || !/^[ce]\d{1,2}$/.test(it)) return J({ ok: false, err: "Eşya örn: c4 veya e5" }, 400);
      const arr = S.own[n] || (S.own[n] = []);
      if (u.pathname === "/admin/grant") { if (!arr.includes(it)) arr.push(it); }
      else S.own[n] = arr.filter(x => x !== it);
      await save(env);
      return J({ ok: true, own: S.own[n] });
    }
    const me = String(b.name || "").toLowerCase();
    const tok = String(b.token || "");
    if (!VALID.test(me) || tok.length < 16) return J({ ok: false, err: "kimlik" }, 400);
    const h = await sha(tok);
    if (!S.users[me]) { S.users[me] = h; }
    else if (S.users[me] !== h) return J({ ok: false, err: "Bu ad başka bir launcher'a ait" }, 403);
    S.seen[me] = t;
    let mut = true;
    const p = u.pathname;
    const isFriend = o => S.friends[fkey(me, o)] === "ok";
    let out = { ok: true };
    if (p === "/invite") {
      mut = true;
      const code = String(b.code || "").toLowerCase();
      if (!VALID.test(code) || code === me) return J({ ok: false, err: "Geçersiz davet kodu" }, 400);
      if (S.inv[me]) return J({ ok: false, err: "Zaten bir davet kodu kullandın" }, 400);
      if (!S.users[code]) return J({ ok: false, err: "Bu kodun sahibi KünefeLauncher ile hiç girmemiş" }, 404);
      S.inv[me] = code;
      const cur = S.vip[code];
      const base = cur && cur.exp > t ? cur.exp : t;
      S.vip[code] = { tier: Math.max(1, cur && cur.exp > t ? cur.tier : 1), exp: base + 86400 };
      out = { ok: true };
    } else if (p === "/invites") {
      mut = false;
      out = { ok: true, count: Object.values(S.inv).filter(x => x === me).length };
    } else if (p === "/friends") {
      mut = false;
      const fr = [], inc = [], outg = [];
      for (const [k, v] of Object.entries(S.friends)) {
        const [a, c] = k.split("|");
        if (a !== me && c !== me) continue;
        const o = a === me ? c : a;
        if (v === "ok") {
          const unread = S.msgs.filter(m => m.to === me && m.from === o && !m.read).length;
          const gm = GM[o] && t - GM[o].t < 90 ? GM[o] : null;
          fr.push({ name: o, online: t - (S.seen[o] || 0) < 90, unread, game: gm ? gm.g : "", addr: gm ? gm.a : "" });
        } else if (v.startsWith("req:")) {
          (v.slice(4) === me ? outg : inc).push(o);
        }
      }
      out = { ok: true, friends: fr, incoming: inc, outgoing: outg };
    } else if (p === "/friend/add") {
      const o = String(b.to || "").toLowerCase();
      if (!VALID.test(o) || o === me) return J({ ok: false, err: "Geçersiz ad" }, 400);
      if (!S.users[o]) return J({ ok: false, err: "Bu oyuncu henüz KünefeLauncher kullanmamış" }, 404);
      const k = fkey(me, o), v = S.friends[k];
      if (v === "ok") out = { ok: true, msg: "Zaten arkadaşsınız" };
      else if (v && v.startsWith("req:") && v.slice(4) === o) { S.friends[k] = "ok"; out = { ok: true, msg: "Arkadaş oldunuz" }; }
      else { S.friends[k] = "req:" + me; out = { ok: true, msg: "İstek gönderildi" }; }
    } else if (p === "/friend/accept") {
      const o = String(b.from || "").toLowerCase(), k = fkey(me, o);
      if (S.friends[k] === "req:" + o) S.friends[k] = "ok"; else return J({ ok: false, err: "İstek yok" }, 404);
    } else if (p === "/friend/remove") {
      delete S.friends[fkey(me, String(b.other || "").toLowerCase())];
    } else if (p === "/msg/send") {
      const o = String(b.to || "").toLowerCase(), text = String(b.text || "").trim().slice(0, 300);
      if (!isFriend(o) || !text) return J({ ok: false, err: "Sadece arkadaşlara yazabilirsin" }, 403);
      S.msgs.push({ id: S.nextId++, from: me, to: o, text, ts: t, read: false });
      if (S.msgs.length > 1500) S.msgs.splice(0, S.msgs.length - 1500);
    } else if (p === "/msg/list") {
      const o = String(b.with || "").toLowerCase(), after = +b.after || 0;
      if (!isFriend(o)) return J({ ok: false, err: "Arkadaş değil" }, 403);
      const l = S.msgs.filter(m => m.id > after && ((m.from === me && m.to === o) || (m.from === o && m.to === me)));
      mut = false;
      for (const m of l) if (m.to === me && !m.read) { m.read = true; mut = true; }
      out = { ok: true, msgs: l.map(m => ({ id: m.id, from: m.from, text: m.text, ts: m.ts })) };
    } else if (p === "/hello") {
      mut = false;
    } else {
      return J({ ok: false, err: "yok" }, 404);
    }
    if (mut) await save(env);
    return J(out);
  },
};
