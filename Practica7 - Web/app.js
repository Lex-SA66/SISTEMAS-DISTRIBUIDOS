if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('sw.js').catch(err => console.log(err));
}

document.getElementById('btn-solicitar').addEventListener('click', async () => {
    const btn = document.getElementById('btn-solicitar');
    const btnText = document.getElementById('btn-text');
    const spinner = document.getElementById('spinner');
    const ticketContainer = document.getElementById('ticket-container');
    const errorBox = document.getElementById('error-box');

    ticketContainer.style.display = "none";
    errorBox.style.display = "none";
    btn.disabled = true;
    btnText.innerText = "Asignando Barbero...";
    spinner.style.display = "block";

    try {
        const res = await fetch('http://127.0.0.1:8080/api/barberia', { 
            method: 'POST',
            headers: { 'Content-Type': 'application/json' }
        });
        const data = await res.json();

        if (res.ok) {
            document.getElementById('t-date').innerText = new Date().toLocaleString();
            document.getElementById('t-cliente').innerText = data.cliente;
            document.getElementById('t-servicio').innerText = data.servicio;
            document.getElementById('t-costo').innerText = data.costo;
            document.getElementById('t-mensaje').innerText = data.ticket;
            ticketContainer.style.display = "block";
        } else {
            document.getElementById('e-mensaje').innerText = data.mensaje;
            errorBox.style.display = "block";
        }
    } catch (error) {
        document.getElementById('e-mensaje').innerText = "No se pudo conectar. Verifica que ServidorPractica7 en Java esté ejecutándose.";
        errorBox.style.display = "block";
    } finally {
        btn.disabled = false;
        btnText.innerText = "Solicitar Nuevo Corte";
        spinner.style.display = "none";
    }
});