let criterioIndex = 0;

function mostrarCamposCriterio() {
    const tipo = document.getElementById('selectTipoCriterio').value;
    const contenedores = document.querySelectorAll('.campo-criterio');

    // Ocultar todos primero
    contenedores.forEach(div => div.classList.add('d-none'));

    // Mostrar según el tipo seleccionado
    if (tipo === 'CATEGORIA') {
        document.querySelector('.campo-criterio[data-tipo="CATEGORIA"]').classList.remove('d-none');
    } else if (tipo === 'FECHA') {
        document.querySelector('.campo-criterio[data-tipo="FECHA"]').classList.remove('d-none');
    } else if (tipo === 'UBICACION') {
        document.querySelector('.campo-criterio[data-tipo="UBICACION"]').classList.remove('d-none');
    } else if (tipo === 'TITULO' || tipo === 'DESCRIPCION') {
        // Reutilizamos el input de texto para ambos
        const divTexto = document.querySelector('.campo-criterio[data-tipo="TITULO DESCRIPCION"]');
        divTexto.classList.remove('d-none');
        // Ajustar el input name dinámicamente si es necesario, pero lo haremos al agregar
    }
}

function renderizarCriterio(criterio) {
    const template = document.getElementById('template-row-criterio');
    const clone = template.content.cloneNode(true);
    const row = clone.querySelector('.criterion-row');
    const prefix = `criterios[${criterioIndex}].`;

    // A. Visuales: Tipo
    row.querySelector('.display-tipo').textContent = criterio.tipo;

    // B. Visuales: Detalle (Texto humano)
    let detalleTexto = "";
    if (criterio.tipo === 'CATEGORIA') {
        // Si viene del backend, criterio.idCategoria ya tiene el valor.
        // Si viene del modal, lo pasamos en el objeto.
        detalleTexto = "ID Categoría: " + (criterio.idCategoria || '');
        // Nota: Para mostrar el nombre real de la categoría aquí al editar,
        // necesitarías que tu DTO del backend traiga el nombre o buscarlo en el select oculto.
    }
    else if (criterio.tipo === 'FECHA') {
        detalleTexto = `Desde: ${criterio.desde || ''} - Hasta: ${criterio.hasta || ''}`;
    }
    else if (criterio.tipo === 'TITULO') {
        detalleTexto = criterio.titulo;
    }
    else if (criterio.tipo === 'DESCRIPCION') {
        detalleTexto = criterio.descripcion;
    }
    else if (criterio.tipo === 'UBICACION') {
        detalleTexto = `Lat: ${criterio.latitud || '-'}, Lon: ${criterio.longitud || '-'}, Prov: ${criterio.provincia || '-'}`;
    }
    row.querySelector('.display-detalle').textContent = detalleTexto;

    // C. Inputs Ocultos (Binding para Spring)
    // Función helper para llenar los hidden inputs
    const setInput = (clase, valor) => {
        const input = row.querySelector('.' + clase);
        if (input) {
            input.name = prefix + clase.replace('field-', ''); // ej: field-tipo -> criterios[0].tipo
            input.value = valor || '';
        }
    };

    setInput('field-tipo', criterio.tipo);
    setInput('field-idCategoria', criterio.idCategoria);
    setInput('field-titulo', criterio.titulo);
    setInput('field-descripcion', criterio.descripcion);
    setInput('field-desde', criterio.desde);
    setInput('field-hasta', criterio.hasta);
    setInput('field-latitud', criterio.latitud);
    setInput('field-longitud', criterio.longitud);
    setInput('field-provincia', criterio.provincia);

    // D. Insertar en el DOM
    document.getElementById('criterios-container').appendChild(row);
    criterioIndex++;
}

// --- FUNCIÓN 2: Captura datos del Modal y llama a renderizar ---
function agregarCriterio() {
    const tipo = document.getElementById('selectTipoCriterio').value;
    if (!tipo) return;

    // Creamos un objeto con la estructura que espera renderizarCriterio
    const nuevoCriterio = { tipo: tipo };

    // Leemos los valores del modal
    if (tipo === 'CATEGORIA') {
        nuevoCriterio.idCategoria = document.querySelector('.campo-criterio[data-tipo="CATEGORIA"] select').value;
    } else if (tipo === 'FECHA') {
        nuevoCriterio.desde = document.querySelector('.campo-criterio[data-tipo="FECHA"] input[data-name="desde"]').value;
        nuevoCriterio.hasta = document.querySelector('.campo-criterio[data-tipo="FECHA"] input[data-name="hasta"]').value;
    } else if (tipo === 'TITULO' || tipo === 'DESCRIPCION') {
        const texto = document.querySelector('.campo-criterio[data-tipo="TITULO DESCRIPCION"] input').value;
        if (tipo === 'TITULO') nuevoCriterio.titulo = texto;
        else nuevoCriterio.descripcion = texto;
    } else if (tipo === 'UBICACION') {
        nuevoCriterio.latitud = document.querySelector('.campo-criterio[data-tipo="UBICACION"] input[data-name="latitud"]').value;
        nuevoCriterio.longitud = document.querySelector('.campo-criterio[data-tipo="UBICACION"] input[data-name="longitud"]').value;

        const inputProv = document.querySelector('.campo-criterio[data-tipo="UBICACION"] [data-name="provincia"]');
        nuevoCriterio.provincia = inputProv ? inputProv.value : '';
    }

    // ¡Reutilizamos la lógica!
    renderizarCriterio(nuevoCriterio);

    // Cerrar y limpiar modal
    const modalEl = document.getElementById('modalCriterio');
    const modal = bootstrap.Modal.getInstance(modalEl);
    modal.hide();
    document.getElementById('selectTipoCriterio').value = "";
    mostrarCamposCriterio();
}

function removerCriterio(btn) {
    // Eliminar la fila visualmente
    // Nota: En una implementación robusta, habría que re-indexar los inputs
    // (criterios[0], criterios[1]...) si se borra uno del medio,
    // o usar una librería que maneje binding de arrays dinámicos.
    // Para este TP, si borras, lo más simple es ocultar el div y deshabilitar los inputs
    // para que no se envíen, o simplemente dejar huecos en el índice (Spring a veces lo maneja con AutoPopulatingList).

    const row = btn.closest('.criterion-row');
    row.remove();
}

function actualizarContadorFuentes() {
    const checkboxes = document.querySelectorAll('.fuente-checkbox:checked');
    const count = checkboxes.length;
    const badge = document.getElementById('countFuentes');
    const btnText = document.querySelector('#dropdownFuentes span:first-child');

    if (count > 0) {
        badge.textContent = count;
        badge.style.display = 'inline-block';
        btnText.textContent = "Fuentes seleccionadas";
        btnText.classList.add('fw-bold');
    } else {
        badge.style.display = 'none';
        btnText.textContent = "Seleccionar fuentes...";
        btnText.classList.remove('fw-bold');
    }
}

// Ejecutar al cargar por si hay datos previos (edición o error de validación)
document.addEventListener("DOMContentLoaded", actualizarContadorFuentes);

function actualizarTextoDropdown() {
    // 1. Obtener todos los checkboxes marcados
    const checkboxes = document.querySelectorAll('.fuente-checkbox:checked');
    const btnText = document.getElementById('dropdownFuentesText');

    // 2. Construir el texto a mostrar
    if (checkboxes.length > 0) {
        // Obtenemos los nombres desde el atributo data-label que agregamos en el HTML
        const nombres = Array.from(checkboxes).map(cb => cb.getAttribute('data-label'));

        // Unimos con comas
        btnText.textContent = nombres.join(', ');
        btnText.classList.remove('text-muted');
        btnText.classList.add('text-dark');
    } else {
        // Estado por defecto (placeholder)
        btnText.textContent = 'Seleccionar fuentes...';
        btnText.classList.add('text-muted');
        btnText.classList.remove('text-dark');
    }
}

// Ejecutar al cargar la página (importante para ediciones o si falla la validación)
document.addEventListener("DOMContentLoaded", actualizarTextoDropdown);