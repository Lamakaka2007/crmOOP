// Maşın fotoları. Hamısı Wikimedia Commons-dandır: müəllif və lisenziya şəklin altında yazılır.
// Dəyişiklik: ölçü kiçildilib, nömrələr və yoldan keçənlər gizlədilib.
const commons = file => 'https://commons.wikimedia.org/wiki/File:' + encodeURIComponent(file.replaceAll(' ', '_'));
const BY_SA = 'CC BY-SA 4.0', BY = 'CC BY 4.0', FREE = 'ictimai mülkiyyət', CC0 = 'CC0';

export const LICENSES = { [BY_SA]: 'https://creativecommons.org/licenses/by-sa/4.0/', [BY]: 'https://creativecommons.org/licenses/by/4.0/', [CC0]: 'https://creativecommons.org/publicdomain/zero/1.0/' };

/** show: 3D zalda modeli olan maşın. */
export const MODELS = {
  camry: { name: 'Toyota Camry (XV40)', type: 'sedan', show: 'camry-xv40', author: 'OSX', license: FREE, source: commons('2010 Toyota Camry (ACV40R MY10) Sportivo sedan (2010-07-05).jpg') },
  bmwf10: { name: 'BMW 5 Series (F10)', type: 'sedan', show: 'bmw-f10', author: 'OSX', license: FREE, source: commons('2012 BMW 520d (F10 MY13) sedan (2015-07-03) 01.jpg') },
  corolla: { name: 'Toyota Corolla', type: 'sedan', author: 'Mateusmatsuda', license: BY, source: commons('Toyota Corolla sedan E210 hydrid.jpg') },
  prado: { name: 'Toyota Land Cruiser Prado', type: 'yolsuzluq avtomobili', author: 'Tokumeigakarinoaoshima', license: CC0, source: commons('Toyota LAND CRUISER PRADO TX "Argento Cross" 4WD (TRJ150W) front.JPG') },
  prius: { name: 'Toyota Prius', type: 'hetçbek', author: 'Corvettec6r', license: FREE, source: commons('2010 Toyota Prius front.JPG') },
  sportage: { name: 'Kia Sportage', type: 'krossover', author: 'EurovisionNim', license: BY_SA, source: commons('2017 Kia Sportage (QL MY18) Si wagon (2018-03-26) 01.jpg') },
  elantra: { name: 'Hyundai Elantra', type: 'sedan', author: 'EurovisionNim', license: BY_SA, source: commons('2017 Hyundai Elantra (AD) Elite sedan (2017-12-09) 01.jpg') },
  rx350: { name: 'Lexus RX 350', type: 'krossover', author: 'SsmIntrigue', license: BY_SA, source: commons('2016 Lexus RX350, Front Left, 04-05-2021.jpg') },
  eclass: { name: 'Mercedes-Benz E-Class (W212)', type: 'sedan', author: 'Tokumeigakarinoaoshima', license: CC0, source: commons('Mercedes-Benz E350 AVANTGARDE (W212) front.JPG') },
  bmw5: { name: 'BMW 5 Series (G30)', type: 'sedan', author: 'Tokumeigakarinoaoshima', license: BY_SA, source: commons('BMW 523i Luxury (G30) front.jpg') },
  vaz2107: { name: 'LADA 2107', type: 'sedan', author: 'MichalPL', license: BY_SA, source: commons('Lada 2107 (VAZ-2107) 01.jpg') },
  transit: { name: 'Ford Transit', type: 'furqon', author: 'Makizox', license: BY_SA, source: commons('2015 Ford Transit 350 LWB 2.2.jpg') }
};

const EXACT = [
  [/camry/, 'camry'], [/corolla/, 'corolla'], [/prado/, 'prado'], [/prius/, 'prius'], [/sportage/, 'sportage'], [/elantra/, 'elantra'],
  [/lexus.*\brx/, 'rx350'], [/mercedes.*(\be ?\d{3}|\be-?( ?class|klass)?$|\be-?class|w21[0-4])/, 'eclass'],
  [/bmw.*\bg3[01]\b/, 'bmw5'], [/bmw.*(\b5\d\d|\b5 ?seri|\bm5|\bf1[01]\b)/, 'bmwf10'],
  [/(lada|vaz).*(2107|\b07\b)/, 'vaz2107'], [/transit/, 'transit']
];
const SIMILAR = [
  [/sprinter|vito|transporter|crafter|caddy|ducato|hiace|starex|staria|kangoo|partner|berlingo|gazel|custom|van\b/, 'transit'],
  [/land cruiser|lx ?\d|gx ?\d|patrol|pajero|tahoe|niva|4runner|hilux|wrangler|defender|g ?class|sequoia|escalade/, 'prado'],
  [/tucson|santa|creta|rav ?4|highlander|c-?hr|x-?trail|qashqai|murano|sorento|seltos|cx-?\d|cr-?v|hr-?v|outlander|asx|captiva|equinox|trax|tracker|duster|captur|koleos|tiguan|touareg|t-?roc|q[3578]\b|x[1-7]\b|gl[abcesk]\b|ml ?\d|nx ?\d|cayenne|macan|rover|range|discovery|evoque|song|yuan|tang|escape|kuga|explorer|edge|mokka|grandland/, 'sportage'],
  [/golf|polo|yaris|aqua|jazz|fit\b|spark|matiz|aveo|picanto|i10|i20|i30|leaf|note\b|tiida|dolphin|clio|megane|corsa|astra|focus|fiesta|a3\b|1 ?series|insight|ioniq|bolt/, 'prius'],
  [/(lada|vaz).*(210[1-6]|jiquli)/, 'vaz2107'],
  [/mercedes|audi|porsche|genesis|lexus/, 'eclass'],
  [/bmw/, 'bmwf10']
];

/** Yazılan marka və modelə uyğun foto. exact=false: həmin model deyil, oxşar kuzovdur. */
export function findModel(brand, model) {
  const text = `${brand} ${model}`.toLowerCase().trim();
  if (!text) return null;
  const hit = EXACT.find(([re]) => re.test(text));
  if (hit) return { key: hit[1], exact: true };
  const near = SIMILAR.find(([re]) => re.test(text));
  return { key: near ? near[1] : 'elantra', exact: false };
}
