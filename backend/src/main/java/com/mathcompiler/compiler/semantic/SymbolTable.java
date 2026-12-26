package com.mathcompiler.compiler.semantic;

import com.mathcompiler.compiler.NumberFormatter;
import com.mathcompiler.model.SymbolEntry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tracks declared MathScript variables, their types, values, and usage metadata.
 */
public class SymbolTable {

    private static final class MutableSymbol {
        final String name;
        final String type;
        Double value;
        final int declaredLine;
        boolean initialized;
        boolean used;

        MutableSymbol(String name, String type, Double value, int declaredLine, boolean initialized) {
            this.name = name;
            this.type = type;
            this.value = value;
            this.declaredLine = declaredLine;
            this.initialized = initialized;
            this.used = false;
        }

        SymbolEntry toEntry() {
            String formatted = (value != null) ? NumberFormatter.format(value) : "undefined";
            return new SymbolEntry(name, type, formatted, declaredLine, initialized, used);
        }
    }

    private final Map<String, MutableSymbol> symbols = new LinkedHashMap<>();

    public boolean contains(String name) {
        return symbols.containsKey(name);
    }

    public void declare(String name, Double value, int line) {
        symbols.put(name, new MutableSymbol(name, "NUMBER", value, line, value != null));
    }

    public void update(String name, Double value) {
        MutableSymbol sym = symbols.get(name);
        if (sym != null) {
            sym.value = value;
            sym.initialized = (value != null);
        }
    }

    public Double getValue(String name) {
        MutableSymbol sym = symbols.get(name);
        return sym != null ? sym.value : null;
    }

    public void markUsed(String name) {
        MutableSymbol sym = symbols.get(name);
        if (sym != null) {
            sym.used = true;
        }
    }

    public List<SymbolEntry> snapshot() {
        List<SymbolEntry> list = new ArrayList<>(symbols.size());
        for (MutableSymbol sym : symbols.values()) {
            list.add(sym.toEntry());
        }
        return list;
    }
}
