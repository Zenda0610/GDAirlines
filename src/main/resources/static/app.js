"use strict";

const buscar = document.querySelector("#busqueda");
const pasajero = document.querySelector("#pasajero");
const consulta = document.querySelector("#consulta-form");
const lista = document.querySelector("#vuelos");
const panelReserva = document.querySelector("#reserva");
const estadoBusqueda = document.querySelector("#estado-busqueda");
const estadoReserva = document.querySelector("#estado-reserva");
const estadoConsulta = document.querySelector("#estado-consulta");
const confirmacion = document.querySelector("#confirmacion");
const itinerario = document.querySelector("#itinerario");
const plantilla = document.querySelector("#vuelo-card");
const moneda = new Intl.NumberFormat("es-CO", { style: "currency", currency: "COP", maximumFractionDigits: 0 });
const reloj = new Intl.DateTimeFormat("es-CO", { dateStyle: "medium", timeStyle: "short", timeZone: "America/Bogota" });
const fecha = buscar.elements.fecha;
fecha.min = new Intl.DateTimeFormat("sv-SE", { timeZone: "America/Bogota" }).format(new Date());
const manana = new Date(fecha.min + "T12:00:00Z");
manana.setUTCDate(manana.getUTCDate() + 1);
fecha.value = manana.toISOString().slice(0, 10);

let vueloElegido;

function horario(fechaLocal) {
  return reloj.format(new Date(fechaLocal + "-05:00"));
}

async function api(url, opciones) {
  let respuesta;
  try {
    respuesta = await fetch(url, opciones);
  } catch {
    throw new Error("No se pudo conectar con el servidor. Intenta de nuevo.");
  }
  const cuerpo = await respuesta.text();
  const datos = respuesta.headers.get("Content-Type")?.includes("json") && cuerpo ? JSON.parse(cuerpo) : null;
  if (!respuesta.ok) {
    const error = new Error(datos?.detail || "No se pudo completar la solicitud.");
    error.status = respuesta.status;
    throw error;
  }
  return datos;
}

async function ejecutar(formulario, estado, accion) {
  const boton = formulario.querySelector("button");
  boton.disabled = true;
  estado.textContent = "Procesando…";
  try {
    await accion();
  } catch (error) {
    estado.textContent = error.message;
  } finally {
    boton.disabled = false;
  }
}

function mostrarVuelos(vuelos) {
  lista.replaceChildren();
  for (const vuelo of vuelos) {
    const tarjeta = plantilla.content.cloneNode(true);
    tarjeta.querySelector("h3").textContent = vuelo.numero + " · " + vuelo.origen + " → " + vuelo.destino;
    tarjeta.querySelector("[data-horario]").textContent = horario(vuelo.salida) + " → " + horario(vuelo.llegada);
    tarjeta.querySelector("[data-precio]").textContent = moneda.format(vuelo.precio);
    tarjeta.querySelector("[data-cupos]").textContent = vuelo.cupos + (vuelo.cupos === 1 ? " cupo" : " cupos");
    tarjeta.querySelector("button").addEventListener("click", () => {
      vueloElegido = vuelo;
      panelReserva.hidden = false;
      pasajero.hidden = false;
      estadoReserva.textContent = "";
      if (cuentaActual) {
        pasajero.elements.nombre.value = cuentaActual.nombre;
        pasajero.elements.correo.value = cuentaActual.correo;
      }
      confirmacion.replaceChildren();
      document.querySelector("#vuelo-elegido").textContent =
        vuelo.numero + " · " + vuelo.origen + " → " + vuelo.destino + " · " + moneda.format(vuelo.precio);
      document.querySelector("#titulo-reserva").focus();
    });
    lista.append(tarjeta);
  }
  estadoBusqueda.textContent = vuelos.length === 0 ? "No hay vuelos disponibles para esa ruta y fecha." :
    vuelos.length + (vuelos.length === 1 ? " vuelo disponible." : " vuelos disponibles.");
}

function mostrarReserva(contenedor, reserva) {
  const ticket = document.createElement("article");
  ticket.className = "ticket";
  const titulo = document.createElement("h3");
  titulo.textContent = "Código " + reserva.codigo;
  ticket.append(titulo);
  for (const linea of [
    reserva.numeroVuelo + " · " + reserva.origen + " → " + reserva.destino,
    "Salida " + horario(reserva.salida) + " · Llegada " + horario(reserva.llegada),
    "Tarifa confirmada " + moneda.format(reserva.precioConfirmado)
  ]) {
    const texto = document.createElement("p");
    texto.textContent = linea;
    ticket.append(texto);
  }
  contenedor.replaceChildren(ticket);
}

buscar.addEventListener("submit", (evento) => {
  evento.preventDefault();
  if (pasajero.querySelector("button").disabled) return;
  panelReserva.hidden = true;
  vueloElegido = undefined;
  lista.replaceChildren();
  const filtros = new URLSearchParams(new FormData(buscar));
  ejecutar(buscar, estadoBusqueda, async () => {
    mostrarVuelos(await api("/api/vuelos?" + filtros));
  });
});

pasajero.addEventListener("submit", (evento) => {
  evento.preventDefault();
  if (!vueloElegido || pasajero.querySelector("button").disabled) return;
  confirmacion.replaceChildren();
  const vuelo = vueloElegido;
  const datos = new FormData(pasajero);
  for (const boton of lista.querySelectorAll("button")) boton.disabled = true;
  ejecutar(pasajero, estadoReserva, async () => {
    const reserva = await conCsrf("/api/reservas", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        vueloId: vuelo.id, nombre: datos.get("nombre").trim(), correo: datos.get("correo").trim()
      })
    });
    mostrarReserva(confirmacion, reserva);
    estadoReserva.textContent = "Reserva confirmada. Guarda tu código para consultar el viaje.";
    pasajero.reset();
    document.dispatchEvent(new Event("reserva-confirmada"));
    pasajero.hidden = true;
    vueloElegido = undefined;
    lista.replaceChildren();
    estadoBusqueda.textContent = "Vuelve a buscar para consultar los cupos actualizados.";
  }).finally(() => {
    for (const boton of lista.querySelectorAll("button")) boton.disabled = false;
  });
});

consulta.addEventListener("submit", (evento) => {
  evento.preventDefault();
  itinerario.replaceChildren();
  const codigo = new FormData(consulta).get("codigo").trim();
  ejecutar(consulta, estadoConsulta, async () => {
    mostrarReserva(itinerario, await api("/api/reservas/" + encodeURIComponent(codigo)));
    estadoConsulta.textContent = "Reserva encontrada.";
  });
});
