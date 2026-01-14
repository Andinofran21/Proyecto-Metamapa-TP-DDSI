document.addEventListener('DOMContentLoaded', function() {

    // 1. Inicializar Mapa
    const map = L.map('mapa-contenedor').setView([-34.6, -58.4], 4);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '© OpenStreetMap contributors'
    }).addTo(map);

    if (typeof L.markerClusterGroup !== 'function') {
        console.error("ERROR CRÍTICO: La librería MarkerCluster no se ha cargado. Revisa mapa.html.");
        alert("Error: No se pudieron cargar las librerías del mapa.");
        return;
    }

    // 2. Configurar CLUSTERS
    const markersGroup = L.markerClusterGroup({
        chunkedLoading: true, // Carga progresiva para no congelar el navegador
        spiderfyOnMaxZoom: true,
        showCoverageOnHover: false,
        zoomToBoundsOnClick: true
    });

    // 3. Leer datos
    const hechos = (typeof hechosData !== 'undefined' && hechosData !== null) ? hechosData : [];
    const targetId = (typeof hechoIdTarget !== 'undefined' && hechoIdTarget !== null) ? String(hechoIdTarget) : null;

    console.log(`[Mapa] Procesando ${hechos.length} puntos...`);

    if (hechos.length === 0) return;

    let specificMarker = null;

    // 4. Crear Marcadores
    const markersList = [];

    hechos.forEach(hecho => {
        if (hecho.ubicacion && hecho.ubicacion.latitud != null && hecho.ubicacion.longitud != null) {

            const marker = L.marker([hecho.ubicacion.latitud, hecho.ubicacion.longitud]);

            const urlParams = new URLSearchParams(window.location.search);
            const currentColeccionId = urlParams.get('coleccionId');

            let paramsLink = "?source=mapa";
            if (currentColeccionId) {
                paramsLink += `&sourceId=${currentColeccionId}`;
            }

            // 2. Usar esa variable en el popup
            const popupContent = `
                <div style="text-align:center; min-width:160px">
                    <h6 style="color:#004E89; font-weight:bold; margin-bottom:5px">${hecho.titulo}</h6>
                    <span class="badge bg-warning text-dark" style="margin-bottom:8px">${hecho.categoria || 'Hecho'}</span>
                    <br>
                    <a href="/hechos/detalle/${hecho.id}${paramsLink}" class="btn btn-sm btn-primary mt-2 text-white w-100">
                        Ver Detalle
                    </a>
                </div>
            `;

            marker.bindPopup(popupContent);

            // Hover para abrir popup
            marker.on('mouseover', function (e) {
                this.openPopup();
            });

            markersGroup.addLayer(marker); // Agregar al cluster, no al mapa directo

            if (targetId && String(hecho.id) === targetId) {
                specificMarker = marker;
            }
        }
    });

    // 5. Agregar el grupo de clusters al mapa (¡Solo una vez al final!)
    map.addLayer(markersGroup);
    console.log("[Mapa] Puntos renderizados.");

    // 6. Ajustar Zoom
    setTimeout(() => {
        map.invalidateSize();

        if (specificMarker) {
            // CASO: Hecho específico (usamos la función del cluster para encontrarlo)
            console.log("Enfocando marcador específico...");

            // Esta función hace zoom hasta que el marcador es visible (sale del cluster)
            markersGroup.zoomToShowLayer(specificMarker, function () {
                specificMarker.openPopup();
            });

        } else if (markersGroup.getLayers().length > 0) {
            // CASO: Mapa general
            map.fitBounds(markersGroup.getBounds(), { padding: [50, 50] });
        }
    }, 500); // Esperamos medio segundo para asegurar que los clusters se calcularon
});