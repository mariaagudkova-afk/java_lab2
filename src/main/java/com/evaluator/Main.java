package com.evaluator;

import com.evaluator.exception.ExpressionException;

import java.util.Scanner;
import java.util.Set;

/**
 * Точка входа приложения. Запрашивает выражение, выявляет недостающие переменные,
 * запрашивает их значения у пользователя и выводит результат.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ExpressionParser parser = new ExpressionParser();

        System.out.print("Введите математическое выражение: ");
        String input = scanner.nextLine();

        try {
            Set<String> missing = parser.findMissingVariables(input);
            for (String var : missing) {
                System.out.printf("Введите значение переменной %s: ", var);
                double val = Double.parseDouble(scanner.nextLine().trim());
                parser.setVariable(var, val);
            }

            double result = parser.evaluate(input);
            System.out.println("Результат: " + result);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введено некорректное число для переменной");
        } catch (ExpressionException e) {
            System.out.println("Ошибка вычисления: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Непредвиденная ошибка: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}