package br.edu.ifpb.glassshop.exception;

// Lançada quando uma regra de negócio é violada (vira 400).
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
