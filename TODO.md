# TODO - Cambios periodo-grid tipo “Excel”

- [x] Implementar UI en `src/main/resources/templates/horarios/periodo-grid.html` (selección tipo Excel: 2 cuadros => menú flotante, asigna misma subárea+grado a ambos, guarda con hidden inputs, opción Libre). 
  - [x] Reemplazar selects por celdas clicables (2 selecciones => abre menú flotante)
  - [x] Menú con opciones: Subárea (solo con al menos 1 `Tema`) + Grado
  - [x] Al confirmar, asignar la misma subárea + grado a ambos cuadros seleccionados
  - [x] Incluir `hidden inputs` por celda para que `guardarGrid` persista (mismo endpoint POST)
  - [x] Permitir “Libre” limpiando selección (subareaId vacío)

- [x] Backend: filtrar subáreas sin temarios (sin cambiar modelo de grado):
  - [x] En `HorarioGridController.verGrid()`, usar una lista filtrada `subareas` donde `subarea.temas` no sea null/empty

- [x] Backend: eliminar “crear con formularios”
  - [x] Deshabilitar/rentar endpoint `HorarioDetalleController` (o dejar inalcanzable) para `GET /horario-detalle/periodo/{periodoId}/nuevo`
  - [x] Eliminar el link “+ Agregar Clase” desde `src/main/resources/templates/horarios/periodo-detail.html`

- [ ] Actualizar lógica necesaria si la UI nueva cambia el formato de keys enviadas
- [x] Agregar flujo “Horario guardado → Generar sesión” con selección de semana y bloqueo de semanas inexistentes según temarios.
- [x] Ejecutar `mvn test` y/o levantar app para pruebas manuales



