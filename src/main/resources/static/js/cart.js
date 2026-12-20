// все формы «В корзину»
const forms = document.querySelectorAll('form[action$="/cart/add"]');

function showToast(text, isError) {
    let box = document.getElementById('toast-box');
    if (!box) {
        box = document.createElement('div');
        box.id = 'toast-box';
        document.body.appendChild(box);
    }
    const toast = document.createElement('div');
    toast.className = 'toast' + (isError ? ' toast-error' : '');

    const span = document.createElement('span');
    span.textContent = text;
    toast.appendChild(span);

    if (!isError) {
        const link = document.createElement('a');
        link.href = '/cart';
        link.textContent = 'Корзина →';
        toast.appendChild(link);
    }

    box.appendChild(toast);
    setTimeout(() => toast.classList.add('hide'), 2600);
    setTimeout(() => toast.remove(), 3100);
}

forms.forEach(form => {
    form.addEventListener('submit', async event => {
        event.preventDefault();   // не даём странице перейти в корзину

        const button = form.querySelector('button[type="submit"]');
        const oldText = button.textContent;
        button.disabled = true;

        try {
            const response = await fetch(form.action, {
                method: 'POST',
                body: new URLSearchParams(new FormData(form)),
                headers: { 'Accept': 'application/json' }
            });
            const result = await response.json();

            if (result.ok) {
                document.querySelectorAll('.badge').forEach(b => b.textContent = result.count);
                showToast('✅ ' + result.message, false);
                button.textContent = 'Добавлено ✓';
            } else {
                showToast('⚠️ ' + result.message, true);
            }
        } catch (err) {
            showToast('Не удалось добавить товар', true);
        } finally {
            setTimeout(() => {
                button.textContent = oldText;
                button.disabled = false;
            }, 1200);
        }
    });
});