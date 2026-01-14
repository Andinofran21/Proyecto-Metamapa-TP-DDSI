/**
 * Archivo: /static/js/detalle-coleccion-ajax.js
 * Lógica para filtros y paginación dinámicos (AJAX)
 */
document.addEventListener('DOMContentLoaded', function() {

    // Contenedores principales
    const filtrosForm = document.querySelector('#filtros-hechos form');
    const hechosGrid = document.getElementById('hechosGrid');
    const paginationContainer = document.getElementById('pagination-nav'); // Necesitas un ID para el <nav> de paginación
    const mainContainer = document.getElementById('hechos-grid-section');

    // ID de la colección (lo sacamos del HTML)
    const coleccionId = document.querySelector('.detalle-container').dataset.coleccionId; // (Ver Paso C)

    const API_BASE_URL_AGREGADOR = "http://localhost:8083/agregador"

    if (!filtrosForm || !hechosGrid || !paginationContainer || !coleccionId) {
        console.error("Faltan elementos esenciales en el DOM (filtros, grilla, paginación o data-coleccion-id)");
        return;
    }

    /**
     * Función principal que busca los hechos en la API
     * que creamos en el Paso A.
     */
    async function fetchHechos(page = 0) {

        // 1. Mostrar un 'loader' (indicador asincrónico)
        showLoader();

        // 2. Construir la URL con los parámetros de filtro
        const formData = new FormData(filtrosForm);
        const params = new URLSearchParams(formData);
        params.append('page', page.toString());
        params.append('size', "9"); // O el tamaño que prefieras

        // La URL de la API que creamos en el Paso A
        const apiUrl = `${API_BASE_URL_AGREGADOR}/colecciones/${coleccionId}/hechos?${params.toString()}`;

        try {
            // 3. Llamar a la API
            const response = await fetch(apiUrl);
            if (!response.ok) {
                throw new Error(`Error en la API: ${response.statusText}`);
            }

            // 4. Obtener el JSON.
            // Este JSON tiene la estructura de un objeto 'Page' de Spring Boot
            const pageObject = await response.json();

            // 5. Renderizar los resultados
            renderHechosGrid(pageObject.content); // 'content' es la lista de hechos
            renderPagination(pageObject); // Pasamos el objeto Page completo

        } catch (error) {
            console.error('Error al cargar hechos:', error);
            renderError('No se pudieron cargar los hechos. Intente nuevamente.');
        } finally {
            // 6. Ocultar el 'loader'
            hideLoader();
        }
    }

    /**
     * Renderiza la grilla de hechos
     */
    function renderHechosGrid(hechos) {
        if (hechos.length === 0) {
            renderError('No se encontraron hechos que coincidan con los filtros.');
            return;
        }

        hechosGrid.innerHTML = hechos.map(hecho => `
            <div class="hecho-card card h-100 shadow-sm border-0 hover-card">
                <img class="card-img-top"
                     src="${hecho.imagen_url || '../images/coleccion-no-image.jpg'}"
                     alt="${hecho.titulo}"
                     style="height: 180px; object-fit: cover;">
                <div class="card-body d-flex flex-column">
                    <span class="hecho-categoria">${hecho.categoria || 'Sin Categoría'}</span>
                    <h3 class="hecho-titulo card-title">${hecho.titulo || 'Sin Título'}</h3>
                    <p class="hecho-descripcion card-text small text-muted">
                        ${hecho.descripcion ? (hecho.descripcion.substring(0, 100) + '...') : ''}
                    </p>
                    <div class="hecho-meta mt-auto pt-2">
                        <span class="hecho-ubicacion small">
                            <i class="bi bi-geo-alt-fill"></i>
                            <span>${hecho.ubicacion?.provincia || 'Ubicación desconocida'}</span>
                        </span>
                        <span class="hecho-fecha small">
                            <i class="bi bi-calendar-event"></i>
                            <span>${hecho.fechaAcontecimiento ? new Date(hecho.fechaAcontecimiento).toLocaleDateString('es-ES') : 'Sin fecha'}</span>
                        </span>
                    </div>
                    <a href="/hechos/detalle/${hecho.id}?source=coleccion&sourceId=${coleccionId}" 
                       class="btn btn-sm btn-outline-primary mt-3 stretched-link">
                        Ver Detalle del Hecho
                    </a>
                </div>
            </div>
        `).join(''); // El .map() devuelve un array de strings HTML. .join('') los une todos en un solo gran string.
    }

    /**
     * Renderiza la paginación
     */
    function renderPagination(pageObject) {
        const { totalPages, number, first, last } = pageObject;
        paginationContainer.innerHTML = ''; // Limpiar paginación anterior

        if (totalPages <= 1) return;

        let paginationHTML = '<ul class="pagination justify-content-center">';

        // Botón "Anterior"
        paginationHTML += `
            <li class="page-item ${first ? 'disabled' : ''}">
                <a class="page-link" href="#" data-page="${number - 1}">Anterior</a>
            </li>
        `;

        // Números de Página
        for (let i = 0; i < totalPages; i++) {
            paginationHTML += `
                <li class="page-item ${i === number ? 'active' : ''}">
                    <a class="page-link" href="#" data-page="${i}">${i + 1}</a>
                </li>
            `;
        }

        // Botón "Siguiente"
        paginationHTML += `
            <li class="page-item ${last ? 'disabled' : ''}">
                <a class="page-link" href="#" data-page="${number + 1}">Siguiente</a>
            </li>
        `;

        paginationHTML += '</ul>';
        paginationContainer.innerHTML = paginationHTML;
    }

    /**
     * Renderiza un mensaje de error o vacío
     */
    function renderError(message) {
        hechosGrid.innerHTML = `
            <div class="alert alert-info w-100" style="grid-column: 1 / -1;">
                ${message}
            </div>
        `;
    }

    /**
     * Muestra el loader y oculta la grilla
     */
    function showLoader() {
        // Añadimos un loader simple. En un proyecto real, usarías un spinner.
        hechosGrid.innerHTML = `
            <div class="loading" style="grid-column: 1 / -1; text-align: center; padding: 4rem;">
                <div class="spinner-border text-primary" role="status">
                    <span class="visually-hidden">Cargando...</span>
                </div>
                <p class="mt-2">Cargando hechos...</p>
            </div>
        `;
        paginationContainer.innerHTML = '';
    }

    function hideLoader() {
        // La grilla se sobreescribe por renderHechosGrid o renderError
    }

    // ----- EVENT LISTENERS -----

    // 1. Al enviar el formulario (Filtrar)
    filtrosForm.addEventListener('submit', function(e) {
        e.preventDefault(); // Evitar la recarga de página
        fetchHechos(0); // Volver a la página 0 con los filtros aplicados
    });

    // 2. Al limpiar el formulario
    const btnLimpiar = filtrosForm.querySelector('a.btn-outline-secondary');
    btnLimpiar.addEventListener('click', function(e) {
        e.preventDefault();
        filtrosForm.reset(); // Limpiar los campos
        fetchHechos(0); // Volver a la página 0 sin filtros
    });

    // 3. Al hacer clic en la paginación
    paginationContainer.addEventListener('click', function(e) {
        e.preventDefault();
        const target = e.target;

        // Asegurarse de que se hizo clic en un link de paginación (`<a ... data-page="...">`)
        if (target.tagName === 'A' && target.dataset.page) {
            const page = parseInt(target.dataset.page, 10);
            if (!isNaN(page)) {
                fetchHechos(page);
            }
        }
    });

    // Carga inicial al entrar a la página
    fetchHechos(0);
});