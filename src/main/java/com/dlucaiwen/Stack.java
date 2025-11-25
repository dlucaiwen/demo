package com.dlucaiwen;

import java.util.ArrayList;
import java.util.TreeMap;

public class Stack {
    ArrayList<Integer> list = new ArrayList<>();
    TreeMap<Integer, Integer> map = new TreeMap<>();

    public boolean empty() {
        return list.isEmpty();
    }

    public int size() {
        return list.size();
    }

    public void push(int x) {
        list.add(x);
        map.put(x, map.getOrDefault(x, 0) + 1);
    }

    public void pop() {
        if (list.isEmpty()) return;
        int x = list.get(list.size() - 1);
        list.remove(list.size() - 1);
        map.put(x, map.get(x) - 1);
        if (map.get(x) == 0) {
            map.remove(x);
        }
    }

    public int top() {
        if (list.isEmpty()) return -1;
        return list.get(list.size() - 1);
    }

    public int getMin() {
        if (list.isEmpty()) return -1;
        return map.firstKey();
    }
}
