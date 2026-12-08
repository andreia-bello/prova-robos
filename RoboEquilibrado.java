public class RoboEquilibrado extends Robo {

    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa) throws Exception {
        super(codigo, nome, ataque, defesa);
    }

    public RoboEquilibrado(int codigo, String nome, int ataque, int defesa, int energia, int vitorias, int derrotas, int empates, int pontos) throws Exception {
        super(codigo, nome, ataque, defesa, energia, vitorias, derrotas, empates, pontos);
    }


    @Override
    public String getTipo() {
        return "Equilibrado";
    }
}
