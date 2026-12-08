public class RoboOfensivo extends Robo {

    public RoboOfensivo(int codigo, String nome, int ataque, int defesa) throws Exception {
        super(codigo, nome, ataque, defesa);
    }

    public RoboOfensivo(int codigo, String nome, int ataque, int defesa, int energia, int vitorias, int derrotas, int empates, int pontos) throws Exception {
        super(codigo, nome, ataque, defesa, energia, vitorias, derrotas, empates, pontos);
    }

    @Override
    public int getAtaqueEfetivo() {
        return getAtaque() + 5;   // só no cálculo, o atributo continua igual
    }

    @Override
    public String getTipo() {
        return "Ofensivo";
    }
}
