package semantic;

import java.math.BigDecimal;
import java.math.MathContext;

import ast.Leaf;
import ast.Node;
import ast.Operation;
import ast.UnaryOp;
import lexer.actions.AS_CHECK_DF;
import model.SymbolTableEntry;

public class StaticEvaluator {

    // Flag que indica si el último evaluate() falló por rango (true) o por no ser computable (false)
    private static boolean outOfRange = false;

    public static boolean wasOutOfRange() {
        return outOfRange;
    }

    /**
     * Evaluador estatico para las variables de tipo "COMPTIME" 
     * Chequea de manera recursiva los nodo nodo de expresión del AST.
     * Retorna un numero (Integer o BigDecimal) si la expresión es computable en compilación,
     * o null si no se puede determinar estáticamente o si hay incompatibilidad/error.
     */
    public static Number evaluate(Node node) {
        outOfRange = false;
        return evaluateNode(node);
    }

    private static Number evaluateNode(Node node) {
        if (node == null) return null;

        // 1. Chequeo de tipo no nulo y no ERROR
        String nodeType = node.getType();
        if (nodeType == null || DataType.of(nodeType) == DataType.ERROR) {
            return null;
        }

        Number result = null;

        // Caso A: Nodo Hoja (Constante literal o Variable COMPTIME)
        if (node instanceof Leaf) {
            result = evaluateLeaf((Leaf) node);
        }

        // Caso B: Operación Unaria (ej: '-' unario)
        if (node instanceof UnaryOp) {
            result = evaluateUnary((UnaryOp) node);
        }

        // Caso C: Operación Binaria (+, -, *, /)
        if (node instanceof Operation) {
            result = evaluateBinary((Operation) node);
        }

        if (result == null) {
            return null; // Error sintáctico, división por cero o no computable
        }

        // 2. CHEQUEO DE RANGO CENTRALIZADO AQUÍ
        if (!isInRange(result, nodeType)) {
            outOfRange = true;
            return null; // Fuera de rango permitido para ese tipo de dato
        }
        return result;
    }

    // =========================================================================
    // EVALUACIÓN DE HOJAS (CONSTANTES Y VARIABLES COMPTIME)
    // =========================================================================
    private static Number evaluateLeaf(Leaf leaf) {
        SymbolTableEntry entry = leaf.getEntry();
        if (entry == null) return null;

        String type = leaf.getType();

        // 1. Si es una variable COMPTIME que ya tiene un valor numérico calculado previamente
        if ("COMPTIME".equals(entry.getUse()) && entry.getValue() != null) {
            Object val = entry.getValue();
            if (val instanceof Number) return (Number) val;
            return parseLiteral(val.toString(), type);
        }

        // 2. Si es una constante literal (ej: "5$us", "3.14")
        return parseLiteral(leaf.getLexeme(), type);
    }

    private static Number parseLiteral(String lexeme, String type) {
        if (lexeme == null || type == null) return null;
        try {
            if ("USHORTINT".equals(type)) {
                String clean = lexeme.replace("$us", "").trim();
                return Integer.parseInt(clean);
            } else if ("DOUBLEF".equals(type)) {
                String clean = lexeme.replace('d', 'e').replace('D', 'E').trim();
                return new BigDecimal(clean);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }

    // =========================================================================
    // EVALUACIÓN DE OPERACIONES BINARIAS (+, -, *, /)
    // =========================================================================
    private static Number evaluateBinary(Operation op) {
        Node leftNode = op.getLeft();
        Node rightNode = op.getRight();

        if (leftNode == null || rightNode == null) return null;

        // Regla: Ambos operandos deben tener tipo válido y ser exactamente del MISMO tipo
        String leftType = leftNode.getType();
        String rightType = rightNode.getType();

        if (leftType == null || rightType == null) return null;
        if ("ERROR".equalsIgnoreCase(leftType) || "ERROR".equalsIgnoreCase(rightType)) return null;
        if (!leftType.equals(rightType)) {
            return null; // Tipos incompatibles / heterogéneos
        }

        // Evaluamos estáticamente ambos hijos
        Number leftVal = evaluateNode(leftNode);
        Number rightVal = evaluateNode(rightNode);

        if (leftVal == null || rightVal == null) {
            return null; // Algún operando no se pudo determinar en compilación
        }

        String operator = op.getLexeme();

        // Cálculo para enteros (USHORTINT)
        if ("USHORTINT".equals(leftType)) {
            int a = leftVal.intValue();
            int b = rightVal.intValue();

            switch (operator) {
                case "+": return a + b;
                case "-": return a - b;
                case "*": return a * b;
                case "/": 
                    if (b == 0) return null; // Error: división por cero
                    return a / b;
                default: return null;
            }
        }

        // Cálculo para reales (DOUBLEF)
        if ("DOUBLEF".equals(leftType)) {
            BigDecimal a = (leftVal instanceof BigDecimal) ? (BigDecimal) leftVal : new BigDecimal(leftVal.toString());
            BigDecimal b = (rightVal instanceof BigDecimal) ? (BigDecimal) rightVal : new BigDecimal(rightVal.toString());

            switch (operator) {
                case "+": return a.add(b);
                case "-": return a.subtract(b);
                case "*": return a.multiply(b);
                case "/": 
                    if (b.compareTo(BigDecimal.ZERO) == 0) return null; // Error: división por cero
                    return a.divide(b, MathContext.DECIMAL64);
                default: return null;
            }
        }

        return null;
    }

    // =========================================================================
    // EVALUACIÓN DE OPERACIONES UNARIAS (- unario)
    // =========================================================================
    private static Number evaluateUnary(UnaryOp uop) {
        Node child = uop.getChild();
        if (child == null) return null;

        Number val = evaluateNode(child);
        if (val == null) return null;

        if ("-".equals(uop.getLexeme())) {
            if ("USHORTINT".equals(child.getType())) {
                return null;
            } else if ("DOUBLEF".equals(child.getType())) {
                BigDecimal bd = (val instanceof BigDecimal) ? (BigDecimal) val : new BigDecimal(val.toString());
                return bd.negate();
            }
        }
        return val;
    }
    // =========================================================================
    // EVALUACIÓN RANGO
    // =========================================================================
    
    private static boolean isInRange(Number value, String type) {
        if ("USHORTINT".equals(type)) {
            int val = value.intValue();
            return val >= 0 && val <= 255;
        }

        if ("DOUBLEF".equals(type)) {
            BigDecimal bd = (value instanceof BigDecimal) ? (BigDecimal) value : new BigDecimal(value.toString());
            return AS_CHECK_DF.esValido(bd);
        }

        return true;
    }
}