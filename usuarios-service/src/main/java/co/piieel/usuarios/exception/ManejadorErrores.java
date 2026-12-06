package co.piieel.usuarios.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** Convierte cualquier excepción del servicio en el mismo JSON de error. */
@RestControllerAdvice
public class ManejadorErrores {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorApi> validacion(MethodArgumentNotValidException ex, HttpServletRequest peticion) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> campos.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return responder(HttpStatus.BAD_REQUEST, "Hay datos por corregir", peticion, campos);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorApi> validacionLista(HandlerMethodValidationException ex, HttpServletRequest peticion) {
        String mensaje = ex.getAllErrors().isEmpty() ? "Hay datos por corregir"
                : ex.getAllErrors().getFirst().getDefaultMessage();
        return responder(HttpStatus.BAD_REQUEST, mensaje, peticion, Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorApi> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest peticion) {
        return responder(HttpStatus.BAD_REQUEST, "El cuerpo de la petición falta o tiene un valor no permitido",
                peticion, Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorApi> tipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest peticion) {
        return responder(HttpStatus.BAD_REQUEST, "Valor no válido para '" + ex.getName() + "'", peticion, Map.of());
    }

    @ExceptionHandler(DatosInvalidosException.class)
    public ResponseEntity<ErrorApi> datosInvalidos(DatosInvalidosException ex, HttpServletRequest peticion) {
        return responder(HttpStatus.BAD_REQUEST, ex.getMessage(), peticion, Map.of());
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorApi> credenciales(CredencialesInvalidasException ex, HttpServletRequest peticion) {
        return responder(HttpStatus.UNAUTHORIZED, ex.getMessage(), peticion, Map.of());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<ErrorApi> accesoDenegado(AccesoDenegadoException ex, HttpServletRequest peticion) {
        return responder(HttpStatus.FORBIDDEN, ex.getMessage(), peticion, Map.of());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorApi> noEncontrado(RecursoNoEncontradoException ex, HttpServletRequest peticion) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), peticion, Map.of());
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorApi> conflicto(ConflictoException ex, HttpServletRequest peticion) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), peticion, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorApi> integridad(DataIntegrityViolationException ex, HttpServletRequest peticion) {
        log.warn("Violación de integridad en {}: {}", peticion.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return responder(HttpStatus.CONFLICT, "El registro ya existe o está siendo usado por otro", peticion, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorApi> otros(Exception ex, HttpServletRequest peticion) {
        // Las excepciones propias de Spring MVC (ruta inexistente, método no permitido...) ya traen su código
        if (ex instanceof ErrorResponse error) {
            HttpStatusCode codigo = error.getStatusCode();
            String mensaje = switch (codigo.value()) {
                case 404 -> "La ruta no existe";
                case 405 -> "Método no permitido en esta ruta";
                case 413 -> "El archivo supera el tamaño permitido";
                case 415 -> "Tipo de contenido no soportado";
                default -> "Petición no válida";
            };
            return responder(codigo, mensaje, peticion, Map.of());
        }
        log.error("Error inesperado en {} {}", peticion.getMethod(), peticion.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado", peticion, Map.of());
    }

    private ResponseEntity<ErrorApi> responder(HttpStatusCode codigo, String mensaje, HttpServletRequest peticion,
                                               Map<String, String> campos) {
        HttpStatus estado = HttpStatus.resolve(codigo.value());
        String error = estado == null ? "Error" : estado.name();
        return ResponseEntity.status(codigo).body(
                new ErrorApi(LocalDateTime.now(), codigo.value(), error, mensaje, peticion.getRequestURI(), campos));
    }
}
