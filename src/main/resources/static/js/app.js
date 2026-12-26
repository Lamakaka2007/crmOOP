'use strict';

// Geri qaytarılmayan addımdan əvvəl soruşur, ikiqat basmanın qarşısını alır.
document.addEventListener('submit', event => {
  const form = event.target;
  if (form.dataset.confirm && !window.confirm(form.dataset.confirm)) {
    event.preventDefault();
    return;
  }
  if (form.method === 'post' && form.target !== '_blank' && !('photo' in form.dataset)) {
    form.querySelectorAll('button').forEach(b => { b.disabled = true; });
  }
});
// "Geri" düyməsi ilə qayıdanda düymələr yenidən işləsin
window.addEventListener('pageshow', () => {
  document.querySelectorAll('form button').forEach(b => { b.disabled = false; });
});

// Şəkli göndərməzdən əvvəl telefonda kiçildir: yükləmə tez olur, şəkil düz istiqamətdə qalır.
document.querySelectorAll('form[data-photo]').forEach(form => {
  form.addEventListener('submit', async event => {
    event.preventDefault();
    const input = form.querySelector('input[type=file]');
    const button = form.querySelector('button');
    button.disabled = true;
    button.textContent = 'Yüklənir…';
    try {
      const bitmap = await createImageBitmap(input.files[0], { imageOrientation: 'from-image' });
      const scale = Math.min(1, 1600 / Math.max(bitmap.width, bitmap.height));
      const canvas = document.createElement('canvas');
      canvas.width = Math.round(bitmap.width * scale);
      canvas.height = Math.round(bitmap.height * scale);
      const context = canvas.getContext('2d');
      context.fillStyle = '#fff';
      context.fillRect(0, 0, canvas.width, canvas.height);
      context.drawImage(bitmap, 0, 0, canvas.width, canvas.height);
      const blob = await new Promise(resolve => canvas.toBlob(resolve, 'image/jpeg', 0.85));
      const files = new DataTransfer();
      files.items.add(new File([blob], 'photo.jpg', { type: 'image/jpeg' }));
      input.files = files.files;
    } catch (e) {
      // Kiçiltmək alınmadı: orijinal gedir, server özü yoxlayır.
    }
    form.submit();
  });
});

// Qarşı tərəf nəsə dəyişəndə səhifə yenilənir. Kimsə yazırsa, əvvəlcə soruşur.
const live = document.querySelector('[data-live]');
if (live) {
  const busy = () => [...document.querySelectorAll('main input, main textarea')].some(el =>
    el.type === 'file' ? el.files.length : el.type === 'checkbox' ? el.checked !== el.defaultChecked
      : el.type !== 'hidden' && el.value !== el.defaultValue);
  const timer = setInterval(async () => {
    if (document.hidden) return;
    try {
      const response = await fetch(live.dataset.live, { cache: 'no-store' });
      if (!response.ok || await response.text() === live.dataset.version) return;
      if (!busy()) { location.reload(); return; }
      clearInterval(timer);
      const note = document.createElement('button');
      note.className = 'btn live-note';
      note.textContent = 'Yenilik var. Səhifəni yenilə';
      note.onclick = () => location.reload();
      document.body.append(note);
    } catch (e) {
      // Wi-Fi kəsilib: növbəti dəfə yenidən yoxlanacaq
    }
  }, 4000);
}
