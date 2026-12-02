package com.cerience.reader.pdf;

import java.util.Hashtable;

/* JADX INFO: loaded from: classes.dex */
class NameToCharCode {
    private Hashtable<String, Integer> tab = new Hashtable<>();

    NameToCharCode() {
    }

    void add(String name, int c) {
        this.tab.put(name, new Integer(c));
    }

    int lookup(String name) {
        Integer i = this.tab.get(name);
        if (i == null) {
            return 0;
        }
        return i.intValue();
    }
}
