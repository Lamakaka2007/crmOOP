// Anbar şəkilləri üçün təkər və disk.
import * as THREE from '/webjars/three/0.187.0/build/three.module.js';

const mat = {
  seam: new THREE.MeshStandardMaterial({ color: '#0c0d0f', roughness: 0.9 }),
  chrome: new THREE.MeshStandardMaterial({ color: '#d9dde2', roughness: 0.18, metalness: 1 }),
  rim: new THREE.MeshStandardMaterial({ color: '#b9bec5', roughness: 0.3, metalness: 0.85 }),
  tyre: new THREE.MeshStandardMaterial({ color: '#1b1c1e', roughness: 0.9 }),
  disc: new THREE.MeshStandardMaterial({ color: '#7d8288', roughness: 0.45, metalness: 0.8 })
};

export function wheel(R, width, spokes) {
  const g = new THREE.Group(), w = width / 2, r = R * 0.68;
  const profile = [[r, -w * 0.86], [R * 0.86, -w], [R * 0.97, -w * 0.82], [R, -w * 0.5], [R, w * 0.5], [R * 0.97, w * 0.82], [R * 0.86, w], [r, w * 0.86]];
  const lathe = (pts, m) => {
    const mesh = new THREE.Mesh(new THREE.LatheGeometry(pts.map(p => new THREE.Vector2(...p)), 56), m);
    mesh.rotation.x = Math.PI / 2;
    g.add(mesh);
  };
  lathe(profile, mat.tyre);
  for (const k of [-0.28, 0, 0.28]) lathe([[R * 1.002, w * k - 0.004], [R * 1.002, w * k + 0.004]], mat.seam);
  lathe([[r * 0.93, -w * 0.8], [r * 0.93, w * 0.6], [r, w * 0.86], [r * 1.03, w * 0.88]], mat.rim); // çənbər
  lathe([[0, w * 0.1], [r * 0.78, w * 0.1]].reverse(), mat.disc);
  lathe([[0, -w * 0.2], [r, -w * 0.2]].reverse(), mat.seam);
  if (spokes) {
    for (let i = 0; i < spokes; i++) {
      const wide = r * (spokes > 6 ? 0.13 : 0.27), s = new THREE.Shape();
      s.moveTo(-wide * 0.7, 0); s.lineTo(-wide / 2, r * 0.97); s.lineTo(wide / 2, r * 0.97); s.lineTo(wide * 0.7, 0);
      const spoke = new THREE.Mesh(new THREE.ExtrudeGeometry(s, { depth: 0.018, bevelSize: 0.006, bevelThickness: 0.008, bevelSegments: 2 }), mat.rim);
      spoke.position.z = w * 0.62;
      spoke.rotation.z = i * 2 * Math.PI / spokes;
      g.add(spoke);
    }
    lathe([[r * 0.24, w * 0.5], [r * 0.22, w * 0.86], [0.001, w * 0.9]], mat.rim);
  } else { // ştamplanmış disk
    lathe([[r * 0.95, w * 0.55], [r * 0.8, w * 0.4], [r * 0.55, w * 0.7], [r * 0.3, w * 0.62], [0.001, w * 0.66]], mat.rim);
    lathe([[r * 0.27, w * 0.6], [r * 0.24, w * 0.82], [0.001, w * 0.86]], mat.chrome);
  }
  return g;
}
