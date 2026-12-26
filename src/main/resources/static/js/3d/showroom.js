// 3D zal: bir avtomobil, studiya işığı, lakda və döşəmədə əks. Model faylları: static/models/*.glb (müəlliflər səhifədə yazılıb).
import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { OrbitControls } from 'three/addons/controls/OrbitControls.js';
import { EffectComposer } from 'three/addons/postprocessing/EffectComposer.js';
import { RenderPass } from 'three/addons/postprocessing/RenderPass.js';
import { UnrealBloomPass } from 'three/addons/postprocessing/UnrealBloomPass.js';
import { OutputPass } from 'three/addons/postprocessing/OutputPass.js';

const box = document.querySelector('[data-showroom]');
const key = box.dataset.showroom;
const canvas = box.querySelector('canvas');
const status = box.querySelector('[data-status]');
const V = (x, y, z) => new THREE.Vector3(x, y, z);

const CARS = {
  'bmw-f10': {
    paint: '#0b2f8f', glass: { color: '#05070a', opacity: 1 },
    lamps: { white: [[0.55, 0.69, 2.12], [-0.55, 0.69, 2.12]], red: [[0.62, 0.82, -2.2], [-0.62, 0.82, -2.2]] },
    views: { on: [V(4.9, 1.35, 7.0), V(0, 0.62, 0.2)], yan: [V(9.2, 1.1, 0.1), V(0, 0.62, 0)], arxa: [V(-4.8, 1.45, -7.0), V(0, 0.62, -0.2)], teker: [V(2.5, 0.55, 2.55), V(0.8, 0.36, 1.58)], fara: [V(1.55, 0.85, 3.7), V(0.5, 0.68, 2.0)] },
  },
  'camry-xv40': {
    paint: '#e9ecef', glass: { color: '#030504', opacity: 0.3 },
    lamps: { white: [[0.68, 0.7, 2.02], [-0.68, 0.7, 2.02]], red: [[0.68, 0.86, -2.2], [-0.68, 0.86, -2.2]] },
    views: { on: [V(4.8, 1.4, 6.9), V(0, 0.68, 0.2)], yan: [V(9.1, 1.15, 0.1), V(0, 0.68, 0)], arxa: [V(-4.7, 1.5, -6.9), V(0, 0.68, -0.2)], teker: [V(2.4, 0.5, 2.6), V(0.8, 0.34, 1.6)], fara: [V(1.6, 0.95, 3.6), V(0.55, 0.7, 2.0)], salon: [V(0.0, 1.17, -0.62), V(0.0, 0.9, 0.75)] },
  },
};
const car = CARS[key];
const phone = matchMedia('(max-width: 700px), (pointer: coarse)').matches;

const renderer = new THREE.WebGLRenderer({ canvas, antialias: false, powerPreference: 'high-performance' });
renderer.toneMapping = THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure = 1.0;
renderer.shadowMap.enabled = true;
renderer.shadowMap.type = THREE.PCFShadowMap;

const scene = new THREE.Scene();
const DARK = new THREE.Color('#0a0d12');
scene.background = DARK;
scene.fog = new THREE.Fog(DARK, 22, 42);
scene.environment = studio();
const camera = new THREE.PerspectiveCamera(24, 1, 0.05, 60);
const controls = new OrbitControls(camera, canvas);
controls.enableDamping = true;
controls.dampingFactor = 0.06;
controls.enablePan = false;
controls.maxPolarAngle = Math.PI / 2 - 0.02;
controls.autoRotateSpeed = 0.9;

const key1 = new THREE.DirectionalLight('#fff6ea', 1.5);
key1.position.set(3.5, 7, 3);
key1.castShadow = true;
key1.shadow.mapSize.set(2048, 2048);
Object.assign(key1.shadow.camera, { left: -3.2, right: 3.2, top: 3.2, bottom: -3.2, near: 1, far: 14 });
key1.shadow.bias = -0.0004;
key1.shadow.normalBias = 0.012;
scene.add(key1);

/** Qaranlıq studiya və parlaq işıq panelləri: lakda görünən uzun parıltılar bunlardır. */
function studio() {
  const room = new THREE.Scene();
  const shell = new THREE.Mesh(new THREE.SphereGeometry(20, 48, 32), new THREE.ShaderMaterial({
    side: THREE.BackSide,
    vertexShader: 'varying vec3 p; void main(){ p = normalize(position); gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.); }',
    fragmentShader: `varying vec3 p; void main(){
      float up = smoothstep(-.05, .9, p.y), low = smoothstep(.02, -.25, p.y);
      vec3 wall = mix(vec3(.17, .19, .23), vec3(.035, .042, .055), up);
      gl_FragColor = vec4(mix(wall, vec3(.03, .033, .04), low), 1.); }`,
  }));
  room.add(shell);
  const panel = (w, h, light, x, y, z, tint = '#ffffff') => {
    const m = new THREE.Mesh(new THREE.PlaneGeometry(w, h), new THREE.MeshBasicMaterial({ color: new THREE.Color(tint).multiplyScalar(light), side: THREE.DoubleSide }));
    m.position.set(x, y, z);
    m.lookAt(0, 0.5, 0);
    room.add(m);
  };
  for (const x of [-3.3, -1.1, 1.1, 3.3]) panel(0.5, 11, 9, x, 6.5, 0.01, '#fdfbf6');
  panel(9, 1.1, 8, 0, 2.7, 10, '#eaf2ff');
  panel(9, 0.9, 7, 0, 3.0, -10, '#eaf2ff');
  panel(13, 1.3, 7, 10, 3.0, 0, '#fff3e0');
  panel(13, 0.5, 9, -10, 2.4, 0, '#dfeaff');
  panel(13, 0.35, 5, -10, 4.2, 0, '#dfeaff');
  const pmrem = new THREE.PMREMGenerator(renderer);
  const map = pmrem.fromScene(room, 0, 0.1, 60, { size: phone ? 512 : 1024 }).texture;
  pmrem.dispose();
  return map;
}

/** Metallik boya: altda xırda parıltılı dənələr, üstdə hamar şəffaf lak. */
function carPaint(color) {
  const m = new THREE.MeshPhysicalMaterial({ clearcoat: 1, clearcoatRoughness: 0.025, side: THREE.DoubleSide });
  m.onBeforeCompile = shader => {
    shader.vertexShader = shader.vertexShader
      .replace('#include <common>', '#include <common>\nvarying vec3 vFlake;')
      .replace('#include <begin_vertex>', '#include <begin_vertex>\nvFlake = (modelMatrix * vec4(position, 1.)).xyz;');
    shader.fragmentShader = shader.fragmentShader
      .replace('#include <common>', `#include <common>
        varying vec3 vFlake;
        vec3 flakeHash(vec3 p) { p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }`)
      .replace('#include <normal_fragment_maps>', `#include <normal_fragment_maps>
        float flakeSize = length(fwidth(vFlake)) * 900.;
        normal = normalize(normal + flakeHash(floor(vFlake * 900.)) * .16 / (1. + flakeSize * flakeSize));`);
  };
  m.customProgramCacheKey = () => 'carPaint';
  setPaint(m, color);
  return m;
}
function setPaint(m, color) {
  m.color.set(color);
  const white = m.color.getHSL({}).l > 0.6; // ağ boya metallik deyil, sədəflidir
  m.metalness = white ? 0.0 : 0.72;
  m.roughness = white ? 0.46 : 0.34;
  m.envMapIntensity = white ? 0.82 : 1;
}

const physical = o => new THREE.MeshPhysicalMaterial(o);
const paint = carPaint(car.paint);
const headGlow = new THREE.MeshStandardMaterial({ color: '#ffffff', emissive: '#eaf3ff', emissiveIntensity: 0, roughness: 0.3 });
const tail = physical({ color: '#8d0508', emissive: '#ff1206', emissiveIntensity: 0, roughness: 0.12, clearcoat: 1, clearcoatRoughness: 0.02, side: THREE.DoubleSide });
// Şüşə: arxadakını yalnız azca tündləşdirir, əksi isə tam gücü ilə üstünə əlavə olunur
const clearGlass = (color, opacity) => physical({ color, opacity, roughness: 0.09, metalness: 0, clearcoat: 0.7, clearcoatRoughness: 0.06, side: THREE.DoubleSide, transparent: true, depthWrite: false,
  blending: THREE.CustomBlending, blendSrc: THREE.OneFactor, blendDst: THREE.OneMinusSrcAlphaFactor });
const lens = clearGlass('#000000', 0.05);
const chrome = new THREE.MeshStandardMaterial({ color: '#e3e6ea', metalness: 1, roughness: 0.09, side: THREE.DoubleSide });
const alloy = physical({ color: '#b9bec5', metalness: 0.95, roughness: 0.24, clearcoat: 0.7, clearcoatRoughness: 0.08, side: THREE.DoubleSide });
const gloss = physical({ color: '#08090b', roughness: 0.22, clearcoat: 1, clearcoatRoughness: 0.05, side: THREE.DoubleSide });
const matte = (color, roughness = 0.85, metalness = 0) => new THREE.MeshStandardMaterial({ color, roughness, metalness, side: THREE.DoubleSide });
const glass = car.glass.opacity < 1 ? clearGlass(car.glass.color, car.glass.opacity)
  : physical({ color: car.glass.color, roughness: 0.02, clearcoat: 1, clearcoatRoughness: 0, side: THREE.DoubleSide });

const materials = {
  paint, shell: paint, chrome, glass, lens, taillight: tail, reflector: physical({ color: '#7a0508', roughness: 0.2, clearcoat: 1 }), rim: alloy, hub: chrome,
  headlight: lens, trim: gloss, grille: gloss, mesh: matte('#0b0c0e', 0.55), tire: matte('#121314', 0.9), liner: matte('#050506', 0.98),
  mirror: new THREE.MeshStandardMaterial({ color: '#dfe6ee', metalness: 1, roughness: 0.02 }),
  disc: matte('#a6a9ad', 0.32, 1), caliper: matte('#5d6166', 0.5, 0.6), amber: physical({ color: '#ff8a00', roughness: 0.15, clearcoat: 1 }), bulb: headGlow,
  seats: matte('#c4b69b', 0.62), cabin: matte('#b5a88f', 0.7), dash: matte('#5a544b', 0.6), button: matte('#1b1c1e', 0.45),
  screen: new THREE.MeshStandardMaterial({ color: '#041318', emissive: '#1aa7c9', emissiveIntensity: 0.22, roughness: 0.15 }),
};

const composer = new EffectComposer(renderer, new THREE.WebGLRenderTarget(1, 1, { type: THREE.HalfFloatType, samples: phone ? 2 : 4 }));
composer.addPass(new RenderPass(scene, camera));
const bloom = new UnrealBloomPass(new THREE.Vector2(1, 1), 0.14, 0.4, 3.2);
composer.addPass(bloom);
composer.addPass(new OutputPass());

let lightsOn = true, glide = null, touched = false;
const beams = new THREE.Group();
scene.add(beams);

start().catch(e => { console.error(e); status.textContent = '3D model açılmadı. Səhifəni yeniləyin və ya başqa brauzerlə yoxlayın.'; });

async function start() {
  const gltf = await new GLTFLoader().loadAsync(`/models/${key}.glb`, e => {
    if (e.total) status.textContent = `Model yüklənir: ${Math.min(100, Math.round(e.loaded / e.total * 100))}%`;
  });
  const model = gltf.scene;
  if (key === 'bmw-f10') await finishBmw(model); else finishCamry(model);
  model.traverse(o => {
    if (!o.isMesh) return;
    if (materials[o.name] && !o.userData.own) o.material = materials[o.name];
    const clear = o.material.transparent;
    o.castShadow = !clear;
    o.receiveShadow = !clear && !['headlight', 'taillight', 'reflector', 'trim', 'glass'].includes(o.name);
    if (clear) o.renderOrder = 2;
  });
  model.add(underbody());
  scene.add(model);
  buildFloor(model);
  buildBeams();
  setLights(true);
  goTo('on', true);
  resize();
  new ResizeObserver(resize).observe(box);
  controls.autoRotate = !matchMedia('(prefers-reduced-motion: reduce)').matches;
  bindButtons();
  renderer.shadowMap.autoUpdate = false;
  renderer.shadowMap.needsUpdate = true;
  status.remove();
  renderer.setAnimationLoop(frame);
  document.addEventListener('visibilitychange', () => renderer.setAnimationLoop(document.hidden ? null : frame));
  box.dataset.ready = 'true';
}

/** F10: fara və arxa işıqların içi, 20 düymlük disklər, nişanlar üçün tekstura. */
async function finishBmw(model) {
  const badges = await new THREE.TextureLoader().loadAsync('/models/bmw-f10-badges.png');
  badges.colorSpace = THREE.SRGBColorSpace;
  badges.flipY = false;
  badges.wrapS = badges.wrapT = THREE.RepeatWrapping;
  badges.anisotropy = 8;
  materials.plate = physical({ map: badges, roughness: 0.35, clearcoat: 0.6, side: THREE.DoubleSide });
  materials.trim = matte('#08090a', 0.6);
  materials.headlight = lampInside(model.getObjectByName('headlight'), physical({ color: '#ffffff', metalness: 0.85, roughness: 0.28, clearcoat: 1, clearcoatRoughness: 0, side: THREE.DoubleSide }), HEADLIGHT);
  materials.taillight = lampInside(model.getObjectByName('taillight'), tail, TAILLIGHT);
  for (const m of [materials.headlight, tail, materials.trim]) Object.assign(m, { polygonOffset: true, polygonOffsetFactor: -2, polygonOffsetUnits: -30 });
  for (const side of [-1, 1]) for (const z of [1.583, -1.337]) {
    const w = sportWheel();
    w.position.set(side * 0.785, 0.342, z);
    w.rotation.y = side > 0 ? 0 : Math.PI;
    model.add(w);
  }
}

// Fara düz səthdir. Baxış şüası şüşədən 6 sm içəri uzadılır, linza və halqalar orada çəkilir: baş tərpənəndə dərinlik görünür.
const HEADLIGHT = `
  vec2 q = vec2(abs(inner.x), inner.y);
  float lit = 0., bright = .055;
  bright += .10 * smoothstep(.0, 1., sin(q.y * 230. + q.x * 60.) * .5 + .5) * smoothstep(.70, .80, q.x);
  for (int i = 0; i < 2; i++) {
    vec2 c = i == 0 ? vec2(.492, .682) : vec2(.632, .708);
    float r = length((q - c) * vec2(1.05, 1.)), R = i == 0 ? .050 : .046;
    float aa = fwidth(r) + .0006;
    bright = mix(bright, .62, (1. - smoothstep(R + .006, R + .006 + aa, r)));
    bright = mix(bright, .05, (1. - smoothstep(R - .007, R - .007 + aa, r)));
    float eye = 1. - smoothstep(R - .015, R - .015 + aa, r);
    bright = mix(bright, .32 + .5 * smoothstep(R, 0., length(q - c - vec2(.008, .014))), eye);
    lit += smoothstep(.0052, .0025, abs(r - R)) * 2.6 + eye * .16;
  }
  diffuseColor.rgb = vec3(bright);
  lampLight = vec3(.82, .92, 1.) * lit;`;
const TAILLIGHT = `
  float rows = sin((inner.y - abs(inner.x) * .10) * 190.);
  float bars = smoothstep(.35, .8, rows);
  diffuseColor.rgb *= .35 + .65 * bars;
  lampLight = vec3(1., .025, .01) * (.05 + .6 * bars);`;
const CAMRY_TAIL = `
  vec2 q = vec2(abs(inner.x), inner.y);
  float ribs = .5 + .5 * sin(q.x * 420.);
  float clearPart = smoothstep(.004, .0, q.y - .815 - (q.x - .5) * .06) * smoothstep(.70, .69, q.x);
  float hot = exp(-dot(q - vec2(.69, .885), q - vec2(.69, .885)) * 160.) + .8 * exp(-dot(q - vec2(.54, .885), q - vec2(.54, .885)) * 260.);
  diffuseColor.rgb = mix(diffuseColor.rgb * (.45 + .55 * ribs), vec3(.75), clearPart);
  lampLight = mix(vec3(1., .02, .008) * (.10 + .10 * ribs + hot * .5), vec3(.03), clearPart);`;
const lampPower = { value: 1 };

function lampInside(node, material, code) {
  const at = node.position.clone(), size = node.scale.x;
  material.onBeforeCompile = shader => {
    Object.assign(shader.uniforms, { lampPower, lampAt: { value: at }, lampSize: { value: size } });
    shader.vertexShader = shader.vertexShader
      .replace('#include <common>', '#include <common>\nvarying vec3 vInCar; varying float vFlip; uniform vec3 lampAt; uniform float lampSize;')
      .replace('#include <begin_vertex>', '#include <begin_vertex>\nvInCar = position * lampSize + lampAt; vFlip = sign(modelMatrix[1][1]);');
    shader.fragmentShader = shader.fragmentShader
      .replace('#include <common>', '#include <common>\nvarying vec3 vInCar; varying float vFlip; uniform float lampPower; vec3 lampLight = vec3(0.);')
      .replace('#include <color_fragment>', `#include <color_fragment>
        vec3 look = normalize(vInCar - cameraPosition * vec3(1., vFlip, 1.));
        vec3 inner = vInCar + look * .06 / max(.35, abs(look.z));
        ${code}`)
      .replace('#include <emissivemap_fragment>', 'totalEmissiveRadiance = lampLight * lampPower;');
  };
  material.customProgramCacheKey = () => code; // eyni tipli materiallar bir-birinin şeyderini götürməsin
  return material;
}

/** Beş qoşa spicli disk, alçaq profilli təkər, dəlikli əyləc diski və göy M supportu. +X tərəf çöldür. */
function sportWheel() {
  const g = new THREE.Group(), lathe = (points, m, n = 96) => {
    const mesh = own(new THREE.Mesh(new THREE.LatheGeometry(points.map(p => new THREE.Vector2(p[0], p[1])), n), m));
    mesh.rotation.z = -Math.PI / 2;
    g.add(mesh);
    return mesh;
  };
  const rubber = matte('#0d0e0f', 0.82), dark = physical({ color: '#4c5056', metalness: 0.9, roughness: 0.3, side: THREE.DoubleSide });
  const R = 0.342, r = 0.262, half = 0.132;
  const tread = [];
  for (let i = 0; i <= 40; i++) { // dörd uzununa yiv
    const x = -0.108 + 0.216 * i / 40, groove = [-0.062, -0.021, 0.021, 0.062].some(c => Math.abs(x - c) < 0.0055);
    tread.push([R - (groove ? 0.0075 : 0) - Math.pow(Math.abs(x) / 0.108, 6) * 0.006, x]);
  }
  lathe([[r, -half + 0.012], [r + 0.02, -half], [r + 0.05, -half - 0.002], [R - 0.016, -half + 0.008], ...tread, [R - 0.016, half - 0.008], [r + 0.05, half + 0.002], [r + 0.046, half + 0.0035], [r + 0.03, half + 0.003], [r + 0.027, half], [r, half - 0.012]], rubber, 128);
  lathe([[r + 0.004, half - 0.014], [r + 0.006, half - 0.004], [r + 0.001, half + 0.001], [r - 0.01, half - 0.002], [r - 0.016, half - 0.02], [r - 0.024, 0.04], [r - 0.034, -0.05], [r - 0.012, -half + 0.01], [r + 0.004, -half + 0.006]], alloy, 128);
  // Spic: ortadan qıraqa daralan, qabarıq
  const shape = new THREE.Shape();
  shape.moveTo(-0.017, 0.03); shape.lineTo(-0.0125, 0.244); shape.lineTo(0.0125, 0.244); shape.lineTo(0.017, 0.03); shape.closePath();
  const spoke = new THREE.ExtrudeGeometry(shape, { depth: 0.018, bevelEnabled: true, bevelThickness: 0.006, bevelSize: 0.005, bevelSegments: 4, steps: 1, curveSegments: 4 });
  const p = spoke.attributes.position;
  for (let i = 0; i < p.count; i++) { const t = p.getY(i) / 0.244; p.setZ(i, p.getZ(i) + 0.026 * Math.pow(t, 2.2)); }
  spoke.computeVertexNormals();
  for (let i = 0; i < 5; i++) for (const s of [-1, 1]) {
    const m = own(new THREE.Mesh(spoke, alloy)), arm = new THREE.Group();
    m.position.set(s * 0.027, 0, 0);
    m.rotation.z = -s * 0.085;
    arm.add(m);
    arm.rotation.z = i * Math.PI * 2 / 5;
    const face = new THREE.Group();
    face.add(arm);
    face.rotation.y = Math.PI / 2;
    face.position.x = 0.068;
    g.add(face);
  }
  lathe([[0, 0.108], [0.034, 0.107], [0.046, 0.101], [0.066, 0.099], [0.074, 0.088], [0.076, 0.05], [0.06, 0.03]], alloy, 64);
  const cap = new THREE.CircleGeometry(0.033, 48), uv = cap.attributes.uv;
  for (let i = 0; i < uv.count; i++) uv.setXY(i, 0.62 + (uv.getX(i) - 0.5) * 0.39, 0.53 - (uv.getY(i) - 0.5) * 0.39);
  const roundel = own(new THREE.Mesh(cap, materials.plate));
  roundel.rotation.y = Math.PI / 2;
  roundel.position.x = 0.1095;
  g.add(roundel);
  for (let i = 0; i < 5; i++) {
    const a = (i + 0.5) * Math.PI * 2 / 5, nut = own(new THREE.Mesh(new THREE.CylinderGeometry(0.0085, 0.0085, 0.02, 6), dark));
    nut.rotation.z = -Math.PI / 2;
    nut.position.set(0.095, Math.cos(a) * 0.056, Math.sin(a) * 0.056);
    g.add(nut);
  }
  lathe([[0.09, 0.022], [0.196, 0.022], [0.198, 0.006], [0.196, -0.012], [0.09, -0.012]], matte('#9da1a6', 0.28, 1), 96);
  lathe([[0, 0.035], [0.088, 0.032], [0.092, 0.01]], dark, 48);
  const caliper = own(new THREE.Mesh(new THREE.TorusGeometry(0.168, 0.036, 14, 30, 1.25), physical({ color: '#1346b8', metalness: 0.25, roughness: 0.35, clearcoat: 1 })));
  caliper.rotation.set(0, Math.PI / 2, 0);
  caliper.scale.z = 1.05;
  caliper.position.x = 0.008;
  caliper.rotation.z = 2.5;
  g.add(caliper);
  return g;
}

/** Camry: arxa işığın içi, nömrələr (demo nömrə) və salon işığı. */
function finishCamry(model) {
  materials.taillight = lampInside(model.getObjectByName('taillight'), tail, CAMRY_TAIL);
  model.updateMatrixWorld(true);
  for (const [from, turn, y] of [[1, 0, 0.475], [-1, Math.PI, 0.8]]) {
    const hit = new THREE.Raycaster(V(0.12, y, from * 5), V(0, 0, -from)).intersectObject(model.getObjectByName('paint'))[0];
    const z = hit.point.z + from * 0.022;
    const plate = own(new THREE.Mesh(new THREE.PlaneGeometry(0.44, 0.094), physical({ map: plateTexture('10-AA-001'), roughness: 0.4, clearcoat: 0.5 })));
    plate.position.set(0, y, z);
    plate.rotation.y = turn;
    model.add(plate);
  }
}
/** Altlıq: modellərdə yoxdur, onsuz döşəmədəki əksdə kuzovun içi görünür. */
function underbody() {
  const tray = own(new THREE.Mesh(new THREE.BoxGeometry(1.34, 0.03, 3.7), matte('#07080a', 0.95)));
  tray.position.y = 0.27;
  return tray;
}
function own(mesh) { mesh.userData.own = true; return mesh; }

function plateTexture(text) {
  const c = document.createElement('canvas');
  c.width = 752; c.height = 160;
  const g = c.getContext('2d');
  g.fillStyle = '#f7f7f4'; g.fillRect(0, 0, 752, 160);
  g.strokeStyle = '#111'; g.lineWidth = 7; g.strokeRect(7, 7, 738, 146);
  g.fillStyle = '#111'; g.font = 'bold 118px Arial, sans-serif'; g.textAlign = 'center'; g.textBaseline = 'middle';
  g.fillText(text, 400, 86, 620);
  g.font = 'bold 34px Arial, sans-serif'; g.fillText('AZ', 48, 118);
  const t = new THREE.CanvasTexture(c);
  t.colorSpace = THREE.SRGBColorSpace;
  t.anisotropy = 8;
  return t;
}

/** Cilalı döşəmə: altda avtomobilin güzgü surəti, üstdə yarışəffaf qat və yumşaq kölgə. */
function buildFloor(model) {
  const twin = model.clone();
  twin.scale.y = -1;
  twin.traverse(o => { o.castShadow = false; o.receiveShadow = false; });
  scene.add(twin);
  const contact = contactShadow(model);
  const floor = new THREE.Mesh(new THREE.CircleGeometry(16, 96), new THREE.ShaderMaterial({
    transparent: true, depthWrite: true,
    uniforms: { shade: { value: contact }, edge: { value: DARK.clone() } },
    vertexShader: 'varying vec3 w; void main(){ vec4 p = modelMatrix * vec4(position, 1.); w = p.xyz; gl_Position = projectionMatrix * viewMatrix * p; }',
    fragmentShader: `uniform sampler2D shade; uniform vec3 edge; varying vec3 w;
      void main() {
        float r = length(w.xz * vec2(1., .8));
        vec3 base = mix(vec3(.052, .058, .07), edge, smoothstep(1.5, 7.5, r));
        vec2 uv = w.xz / ${SHADOW_SIZE.toFixed(1)} + .5;
        float s = texture2D(shade, uv).r;
        float grazing = pow(1. - abs(normalize(cameraPosition - w).y), 3.);
        float mirror = mix(.10, .34, grazing) * (1. - s * .45) * smoothstep(6.5, 2., r);
        gl_FragColor = vec4(base * (1. - s * .92), 1. - mirror);
      }`,
  }));
  floor.rotation.x = -Math.PI / 2;
  floor.renderOrder = 1;
  scene.add(floor);
  // Güzgü surəti yalnız döşəmənin içindən görünsün
  twin.traverse(o => { if (o.isMesh) o.renderOrder = -1; });
}

var SHADOW_SIZE;
function contactShadow(model) {
  SHADOW_SIZE = 7;
  const n = 512, opts = { type: THREE.HalfFloatType };
  const a = new THREE.WebGLRenderTarget(n, n, opts), b = new THREE.WebGLRenderTarget(n, n, opts);
  const cam = new THREE.OrthographicCamera(-3.5, 3.5, 3.5, -3.5, 0, 0.9);
  cam.position.y = -0.01;
  cam.up.set(0, 0, 1);
  cam.lookAt(0, 1, 0);
  const stage = new THREE.Scene(), copy = model.clone();
  stage.add(copy);
  stage.overrideMaterial = new THREE.ShaderMaterial({
    side: THREE.DoubleSide,
    vertexShader: 'varying float h; void main(){ vec4 p = modelMatrix * vec4(position, 1.); h = p.y; gl_Position = projectionMatrix * viewMatrix * p; }',
    fragmentShader: 'varying float h; void main(){ gl_FragColor = vec4(vec3(1. - smoothstep(0., .9, h)), 1.); }',
  });
  const wasClear = renderer.getClearColor(new THREE.Color()), wasTone = renderer.toneMapping;
  renderer.toneMapping = THREE.NoToneMapping;
  renderer.setClearColor(0x000000, 1);
  renderer.setRenderTarget(a);
  renderer.clear();
  renderer.render(stage, cam);
  const blur = new THREE.ShaderMaterial({
    uniforms: { t: { value: null }, d: { value: new THREE.Vector2() } },
    vertexShader: 'varying vec2 v; void main(){ v = uv; gl_Position = vec4(position.xy, 0., 1.); }',
    fragmentShader: `uniform sampler2D t; uniform vec2 d; varying vec2 v; void main(){ float s = 0., k = 0.;
      for (int i = -8; i <= 8; i++) { float g = exp(-float(i * i) / 26.); s += texture2D(t, v + d * float(i)).r * g; k += g; } gl_FragColor = vec4(vec3(s / k), 1.); }`,
  });
  const quad = new THREE.Scene(), flat = new THREE.OrthographicCamera(-1, 1, 1, -1, 0, 1);
  quad.add(new THREE.Mesh(new THREE.PlaneGeometry(2, 2), blur));
  let from = a, to = b;
  for (const step of [1, 1, 2.4, 2.4, 1.2, 1.2]) {
    const across = to === b;
    blur.uniforms.t.value = from.texture;
    blur.uniforms.d.value.set(across ? step / n : 0, across ? 0 : step / n);
    renderer.setRenderTarget(to);
    renderer.render(quad, flat);
    [from, to] = [to, from];
  }
  renderer.setRenderTarget(null);
  renderer.setClearColor(wasClear, 1);
  renderer.toneMapping = wasTone;
  return from.texture;
}

function buildBeams() {
  const c = document.createElement('canvas');
  c.width = c.height = 128;
  const g = c.getContext('2d'), shine = g.createRadialGradient(64, 64, 0, 64, 64, 64);
  shine.addColorStop(0, 'rgba(255,255,255,1)');
  shine.addColorStop(0.18, 'rgba(255,255,255,.42)');
  shine.addColorStop(0.5, 'rgba(255,255,255,.08)');
  shine.addColorStop(1, 'rgba(255,255,255,0)');
  g.fillStyle = shine;
  g.fillRect(0, 0, 128, 128);
  const map = new THREE.CanvasTexture(c);
  const flare = ([x, y, z], color, size, facing) => {
    const s = new THREE.Sprite(new THREE.SpriteMaterial({ map, color, blending: THREE.AdditiveBlending, depthWrite: false, transparent: true, fog: false }));
    s.position.set(x, y, z);
    s.scale.setScalar(size);
    s.userData.facing = facing;
    s.renderOrder = 3;
    beams.add(s);
  };
  car.lamps.white.forEach(p => {
    flare([p[0], p[1], p[2] + 0.12], '#c9d9f2', 0.46, 1);
    const spot = new THREE.SpotLight('#e6f0ff', 26, 9, 0.5, 0.8, 1.6);
    spot.position.set(p[0], p[1], p[2] + 0.2);
    spot.target.position.set(p[0] * 1.2, 0, p[2] + 4.5);
    beams.add(spot, spot.target);
  });
  car.lamps.red.forEach(p => flare([p[0], p[1], p[2] - 0.1], '#b81408', 0.4, -1));
}

function setLights(on) {
  lightsOn = on;
  beams.visible = on;
  headGlow.emissiveIntensity = on ? 7 : 0;
    lampPower.value = on ? 1.6 : 0;
}

const cabinLight = new THREE.PointLight('#fff1dc', 0, 2.4, 1.4);
cabinLight.position.set(0, 1.32, -0.05);
scene.add(cabinLight);

function goTo(name, now) {
  const [from, at] = car.views[name];
  const inside = name === 'salon';
  controls.minDistance = inside ? 0.1 : name === 'teker' || name === 'fara' ? 0.9 : 4;
  controls.maxDistance = inside ? 1.6 : 11;
  if (name !== 'on' || !now) controls.autoRotate = false;
  const narrow = !inside && camera.aspect < 1.75 && ['on', 'yan', 'arxa'].includes(name) ? Math.min(2.6, 1.75 / camera.aspect) : 1;
  const to = from.clone().sub(at).multiplyScalar(narrow).add(at);
  controls.maxDistance = Math.max(controls.maxDistance, to.distanceTo(at) + 0.5);
  cabinLight.intensity = inside ? 1.5 : 0;
  const lensAngle = inside ? 62 : 24;
  if (now) { camera.fov = lensAngle; camera.updateProjectionMatrix(); camera.position.copy(to); controls.target.copy(at); controls.update(); return; }
  const a = new THREE.Spherical().setFromVector3(camera.position.clone().sub(controls.target)), b = new THREE.Spherical().setFromVector3(to.clone().sub(at));
  b.theta = a.theta + Math.atan2(Math.sin(b.theta - a.theta), Math.cos(b.theta - a.theta)); // qısa tərəfdən dolansın
  glide = { t: 0, a, b, c: controls.target.clone(), d: at.clone(), e: camera.fov, f: lensAngle };
}

let before = 0;
function frame(time) {
  const dt = Math.min(0.05, (time - before) / 1000 || 0);
  before = time;
  if (glide) {
    glide.t = Math.min(1, glide.t + dt / 1.1);
    const k = glide.t * glide.t * (3 - 2 * glide.t);
    const { a, b } = glide, mix = THREE.MathUtils.lerp;
    controls.target.lerpVectors(glide.c, glide.d, k);
    // Kamera avtomobilin içindən keçməsin: qövslə dolanır
    camera.position.setFromSpherical(new THREE.Spherical(mix(a.radius, b.radius, k), mix(a.phi, b.phi, k), mix(a.theta, b.theta, k))).add(controls.target);
    camera.fov = THREE.MathUtils.lerp(glide.e, glide.f, k);
    camera.updateProjectionMatrix();
    camera.lookAt(controls.target);
    if (glide.t === 1) { glide = null; controls.update(); }
  } else controls.update(dt);
  if (lightsOn) beams.children.forEach(s => {
    if (!s.isSprite) return;
    const toEye = camera.position.clone().sub(s.position).normalize();
    s.material.opacity = Math.pow(Math.max(0, toEye.z * s.userData.facing), 1.6);
  });
  composer.render(dt);
}

function resize() {
  const w = box.clientWidth, h = box.clientHeight;
  if (!w || !h) return;
  const ratio = Math.min(window.devicePixelRatio || 1, phone ? 1.6 : 2);
  renderer.setPixelRatio(ratio);
  renderer.setSize(w, h, false);
  composer.setPixelRatio(ratio);
  composer.setSize(w, h);
  camera.aspect = w / h;
  camera.updateProjectionMatrix();
  if (!touched) goTo('on', true);
}

function bindButtons() {
  const panel = document.querySelector('[data-controls]');
  panel.hidden = false;
  controls.addEventListener('start', () => { touched = true; glide = null; controls.autoRotate = false; mark(); });
  const spin = panel.querySelector('[data-spin]'), lamp = panel.querySelector('[data-lights]');
  const mark = () => { spin.setAttribute('aria-pressed', controls.autoRotate); lamp.setAttribute('aria-pressed', lightsOn); };
  spin.onclick = () => { controls.autoRotate = !controls.autoRotate; mark(); };
  lamp.onclick = () => { setLights(!lightsOn); mark(); };
  panel.querySelectorAll('[data-view]').forEach(b => {
    if (!car.views[b.dataset.view]) { b.remove(); return; }
    b.onclick = () => { touched = true; goTo(b.dataset.view); mark(); };
  });
  const colors = panel.querySelectorAll('[data-paint]');
  const chosen = color => colors.forEach(b => b.setAttribute('aria-pressed', b.dataset.paint === color));
  colors.forEach(b => {
    b.style.background = b.dataset.paint;
    b.onclick = () => { setPaint(paint, b.dataset.paint); chosen(b.dataset.paint); };
  });
  chosen(car.paint);
  mark();
}

document.querySelector('[data-back]').onclick = () => { if (history.length > 1) history.back(); else location.href = '/'; };
