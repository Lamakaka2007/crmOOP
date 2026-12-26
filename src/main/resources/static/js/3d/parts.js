// Ehtiyat hissələrinin 3D şəkilləri. Şəkil hissənin adındakı sözə görə seçilir.
import * as THREE from '/webjars/three/0.187.0/build/three.module.js';
import { wheel } from './wheel.js';

const std = (color, roughness = 0.5, metalness = 0, extra = {}) => new THREE.MeshStandardMaterial({ color, roughness, metalness, ...extra });
const m = {
  steel: std('#c3c8ce', 0.28, 0.95), dark: std('#4a4f56', 0.45, 0.85), iron: std('#7e8389', 0.5, 0.8), black: std('#1c1d20', 0.55),
  rubber: std('#17181a', 0.85), white: std('#f4f2ec', 0.25), brass: std('#c79a4b', 0.3, 0.9), red: std('#c22a25', 0.4), paper: std('#e9dfc2', 0.9),
  orange: std('#f08a1d', 0.35), blue: std('#1f4b99', 0.35), friction: std('#3a3634', 0.95), card: std('#c19a6b', 0.9)
};

const mesh = (g, geometry, material, x = 0, y = 0, z = 0) => {
  const o = new THREE.Mesh(geometry, material);
  o.position.set(x, y, z);
  g.add(o);
  return o;
};
const turned = (g, points, material, segments = 64) => mesh(g, new THREE.LatheGeometry(points.map(p => new THREE.Vector2(...p)), segments), material);
const box = (g, w, h, d, material, x, y, z) => mesh(g, new THREE.BoxGeometry(w, h, d), material, x, y, z);
const tube = (g, points, r, material) => mesh(g, new THREE.TubeGeometry(new THREE.CatmullRomCurve3(points.map(p => new THREE.Vector3(...p))), 160, r, 10), material);
const slab = (g, shape, depth, material, bevel = 0.012) => mesh(g, new THREE.ExtrudeGeometry(shape, { depth, bevelSize: bevel, bevelThickness: bevel, bevelSegments: 3, curveSegments: 48 }), material);

function rounded(w, h, r) {
  const s = new THREE.Shape(), x = -w / 2, y = -h / 2;
  s.moveTo(x + r, y); s.lineTo(x + w - r, y); s.absarc(x + w - r, y + r, r, -Math.PI / 2, 0);
  s.lineTo(x + w, y + h - r); s.absarc(x + w - r, y + h - r, r, 0, Math.PI / 2);
  s.lineTo(x + r, y + h); s.absarc(x + r, y + h - r, r, Math.PI / 2, Math.PI);
  s.lineTo(x, y + r); s.absarc(x + r, y + r, r, Math.PI, Math.PI * 1.5);
  return s;
}

function label(lines, back, front, w = 256, h = 160) {
  const c = document.createElement('canvas');
  c.width = w * 2; c.height = h * 2;
  const g = c.getContext('2d');
  g.scale(2, 2);
  g.fillStyle = back; g.fillRect(0, 0, w, h);
  g.fillStyle = front; g.textAlign = 'center'; g.textBaseline = 'middle';
  lines.forEach(([text, size], i) => { g.font = `700 ${size}px Arial`; g.fillText(text, w / 2, h * (i + 1) / (lines.length + 1), w - 16); });
  const t = new THREE.CanvasTexture(c);
  t.colorSpace = THREE.SRGBColorSpace;
  t.anisotropy = 8;
  return new THREE.MeshStandardMaterial({ map: t, roughness: 0.4 });
}

const BUILD = {
  oilFilter(g) {
    turned(g, [[0, 1.12], [0.3, 1.12], [0.4, 1.08], [0.43, 1.0], [0.43, 0.14], [0.47, 0.1], [0.47, 0.03], [0.44, 0], [0, 0]].reverse(), m.orange);
    for (let i = 0; i < 24; i++) { // açar üçün dişlər
      const a = i * Math.PI / 12, r = mesh(g, new THREE.CapsuleGeometry(0.022, 0.2, 4, 8), m.orange, 0.425 * Math.cos(a), 0.92, 0.425 * Math.sin(a));
      r.rotation.y = -a;
    }
    const band = mesh(g, new THREE.CylinderGeometry(0.433, 0.433, 0.44, 64, 1, true), label([['OIL FILTER', 44]], '#14213d', '#ffffff', 900, 160), 0, 0.5, 0);
    band.rotation.y = Math.PI + 0.5;
  },
  oil(g) {
    const s = new THREE.Shape();
    s.moveTo(-0.42, 0); s.lineTo(0.42, 0); s.quadraticCurveTo(0.47, 0, 0.47, 0.05); s.lineTo(0.47, 0.88); s.quadraticCurveTo(0.47, 1.12, 0.24, 1.18);
    s.lineTo(0.2, 1.24); s.lineTo(-0.02, 1.24); s.lineTo(-0.06, 1.17); s.lineTo(-0.36, 1.17); s.quadraticCurveTo(-0.47, 1.16, -0.47, 1.02);
    s.lineTo(-0.47, 0.05); s.quadraticCurveTo(-0.47, 0, -0.42, 0);
    const hole = new THREE.Path();
    hole.absellipse(-0.23, 0.98, 0.14, 0.075, 0, Math.PI * 2);
    s.holes.push(hole);
    slab(g, s, 0.34, m.blue, 0.04).position.z = -0.17;
    mesh(g, new THREE.CylinderGeometry(0.115, 0.115, 0.13, 32), m.orange, 0.09, 1.33, 0);
    mesh(g, new THREE.PlaneGeometry(0.76, 0.6), label([['MOTOR OIL', 30], ['5W-30', 58], ['4 L', 30]], '#f4f2ec', '#14213d', 256, 202), 0, 0.42, 0.213);
  },
  pads(g) {
    const arc = (r0, r1, a, shift = 0) => {
      const s = new THREE.Shape();
      s.absarc(0, 0, r1, Math.PI / 2 + a + shift, Math.PI / 2 - a + shift, true);
      s.absarc(0, 0, r0, Math.PI / 2 - a + shift, Math.PI / 2 + a + shift, false);
      return s;
    };
    [[-0.12, 0.28, -0.12], [0.12, -0.3, 0.12]].forEach(([x, z, turn]) => {
      const pad = new THREE.Group();
      slab(pad, arc(1.0, 1.58, 0.5), 0.05, m.dark, 0.008);
      for (const side of [-1, 1]) box(pad, 0.14, 0.2, 0.05, m.dark, side * 0.64, 1.12, 0.025).rotation.z = -side * 0.45;
      for (const side of [-0.225, 0.225]) slab(pad, arc(1.05, 1.54, 0.21, side), 0.15, m.friction, 0.01).position.z = 0.065;
      pad.position.set(x, -0.98, z);
      pad.rotation.y = turn;
      pad.rotation.x = -0.12;
      g.add(pad);
    });
  },
  battery(g) {
    box(g, 1.3, 0.78, 0.82, m.black, 0, 0.39, 0);
    box(g, 1.34, 0.14, 0.86, std('#2b2d31', 0.4), 0, 0.84, 0);
    for (const [x, c] of [[-0.45, m.red], [0.45, m.black]]) {
      mesh(g, new THREE.CylinderGeometry(0.13, 0.14, 0.05, 32), c, x, 0.93, 0.22);
      mesh(g, new THREE.CylinderGeometry(0.07, 0.085, 0.13, 32), m.steel, x, 1.0, 0.22);
    }
    for (let i = 0; i < 6; i++) mesh(g, new THREE.CylinderGeometry(0.055, 0.055, 0.03, 24), m.dark, -0.45 + i * 0.18, 0.92, -0.18);
    tube(g, [[-0.62, 0.86, -0.05], [-0.55, 1.12, -0.05], [0, 1.16, -0.05], [0.55, 1.12, -0.05], [0.62, 0.86, -0.05]], 0.025, m.red);
    mesh(g, new THREE.PlaneGeometry(1.12, 0.52), label([['12 V  60 Ah', 46], ['+               −', 34]], '#fca311', '#14213d', 340, 158), 0, 0.4, 0.412);
  },
  bulb(g) {
    const glass = new THREE.MeshPhysicalMaterial({ color: '#dcebf7', roughness: 0.02, transparent: true, opacity: 0.38, clearcoat: 1, side: THREE.DoubleSide });
    turned(g, [[0.36, 0], [0.36, 0.06], [0.22, 0.08], [0.2, 0.26], [0, 0.26]], m.steel);
    turned(g, [[0.16, 0.24], [0.17, 0.95], [0.15, 1.06], [0.07, 1.14], [0, 1.16]], glass);
    turned(g, [[0.155, 1.05], [0.075, 1.145], [0, 1.165]], m.dark);
    const wire = [];
    for (let i = 0; i <= 60; i++) wire.push([0.03 * Math.cos(i * 0.8), 0.56 + i * 0.004, 0.03 * Math.sin(i * 0.8)]);
    tube(g, wire, 0.009, new THREE.MeshBasicMaterial({ color: '#ffb52e' }));
    tube(g, [[-0.07, 0.26, 0], [-0.07, 0.5, 0], [0, 0.56, 0]], 0.01, m.steel);
    tube(g, [[0.07, 0.26, 0], [0.07, 0.75, 0], [0, 0.8, 0]], 0.01, m.steel);
    turned(g, [[0, -0.16], [0.17, -0.16], [0.19, 0], [0, 0]], m.white);
    for (const x of [-0.08, 0.08]) box(g, 0.07, 0.24, 0.02, m.brass, x, -0.26, 0);
    box(g, 0.1, 0.05, 0.16, m.steel, 0, 0.03, 0.36);
  },
  spark(g) {
    turned(g, [[0, 1.6], [0.06, 1.6], [0.075, 1.56], [0.05, 1.5], [0.075, 1.45], [0.055, 1.4], [0, 1.4]].reverse(), m.steel);
    turned(g, [[0.1, 0.78], [0.13, 0.84], ...[0, 1, 2, 3].flatMap(i => [[0.13, 0.92 + i * 0.09], [0.115, 0.95 + i * 0.09], [0.13, 0.98 + i * 0.09]]), [0.1, 1.38], [0.06, 1.41], [0, 1.41]], m.white);
    mesh(g, new THREE.CylinderGeometry(0.215, 0.215, 0.2, 6), m.steel, 0, 0.68, 0);
    turned(g, [[0.15, 0.5], [0.19, 0.53], [0.19, 0.58], [0.15, 0.78], [0.13, 0.82]], m.steel);
    const thread = [[0, 0.1]];
    for (let i = 0; i <= 13; i++) thread.push([0.125, 0.1 + i * 0.03], [0.142, 0.115 + i * 0.03]);
    turned(g, thread, m.iron);
    turned(g, [[0, 0.02], [0.03, 0.02], [0.045, 0.1], [0, 0.1]], m.white);
    tube(g, [[0.12, 0.11, 0], [0.125, 0, 0], [0.09, -0.045, 0], [-0.02, -0.045, 0]], 0.022, m.iron);
    g.rotation.z = -0.5;
  },
  disc(g) {
    const ring = new THREE.Shape();
    ring.absarc(0, 0, 0.8, 0, Math.PI * 2);
    const inner = new THREE.Path();
    inner.absarc(0, 0, 0.42, 0, Math.PI * 2);
    ring.holes.push(inner);
    for (let i = 0; i < 36; i++) {
      const a = i * Math.PI / 18, r = 0.51 + (i % 3) * 0.095, h = new THREE.Path();
      h.absarc(r * Math.cos(a), r * Math.sin(a), 0.017, 0, Math.PI * 2);
      ring.holes.push(h);
    }
    const plate = { depth: 0.045, bevelSize: 0.004, bevelThickness: 0.004, bevelSegments: 1, curveSegments: 48 };
    mesh(g, new THREE.ExtrudeGeometry(ring, plate), m.steel, 0, 0, 0.05);
    mesh(g, new THREE.ExtrudeGeometry(ring, plate), m.steel, 0, 0, -0.06);
    for (let i = 0; i < 40; i++) {
      const a = i * Math.PI / 20;
      box(g, 0.36, 0.02, 0.07, m.iron, 0.6 * Math.cos(a), 0.6 * Math.sin(a), 0.02).rotation.z = a;
    }
    const hat = new THREE.Shape();
    hat.absarc(0, 0, 0.4, 0, Math.PI * 2);
    const bore = new THREE.Path();
    bore.absarc(0, 0, 0.17, 0, Math.PI * 2);
    hat.holes.push(bore);
    for (let i = 0; i < 5; i++) {
      const a = i * Math.PI * 0.4, h = new THREE.Path();
      h.absarc(0.28 * Math.cos(a), 0.28 * Math.sin(a), 0.035, 0, Math.PI * 2);
      hat.holes.push(h);
    }
    mesh(g, new THREE.ExtrudeGeometry(hat, { ...plate, depth: 0.03 }), m.iron, 0, 0, 0.22);
    const wall = mesh(g, new THREE.CylinderGeometry(0.4, 0.43, 0.24, 64, 1, true), std('#7e8389', 0.5, 0.8, { side: THREE.DoubleSide }), 0, 0, 0.12);
    wall.rotation.x = Math.PI / 2;
  },
  airFilter(g) {
    const frame = rounded(1.5, 1.0, 0.1), hole = new THREE.Path(rounded(1.3, 0.8, 0.05).getPoints(12));
    frame.holes.push(hole);
    slab(g, frame, 0.12, m.black, 0.02);
    for (let i = 0; i < 26; i++) {
      const a = box(g, 0.012, 0.8, 0.13, m.paper, -0.63 + i * 0.0505, 0, 0.07);
      a.rotation.y = i % 2 ? 0.36 : -0.36;
    }
    box(g, 1.32, 0.82, 0.01, std('#cfc29c', 0.95), 0, 0, 0.005);
    g.rotation.x = -0.35;
  },
  shock(g) {
    turned(g, [[0, 0.1], [0.13, 0.1], [0.14, 0.13], [0.14, 0.78], [0.12, 0.82], [0, 0.82]], m.black);
    turned(g, [[0, 0.8], [0.045, 0.8], [0.045, 1.62], [0.03, 1.64], [0.03, 1.76], [0, 1.76]], m.steel);
    turned(g, [[0.14, 0.5], [0.29, 0.53], [0.31, 0.58], [0.29, 0.56], [0.14, 0.53]], m.dark);
    turned(g, [[0.05, 1.5], [0.29, 1.5], [0.3, 1.55], [0.12, 1.6], [0.05, 1.6]], m.dark);
    const coil = [];
    for (let i = 0; i <= 150; i++) coil.push([0.235 * Math.cos(i * 0.25), 0.59 + i * 0.0059, 0.235 * Math.sin(i * 0.25)]);
    mesh(g, new THREE.TubeGeometry(new THREE.CatmullRomCurve3(coil.map(p => new THREE.Vector3(...p))), 400, 0.03, 10), m.red);
    const eye = mesh(g, new THREE.TorusGeometry(0.085, 0.035, 14, 32), m.dark, 0, 0.02, 0);
    eye.scale.z = 1.8;
  },
  tyre(g) {
    const w = wheel(0.8, 0.52, 5);
    w.position.y = 0.8;
    g.add(w);
  },
  belt(g) {
    const loop = grow => {
      const s = new THREE.Shape();
      s.absarc(0.55, 0, 0.36 + grow, -Math.PI / 2, Math.PI / 2);
      s.absarc(-0.55, 0, 0.24 + grow, Math.PI / 2, Math.PI * 1.5);
      return s;
    };
    const outer = loop(0.035);
    outer.holes.push(new THREE.Path(loop(0).getPoints(40)));
    slab(g, outer, 0.24, m.rubber, 0.004);
    const pts = loop(-0.012).getSpacedPoints(96);
    for (let i = 0; i < pts.length - 1; i++) {
      const t = box(g, 0.022, 0.03, 0.24, m.black, pts[i].x, pts[i].y, 0.12);
      t.rotation.z = Math.atan2(pts[i + 1].y - pts[i].y, pts[i + 1].x - pts[i].x);
    }
    g.rotation.x = -0.3;
  },
  box(g) {
    box(g, 1.2, 0.8, 0.9, m.card, 0, 0.4, 0);
    box(g, 0.16, 0.805, 0.905, std('#d9c39a', 0.5), 0, 0.4, 0);
    mesh(g, new THREE.PlaneGeometry(0.4, 0.26), label([['HİSSƏ', 60]], '#ffffff', '#14213d'), 0.34, 0.25, 0.452);
  }
};

/** Baxış bucağı hissənin tanınan tərəfini göstərir. */
const ANGLE = { pads: 0.35, disc: 0.55, tyre: 0.6, airFilter: 0.45, belt: 0.45, bulb: 0.3, spark: 0.2 };

const WORDS = [
  [/(hava|salon|kondisioner|air|cabin).*filt/, 'airFilter'], [/filt/, 'oilFilter'], [/disk|disc/, 'disc'],
  [/\byag(i|lar|lari)?\b|\boil|antifriz|maye|5w|10w/, 'oil'], [/eylec|kolodk|nakladka|brake/, 'pads'], [/akkum|batare|akb/, 'battery'],
  [/lampa|fara|isiq|\bled\b|ksenon/, 'bulb'], [/\bsam|buji|svec|spark/, 'spark'], [/amort|yay\b|stoyka/, 'shock'],
  [/teker|\bsin\b|balon|pokris/, 'tyre'], [/kemer|remen|qayis|zencir/, 'belt']
];

/** Azərbaycan hərflərini sadələşdirir: "Əyləc şamı" -> "eylec sami". */
const plain = text => text.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/ə/g, 'e').replace(/ı/g, 'i');

export function findPart(name) {
  const hit = WORDS.find(([re]) => re.test(plain(name)));
  return hit ? hit[1] : 'box';
}

export function buildPart(kind) {
  const inner = new THREE.Group(), g = new THREE.Group();
  BUILD[kind](inner);
  g.add(inner);
  g.updateMatrixWorld(true);
  const bounds = new THREE.Box3().setFromObject(g), size = bounds.getSize(new THREE.Vector3()), c = bounds.getCenter(new THREE.Vector3());
  const k = 1 / Math.max(size.x, size.y, size.z);
  inner.position.sub(new THREE.Vector3(c.x, bounds.min.y, c.z));
  g.scale.setScalar(k);
  g.userData = { angle: ANGLE[kind] ?? 0.5, height: size.y * k, width: Math.max(size.x, size.z) * k };
  return g;
}

export const PART_NAMES = {
  oilFilter: 'Yağ filtri', oil: 'Mühərrik yağı', pads: 'Əyləc bəndi', battery: 'Akkumulyator', bulb: 'Fara lampası', spark: 'Alışdırma şamı',
  disc: 'Əyləc diski', airFilter: 'Hava filtri', shock: 'Amortizator', tyre: 'Təkər', belt: 'Kəmər', box: 'Başqa hissə'
};
