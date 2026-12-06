// Panel: inventario, enlaces, confirmaciones y venta manual.
(() => {
    'use strict';

    document.querySelectorAll('form[data-confirmar]').forEach(form =>
        form.addEventListener('submit', e => { if (!confirm(form.dataset.confirmar)) e.preventDefault(); }));

    document.querySelectorAll('form').forEach(form => form.addEventListener('submit', e => {
        if (e.defaultPrevented) return;
        // Evita registrar dos veces el mismo pago con un doble toque
        setTimeout(() => form.querySelectorAll('button:not([type=button])').forEach(b => { b.disabled = true; }));
    }));
    window.addEventListener('pageshow', e => { if (e.persisted) location.reload(); });

    document.querySelectorAll('[data-autoenviar]').forEach(campo =>
        campo.addEventListener('change', () => campo.form.submit()));

    // ---------- botones − y + del inventario ----------
    const meta = nombre => document.querySelector(`meta[name="${nombre}"]`)?.content;
    document.querySelectorAll('.contador').forEach(contador => {
        const numero = contador.querySelector('output');
        const botones = contador.querySelectorAll('button');
        botones.forEach(boton => boton.addEventListener('click', async () => {
            botones.forEach(b => { b.disabled = true; });
            try {
                const respuesta = await fetch(`/admin/inventario/${contador.dataset.variante}/stock`, {
                    method: 'POST',
                    headers: {[meta('_csrf_header')]: meta('_csrf')},
                    body: new URLSearchParams({cambio: boton.dataset.cambio})
                });
                if (respuesta.redirected || respuesta.status === 401) { location.reload(); return; } // venció la sesión
                const datos = await respuesta.json();
                if (!respuesta.ok) throw new Error(datos.mensaje);
                const total = document.getElementById('total-unidades');
                total.textContent = Number(total.textContent) + datos.stock - Number(numero.value);
                numero.value = datos.stock;
                contador.classList.toggle('agotado', datos.stock === 0);
                contador.classList.toggle('bajo', datos.stock > 0 && datos.bajo);
            } catch (error) {
                alert(error.message || 'No se pudo guardar. Revisa tu conexión.');
            } finally {
                botones.forEach(b => { b.disabled = b.dataset.cambio === '-1' && Number(numero.value) === 0; });
            }
        }));
    });

    // ---------- copiar enlaces ----------
    document.querySelectorAll('[data-copiar]').forEach(boton => boton.addEventListener('click', async () => {
        const texto = boton.textContent;
        try {
            await navigator.clipboard.writeText(boton.dataset.copiar);
            boton.textContent = 'Copiado';
        } catch {
            prompt('Copia el enlace:', boton.dataset.copiar); // sin https algunos navegadores no dejan copiar
        }
        setTimeout(() => { boton.textContent = texto; }, 1500);
    }));

    // ---------- valores sugeridos del pago ----------
    document.querySelectorAll('[data-valor]').forEach(boton => boton.addEventListener('click', () => {
        document.getElementById('valor-pago').value = boton.dataset.valor;
    }));

    // ---------- venta manual ----------
    const prendas = document.getElementById('prendas-venta');
    if (prendas) {
        const modelo = prendas.firstElementChild.cloneNode(true);
        document.getElementById('agregar-prenda').addEventListener('click', () => {
            prendas.append(modelo.cloneNode(true));
            prendas.lastElementChild.querySelector('select').focus();
        });
        prendas.addEventListener('click', e => {
            if (e.target.closest('[data-quitar]') && prendas.children.length > 1) e.target.closest('.renglon-venta').remove();
        });
        // Al escribir el celular de alguien registrado, completa sus datos
        const telefono = document.getElementById('telefono');
        telefono.addEventListener('change', () => {
            const conocido = [...document.querySelectorAll('#clientes option')].find(o => o.value === telefono.value);
            if (!conocido) return;
            for (const campo of ['nombre', 'empresa', 'ciudad', 'direccion', 'tipo']) {
                telefono.form.elements[campo].value = conocido.dataset[campo] || '';
            }
        });
    }

    // ---------- tallas según la pieza ----------
    const pieza = document.getElementById('pieza');
    if (pieza) {
        const ajustar = () => {
            document.getElementById('campo-blusa').hidden = pieza.value === 'PANTALON';
            document.getElementById('campo-pantalon').hidden = pieza.value === 'BLUSA';
        };
        pieza.addEventListener('change', ajustar);
        ajustar();
    }
})();
