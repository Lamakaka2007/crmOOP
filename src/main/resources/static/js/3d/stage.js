// Bir WebGL səhnəsi bütün şəkilləri çəkir, nəticə adi canvas-a köçürülür: telefonda da yüngüldür.
import * as THREE from '/webjars/three/0.187.0/build/three.module.js';

let renderer, scene, camera, shadow;

function start() {
  renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true, preserveDrawingBuffer: true });
  renderer.toneMapping = THREE.ACESFilmicToneMapping;
  renderer.toneMappingExposure = 1.05;
  scene = new THREE.Scene();
  scene.environment = studio();
  const sun = new THREE.DirectionalLight('#ffffff', 1.6);
  sun.position.set(3, 6, 4);
  scene.add(sun);
  camera = new THREE.PerspectiveCamera(26, 1, 0.1, 60);
  shadow = new THREE.Mesh(new THREE.PlaneGeometry(1, 1), new THREE.MeshBasicMaterial({ map: blob(), transparent: true, depthWrite: false }));
  shadow.rotation.x = -Math.PI / 2;
  scene.add(shadow);
}

/** Foto studiyası: ağ işıq panelləri, boyada və şüşədə əks olunur. */
function studio() {
  const room = new THREE.Scene();
  room.background = new THREE.Color('#5d6672');
  const panel = (w, h, power, x, y, z) => {
    const m = new THREE.Mesh(new THREE.PlaneGeometry(w, h), new THREE.MeshBasicMaterial({ color: new THREE.Color(power, power, power), side: THREE.DoubleSide }));
    m.position.set(x, y, z);
    m.lookAt(0, 0, 0);
    room.add(m);
  };
  panel(9, 4, 5, 0, 8, 0.01);
  panel(12, 2.4, 3.2, 0, 4, 9);
  panel(12, 2.4, 2.4, 0, 4, -9);
  panel(4, 3, 2.6, 9, 3, 0);
  panel(4, 3, 2.2, -9, 3, 0);
  const floor = new THREE.Mesh(new THREE.PlaneGeometry(40, 40), new THREE.MeshBasicMaterial({ color: '#3a3f47' }));
  floor.rotation.x = -Math.PI / 2;
  floor.position.y = -3;
  room.add(floor);
  const pmrem = new THREE.PMREMGenerator(renderer);
  const map = pmrem.fromScene(room, 0.02).texture;
  pmrem.dispose();
  return map;
}

function blob() {
  const c = document.createElement('canvas');
  c.width = c.height = 256;
  const g = c.getContext('2d');
  const gradient = g.createRadialGradient(128, 128, 20, 128, 128, 126);
  gradient.addColorStop(0, 'rgba(10,14,24,.62)');
  gradient.addColorStop(0.6, 'rgba(10,14,24,.38)');
  gradient.addColorStop(1, 'rgba(10,14,24,0)');
  g.fillStyle = gradient;
  g.fillRect(0, 0, 256, 256);
  return new THREE.CanvasTexture(c);
}

/** Obyekti verilmiş bucaqla canvas-a çəkir. view: { angle, tilt, distance, target, shadow: [uzunluq, en] } */
export function draw(object, canvas, view) {
  if (!renderer) start();
  const scale = Math.min(2, window.devicePixelRatio || 1);
  const w = Math.round(canvas.clientWidth * scale), h = Math.round(canvas.clientHeight * scale);
  if (!w || !h) return;
  if (canvas.width !== w || canvas.height !== h) { canvas.width = w; canvas.height = h; }
  renderer.setSize(w, h, false);
  camera.aspect = w / h;
  // Ensiz ekranda da tam görünsün
  const fit = Math.max(1, (view.aspect ?? 1) / camera.aspect);
  const d = view.distance * fit, tilt = view.tilt ?? 0.24;
  camera.position.set(d * Math.cos(tilt) * Math.sin(view.angle), view.target + d * Math.sin(tilt), d * Math.cos(tilt) * Math.cos(view.angle));
  camera.lookAt(0, view.target, 0);
  camera.updateProjectionMatrix();
  shadow.visible = !!view.shadow;
  if (view.shadow) shadow.scale.set(view.shadow[0], view.shadow[1], 1);
  shadow.position.y = 0.004;
  scene.add(object);
  renderer.render(scene, camera);
  scene.remove(object);
  const c = canvas.getContext('2d');
  c.clearRect(0, 0, w, h);
  c.drawImage(renderer.domElement, 0, 0);
}
