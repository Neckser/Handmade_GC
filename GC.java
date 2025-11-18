import java.util.Map;
import java.util.TreeMap;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Set;
import java.util.Stack;

public class GC {

    final int[] memory;

    Map<Integer, Integer> objects = new TreeMap<>();

    public GC(int[] memory) {
        this.memory = memory;
    }

    public int allocate(int size, int[] roots, int numRoots) {
        if (size <= 0) {
            throw new IllegalArgumentException("Incorrect size");
        } else if (size > memory.length) {
            throw new OutOfMemoryError("Object size > memory size");
        } else {
            int pos = search(size);
            if (pos != -1) {
                objects.put(pos, size);
                return pos;
            }
            gc(roots, numRoots);
            pos = search(size);
            if (pos != -1) {
                objects.put(pos, size);
                return pos;
            }
        }
        throw new OutOfMemoryError("No enough memory");
    }

    private int search(int need) {
        int ind = 0;
        for (var e : objects.entrySet()) {
            if (e.getKey() - ind >= need) {
                return ind;
            }
            if (e.getKey() + e.getValue() > ind) {
                ind = e.getKey() + e.getValue();
            }
        }
        if (memory.length - ind >= need) {
            return ind;
        }
        return -1;
    }

    private void gc(int[] roots, int numRoots) {
        int next = 0;
        Set<Integer> marked = new HashSet<>();
        Stack<Integer> stack = new Stack<>();
        Map<Integer, Integer> relocation = new HashMap<>();
        Map<Integer, Integer> compacted = new TreeMap<>();
        for (int i = 0; i < numRoots; i++) {
            if (objects.containsKey(roots[i])) {
                stack.push(roots[i]);
            }
        }

        while (!stack.isEmpty()) {
            int s = stack.pop();
            if (!marked.add(s)) {
                continue;
            }
            for (int j = 1; j < objects.get(s); j++) {
                if (objects.containsKey(memory[s + j])) {
                    stack.push(memory[s + j]);
                }
            }
        }
        for (var x: objects.entrySet()) {
            if (!marked.contains(x.getKey())) {
                continue;
            }
            relocation.put(x.getKey(), next);
            compacted.put(next, x.getValue());
            if (next != x.getKey()) {
                for (int k = 0; k < x.getValue(); k++) {
                    memory[next + k] = memory[x.getKey() + k];
                }
            }
            next += x.getValue();
        }
        for (var x: compacted.entrySet()) {
            for (int j = 1; j < x.getValue(); j++) {
                if (relocation.get(memory[x.getKey() + j]) != null) {
                    memory[x.getKey() + j] = relocation.get(memory[x.getKey() + j]);
                }
            }
        }
        for (int i = 0; i < numRoots; i++) {
            if (relocation.get(roots[i]) != null) {
                roots[i] = relocation.get(roots[i]);
            }
        }
        objects = compacted;
    }
}
