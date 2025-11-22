import java.util.Scanner;


class MyList<T> {
    private Object[] array;
    private int count;
    private static final int INITIAL_CAPACITY = 16;

    public MyList() {
        this.array = new Object[INITIAL_CAPACITY];
        this.count = 0;
    }

    public void add(T item) {
        if (count == array.length) {
            resize();
        }
        array[count] = item;
        count++;
    }

    public boolean remove(T item) {
        for (int i = 0; i < count; i++) {
            if (array[i].equals(item)) {
                for (int j = i; j < count - 1; j++) {
                    array[j] = array[j + 1];
                }
                array[count - 1] = null;
                count--;
                return true;
            }
        }
        return false;
    }

    public T get(int index) {
        if (index < 0 || index >= count) {
            throw new IndexOutOfBoundsException("Индекс " + index + " выходит за пределы размера. Текущий индекс: " + count);
        }
        return (T) array[index];
    }

    public int size() {
        return count;
    }

    private void resize() {
        int newCapacity = array.length * 2;
        Object[] newArray = new Object[newCapacity];
        System.arraycopy(array, 0, newArray, 0, count);
        array = newArray;
    }
}


class MyMap<K, V> {
    public static class Pair<K, V> {
        K key;
        V value;
        Pair(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private MyList<Pair<K, V>> list;

    public MyMap() {
        this.list = new MyList<>();
    }

    public void put(K key, V value) {
        for (int i = 0; i < list.size(); i++) {
            Pair<K, V> p = list.get(i);
            if (p.key.equals(key)) {
                p.value = value;
                return;
            }
        }
        list.add(new Pair<>(key, value));
    }

    public V get(K key) {
        for (int i = 0; i < list.size(); i++) {
            Pair<K, V> p = list.get(i);
            if (p.key.equals(key)) {
                return p.value;
            }
        }
        return null;
    }

    public boolean containsKey(K key) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    public void remove(K key) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).key.equals(key)) {
                list.remove(list.get(i));
                return;
            }
        }
    }

    public MyList<Pair<K, V>> getEntries() {
        return list;
    }
}

class TrieNode {
    MyMap<Character, TrieNode> children;
    boolean isWord;

    public TrieNode() {
        children = new MyMap<>();
        isWord = false;
    }
}

public class Trie {
    private TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    public void insert(String word) {
        if (word == null) {
            throw new IllegalArgumentException("Пустое слово не может быть добавлено");
        }
        TrieNode current = root;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (!current.children.containsKey(ch)) {
                current.children.put(ch, new TrieNode());
            }
            current = current.children.get(ch);
        }
        current.isWord = true;
    }

    public boolean contains(String word) {
        if (word == null) return false;
        TrieNode current = root;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (!current.children.containsKey(ch)) {
                return false;
            }
            current = current.children.get(ch);
        }
        return current.isWord;
    }

    public boolean startsWith(String prefix) {
        if (prefix == null) return false;
        TrieNode current = root;
        for (int i = 0; i < prefix.length(); i++) {
            char ch = prefix.charAt(i);
            if (!current.children.containsKey(ch)) {
                return false;
            }
            current = current.children.get(ch);
        }
        return true;
    }

    public MyList<String> getByPrefix(String prefix) {
        if (prefix == null) {
            return new MyList<>();
        }
        MyList<String> result = new MyList<>();
        TrieNode node = getNodeForPrefix(prefix);
        if (node == null) {
            return result;
        }
        collectWords(node, prefix, result);
        return result;
    }

    private TrieNode getNodeForPrefix(String prefix) {
        TrieNode current = root;
        for (int i = 0; i < prefix.length(); i++) {
            char ch = prefix.charAt(i);
            if (!current.children.containsKey(ch)) {
                return null;
            }
            current = current.children.get(ch);
        }
        return current;
    }

    private void collectWords(TrieNode node, String currentWord, MyList<String> result) {
        if (node.isWord) {
            result.add(currentWord);
        }

        MyList<MyMap.Pair<Character, TrieNode>> entries = node.children.getEntries();
        for (int i = 0; i < entries.size(); i++) {
            MyMap.Pair<Character, TrieNode> entry = entries.get(i);
            collectWords(entry.value, currentWord + entry.key, result);
        }
    }

    @Override
    public String toString() {
        MyList<String> all = getByPrefix("");
        StringBuilder sb = new StringBuilder();
        sb.append("Trie contents:\n");
        for (int i = 0; i < all.size(); i++) {
            sb.append("- ").append(all.get(i)).append("\n");
        }
        return sb.toString();
    }
}


class Main {
    public static void main(String[] args) {
        Trie trie = new Trie();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Меню ===");
            System.out.println("1. Добавить слово");
            System.out.println("2. Проверить, есть ли слово");
            System.out.println("3. Проверить, есть ли префикс");
            System.out.println("4. Получить все слова по префиксу");
            System.out.println("5. Вывести всё содержимое дерева");
            System.out.println("6. Выйти из программы");
            System.out.print("Выберите действие (введите цифру): ");

            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Пустой ввод. Попробуйте снова.");
                continue;
            }

            int choice = -1;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Некорректный ввод. Введите число от 1 до 6.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Введите слово для добавления: ");
                    String wordToInsert = scanner.nextLine().trim();
                    try {
                        trie.insert(wordToInsert);
                        System.out.println("Слово \"" + wordToInsert + "\" добавлено.");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                    break;

                case 2:
                    System.out.print("Введите слово для проверки: ");
                    String wordToCheck = scanner.nextLine().trim();
                    boolean exists = trie.contains(wordToCheck);
                    System.out.println("Слово \"" + wordToCheck + "\" " + (exists ? "существует." : "не существует."));
                    break;

                case 3:
                    System.out.print("Введите префикс для проверки: ");
                    String prefixToCheck = scanner.nextLine().trim();
                    boolean prefixExists = trie.startsWith(prefixToCheck);
                    System.out.println("Префикс \"" + prefixToCheck + "\" " + (prefixExists ? "существует." : "не существует."));
                    break;

                case 4:
                    System.out.print("Введите префикс для поиска слов: ");
                    String prefix = scanner.nextLine().trim();
                    MyList<String> words = trie.getByPrefix(prefix);
                    if (words.size() == 0) {
                        System.out.println("Нет слов с префиксом \"" + prefix + "\".");
                    } else {
                        System.out.println("Слова с префиксом \"" + prefix + "\":");
                        for (int i = 0; i < words.size(); i++) {
                            System.out.println("- " + words.get(i));
                        }
                    }
                    break;

                case 5:
                    System.out.println(trie);
                    break;

                case 6:
                    System.out.println("Выход из программы. До свидания!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Некорректный выбор. Введите число от 1 до 6.");
                    break;
            }
        }
    }
}
