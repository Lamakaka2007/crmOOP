package az.avtoservis.model;

/** Biznes qaydası pozulanda atılır. Mətni istifadəçiyə olduğu kimi göstərilir. */
public class RuleException extends RuntimeException {
    public RuleException(String message) {
        super(message);
    }
}
