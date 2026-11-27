package locadora.modelo;

/** Modelos de motocicletas. */
public enum ModeloMotocicleta {
    CG_125("CG 125"), CBR_500("CBR 500"), XRE_300("XRE 300"), FAZER_250("Fazer 250");

    private final String nome;

    ModeloMotocicleta(String nome) {
        this.nome = nome;
    }

    @Override
    public String toString() {
        return nome;
    }
}
