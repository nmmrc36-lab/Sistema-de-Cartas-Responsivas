package cartas_responsivas_api.controller;

import cartas_responsivas_api.model.EquipoItem;
import cartas_responsivas_api.model.MovimientoActivo;
import cartas_responsivas_api.model.ResponsivaComputo;
import cartas_responsivas_api.model.ResponsivaMovil;
import cartas_responsivas_api.repository.MovimientoActivoRepository;
import cartas_responsivas_api.repository.ResponsivaComputoRepository;
import cartas_responsivas_api.repository.ResponsivaMovilRepository;
import cartas_responsivas_api.service.PdfGeneratorService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/responsivas")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ResponsivaController {

    private final ResponsivaComputoRepository computoRepo;
    private final ResponsivaMovilRepository movilRepo;
    private final MovimientoActivoRepository movimientoRepo;
    private final PdfGeneratorService pdfService;

    @Data
    public static class EquipoItemDto {
        private String tipo;
        private String equipo;
        private String marca;
        private String modelo;
        private String numeroSerie;
        private String serie;
        private String hostname;
        private String detalles;
        // Ficha técnica para Sistemas
        private String procesador;
        private String memoriaRam;
        private String discoDuro;
        private String sistemaOperativo;
        private String ip;
        private String mac;
        private String dominio;
        private String usuarioAd;
    }

    @Data
    public static class ResponsivaComputoDto {
        private String nombreUsuario;
        private String departamento;
        private String ubicacion;
        private String puesto;
        private String numeroEmpleado;
        private String hostname;
        private String correo;
        private LocalDate fechaEntrega;
        private String entregaSistemas;
        private String observaciones;
        private List<EquipoItemDto> equipos = new ArrayList<>();
    }

    @Data
    public static class LiberarEquipoRequest {
        private String motivo;
        private String liberadoPor;
    }

    @Data
    public static class CambiarEstadoActivoRequest {
        private String nuevoEstado; // LIBERADO | MANTENIMIENTO | SCRAP
        private String motivo;
        private String realizadoPor;
    }

    private ResponsivaComputo toEntity(ResponsivaComputoDto dto) {
        ResponsivaComputo r = new ResponsivaComputo();
        r.setNombreUsuario(dto.getNombreUsuario());
        r.setDepartamento(dto.getDepartamento());
        r.setUbicacion(dto.getUbicacion());
        r.setPuesto(dto.getPuesto());
        r.setNumeroEmpleado(
                dto.getNumeroEmpleado() != null && !dto.getNumeroEmpleado().isBlank()
                        ? dto.getNumeroEmpleado()
                        : dto.getHostname()
        );
        r.setCorreo(dto.getCorreo());
        r.setFechaEntrega(dto.getFechaEntrega() != null ? dto.getFechaEntrega() : LocalDate.now());
        r.setEntregaSistemas(
                dto.getEntregaSistemas() != null && !dto.getEntregaSistemas().isBlank()
                        ? dto.getEntregaSistemas().trim()
                        : "Sistemas"
        );
        r.setObservaciones(dto.getObservaciones());

        if (dto.getEquipos() != null) {
            for (EquipoItemDto itemDto : dto.getEquipos()) {
                if (itemDto == null) continue;
                String tipo = itemDto.getTipo() != null && !itemDto.getTipo().isBlank()
                        ? itemDto.getTipo().trim()
                        : (itemDto.getEquipo() != null ? itemDto.getEquipo().trim() : "");
                String marca = itemDto.getMarca() != null ? itemDto.getMarca().trim() : "";
                String modelo = itemDto.getModelo() != null ? itemDto.getModelo().trim() : "";
                String serie = itemDto.getNumeroSerie() != null && !itemDto.getNumeroSerie().isBlank()
                        ? itemDto.getNumeroSerie().trim()
                        : (itemDto.getSerie() != null ? itemDto.getSerie().trim() : "");
                String rawHostname = itemDto.getHostname() != null ? itemDto.getHostname().trim() : "";
                String hostname = esEquipoConHostname(tipo) ? rawHostname : "";
                String detalles = itemDto.getDetalles() != null ? itemDto.getDetalles().trim() : "";

                String procesador = itemDto.getProcesador() != null ? itemDto.getProcesador().trim() : "";
                String memoriaRam = itemDto.getMemoriaRam() != null ? itemDto.getMemoriaRam().trim() : "";
                String discoDuro = itemDto.getDiscoDuro() != null ? itemDto.getDiscoDuro().trim() : "";
                String sistemaOperativo = itemDto.getSistemaOperativo() != null ? itemDto.getSistemaOperativo().trim() : "";
                String ip = itemDto.getIp() != null ? itemDto.getIp().trim() : "";
                String mac = itemDto.getMac() != null ? itemDto.getMac().trim() : "";
                String dominio = itemDto.getDominio() != null ? itemDto.getDominio().trim() : "";
                String usuarioAd = itemDto.getUsuarioAd() != null ? itemDto.getUsuarioAd().trim() : "";

                boolean tieneFicha = !procesador.isEmpty() || !memoriaRam.isEmpty() || !discoDuro.isEmpty()
                        || !sistemaOperativo.isEmpty() || !ip.isEmpty() || !mac.isEmpty()
                        || !dominio.isEmpty() || !usuarioAd.isEmpty();

                if (tipo.isEmpty() && marca.isEmpty() && modelo.isEmpty() && serie.isEmpty()
                        && hostname.isEmpty() && detalles.isEmpty() && !tieneFicha) {
                    continue;
                }

                EquipoItem entityItem = new EquipoItem();
                entityItem.setTipo(tipo.isEmpty() ? "Equipo" : tipo);
                entityItem.setMarca(marca);
                entityItem.setModelo(modelo);
                entityItem.setNumeroSerie(serie);
                entityItem.setHostname(hostname);
                entityItem.setDetalles(detalles);
                entityItem.setProcesador(procesador);
                entityItem.setMemoriaRam(memoriaRam);
                entityItem.setDiscoDuro(discoDuro);
                entityItem.setSistemaOperativo(sistemaOperativo);
                entityItem.setIp(ip);
                entityItem.setMac(mac);
                entityItem.setDominio(dominio);
                entityItem.setUsuarioAd(usuarioAd);
                entityItem.setEstado("ASIGNADO");
                r.agregarEquipo(entityItem);
            }
        }
        return r;
    }

    private boolean esEquipoConHostname(String tipo) {
        if (tipo == null) return false;
        String t = tipo.trim().toLowerCase();
        return t.equals("laptop")
                || t.equals("pc de escritorio")
                || t.contains("laptop")
                || t.contains("pc")
                || t.contains("escritorio");
    }

    private boolean estaAsignado(EquipoItem item) {
        if (item == null) return false;
        String st = item.getEstado();
        return st == null || st.isBlank() || "ASIGNADO".equalsIgnoreCase(st.trim());
    }

    private boolean estaAsignadoMovil(ResponsivaMovil movil) {
        if (movil == null) return false;
        String st = movil.getEstado();
        return st == null || st.isBlank() || "ASIGNADO".equalsIgnoreCase(st.trim());
    }

    private String normalizarMovilAntesDeGuardar(ResponsivaMovil movil) {
        if (movil == null) {
            return "Los datos de la responsiva móvil no son válidos.";
        }
        if (movil.getEstado() == null || movil.getEstado().isBlank()) {
            movil.setEstado("ASIGNADO");
        }
        if (movil.getFechaEntrega() == null) {
            movil.setFechaEntrega(LocalDate.now());
        }

        String candNumEmp = normalizeKey(movil.getNumeroEmpleado());
        String candNombre = normalizeKey(movil.getNombreEmpleado());
        String candImei = normalizeKey(movil.getImei());
        String candSerie = normalizeKey(movil.getSerie());

        // 1. Validar que el número de empleado no pertenezca a otra persona diferente
        if (!candNumEmp.isEmpty()) {
            String conflictoEmpleado = validarNumeroEmpleadoUnico(candNumEmp, candNombre);
            if (conflictoEmpleado != null) {
                return conflictoEmpleado;
            }
        }

        // 2. Validar que el celular (por Serie o IMEI) no siga asignado actualmente a otro colaborador
        List<ResponsivaMovil> existentes = movilRepo.findAllByOrderByCreadoEnDesc();
        for (ResponsivaMovil ex : existentes) {
            if (!estaAsignadoMovil(ex)) {
                continue;
            }
            String exImei = normalizeKey(ex.getImei());
            String exSerie = normalizeKey(ex.getSerie());

            if (!candSerie.isEmpty() && candSerie.equals(exSerie)) {
                return "El equipo móvil con número de serie '" + movil.getSerie()
                        + "' sigue ASIGNADO a " + ex.getNombreEmpleado() + " (Folio #" + ex.getId()
                        + "). Libéralo primero en Inventario antes de reasignarlo.";
            }
            if (!candImei.isEmpty() && candImei.equals(exImei)) {
                return "El equipo móvil con IMEI '" + movil.getImei()
                        + "' sigue ASIGNADO a " + ex.getNombreEmpleado() + " (Folio #" + ex.getId()
                        + "). Libéralo primero en Inventario antes de reasignarlo.";
            }
        }
        return null;
    }

    /**
     * Valida que un número de empleado pertenezca siempre a la misma persona (evita duplicados de personas).
     */
    private String validarNumeroEmpleadoUnico(String candNumEmp, String candNombre) {
        if (candNumEmp == null || candNumEmp.isEmpty() || candNombre == null || candNombre.isEmpty()) {
            return null;
        }
        for (ResponsivaComputo ex : computoRepo.findAllByOrderByCreadoEnDesc()) {
            String exNum = normalizeKey(ex.getNumeroEmpleado());
            String exNom = normalizeKey(ex.getNombreUsuario());
            if (!exNum.isEmpty() && exNum.equals(candNumEmp) && !exNom.isEmpty() && !exNom.equals(candNombre)) {
                return "El número de empleado '" + ex.getNumeroEmpleado()
                        + "' ya está registrado a nombre de '" + ex.getNombreUsuario()
                        + "'. No se permiten colaboradores duplicados con el mismo número de empleado.";
            }
        }
        for (ResponsivaMovil ex : movilRepo.findAllByOrderByCreadoEnDesc()) {
            String exNum = normalizeKey(ex.getNumeroEmpleado());
            String exNom = normalizeKey(ex.getNombreEmpleado());
            if (!exNum.isEmpty() && exNum.equals(candNumEmp) && !exNom.isEmpty() && !exNom.equals(candNombre)) {
                return "El número de empleado '" + ex.getNumeroEmpleado()
                        + "' ya está registrado a nombre de '" + ex.getNombreEmpleado()
                        + "'. No se permiten colaboradores duplicados con el mismo número de empleado.";
            }
        }
        return null;
    }

    /**
     * Valida que:
     * 1) El número de empleado no esté asignado a una persona distinta.
     * 2) Ningún número de serie de la nueva responsiva siga actualmente ASIGNADO a otro colaborador
     *    ni exista en telefonía móvil como activo asignado.
     */
    private String buscarMotivoDuplicado(ResponsivaComputo candidate) {
        List<ResponsivaComputo> existentes = computoRepo.findAllByOrderByCreadoEnDesc();
        String candNombre = normalizeKey(candidate.getNombreUsuario());
        String candNumEmp = normalizeKey(candidate.getNumeroEmpleado());
        LocalDate candFecha = candidate.getFechaEntrega() != null ? candidate.getFechaEntrega() : LocalDate.now();

        if (!candNumEmp.isEmpty()) {
            String conflictoEmpleado = validarNumeroEmpleadoUnico(candNumEmp, candNombre);
            if (conflictoEmpleado != null) {
                return conflictoEmpleado;
            }
        }

        Set<String> seriesEnMismaCarta = new HashSet<>();
        List<String> candSeries = new ArrayList<>();
        if (candidate.getEquipos() != null) {
            for (EquipoItem e : candidate.getEquipos()) {
                String s = normalizeKey(e.getNumeroSerie());
                if (!s.isEmpty()) {
                    if (!seriesEnMismaCarta.add(s)) {
                        return "El número de serie '" + e.getNumeroSerie() + "' está repetido dentro de la misma carta.";
                    }
                    candSeries.add(s);
                }
            }
        }

        for (ResponsivaComputo ex : existentes) {
            if (ex.getEquipos() != null && !candSeries.isEmpty()) {
                for (EquipoItem item : ex.getEquipos()) {
                    String serieExistente = normalizeKey(item.getNumeroSerie());
                    if (!serieExistente.isEmpty() && candSeries.contains(serieExistente)) {
                        String st = item.getEstado() != null ? item.getEstado().trim().toUpperCase() : "ASIGNADO";
                        if ("SCRAP".equals(st)) {
                            return "El equipo con serie '" + item.getNumeroSerie() + "' (" + item.getTipo()
                                    + ") se encuentra en SCRAP (baja definitiva) y no puede volver a asignarse.";
                        }
                        if (estaAsignado(item)) {
                            return "El equipo con serie '" + item.getNumeroSerie() + "' (" + item.getTipo()
                                    + ") sigue ASIGNADO a " + ex.getNombreUsuario() + " (Folio #" + ex.getId()
                                    + "). Libéralo primero en Inventario antes de reasignarlo.";
                        }
                    }
                }
            }

            if (candSeries.isEmpty() && esFechaDentroDeTresDias(ex, candFecha)) {
                boolean mismoUsuario = !candNombre.isEmpty() && candNombre.equals(normalizeKey(ex.getNombreUsuario()));
                boolean mismoDepto = normalizeKey(candidate.getDepartamento()).equals(normalizeKey(ex.getDepartamento()));
                boolean mismasObs = normalizeKey(candidate.getObservaciones()).equals(normalizeKey(ex.getObservaciones()));

                if (mismoUsuario && mismoDepto && mismasObs) {
                    return "Ya existe una responsiva registrada (#" + ex.getId()
                            + ") para " + ex.getNombreUsuario() + " dentro de un rango de 3 días.";
                }
            }
        }
        return null;
    }

    private boolean esFechaDentroDeTresDias(ResponsivaComputo ex, LocalDate candFecha) {
        LocalDate fechaExistente = ex.getFechaEntrega();
        if (fechaExistente == null || candFecha == null) {
            return false;
        }
        return Math.abs(ChronoUnit.DAYS.between(fechaExistente, candFecha)) <= 3;
    }

    private String normalizeKey(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    private void registrarMovimientosComputo(ResponsivaComputo r) {
        if (r == null || r.getEquipos() == null) return;
        for (EquipoItem item : r.getEquipos()) {
            boolean yaTuvoMovimientos = false;
            if (item.getNumeroSerie() != null && !item.getNumeroSerie().isBlank()) {
                yaTuvoMovimientos = !movimientoRepo
                        .findByNumeroSerieIgnoreCaseOrderByFechaMovimientoDescIdDesc(item.getNumeroSerie().trim())
                        .isEmpty();
            }
            String tipoMov = yaTuvoMovimientos ? "REASIGNACION" : "ASIGNACION";
            MovimientoActivo mov = MovimientoActivo.builder()
                    .categoriaActivo("COMPUTO")
                    .tipoMovimiento(tipoMov)
                    .estadoResultante("ASIGNADO")
                    .folioResponsivaId(r.getId())
                    .equipoItemId(item.getId())
                    .tipoEquipo(item.getTipo())
                    .marca(item.getMarca())
                    .modelo(item.getModelo())
                    .numeroSerie(item.getNumeroSerie())
                    .hostname(item.getHostname())
                    .numeroEmpleado(r.getNumeroEmpleado())
                    .nombreColaborador(r.getNombreUsuario())
                    .departamento(r.getDepartamento())
                    .ubicacion(r.getUbicacion())
                    .motivo(yaTuvoMovimientos ? "Reasignación de activo" : "Asignación inicial mediante responsiva")
                    .realizadoPor(r.getEntregaSistemas() != null && !r.getEntregaSistemas().isBlank() ? r.getEntregaSistemas() : "Sistemas")
                    .detalle(item.getDetalles())
                    .build();
            movimientoRepo.save(mov);
        }
    }

    private void registrarMovimientoMovil(ResponsivaMovil m) {
        if (m == null) return;
        boolean yaTuvoMovimientos = false;
        if (m.getSerie() != null && !m.getSerie().isBlank()) {
            yaTuvoMovimientos = !movimientoRepo
                    .findByNumeroSerieIgnoreCaseOrderByFechaMovimientoDescIdDesc(m.getSerie().trim())
                    .isEmpty();
        } else if (m.getImei() != null && !m.getImei().isBlank()) {
            yaTuvoMovimientos = !movimientoRepo
                    .findByImeiIgnoreCaseOrderByFechaMovimientoDescIdDesc(m.getImei().trim())
                    .isEmpty();
        }
        String tipoMov = yaTuvoMovimientos ? "REASIGNACION" : "ASIGNACION";
        MovimientoActivo mov = MovimientoActivo.builder()
                .categoriaActivo("MOVIL")
                .tipoMovimiento(tipoMov)
                .estadoResultante("ASIGNADO")
                .folioResponsivaId(m.getId())
                .movilId(m.getId())
                .tipoEquipo("Teléfono Móvil")
                .marca(m.getMarca())
                .modelo(m.getModelo())
                .numeroSerie(m.getSerie())
                .imei(m.getImei())
                .numeroTelefono(m.getNumeroTelefono())
                .numeroEmpleado(m.getNumeroEmpleado())
                .nombreColaborador(m.getNombreEmpleado())
                .departamento(m.getDepartamento())
                .motivo(yaTuvoMovimientos ? "Reasignación de equipo móvil" : "Asignación inicial de telefonía móvil")
                .realizadoPor("Sistemas")
                .detalle(m.getPlanAsignado())
                .build();
        movimientoRepo.save(mov);
    }

    // ==================== EQUIPO DE CÓMPUTO ====================

    @GetMapping("/computo")
    public List<ResponsivaComputo> listarComputo() {
        return computoRepo.findAllByOrderByCreadoEnDesc();
    }

    @PostMapping("/computo")
    public ResponseEntity<?> guardarComputo(@RequestBody ResponsivaComputoDto dto) {
        ResponsivaComputo entity = toEntity(dto);
        String motivoDuplicado = buscarMotivoDuplicado(entity);
        if (motivoDuplicado != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", motivoDuplicado));
        }
        return ResponseEntity.ok(computoRepo.save(entity));
    }

    @PostMapping("/computo/masiva")
    public List<ResponsivaComputo> guardarComputoMasiva(@RequestBody List<ResponsivaComputoDto> lote) {
        List<ResponsivaComputo> entities = lote.stream().map(this::toEntity).toList();
        return computoRepo.saveAll(entities);
    }

    @PostMapping(value = "/computo/pdf")
    public ResponseEntity<?> crearYDescargarPdfComputo(@RequestBody ResponsivaComputoDto dto) {
        ResponsivaComputo entity = toEntity(dto);
        String motivoDuplicado = buscarMotivoDuplicado(entity);
        if (motivoDuplicado != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("message", motivoDuplicado));
        }

        ResponsivaComputo guardada = computoRepo.save(entity);
        registrarMovimientosComputo(guardada);
        byte[] pdf = pdfService.generarPdfComputo(guardada);
        String filename = "Responsiva_Computo_" + sanitizeFilename(guardada.getNombreUsuario()) + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .header("Access-Control-Expose-Headers", "X-Responsiva-Id")
                .header("X-Responsiva-Id", guardada.getId() != null ? String.valueOf(guardada.getId()) : "")
                .body(pdf);
    }

    @PostMapping(value = "/computo/masiva/pdf")
    public ResponseEntity<?> crearYDescargarPdfMasiva(@RequestBody List<ResponsivaComputoDto> lote) {
        List<ResponsivaComputo> entities = new ArrayList<>();
        Set<String> seriesEnLote = new HashSet<>();

        for (ResponsivaComputoDto dto : lote) {
            ResponsivaComputo entity = toEntity(dto);
            String motivoDuplicado = buscarMotivoDuplicado(entity);
            if (motivoDuplicado != null) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of("message", "Error en lote (" + entity.getNombreUsuario() + "): " + motivoDuplicado));
            }
            if (entity.getEquipos() != null) {
                for (EquipoItem item : entity.getEquipos()) {
                    String s = normalizeKey(item.getNumeroSerie());
                    if (!s.isEmpty() && !seriesEnLote.add(s)) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(Map.of("message", "El número de serie '" + item.getNumeroSerie()
                                        + "' está asignado a más de un colaborador dentro del mismo lote."));
                    }
                }
            }
            entities.add(entity);
        }

        List<ResponsivaComputo> guardadas = computoRepo.saveAll(entities);
        guardadas.forEach(this::registrarMovimientosComputo);
        byte[] pdf = pdfService.generarPdfComputoLote(guardadas);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Responsivas_Masivas_ElNuevoMundo.pdf\"")
                .body(pdf);
    }

    @GetMapping(value = "/computo/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarPdfComputoPorId(@PathVariable Long id) {
        ResponsivaComputo r = computoRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Responsiva no encontrada: " + id));
        byte[] pdf = pdfService.generarPdfComputo(r);
        String filename = "Responsiva_Computo_" + sanitizeFilename(r.getNombreUsuario()) + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(pdf);
    }

    // ==================== LIBERACIÓN Y TRAZABILIDAD DE ACTIVOS ====================

    @PostMapping("/equipos/{equipoId}/liberar")
    public ResponseEntity<?> liberarEquipo(
            @PathVariable Long equipoId,
            @RequestBody(required = false) LiberarEquipoRequest req
    ) {
        List<ResponsivaComputo> todas = computoRepo.findAllByOrderByCreadoEnDesc();
        for (ResponsivaComputo r : todas) {
            if (r.getEquipos() == null) continue;
            for (EquipoItem item : r.getEquipos()) {
                if (Objects.equals(item.getId(), equipoId)) {
                    if (!estaAsignado(item)) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(Map.of("message", "Este equipo ya se encontraba liberado."));
                    }
                    item.setEstado("LIBERADO");
                    item.setFechaLiberacion(LocalDateTime.now());
                    String motivo = (req != null && req.getMotivo() != null && !req.getMotivo().isBlank())
                            ? req.getMotivo().trim()
                            : "Baja de colaborador / Devolución a Sistemas";
                    String liberadoPor = (req != null && req.getLiberadoPor() != null && !req.getLiberadoPor().isBlank())
                            ? req.getLiberadoPor().trim()
                            : "Sistemas";
                    String nuevoEstado = motivo.equalsIgnoreCase("Scrap")
                            ? "SCRAP"
                            : (motivo.equalsIgnoreCase("Mantenimiento") ? "MANTENIMIENTO" : "LIBERADO");
                    item.setEstado(nuevoEstado);
                    item.setFechaLiberacion(LocalDateTime.now());
                    item.setMotivoLiberacion(motivo);
                    item.setLiberadoPor(liberadoPor);
                    computoRepo.save(r);

                    String tipoMov = "SCRAP".equals(nuevoEstado)
                            ? "SCRAP"
                            : ("MANTENIMIENTO".equals(nuevoEstado) ? "MANTENIMIENTO" : "LIBERACION");
                    movimientoRepo.save(MovimientoActivo.builder()
                            .categoriaActivo("COMPUTO")
                            .tipoMovimiento(tipoMov)
                            .estadoResultante(nuevoEstado)
                            .folioResponsivaId(r.getId())
                            .equipoItemId(item.getId())
                            .tipoEquipo(item.getTipo())
                            .marca(item.getMarca())
                            .modelo(item.getModelo())
                            .numeroSerie(item.getNumeroSerie())
                            .hostname(item.getHostname())
                            .numeroEmpleado(r.getNumeroEmpleado())
                            .nombreColaborador(r.getNombreUsuario())
                            .departamento(r.getDepartamento())
                            .ubicacion(r.getUbicacion())
                            .motivo(motivo)
                            .realizadoPor(liberadoPor)
                            .detalle("Desasignado de " + r.getNombreUsuario() + " (" + motivo + ")")
                            .build());

                    return ResponseEntity.ok(Map.of(
                            "message", "Equipo liberado correctamente y disponible para reasignación.",
                            "equipoId", item.getId(),
                            "numeroSerie", item.getNumeroSerie() != null ? item.getNumeroSerie() : "",
                            "estado", item.getEstado()
                    ));
                }
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "No se encontró el equipo especificado."));
    }

    @PostMapping("/moviles/{movilId}/liberar")
    public ResponseEntity<?> liberarMovil(
            @PathVariable Long movilId,
            @RequestBody(required = false) LiberarEquipoRequest req
    ) {
        Optional<ResponsivaMovil> optMovil = movilRepo.findById(movilId);
        if (optMovil.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No se encontró la responsiva móvil solicitada."));
        }

        ResponsivaMovil movil = optMovil.get();
        if (!estaAsignadoMovil(movil)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Este equipo móvil ya se encontraba liberado."));
        }

        movil.setEstado("LIBERADO");
        movil.setFechaLiberacion(LocalDateTime.now());
        String motivo = (req != null && req.getMotivo() != null && !req.getMotivo().isBlank())
                ? req.getMotivo().trim()
                : "Baja de colaborador / Devolución a Sistemas";
        String liberadoPor = (req != null && req.getLiberadoPor() != null && !req.getLiberadoPor().isBlank())
                ? req.getLiberadoPor().trim()
                : "Sistemas";
        String nuevoEstado = motivo.equalsIgnoreCase("Scrap")
                ? "SCRAP"
                : (motivo.equalsIgnoreCase("Mantenimiento") ? "MANTENIMIENTO" : "LIBERADO");
        movil.setEstado(nuevoEstado);
        movil.setFechaLiberacion(LocalDateTime.now());
        movil.setMotivoLiberacion(motivo);
        movil.setLiberadoPor(liberadoPor);
        movilRepo.save(movil);

        String tipoMov = "SCRAP".equals(nuevoEstado)
                ? "SCRAP"
                : ("MANTENIMIENTO".equals(nuevoEstado) ? "MANTENIMIENTO" : "LIBERACION");
        movimientoRepo.save(MovimientoActivo.builder()
                .categoriaActivo("MOVIL")
                .tipoMovimiento(tipoMov)
                .estadoResultante(nuevoEstado)
                .folioResponsivaId(movil.getId())
                .movilId(movil.getId())
                .tipoEquipo("Teléfono Móvil")
                .marca(movil.getMarca())
                .modelo(movil.getModelo())
                .numeroSerie(movil.getSerie())
                .imei(movil.getImei())
                .numeroTelefono(movil.getNumeroTelefono())
                .numeroEmpleado(movil.getNumeroEmpleado())
                .nombreColaborador(movil.getNombreEmpleado())
                .departamento(movil.getDepartamento())
                .motivo(motivo)
                .realizadoPor(liberadoPor)
                .detalle("Desasignado de " + movil.getNombreEmpleado() + " (" + motivo + ")")
                .build());

        return ResponseEntity.ok(Map.of(
                "message", "Equipo móvil liberado correctamente y disponible para reasignación.",
                "movilId", movil.getId(),
                "imei", movil.getImei() != null ? movil.getImei() : "",
                "serie", movil.getSerie() != null ? movil.getSerie() : "",
                "estado", movil.getEstado()
        ));
    }

    @PostMapping("/equipos/{equipoId}/estado")
    public ResponseEntity<?> cambiarEstadoEquipo(
            @PathVariable Long equipoId,
            @RequestBody CambiarEstadoActivoRequest req
    ) {
        if (req == null || req.getNuevoEstado() == null || req.getNuevoEstado().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Debes indicar el nuevo estado."));
        }
        String nuevoEstado = req.getNuevoEstado().trim().toUpperCase();
        if (!List.of("LIBERADO", "MANTENIMIENTO", "SCRAP").contains(nuevoEstado)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Estado no válido. Usa LIBERADO, MANTENIMIENTO o SCRAP."));
        }

        List<ResponsivaComputo> todas = computoRepo.findAllByOrderByCreadoEnDesc();
        for (ResponsivaComputo r : todas) {
            if (r.getEquipos() == null) continue;
            for (EquipoItem item : r.getEquipos()) {
                if (Objects.equals(item.getId(), equipoId)) {
                    String estadoAnterior = item.getEstado() != null ? item.getEstado().trim().toUpperCase() : "ASIGNADO";
                    String motivo = (req.getMotivo() != null && !req.getMotivo().isBlank())
                            ? req.getMotivo().trim()
                            : ("SCRAP".equals(nuevoEstado) ? "Scrap" : ("MANTENIMIENTO".equals(nuevoEstado) ? "Mantenimiento" : "Disponible / Liberado"));
                    String realizadoPor = (req.getRealizadoPor() != null && !req.getRealizadoPor().isBlank())
                            ? req.getRealizadoPor().trim()
                            : "Sistemas";

                    item.setEstado(nuevoEstado);
                    item.setFechaLiberacion(LocalDateTime.now());
                    item.setMotivoLiberacion(motivo);
                    item.setLiberadoPor(realizadoPor);
                    computoRepo.save(r);

                    String tipoMov = "SCRAP".equals(nuevoEstado)
                            ? "SCRAP"
                            : ("MANTENIMIENTO".equals(nuevoEstado) ? "MANTENIMIENTO" : "LIBERACION");

                    boolean veniaAsignado = "ASIGNADO".equalsIgnoreCase(estadoAnterior);
                    String colaboradorMov = veniaAsignado ? r.getNombreUsuario() : "Stock TI (Sistemas)";
                    String numEmpMov = veniaAsignado ? r.getNumeroEmpleado() : null;
                    String deptoMov = veniaAsignado ? r.getDepartamento() : "Sistemas";
                    String detalleMov = veniaAsignado
                            ? "Desasignado de " + r.getNombreUsuario() + " y movido a " + nuevoEstado + " (" + motivo + ")"
                            : "Movimiento interno en TI de " + estadoAnterior + " a " + nuevoEstado + " (" + motivo + ")";

                    movimientoRepo.save(MovimientoActivo.builder()
                            .categoriaActivo("COMPUTO")
                            .tipoMovimiento(tipoMov)
                            .estadoResultante(nuevoEstado)
                            .folioResponsivaId(r.getId())
                            .equipoItemId(item.getId())
                            .tipoEquipo(item.getTipo())
                            .marca(item.getMarca())
                            .modelo(item.getModelo())
                            .numeroSerie(item.getNumeroSerie())
                            .hostname(item.getHostname())
                            .numeroEmpleado(numEmpMov)
                            .nombreColaborador(colaboradorMov)
                            .departamento(deptoMov)
                            .ubicacion(r.getUbicacion())
                            .motivo(motivo)
                            .realizadoPor(realizadoPor)
                            .detalle(detalleMov)
                            .build());

                    return ResponseEntity.ok(Map.of(
                            "message", "Estatus actualizado a " + nuevoEstado,
                            "equipoId", item.getId(),
                            "estado", item.getEstado()
                    ));
                }
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "No se encontró el equipo especificado."));
    }

    @PostMapping("/moviles/{movilId}/estado")
    public ResponseEntity<?> cambiarEstadoMovil(
            @PathVariable Long movilId,
            @RequestBody CambiarEstadoActivoRequest req
    ) {
        if (req == null || req.getNuevoEstado() == null || req.getNuevoEstado().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Debes indicar el nuevo estado."));
        }
        String nuevoEstado = req.getNuevoEstado().trim().toUpperCase();
        if (!List.of("LIBERADO", "MANTENIMIENTO", "SCRAP").contains(nuevoEstado)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Estado no válido. Usa LIBERADO, MANTENIMIENTO o SCRAP."));
        }

        Optional<ResponsivaMovil> optMovil = movilRepo.findById(movilId);
        if (optMovil.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No se encontró el equipo móvil especificado."));
        }

        ResponsivaMovil movil = optMovil.get();
        String estadoAnterior = movil.getEstado() != null ? movil.getEstado().trim().toUpperCase() : "ASIGNADO";
        String motivo = (req.getMotivo() != null && !req.getMotivo().isBlank())
                ? req.getMotivo().trim()
                : ("SCRAP".equals(nuevoEstado) ? "Scrap" : ("MANTENIMIENTO".equals(nuevoEstado) ? "Mantenimiento" : "Disponible / Liberado"));
        String realizadoPor = (req.getRealizadoPor() != null && !req.getRealizadoPor().isBlank())
                ? req.getRealizadoPor().trim()
                : "Sistemas";

        movil.setEstado(nuevoEstado);
        movil.setFechaLiberacion(LocalDateTime.now());
        movil.setMotivoLiberacion(motivo);
        movil.setLiberadoPor(realizadoPor);
        movilRepo.save(movil);

        String tipoMov = "SCRAP".equals(nuevoEstado)
                ? "SCRAP"
                : ("MANTENIMIENTO".equals(nuevoEstado) ? "MANTENIMIENTO" : "LIBERACION");

        boolean veniaAsignado = "ASIGNADO".equalsIgnoreCase(estadoAnterior);
        String colaboradorMov = veniaAsignado ? movil.getNombreEmpleado() : "Stock TI (Sistemas)";
        String numEmpMov = veniaAsignado ? movil.getNumeroEmpleado() : null;
        String deptoMov = veniaAsignado ? movil.getDepartamento() : "Sistemas";
        String detalleMov = veniaAsignado
                ? "Desasignado de " + movil.getNombreEmpleado() + " y movido a " + nuevoEstado + " (" + motivo + ")"
                : "Movimiento interno en TI de " + estadoAnterior + " a " + nuevoEstado + " (" + motivo + ")";

        movimientoRepo.save(MovimientoActivo.builder()
                .categoriaActivo("MOVIL")
                .tipoMovimiento(tipoMov)
                .estadoResultante(nuevoEstado)
                .folioResponsivaId(movil.getId())
                .movilId(movil.getId())
                .tipoEquipo("Teléfono Móvil")
                .marca(movil.getMarca())
                .modelo(movil.getModelo())
                .numeroSerie(movil.getSerie())
                .imei(movil.getImei())
                .numeroTelefono(movil.getNumeroTelefono())
                .numeroEmpleado(numEmpMov)
                .nombreColaborador(colaboradorMov)
                .departamento(deptoMov)
                .motivo(motivo)
                .realizadoPor(realizadoPor)
                .detalle(detalleMov)
                .build());

        return ResponseEntity.ok(Map.of(
                "message", "Estatus móvil actualizado a " + nuevoEstado,
                "movilId", movil.getId(),
                "estado", movil.getEstado()
        ));
    }

    // ==================== TELEFONÍA MÓVIL ====================

    @GetMapping("/movil")
    public List<ResponsivaMovil> listarMovil() {
        return movilRepo.findAllByOrderByCreadoEnDesc();
    }

    @PostMapping("/movil")
    public ResponseEntity<?> guardarMovil(@RequestBody ResponsivaMovil movil) {
        String motivoDuplicado = normalizarMovilAntesDeGuardar(movil);
        if (motivoDuplicado != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", motivoDuplicado));
        }
        return ResponseEntity.ok(movilRepo.save(movil));
    }

    @PostMapping(value = "/movil/pdf")
    public ResponseEntity<?> crearYDescargarPdfMovil(@RequestBody ResponsivaMovil movil) {
        String motivoDuplicado = normalizarMovilAntesDeGuardar(movil);
        if (motivoDuplicado != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("message", motivoDuplicado));
        }

        ResponsivaMovil guardada = movilRepo.save(movil);
        registrarMovimientoMovil(guardada);
        byte[] pdf = pdfService.generarPdfMovil(guardada);
        String filename = "Responsiva_Movil_" + sanitizeFilename(guardada.getNombreEmpleado()) + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(pdf);
    }

    @GetMapping(value = "/movil/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarPdfMovilPorId(@PathVariable Long id) {
        ResponsivaMovil m = movilRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Responsiva móvil no encontrada: " + id));
        byte[] pdf = pdfService.generarPdfMovil(m);
        String filename = "Responsiva_Movil_" + sanitizeFilename(m.getNombreEmpleado()) + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(pdf);
    }

    private String sanitizeFilename(String input) {
        if (input == null || input.isBlank()) return "Usuario";
        return input.trim().replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    @GetMapping("/movimientos")
    public List<MovimientoActivo> consultarMovimientosActivo(
            @RequestParam(required = false) String serie,
            @RequestParam(required = false) String imei,
            @RequestParam(required = false) Long equipoId,
            @RequestParam(required = false) Long movilId
    ) {
        if (serie != null && !serie.isBlank()) {
            return movimientoRepo.findByNumeroSerieIgnoreCaseOrderByFechaMovimientoDescIdDesc(serie.trim());
        }
        if (imei != null && !imei.isBlank()) {
            return movimientoRepo.findByImeiIgnoreCaseOrderByFechaMovimientoDescIdDesc(imei.trim());
        }
        if (equipoId != null) {
            return movimientoRepo.findByEquipoItemIdOrderByFechaMovimientoDescIdDesc(equipoId);
        }
        if (movilId != null) {
            return movimientoRepo.findByMovilIdOrderByFechaMovimientoDescIdDesc(movilId);
        }
        return movimientoRepo.findAllByOrderByFechaMovimientoDescIdDesc();
    }
}