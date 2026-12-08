public class StringSET {
    private final TrieST<Boolean> trie;

    public StringSET() {
        trie = new TrieST<>();
    }

    public void add(String key) {
        if (key == null) throw new IllegalArgumentException("chave nula");
        if (!trie.contains(key)) trie.put(key, Boolean.TRUE);
    }

    public void delete(String key) {
        if (key == null) throw new IllegalArgumentException("chave nula");
        trie.delete(key);
    }

    public boolean contains(String key) {
        if (key == null) throw new IllegalArgumentException("chave nula");
        return trie.contains(key);
    }

    public boolean isEmpty() {
        return trie.isEmpty();
    }

    public int size() {
        return trie.size();
    }

    public StringSET union(StringSET other) {
        StringSET result = new StringSET();
        for (String s : this.trie.keys()) result.add(s);
        for (String s : other.trie.keys()) result.add(s);
        return result;
    }

    public StringSET intersection(StringSET other) {
        StringSET result = new StringSET();
        for (String s : this.trie.keys()) {
            if (other.contains(s)) result.add(s);
        }
        return result;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean primeiro = true;
        for (String s : trie.keys()) {
            if (!primeiro) sb.append(", ");
            sb.append(s);
            primeiro = false;
        }
        return sb.append("}").toString();
    }
}
