const numberInput = document.getElementById('cardNumber');
const expiryInput = document.getElementById('cardExpiry');
const cvvInput = document.getElementById('cardCvv');
const nameInput = document.querySelector('input[name="fullName"]');

const pvNumber = document.getElementById('pvNumber');
const pvName = document.getElementById('pvName');
const pvExp = document.getElementById('pvExp');

// номер карты: только цифры, пробел после каждых 4
numberInput.addEventListener('input', () => {
    const digits = numberInput.value.replace(/\D/g, '').slice(0, 19);
    numberInput.value = digits.replace(/(.{4})/g, '$1 ').trim();
    pvNumber.textContent = numberInput.value || '•••• •••• •••• ••••';
});

// срок: ММ/ГГ, слэш ставится сам
expiryInput.addEventListener('input', () => {
    let digits = expiryInput.value.replace(/\D/g, '').slice(0, 4);
    if (digits.length > 2) {
        digits = digits.slice(0, 2) + '/' + digits.slice(2);
    }
    expiryInput.value = digits;
    pvExp.textContent = digits || 'ММ/ГГ';
});

// CVV: только цифры
cvvInput.addEventListener('input', () => {
    cvvInput.value = cvvInput.value.replace(/\D/g, '').slice(0, 4);
});

// имя на карте берём из поля «Имя»
function updateName() {
    pvName.textContent = nameInput.value.trim().toUpperCase() || 'ИМЯ ВЛАДЕЛЬЦА';
}
nameInput.addEventListener('input', updateName);
updateName();