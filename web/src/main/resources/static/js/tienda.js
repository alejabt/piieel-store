// Tienda: selector de prenda, filtros y envío del pedido.
(() => {
    'use strict';

    // Formularios que se envían solos al cambiar un dato (filtros, cantidad del carrito)
    document.querySelectorAll('form[data-autoenviar]').forEach(form =>
        form.addEventListener('change', () => {
            if (!form.reportValidity()) return;
            // Los filtros vacíos no ensucian la dirección
            if (form.method === 'get') form.querySelectorAll('select').forEach(s => { s.disabled = !s.value; });
            form.submit();
        }));

    // Evita crear dos pedidos con un doble toque
    document.querySelectorAll('form[data-unico]').forEach(form =>
        form.addEventListener('submit', () => {
            const boton = form.querySelector('button:not([type=button])');
            setTimeout(() => { boton.disabled = true; });
            // Si la clienta vuelve con el botón atrás, se puede usar de nuevo
            window.addEventListener('pageshow', () => { boton.disabled = false; });
        }));

    // Abre WhatsApp una sola vez por pedido, para que al volver atrás no se abra de nuevo
    const whatsapp = document.getElementById('abrir-whatsapp');
    if (whatsapp && sessionStorage.getItem('pedidoAbierto') !== whatsapp.dataset.pedido) {
        sessionStorage.setItem('pedidoAbierto', whatsapp.dataset.pedido);
        location.href = whatsapp.href;
    }

    const datos = document.getElementById('datos-producto');
    const form = document.getElementById('form-compra');
    if (datos && form) iniciarSelector(JSON.parse(datos.textContent), form);

    function iniciarSelector({producto, tallas}, form) {
        const $ = id => document.getElementById(id);
        const pesos = valor => '$' + new Intl.NumberFormat('es-CO', {maximumFractionDigits: 0}).format(valor);
        const prendas = producto.colores.flatMap(c => c.variantes);
        const elegido = {color: null, tela: null, modelo: null, talla: null};

        const claveModelo = v => [v.descripcion || '', v.pieza, v.genero].join('|');
        const textoModelo = v => {
            const partes = [];
            if (v.descripcion && v.descripcion.toLowerCase() !== v.color.toLowerCase()) partes.push(v.descripcion);
            if (v.pieza === 'BLUSA') partes.push('Solo blusa');
            if (v.pieza === 'PANTALON') partes.push('Solo pantalón');
            if (v.pieza === 'CONJUNTO' && !partes.length) partes.push('Conjunto');
            if (v.genero === 'HOMBRE') partes.push('Hombre');
            return partes.join(' · ');
        };
        const unicos = lista => [...new Set(lista)];
        const delColor = () => prendas.filter(v => v.color === elegido.color);
        const deLaTela = () => delColor().filter(v => v.tela === elegido.tela);
        const delModelo = () => deLaTela().filter(v => claveModelo(v) === elegido.modelo);

        function opcion(texto, activa, alElegir) {
            const boton = document.createElement('button');
            boton.type = 'button';
            boton.textContent = texto;
            boton.setAttribute('aria-pressed', activa);
            boton.addEventListener('click', alElegir);
            return boton;
        }

        /** La prenda exacta, o la que sirve de referencia para mandar a hacer esa talla. */
        function seleccion() {
            if (!elegido.talla) return null;
            const exactas = delModelo().filter(v => v.talla === elegido.talla);
            const exacta = exactas.find(v => v.stock > 0) || exactas[0];
            if (exacta) return {prenda: exacta, tallaEncargo: '', stock: exacta.stock};
            // Se cobra el precio pleno del color: las tallas rebajadas no cuentan
            const base = delModelo()[0];
            const referencia = deLaTela().filter(v => v.pieza === base.pieza && v.genero === base.genero)
                .reduce((a, b) => (b.precio > a.precio ? b : a));
            return {prenda: base, precio: referencia, tallaEncargo: elegido.talla, stock: 0};
        }

        function completarEleccion() {
            const telas = unicos(delColor().map(v => v.tela));
            if (!telas.includes(elegido.tela)) elegido.tela = telas.includes('ESTANDAR') ? 'ESTANDAR' : telas[0];
            const modelos = unicos(deLaTela().map(claveModelo));
            if (!modelos.includes(elegido.modelo)) {
                // Por defecto, un conjunto; la blusa suelta solo si es lo único que hay
                elegido.modelo = claveModelo(deLaTela().find(v => v.pieza === 'CONJUNTO') || deLaTela()[0]);
            }
        }

        function pintar() {
            completarEleccion();
            $('nombre-color').textContent = elegido.color;
            form.querySelectorAll('.color').forEach(b => b.setAttribute('aria-pressed', b.dataset.color === elegido.color));

            $('telas').replaceChildren(...[['ESTANDAR', 'Estándar'], ['PREMIUM', 'Premium']].map(([valor, texto]) => {
                const boton = opcion(texto, valor === elegido.tela, () => { elegido.tela = valor; pintar(); });
                boton.disabled = !delColor().some(v => v.tela === valor);
                if (boton.disabled) boton.title = 'No disponible en este color';
                return boton;
            }));

            const modelos = unicos(deLaTela().map(claveModelo));
            $('grupo-modelos').hidden = modelos.length < 2 && textoModelo(deLaTela()[0]) === 'Conjunto';
            $('modelos').replaceChildren(...modelos.map(clave => opcion(
                textoModelo(deLaTela().find(v => claveModelo(v) === clave)), clave === elegido.modelo,
                () => { elegido.modelo = clave; pintar(); })));

            const combinadas = unicos(delModelo().map(v => v.talla)).filter(t => !tallas.includes(t));
            if (elegido.talla && ![...tallas, ...combinadas].includes(elegido.talla)) elegido.talla = null;
            $('tallas').replaceChildren(...[...tallas, ...combinadas].map(talla => {
                const hay = delModelo().some(v => v.talla === talla && v.stock > 0);
                const boton = opcion(talla, talla === elegido.talla, () => { elegido.talla = talla; pintar(); });
                boton.classList.toggle('por-encargo', !hay);
                boton.setAttribute('aria-label', talla + (hay ? '' : ', por encargo'));
                if (talla.includes('-')) {
                    const [blusa, pantalon] = talla.split('-');
                    boton.title = `Blusa ${blusa} y pantalón ${pantalon}`;
                }
                return boton;
            }));
            pintarCompra();
        }

        function pintarCompra() {
            const actual = seleccion();
            const boton = $('boton-compra');
            const precios = delModelo();
            const mostrado = actual ? (actual.precio || actual.prenda)
                : precios.reduce((a, b) => (b.precioFinal < a.precioFinal ? b : a));
            const varia = !actual && precios.some(v => v.precioFinal !== mostrado.precioFinal);
            $('precio').textContent = (varia ? 'Desde ' : '') + pesos(mostrado.precioFinal);
            $('precio-antes').hidden = mostrado.precio === mostrado.precioFinal;
            $('etiqueta-dto')?.toggleAttribute('hidden', mostrado.precio === mostrado.precioFinal);
            $('precio-antes').textContent = pesos(mostrado.precio);

            boton.disabled = !actual;
            if (!actual) {
                boton.textContent = 'Elige tu talla';
                $('disponibilidad').textContent = '';
                return;
            }
            $('varianteId').value = actual.prenda.id;
            $('tallaEncargo').value = actual.tallaEncargo;
            const alcanza = actual.stock >= Number($('cantidad').value || 1);
            boton.textContent = alcanza ? 'Agregar al carrito' : 'Pedir por encargo';
            $('disponibilidad').textContent = alcanza
                ? (actual.stock === 1 ? 'Lista para entregar. Queda 1.' : `Lista para entregar. Quedan ${actual.stock}.`)
                : actual.stock > 0 ? `Solo hay ${actual.stock} lista: el pedido se hace por encargo.`
                    : 'La hacemos para ti. Te confirmamos la fecha por WhatsApp.';
        }

        function pintarFotos() {
            const color = producto.colores.find(c => c.color === elegido.color);
            const fotos = [...color.imagenes, ...producto.imagenesGenerales];
            const principal = $('foto');
            const dibujo = document.querySelector('#foto-principal .uniforme');
            const boton = form.querySelector(`.color[data-color="${CSS.escape(elegido.color)}"]`);
            dibujo.style.setProperty('--c1', boton.dataset.c1);
            dibujo.style.setProperty('--c2', boton.dataset.c2);

            const mostrar = foto => {
                principal.src = '/imagenes/' + foto.archivo;
                principal.alt = `${producto.nombre}, ${elegido.color}`;
                $('miniaturas').querySelectorAll('button').forEach(b =>
                    b.setAttribute('aria-pressed', b.dataset.archivo === foto.archivo));
            };
            principal.hidden = !fotos.length;
            dibujo.toggleAttribute('hidden', fotos.length > 0);
            $('nota-dibujo').hidden = fotos.length > 0;
            $('miniaturas').replaceChildren(...(fotos.length > 1 ? fotos : []).map((foto, i) => {
                const b = opcion('', false, () => mostrar(foto));
                b.dataset.archivo = foto.archivo;
                b.setAttribute('aria-label', `Foto ${i + 1}`);
                const img = document.createElement('img');
                img.src = '/imagenes/' + foto.archivo;
                img.alt = '';
                b.append(img);
                return b;
            }));
            if (fotos.length) mostrar(fotos[0]);
        }

        form.querySelectorAll('.color').forEach(b => b.addEventListener('click', () => {
            elegido.color = b.dataset.color;
            pintar();
            pintarFotos();
        }));
        $('cantidad').addEventListener('input', pintarCompra);

        elegido.color = producto.colores[0].color;
        pintar();
        pintarFotos();
    }
})();
