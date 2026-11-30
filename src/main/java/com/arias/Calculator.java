package com.arias;

import java.util.Stack;

public class Calculator {
    public static int evaluate(String expression) {
        if (expression == null) {
            throw new IllegalArgumentException("Выражение не должно быть null");
        }
        expression = expression.replaceAll("\\s+", "");
        if (expression.isEmpty()) {
            throw new IllegalArgumentException("Вы ничего не ввели");
        }
        if (!expression.matches("[0-9+*/()\\-]+")) {
            throw new IllegalArgumentException("Выражение содержит посторонние символы");
        }
        Stack<Integer> numbers = new Stack<>();
        Stack<Character> operators = new Stack<>();
        boolean expectNumber = true;
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            if (c == '(') {
                if (!expectNumber) {
                    throw new IllegalArgumentException("Некорректное расположение скобки");
                }
                operators.push(c);
            } else if (c == ')') {
                if (expectNumber) {
                    throw new IllegalArgumentException("Пустые скобки или отсутствует число");
                }
                while (!operators.empty() && operators.peek() != '(') {
                    calculate(numbers, operators);
                }
                if (operators.empty()) {
                    throw new IllegalArgumentException("Несбалансированные скобки");
                }
                operators.pop();
            } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                if (expectNumber) {
                    if (c == '-') {
                        operators.push('~');
                    } else {
                        throw new IllegalArgumentException("Некорректное расположение оператора");
                    }
                } else {
                    while (!operators.empty() && operators.peek() != '('
                            && getPriority(operators.peek()) >= getPriority(c)) {
                        calculate(numbers, operators);
                    }
                    operators.push(c);
                    expectNumber = true;
                }
            } else if (Character.isDigit(c)) {
                if (!expectNumber) {
                    throw new IllegalArgumentException("Некорректное выражение");
                }
                int number = 0;
                while (i < expression.length() && Character.isDigit(expression.charAt(i))) {
                    number = number * 10 + (expression.charAt(i) - '0');
                    i++;
                }
                numbers.push(number);
                i--;
                expectNumber = false;
            }
        }
        if (expectNumber) {
            throw new IllegalArgumentException("Выражение не завершено");
        }
        while (!operators.empty()) {
            if (operators.peek() == '(') {
                throw new IllegalArgumentException("Несбалансированные скобки");
            }
            calculate(numbers, operators);
        }
        if (numbers.size() != 1) {
            throw new IllegalArgumentException("Некорректное выражение");
        }
        return numbers.pop();
    }

    private static int getPriority(char operator) {
        return switch (operator) {
            case '~' -> 3;
            case '*', '/' -> 2;
            case '+', '-' -> 1;
            default -> 0;
        };
    }

    private static void calculate(Stack<Integer> numbers, Stack<Character> operators) {
        char operator = operators.pop();
        if (operator == '~') {
            if (numbers.isEmpty()) {
                throw new IllegalArgumentException("Отсутствует число для унарного минуса");
            }
            numbers.push(-numbers.pop());
            return;
        }
        if (numbers.size() < 2) {
            throw new IllegalArgumentException("Некорректное выражение");
        }
        int right = numbers.pop();
        int left = numbers.pop();
        int result;
        switch (operator) {
            case '+' -> result = left + right;
            case '-' -> result = left - right;
            case '*' -> result = left * right;
            case '/' -> {
                if (right == 0) {
                    throw new IllegalArgumentException("Деление на ноль");
                }
                result = left / right;
            }
            default -> throw new IllegalArgumentException("Неизвестный оператор");
        }
        numbers.push(result);
    }
}