const urlResumen = "/inventario/resumen";
const urlBienes = "/inventario/api/bienes";

async function cargarResumen() {
    const txt = document.getElementById("infoResumen");
    try {
        const res = await fetch(urlResumen);
        const data = await res.json();
        txt.textContent = "Productos registrados: " + data.totalItems +
            "  |  Unidades totales: " + data.totalUnidades +
            "  |  Actualizado: " + data.hora;
    } catch (e) {
        txt.textContent = "No se pudo consultar el resumen.";
    }
}

async function cargarTabla() {
    const tbody = document.getElementById("cuerpoBienes");
    try {
        const res = await fetch(urlBienes);
        const lista = await res.json();
        tbody.innerHTML = "";

        for (let i = 0; i < lista.length; i++) {
            const item = lista[i];
            const fila = document.createElement("tr");

            const c1 = document.createElement("td");
            c1.textContent = item.codigo;
            const c2 = document.createElement("td");
            c2.textContent = item.nombre;
            const c3 = document.createElement("td");
            c3.textContent = item.categoria;
            const c4 = document.createElement("td");
            c4.textContent = item.cantidad;

            fila.append(c1, c2, c3, c4);
            tbody.appendChild(fila);
        }
    } catch (e) {
        tbody.innerHTML = "<tr><td colspan='4'>No se pudo cargar la lista.</td></tr>";
    }
}


document.getElementById("formularioApi").addEventListener("submit", async function (ev) {
    ev.preventDefault();
    const aviso = document.getElementById("alertaApi");
    aviso.hidden = false;

    const datos = {
        codigo: document.getElementById("txtCodigo").value,
        nombre: document.getElementById("txtNombre").value,
        categoria: document.getElementById("selCategoria").value,
        cantidad: Number(document.getElementById("numCantidad").value)
    };

    try {
        const res = await fetch(urlBienes, {
            method: "POST",
            headers: { "Content-Type": "application/json;charset=UTF-8" },
            body: JSON.stringify(datos)
        });
        const respJson = await res.json();

        if (res.status === 201) {
            aviso.className = "caja-exito";
            aviso.textContent = "Donación registrada: " + respJson.codigo;
            document.getElementById("formularioApi").reset();
            cargarResumen();
            cargarTabla();
        } else {
            aviso.className = "caja-error";
            aviso.textContent = respJson.errores ? respJson.errores.join(" ") : respJson.error;
        }
    } catch (e) {
        aviso.className = "caja-error";
        aviso.textContent = "No se pudo conectar con el servidor.";
    }
});

cargarResumen();
cargarTabla();
