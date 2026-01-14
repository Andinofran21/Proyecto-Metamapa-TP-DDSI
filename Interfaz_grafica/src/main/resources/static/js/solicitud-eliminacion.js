document.addEventListener('DOMContentLoaded', function() {
    console.log("🚀 Script solicitud-eliminacion.js CARGADO.");

    const fundamentoInput = document.getElementById('fundamento');
    const charCountDisplay = document.getElementById('charCount');
    const btnEnviar = document.getElementById('btnEnviarSolicitud');
    const form = document.getElementById('formSolicitudEliminacion');
    const alertMessage = document.getElementById('alertMessage');

    const MIN_CHARS = 500;

    // VERIFICACIÓN INICIAL
    if (!fundamentoInput) {
        console.error("❌ ERROR: No se encontró el elemento con id='fundamento'");
        return;
    } else {
        console.log("✅ Elemento 'fundamento' encontrado.");
    }

    // 1. EVENTO DE ESCRITURA (CONTADOR)
    fundamentoInput.addEventListener('input', function() {
        const currentLength = this.value.length;
        console.log("Escribiendo... caracteres: " + currentLength); // Debug

        if (charCountDisplay) {
            charCountDisplay.textContent = currentLength + ' caracteres';

            if (currentLength >= MIN_CHARS) {
                charCountDisplay.classList.remove('text-danger');
                charCountDisplay.classList.add('text-success');
                this.classList.remove('is-invalid');
                this.classList.add('is-valid');
            } else {
                charCountDisplay.classList.remove('text-success');
                charCountDisplay.classList.add('text-danger');
                this.classList.remove('is-valid');
            }
        }
    });

    // 2. EVENTO DE ENVÍO (BOTÓN)
    if (btnEnviar) {
        btnEnviar.addEventListener('click', function(e) {
            console.log("🖱️ Botón clickeado");
            e.preventDefault(); // Detenemos el envío automático para validar

            const text = fundamentoInput.value.trim();
            const length = text.length;

            if (length < MIN_CHARS) {
                console.warn("⚠️ Validación fallida: " + length + " caracteres.");
                fundamentoInput.classList.add('is-invalid');

                if (alertMessage) {
                    alertMessage.textContent = `Te faltan caracteres. Tienes ${length}, mínimo ${MIN_CHARS}.`;
                    alertMessage.classList.remove('d-none');
                    alertMessage.classList.add('alert-danger');
                }
            } else {
                console.log("✅ Validación exitosa. Enviando formulario...");
                // Deshabilitar botón y cambiar texto
                btnEnviar.disabled = true;
                btnEnviar.textContent = "Enviando...";

                // Enviar formulario manualmente
                if (form) {
                    form.submit();
                } else {
                    console.error("❌ No se encontró el formulario para enviar.");
                }
            }
        });
    }
});