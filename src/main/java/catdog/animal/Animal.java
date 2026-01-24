package catdog.animal;

public class Animal {
  protected String name;

  public Animal(String name) {
    this.name = name;
  }

  public void eat() {
    System.out.println(name + " ест");
  }

  public void sleep() {
    System.out.println(name + " спит");
  }

  public void makeSound() {
    System.out.println(name + " издает звук");
  }
}
