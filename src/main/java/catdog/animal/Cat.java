package catdog.animal;

public class Cat extends Animal {
  public Cat(String name) {
    super(name);
  }

  public void purr() {
    System.out.println(name + " мурлычет");
  }

  @Override
  public void makeSound() {
    System.out.println(name + " мяукает");
  }
}
