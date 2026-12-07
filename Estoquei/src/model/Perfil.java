package model;

/** Tipos de usuário da tela de login. */
public enum Perfil {
    GERENTE("Gerente"),
    FUNCIONARIO("Funcionário"),
    CLIENTE("Cliente");

    private final String rotulo;

    Perfil(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
