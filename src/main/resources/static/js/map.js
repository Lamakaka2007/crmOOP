'use strict';

const DISTRICTS = [
  ['Əhmədli', 40.3852, 49.9539], ['28 May', 40.3800, 49.8490], ['Gənclik', 40.4003, 49.8515],
  ['Həzi Aslanov', 40.3724, 49.9535], ['İnşaatçılar', 40.3910, 49.8025], ['20 Yanvar', 40.4045, 49.8080],
  ['Memar Əcəmi', 40.4115, 49.8140], ['Nərimanov', 40.4030, 49.8705], ['Neftçilər', 40.4110, 49.9445],
  ['Xalqlar Dostluğu', 40.3975, 49.9527], ['Sumqayıt', 40.5897, 49.6686], ['Gəncə', 40.6828, 46.3606],
  ['Neftçala', 39.3792, 49.2478]
];

const districtSelect = document.querySelector('[data-district]');
districtSelect.append(new Option('Xəritədə seçilib', ''));
DISTRICTS.forEach(([name], i) => districtSelect.append(new Option(name, i)));
districtSelect.value = '0';

function createMap(id, center, zoom) {
  const map = L.map(id).setView(center, zoom);
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19, attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
  }).addTo(map);
  return map;
}

function element(tag, text) {
  const el = document.createElement(tag);
  el.textContent = text; // mətn kimi yazılır: servisin adındakı HTML işə düşmür
  return el;
}

L.Icon.Default.imagePath = '/webjars/leaflet/1.9.4/dist/images/';

if (document.getElementById('map')) {
  let position = DISTRICTS[0].slice(1);
  const map = createMap('map', position, 13);
  const markers = L.layerGroup().addTo(map);
  const me = L.circleMarker(position, { radius: 9, color: '#14213D', fillColor: '#FCA311', fillOpacity: 1, weight: 3 })
    .addTo(map).bindTooltip('Siz buradasınız');
  const brand = document.getElementById('brand');
  const results = document.getElementById('results');
  let request = 0;

  const show = async () => {
    const current = ++request;
    const query = new URLSearchParams({ lat: position[0], lon: position[1], brand: brand.value, maxKm: 15 });
    let list;
    try {
      const response = await fetch('/api/workshops?' + query);
      if (!response.ok) throw new Error();
      list = await response.json();
    } catch (e) {
      results.replaceChildren(element('li', 'Siyahı yüklənmədi. Yenidən cəhd edin.'));
      return;
    }
    if (current !== request) return; // daha yeni axtarış var
    markers.clearLayers();
    results.replaceChildren();
    if (!list.length) {
      results.append(element('li', '15 km ətrafda uyğun servis yoxdur. Başqa marka və ya yer seçin.'));
    }
    for (const w of list) {
      const popup = document.createElement('div');
      popup.append(element('strong', w.name), document.createElement('br'), w.address);
      if (w.phone) {
        const call = element('a', w.phone);
        call.href = 'tel:' + w.phone;
        popup.append(document.createElement('br'), call);
      }
      // Mənbəsi olan yer CRM-də qeydiyyatdan keçməyib, xəritədə solğun görünür
      const marker = L.marker([w.lat, w.lon], { alt: w.name, opacity: w.source ? 0.65 : 1 }).addTo(markers).bindPopup(popup);
      const item = document.createElement('li');
      const row = document.createElement('div');
      const title = element('button', w.name);
      title.type = 'button';
      title.onclick = () => { map.setView([w.lat, w.lon], 15); marker.openPopup(); };
      row.append(title, element('span', w.km.toFixed(1) + ' km'));
      const note = w.source ? 'Mənbə: ' + w.source + '. CRM-ə qoşulmayıb, telefon və markalar məlum deyil' : w.brands.join(', ');
      item.append(row, element('p', w.address), element('p', note));
      results.append(item);
    }
  };
  const moveTo = (lat, lon) => {
    position = [lat, lon];
    me.setLatLng(position);
    show();
  };
  map.on('click', e => { districtSelect.value = ''; moveTo(e.latlng.lat, e.latlng.lng); });
  brand.onchange = show;
  districtSelect.onchange = () => {
    if (districtSelect.value === '') return;
    const [, lat, lon] = DISTRICTS[districtSelect.value];
    map.setView([lat, lon], 13);
    moveTo(lat, lon);
  };
  // Brauzer yeri yalnız HTTPS və ya localhost üzərindən verir
  const locate = document.getElementById('locate');
  if (window.isSecureContext && navigator.geolocation) {
    locate.hidden = false;
    locate.onclick = () => navigator.geolocation.getCurrentPosition(p => {
      districtSelect.value = '';
      map.setView([p.coords.latitude, p.coords.longitude], 14);
      moveTo(p.coords.latitude, p.coords.longitude);
    }, () => { locate.textContent = 'Yer təyin olunmadı, rayonu seçin'; });
  }
  show();
}

if (document.getElementById('pick-map')) {
  const lat = document.querySelector('[name=lat]');
  const lon = document.querySelector('[name=lon]');
  const restored = lat.value && lon.value;
  if (restored) districtSelect.value = '';
  const start = restored ? [+lat.value, +lon.value] : DISTRICTS[0].slice(1);
  const map = createMap('pick-map', start, 14);
  const marker = L.marker(start, { draggable: true, alt: 'Servisin yeri' }).addTo(map);
  const save = point => {
    const p = L.latLng(point).wrap();
    marker.setLatLng(p);
    lat.value = p.lat;
    lon.value = p.lng;
  };
  save(start);
  map.on('click', e => { districtSelect.value = ''; save(e.latlng); });
  marker.on('dragend', () => { districtSelect.value = ''; save(marker.getLatLng()); });
  districtSelect.onchange = () => {
    if (districtSelect.value === '') return;
    const point = DISTRICTS[districtSelect.value].slice(1);
    map.setView(point, 14);
    save(point);
  };
}
