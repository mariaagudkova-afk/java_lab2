package com.evaluator;

import com.evaluator.exception.ExpressionException;

import java.util.*;
import java.util.function.DoubleUnaryOperator;

/**
 * Рекурсивный синтаксический анализатор и вычислитель математических выражений.
 * Поддерживает числа, основные операции (+, -, *, /, ^), скобки, переменные и стандартные функции.
 */
public class ExpressionParser {

    private static final Set<String> SUPPORTED_FUNCTIONS = Set.of(
            "sin", "cos", "tan", "asin", "acos", "atan",
            "sqrt", "abs", "log", "ln", "exp", "ceil", "floor", "round"
    );

    private final Map<String, Double> variables = new HashMap<>();
    private final Map<String, DoubleUnaryOperator> unaryFunctions = new HashMap<>();

    private String expression;
    private int position;

    public ExpressionParser() {
        registerStandardFunctions();
    }

    private void registerStandardFunctions() {
        unaryFunctions.put("sin", Math::sin);
        unaryFunctions.put("cos", Math::cos);
        unaryFunctions.put("tan", Math::tan);
        unaryFunctions.put("asin", Math::asin);
        unaryFunctions.put("acos", Math::acos);
        unaryFunctions.put("atan", Math::atan);
        unaryFunctions.put("sqrt", Math::sqrt);
        unaryFunctions.put("abs", Math::abs);
        unaryFunctions.put("log", Math::log10);
        unaryFunctions.put("ln", Math::log);
        unaryFunctions.put("exp", Math::exp);
        unaryFunctions.put("ceil", Math::ceil);
        unaryFunctions.put("floor", Math::floor);
        unaryFunctions.put("round", Math::round);
    }

    /**
     * Вычисляет значение математического выражения.
     * @param input строка с выражением
     * @return результат вычисления
     * @throws ExpressionException при синтаксической ошибке или некорректных данных
     */
    public double evaluate(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new ExpressionException("Выражение не может быть пустым");
        }
        this.expression = input.replaceAll("\\s+", "");
        this.position = 0;

        double result = parseExpression();
        skipWhitespace();
        if (position < expression.length()) {
            throw new ExpressionException("Неожиданный символ: " + expression.charAt(position));
        }
        return result;
    }

    /**
     * Извлекает из выражения имена переменных, значения которых отсутствуют.
     */
    public Set<String> findMissingVariables(String input) {
        Set<String> found = new LinkedHashSet<>();
        String cleaned = input.replaceAll("\\s+", "");
        int i = 0;
        while (i < cleaned.length()) {
            char c = cleaned.charAt(i);
            if (Character.isLetter(c) || c == '_') {
                int start = i;
                while (i < cleaned.length() && (Character.isLetterOrDigit(cleaned.charAt(i)) || cleaned.charAt(i) == '_')) {
                    i++;
                }
                String name = cleaned.substring(start, i);
                if (!SUPPORTED_FUNCTIONS.contains(name) && !variables.containsKey(name)) {
                    found.add(name);
                }
                continue;
            }
            i++;
        }
        return found;
    }

    public void setVariable(String name, double value) {
        variables.put(name, value);
    }

    private double parseExpression() {
        double left = parseTerm();
        while (position < expression.length()) {
            char op = currentChar();
            if (op == '+' || op == '-') {
                position++;
                double right = parseTerm();
                left = (op == '+') ? left + right : left - right;
            } else {
                break;
            }
        }
        return left;
    }

    private double parseTerm() {
        double left = parsePower();
        while (position < expression.length()) {
            char op = currentChar();
            if (op == '*' || op == '/') {
                position++;
                double right = parsePower();
                if (op == '*') left *= right;
                else {
                    if (right == 0.0) throw new ExpressionException("Деление на ноль");
                    left /= right;
                }
            } else {
                break;
            }
        }
        return left;
    }

    private double parsePower() {
        double base = parseUnary();
        if (position < expression.length() && currentChar() == '^') {
            position++;
            double exponent = parseUnary();
            return Math.pow(base, exponent);
        }
        return base;
    }

    private double parseUnary() {
        char ch = currentChar();
        if (ch == '+') {
            position++;
            return parseUnary();
        }
        if (ch == '-') {
            position++;
            return -parseUnary();
        }
        return parsePrimary();
    }

    private double parsePrimary() {
        char ch = currentChar();

        if (ch == '(') {
            position++;
            double result = parseExpression();
            if (position >= expression.length() || currentChar() != ')') {
                throw new ExpressionException("Отсутствует закрывающая скобка");
            }
            position++;
            return result;
        }

        if (Character.isDigit(ch) || ch == '.') {
            return parseNumber();
        }

        if (Character.isLetter(ch) || ch == '_') {
            String name = parseIdentifier();
            if (unaryFunctions.containsKey(name)) {
                if (position < expression.length() && currentChar() == '(') {
                    position++;
                    double arg = parseExpression();
                    if (position >= expression.length() || currentChar() != ')') {
                        throw new ExpressionException("Отсутствует закрывающая скобка у функции " + name);
                    }
                    position++;
                    return unaryFunctions.get(name).applyAsDouble(arg);
                } else {
                    throw new ExpressionException("Функция " + name + " требует аргумент в скобках");
                }
            }
            if (variables.containsKey(name)) {
                return variables.get(name);
            }
            throw new ExpressionException("Неизвестная переменная или функция: " + name);
        }

        throw new ExpressionException("Недопустимый символ: " + ch);
    }

    private double parseNumber() {
        int start = position;
        while (position < expression.length() && (Character.isDigit(expression.charAt(position)) || expression.charAt(position) == '.')) {
            position++;
        }
        String numStr = expression.substring(start, position);
        if (numStr.equals(".")) {
            throw new ExpressionException("Некорректное число");
        }
        try {
            return Double.parseDouble(numStr);
        } catch (NumberFormatException e) {
            throw new ExpressionException("Некорректное число: " + numStr);
        }
    }

    private String parseIdentifier() {
        int start = position;
        while (position < expression.length() && (Character.isLetterOrDigit(expression.charAt(position)) || expression.charAt(position) == '_')) {
            position++;
        }
        return expression.substring(start, position);
    }

    private char currentChar() {
        if (position >= expression.length()) {
            throw new ExpressionException("Неожиданный конец выражения");
        }
        return expression.charAt(position);
    }

    private void skipWhitespace() {
        while (position < expression.length() && Character.isWhitespace(expression.charAt(position))) {
            position++;
        }
    }
}