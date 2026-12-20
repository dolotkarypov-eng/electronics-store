const chips = document.querySelectorAll('.chip');
const cards = document.querySelectorAll('.card');
const search = document.getElementById('search');
let selectedCategory = 'all';

function applyFilters() {
    const text = search.value.trim().toLowerCase();
    cards.forEach(card => {
        const categoryOk = selectedCategory === 'all' || card.dataset.category === selectedCategory;
        const textOk = card.dataset.name.toLowerCase().includes(text);
        card.style.display = (categoryOk && textOk) ? '' : 'none';
    });
}

chips.forEach(chip => {
    chip.addEventListener('click', () => {
        chips.forEach(c => c.classList.remove('active'));
        chip.classList.add('active');
        selectedCategory = chip.dataset.category;
        applyFilters();
    });
});

search.addEventListener('input', applyFilters);