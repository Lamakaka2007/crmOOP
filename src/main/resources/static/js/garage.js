// [data-car] yerinə maşının fotosunu, [data-part] yerinə hissənin 3D şəklini qoyur.
import { MODELS, LICENSES, findModel } from './catalog.js';

document.querySelectorAll('[data-car]').forEach(showCar);

const partSpots = document.querySelectorAll('[data-part]');
if (partSpots.length) { // three.js yalnız hissə şəkli olan səhifədə yüklənir
  try {
    const [parts, stage] = await Promise.all([import('./3d/parts.js'), import('./3d/stage.js')]);
    partSpots.forEach(spot => showPart(spot, parts, stage));
  } catch (e) {
    console.warn('3D göstərilmədi:', e); // köhnə telefon: səhifə şəkilsiz də işləyir
    partSpots.forEach(spot => spot.remove());
  }
}

function link(text, href) {
  const a = document.createElement('a');
  a.textContent = text;
  a.href = href;
  if (href.startsWith('http')) { a.target = '_blank'; a.rel = 'noopener noreferrer'; }
  return a;
}

function showCar(spot) {
  let shown;
  const choose = () => {
    const form = 'form' in spot.dataset ? spot.closest('form').elements : null;
    const brand = form ? form.brand.value : spot.dataset.brand, model = form ? form.model.value : spot.dataset.model;
    const found = spot.dataset.key ? { key: spot.dataset.key, exact: true } : findModel(brand, model);
    spot.hidden = !found;
    const now = found && found.key + found.exact;
    if (now === shown) return;
    shown = now;
    if (!found) { spot.replaceChildren(); return; }

    const m = MODELS[found.key], title = found.exact ? m.name : `Oxşar kuzov: ${m.name}, ${m.type}`;
    const img = document.createElement('img'), caption = document.createElement('figcaption'), credit = document.createElement('small');
    img.src = `/img/cars/${found.key}.jpg`;
    img.alt = `Nümunə foto. ${title}`;
    if ('still' in spot.dataset) img.loading = 'lazy';
    const name = document.createElement('strong');
    name.textContent = title;
    credit.append('Foto: ', link(m.author, m.source), ', ', LICENSES[m.license] ? link(m.license, LICENSES[m.license]) : m.license);
    caption.append(name, credit);
    spot.replaceChildren(img, caption);
    if (m.show) {
      const open = link('3D 360°', `/showroom/${m.show}`);
      open.className = 'open3d';
      open.setAttribute('aria-label', `${m.name}: 3D zalda bax`);
      spot.append(open);
    }
  };
  if ('form' in spot.dataset) {
    let wait;
    spot.closest('form').addEventListener('input', e => {
      if (e.target.name !== 'brand' && e.target.name !== 'model') return;
      clearTimeout(wait);
      wait = setTimeout(choose, 250);
    });
  }
  choose();
}

function showPart(spot, { findPart, buildPart }, { draw }) {
  const part = buildPart(spot.dataset.kind || findPart(spot.dataset.part));
  const canvas = document.createElement('canvas');
  spot.replaceChildren(canvas);
  const { angle, height, width } = part.userData;
  const paint = () => draw(part, canvas, { angle, tilt: 0.32, distance: 2.75, target: height / 2, aspect: 1, shadow: [width * 1.3, width * 1.1] });
  paint();
  new ResizeObserver(paint).observe(canvas);
}
