const stage = document.getElementById('stage');
const coin = document.getElementById('coin');
const toggleBtn = document.getElementById('toggleSpin');

let angle = 20;
let spinning = true;
let dragging = false;
let lastX = 0;

function loop() {
    if (spinning && !dragging) {
        angle += 0.5;
    }
    coin.style.transform = 'rotateY(' + angle + 'deg)';
    requestAnimationFrame(loop);
}

stage.addEventListener('pointerdown', e => {
    dragging = true;
    lastX = e.clientX;
    stage.setPointerCapture(e.pointerId);
});

stage.addEventListener('pointermove', e => {
    if (!dragging) return;
    angle += (e.clientX - lastX) * 0.6;
    lastX = e.clientX;
});

stage.addEventListener('pointerup', () => { dragging = false; });

toggleBtn.addEventListener('click', () => {
    spinning = !spinning;
    toggleBtn.textContent = spinning ? 'Пауза' : 'Крутить';
});

loop();