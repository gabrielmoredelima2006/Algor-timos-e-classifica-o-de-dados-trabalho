public class TesteStringSET {

    static int total = 0;
    static int falhas = 0;

    static void verifica(String descricao, Object esperado, Object obtido) {
        total++;
        boolean ok = esperado.equals(obtido);
        if (!ok) falhas++;
        System.out.println((ok ? "[OK]    " : "[FALHA] ") + descricao
                + (ok ? "" : "  esperado=" + esperado + " obtido=" + obtido));
    }

    static StringSET conjunto(String... elementos) {
        StringSET s = new StringSET();
        for (String e : elementos) s.add(e);
        return s;
    }

    public static void main(String[] args) {
        System.out.println("== Conjunto vazio e inserção ==");
        StringSET a = new StringSET();
        verifica("novo conjunto isEmpty", true, a.isEmpty());
        verifica("novo conjunto size", 0, a.size());
        verifica("novo conjunto toString", "{}", a.toString());
        verifica("vazio não contém 'casa'", false, a.contains("casa"));

        a.add("casa");
        a.add("carro");
        a.add("cabo");
        a.add("rede");
        verifica("após 4 inserções size", 4, a.size());
        verifica("após inserções isEmpty", false, a.isEmpty());
        verifica("toString ordenado", "{cabo, carro, casa, rede}", a.toString());

        System.out.println("\n== Elementos repetidos ==");
        a.add("casa");
        a.add("rede");
        verifica("size após repetidos", 4, a.size());
        verifica("toString após repetidos", "{cabo, carro, casa, rede}", a.toString());

        System.out.println("\n== Prefixos e string vazia ==");
        StringSET p = conjunto("car", "carro", "carroça");
        verifica("prefixo 'car' presente", true, p.contains("car"));
        verifica("prefixo 'ca' ausente", false, p.contains("ca"));
        verifica("size com prefixos", 3, p.size());
        p.delete("carro");
        verifica("remover meio mantém 'car'", true, p.contains("car"));
        verifica("remover meio mantém 'carroça'", true, p.contains("carroça"));
        verifica("remover meio: 'carro' ausente", false, p.contains("carro"));
        StringSET v = new StringSET();
        v.add("");
        verifica("string vazia contida", true, v.contains(""));
        verifica("string vazia size", 1, v.size());

        System.out.println("\n== Consulta e remoção ==");
        verifica("contains 'carro'", true, a.contains("carro"));
        verifica("contains 'carr'", false, a.contains("carr"));
        verifica("contains 'carros'", false, a.contains("carros"));
        a.delete("carro");
        verifica("após delete 'carro' contains", false, a.contains("carro"));
        verifica("após delete 'carro' size", 3, a.size());
        verifica("após delete 'carro' toString", "{cabo, casa, rede}", a.toString());
        a.delete("inexistente");
        a.delete("car");
        verifica("delete inexistente mantém size", 3, a.size());
        verifica("delete inexistente mantém toString", "{cabo, casa, rede}", a.toString());
        a.delete("cabo");
        a.delete("casa");
        a.delete("rede");
        verifica("esvaziado isEmpty", true, a.isEmpty());
        verifica("esvaziado size", 0, a.size());
        a.delete("casa");
        verifica("delete em vazio sem erro", 0, a.size());
        a.add("nova");
        verifica("reinserção após esvaziar", "{nova}", a.toString());

        System.out.println("\n== União e interseção ==");
        StringSET x = conjunto("a", "b", "c", "d");
        StringSET y = conjunto("c", "d", "e", "f");
        StringSET u = x.union(y);
        StringSET i = x.intersection(y);
        verifica("união", "{a, b, c, d, e, f}", u.toString());
        verifica("união size", 6, u.size());
        verifica("interseção", "{c, d}", i.toString());
        verifica("interseção size", 2, i.size());
        verifica("x inalterado", "{a, b, c, d}", x.toString());
        verifica("x size inalterado", 4, x.size());
        verifica("y inalterado", "{c, d, e, f}", y.toString());
        verifica("y size inalterado", 4, y.size());

        System.out.println("\n== Resultados independentes dos operandos ==");
        u.add("z");
        i.delete("c");
        verifica("alterar união não afeta x", false, x.contains("z"));
        verifica("alterar união não afeta y", false, y.contains("z"));
        verifica("alterar interseção não afeta x", true, x.contains("c"));
        verifica("alterar interseção não afeta y", true, y.contains("c"));

        System.out.println("\n== Conjuntos vazios ==");
        StringSET vazio = new StringSET();
        StringSET m = conjunto("m", "n");
        verifica("união com vazio", "{m, n}", m.union(vazio).toString());
        verifica("união vazio com m", "{m, n}", vazio.union(m).toString());
        verifica("união vazio com vazio", "{}", vazio.union(new StringSET()).toString());
        verifica("interseção com vazio", "{}", m.intersection(vazio).toString());
        verifica("interseção vazio com m", "{}", vazio.intersection(m).toString());
        verifica("interseção vazio com vazio isEmpty", true, vazio.intersection(new StringSET()).isEmpty());
        verifica("m inalterado após vazios", "{m, n}", m.toString());
        verifica("vazio inalterado", true, vazio.isEmpty());

        System.out.println("\n== Sem elementos em comum ==");
        StringSET g1 = conjunto("alfa", "beta");
        StringSET g2 = conjunto("gama", "delta");
        verifica("união disjuntos", "{alfa, beta, delta, gama}", g1.union(g2).toString());
        verifica("interseção disjuntos", "{}", g1.intersection(g2).toString());
        verifica("interseção disjuntos isEmpty", true, g1.intersection(g2).isEmpty());
        verifica("g1 inalterado", "{alfa, beta}", g1.toString());
        verifica("g2 inalterado", "{delta, gama}", g2.toString());

        System.out.println("\n== Conjuntos idênticos e auto-operações ==");
        StringSET s1 = conjunto("x", "y");
        StringSET s2 = conjunto("y", "x");
        verifica("união de iguais", "{x, y}", s1.union(s2).toString());
        verifica("interseção de iguais", "{x, y}", s1.intersection(s2).toString());
        verifica("união consigo mesmo", "{x, y}", s1.union(s1).toString());
        verifica("interseção consigo mesmo", "{x, y}", s1.intersection(s1).toString());
        verifica("s1 inalterado", "{x, y}", s1.toString());

        System.out.println("\nResultado: " + (total - falhas) + "/" + total + " testes passaram.");
    }
}
