package exceptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class NewClass {

  public static void main(String[] args) {
//    readFile("file.txt");
    stringLength(null);
  }

  public static int divide(int a, int b) {
    if (b == 0) {
      throw new IllegalArgumentException("Деление на 0 запрещено! Знаменатель не должен быть равен нулю!");
    }

    return a / b;
  }

  public static void stringLength(String string) {
    try {
      System.out.println(string.length());
    } catch (IllegalAccessError e) {
      System.out.println("String cannot be null!");
    } finally {
      System.out.println("Закрываю соединение с Базой данных");
    }
  }

  public static void readFile(String path) {
    try {
      Files.readString(Path.of(path));
    } catch (IOException e) {
      System.out.println("Ошибка во время чтения файла: " + e.getCause());
    }
  }
}
