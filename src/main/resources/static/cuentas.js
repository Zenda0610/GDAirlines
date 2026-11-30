"use strict";

const cuentaEstado = document.querySelector("#cuenta-estado");
const acceso = document.querySelector("#acceso");
const perfil = document.querySelector("#perfil");
const historial = document.querySelector("#historial");
const panelAdmin = document.querySelector("#administracion");
const vueloForm = document.querySelector("#vuelo-admin");
const adminEstado = document.querySelector("#admin-estado");
const adminVuelos = document.querySelector("#admin-vuelos");
const adminReservas = document.querySelector("#admin-reservas");
const cancelarEdicion = document.querySelector("#cancelar-edicion");
let cuentaActual;
let idEdicion;

async function conCsrf(url, options) {
  const token = await api("/api/cuenta/csrf");
  return api(url, { ...options, headers: { ...options.headers, [token.headerName]: token.token } });
}

function jsonMutation(url, method, data) {
  return conCsrf(url, { method, headers: { "Content-Type": "application/json" }, body: JSON.stringify(data) });
}

async function cargarCuenta() {
  cuentaActual = await api("/api/cuenta");
  acceso.hidden = Boolean(cuentaActual);
  perfil.hidden = !cuentaActual;
  panelAdmin.hidden = cuentaActual?.rol !== "ADMIN";
  historial.replaceChildren();
  adminReservas.replaceChildren();
  adminVuelos.replaceChildren();
  if (cuentaActual) {
    document.querySelector("#cuenta-nombre").textContent = cuentaActual.nombre;
    pasajero.elements.nombre.value = cuentaActual.nombre;
    pasajero.elements.correo.value = cuentaActual.correo;
    await cargarHistorial();
    if (cuentaActual.rol === "ADMIN") await cargarAdmin();
  }
}

async function cargarHistorial() {
  if (!cuentaActual) return;
  const reservas = await api("/api/reservas/mias");
  historial.replaceChildren();
  for (const reserva of reservas) {
    const item = document.createElement("div");
    mostrarReserva(item, reserva);
    historial.append(item.firstElementChild);
  }
  if (!reservas.length) historial.textContent = "Todavía no tienes reservas en esta cuenta.";
}

document.querySelector("#registro").addEventListener("submit", (evento) => {
  evento.preventDefault();
  const form = evento.currentTarget;
  ejecutar(form, cuentaEstado, async () => {
    await jsonMutation("/api/cuenta/registro", "POST", Object.fromEntries(new FormData(form)));
    form.reset();
    cuentaEstado.textContent = "Cuenta creada. Ya puedes iniciar sesión.";
  });
});

document.querySelector("#entrar").addEventListener("submit", (evento) => {
  evento.preventDefault();
  const form = evento.currentTarget;
  ejecutar(form, cuentaEstado, async () => {
    try {
      await conCsrf("/api/cuenta/entrar", { method: "POST", body: new URLSearchParams(new FormData(form)) });
    } catch (error) {
      if (error.status === 401) throw new Error("Correo o contraseña incorrectos.");
      throw error;
    }
    form.reset();
    await cargarCuenta();
    cuentaEstado.textContent = "Sesión iniciada.";
  });
});

document.querySelector("#salir").addEventListener("submit", (evento) => {
  evento.preventDefault();
  ejecutar(evento.currentTarget, cuentaEstado, async () => {
    await conCsrf("/api/cuenta/salir", { method: "POST" });
    pasajero.reset();
    limpiarEdicion();
    await cargarCuenta();
    cuentaEstado.textContent = "Sesión cerrada.";
  });
});

document.addEventListener("reserva-confirmada", () => {
  cargarHistorial().catch(error => { cuentaEstado.textContent = error.message; });
  if (cuentaActual?.rol === "ADMIN") {
    cargarAdmin().catch(error => { adminEstado.textContent = error.message; });
  }
});

function limpiarEdicion() {
  idEdicion = undefined;
  vueloForm.reset();
  cancelarEdicion.hidden = true;
  vueloForm.querySelector("button").textContent = "Crear vuelo";
}

function tabla(contenedor, encabezados, datos) {
  const table = document.createElement("table");
  const header = table.createTHead().insertRow();
  for (const valor of encabezados) {
    const celda = document.createElement("th");
    celda.scope = "col";
    celda.textContent = valor;
    header.append(celda);
  }
  const body = table.createTBody();
  for (const fila of datos) {
    const row = body.insertRow();
    for (const valor of fila) {
      const celda = row.insertCell();
      if (valor instanceof Node) celda.append(valor);
      else celda.textContent = valor;
    }
  }
  if (datos.length) contenedor.replaceChildren(table);
  else contenedor.textContent = "Sin registros.";
}

async function cargarAdmin() {
  const [vuelos, reservas] = await Promise.all([api("/api/admin/vuelos"), api("/api/admin/reservas")]);
  tabla(adminVuelos, ["Vuelo", "Ruta", "Salida", "Tarifa", "Cupos", "Acciones"], vuelos.map(vuelo => {
    const botones = document.createElement("div");
    botones.className = "row-actions";
    const editar = document.createElement("button");
    editar.textContent = "Editar";
    editar.onclick = () => {
      idEdicion = vuelo.id;
      for (const campo of vueloForm.querySelectorAll("input")) {
        const valor = vuelo[campo.name];
        campo.value = campo.type === "datetime-local" ? valor.slice(0, 16) : valor;
      }
      cancelarEdicion.hidden = false;
      vueloForm.querySelector("button").textContent = "Guardar cambios";
      vueloForm.elements.numero.focus();
    };
    const eliminar = document.createElement("button");
    eliminar.textContent = "Eliminar";
    eliminar.onclick = async () => {
      if (!window.confirm("¿Eliminar el vuelo " + vuelo.numero + "?")) return;
      eliminar.disabled = true;
      try {
        await conCsrf("/api/admin/vuelos/" + vuelo.id, { method: "DELETE" });
        if (idEdicion === vuelo.id) limpiarEdicion();
        await cargarAdmin();
        adminEstado.textContent = "Vuelo eliminado.";
      } catch (error) {
        adminEstado.textContent = error.message;
      } finally {
        eliminar.disabled = false;
      }
    };
    botones.append(editar, eliminar);
    return [vuelo.numero, vuelo.origen + " → " + vuelo.destino, horario(vuelo.salida),
      moneda.format(vuelo.precio), vuelo.cupos, botones];
  }));
  tabla(adminReservas, ["Código", "Vuelo", "Pasajero", "Correo"], reservas.map(({ itinerario, nombre, correo }) =>
    [itinerario.codigo, itinerario.numeroVuelo, nombre, correo]));
}

cancelarEdicion.addEventListener("click", limpiarEdicion);
vueloForm.addEventListener("submit", (evento) => {
  evento.preventDefault();
  ejecutar(vueloForm, adminEstado, async () => {
    const datos = Object.fromEntries(new FormData(vueloForm));
    datos.origen = datos.origen.toUpperCase();
    datos.destino = datos.destino.toUpperCase();
    datos.precio = Number(datos.precio);
    datos.cupos = Number(datos.cupos);
    const editando = idEdicion !== undefined;
    await jsonMutation("/api/admin/vuelos" + (editando ? "/" + idEdicion : ""), editando ? "PUT" : "POST", datos);
    limpiarEdicion();
    await cargarAdmin();
    adminEstado.textContent = editando ? "Vuelo actualizado." : "Vuelo creado.";
  });
});

cargarCuenta().catch(error => { cuentaEstado.textContent = error.message; });
