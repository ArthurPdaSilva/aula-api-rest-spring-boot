package br.edu.ifpb.glassshop.exception;

// Lançada quando o recurso pedido não existe (vira 404).
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
