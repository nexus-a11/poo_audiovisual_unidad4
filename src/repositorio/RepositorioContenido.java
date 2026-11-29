package repositorio;

/** Repositorio completo: quien solo necesita leer o solo guardar puede pedir la interfaz más pequeña. */
public interface RepositorioContenido extends LectorContenido, EscritorContenido {
}
