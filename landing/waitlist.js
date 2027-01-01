const form = document.querySelector('#waitlist');
const note = form.querySelector('[role=status]');
const button = form.querySelector('button');

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  if (form.website.value) return; // Only bots fill the hidden field.

  button.disabled = true;
  show('جارٍ التسجيل…');
  try {
    const response = await fetch('/api/waitlist', {
      method: 'POST',
      body: new URLSearchParams({ email: form.email.value.trim() }),
    });
    if (!response.ok) throw new Error('not saved');
    form.reset();
    show('تم التسجيل. سنراسلك عند صدور التطبيق.');
  } catch {
    show('تعذّر التسجيل. تحقّق من اتصالك ثم حاول مرة أخرى.', true);
  }
  button.disabled = false;
});

function show(text, failed = false) {
  note.textContent = text;
  note.classList.toggle('failed', failed);
}
